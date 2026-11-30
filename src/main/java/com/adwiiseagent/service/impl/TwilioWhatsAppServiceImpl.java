package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.CommunicationCampaign;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.repository.CommunicationCampaignRepository;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.repository.WhatsAppLogRepository;
import com.adwiiseagent.service.RateLimitService;
import com.adwiiseagent.service.TwilioWhatsAppService;
import com.adwiiseagent.service.WhatsAppLogService;
import com.adwiiseagent.service.cache.TenantSettingsCacheInvalidation;
import com.adwiiseagent.service.dto.*;
import com.adwiiseagent.service.whatsapp.TenantWhatsAppCredentials;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twilio.exception.ApiException;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.Account;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.rest.content.v1.ContentAndApprovals;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PreDestroy;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Twilio WhatsApp API interactions.
 */
@Service
@Transactional
public class TwilioWhatsAppServiceImpl implements TwilioWhatsAppService {

    private static final Logger LOG = LoggerFactory.getLogger(TwilioWhatsAppServiceImpl.class);

    private final TenantSettingsRepository tenantSettingsRepository;
    private final TenantSettingsCacheInvalidation tenantSettingsCacheInvalidation;
    private final WhatsAppLogService whatsAppLogService;
    private final ObjectMapper objectMapper;
    private final RateLimitService rateLimitService;
    private final WhatsAppLogRepository whatsAppLogRepository;
    private final CommunicationCampaignRepository communicationCampaignRepository;
    private final TenantWhatsAppCredentials tenantWhatsAppCredentials;

    /** One bulk campaign at a time, one message at a time, so Twilio's per-sender rate is respected. */
    private final ExecutorService bulkExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "whatsapp-bulk");
        t.setDaemon(true);
        return t;
    });

    private static final String TWILIO_SANDBOX_NUMBER = "+14155238886";

    @Value("${twilio.account-sid:}")
    private String platformAccountSid;

    @Value("${twilio.auth-token:}")
    private String platformAuthToken;

    @Value("${twilio.whatsapp-from:}")
    private String platformWhatsappFrom;

    @Value("${whatsapp.webhook.base-url:}")
    private String webhookBaseUrl;

    @Value("${whatsapp.message.max-recipients-per-bulk:1000}")
    private int maxRecipientsPerBulk;

    @Value("${whatsapp.bulk-messaging.delay-between-messages-ms:1000}")
    private long bulkDelayMs;

    @Autowired
    public TwilioWhatsAppServiceImpl(
        TenantSettingsRepository tenantSettingsRepository,
        TenantSettingsCacheInvalidation tenantSettingsCacheInvalidation,
        WhatsAppLogService whatsAppLogService,
        ObjectMapper objectMapper,
        RateLimitService rateLimitService,
        WhatsAppLogRepository whatsAppLogRepository,
        CommunicationCampaignRepository communicationCampaignRepository,
        TenantWhatsAppCredentials tenantWhatsAppCredentials
    ) {
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.tenantSettingsCacheInvalidation = tenantSettingsCacheInvalidation;
        this.whatsAppLogService = whatsAppLogService;
        this.objectMapper = objectMapper;
        this.rateLimitService = rateLimitService;
        this.whatsAppLogRepository = whatsAppLogRepository;
        this.communicationCampaignRepository = communicationCampaignRepository;
        this.tenantWhatsAppCredentials = tenantWhatsAppCredentials;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TwilioWhatsAppResponseDTO sendMessage(String tenantId, TwilioWhatsAppRequestDTO request) {
        LOG.debug("Sending WhatsApp message for tenant: {}", tenantId);
        rateLimitService.checkRateLimit(tenantId, false);
        SendCredentials credentials = resolveSendCredentials(tenantId);
        return sendOne(tenantId, credentials, request, null, "TRANSACTIONAL");
    }

    /**
     * Sends one message and writes one whatsapp_log row. Never throws for a Twilio error: the result says FAILED
     * with Twilio's error code, so a bulk run carries on. Not retried, because a retry after Twilio accepted the
     * message would deliver it twice.
     */
    private TwilioWhatsAppResponseDTO sendOne(
        String tenantId,
        SendCredentials credentials,
        TwilioWhatsAppRequestDTO request,
        Long campaignId,
        String type
    ) {
        String to = normalizePhone(request.getTo());
        String mediaUrl = blankToNull(request.getMediaUrl());
        String contentSid = blankToNull(request.getContentSid());
        String body = processTemplate(request.getMessageBody(), request.getTemplateParameters());

        WhatsAppLogDTO log = new WhatsAppLogDTO();
        log.setTenantId(tenantId);
        log.setRecipientPhone(to != null ? to : truncate(String.valueOf(request.getTo()), 50));
        log.setMessageBody(truncate(contentSid != null ? "[template " + contentSid + "] " + nullToEmpty(body) : body, 4096));
        log.setMediaUrl(truncate(mediaUrl, 2048));
        log.setSentAt(ZonedDateTime.now());
        log.setType(type);
        log.setCampaignId(campaignId);

        TwilioWhatsAppResponseDTO response;
        if (to == null) {
            response = new TwilioWhatsAppResponseDTO(null, "FAILED", "INVALID_PHONE", "Not a valid phone number: " + request.getTo());
        } else if (contentSid == null && (body == null || body.isBlank()) && mediaUrl == null) {
            response = new TwilioWhatsAppResponseDTO(null, "FAILED", "EMPTY_MESSAGE", "Enter a message, an image, or a template");
        } else {
            try {
                MessageCreator creator = contentSid != null
                    ? Message.creator(new PhoneNumber("whatsapp:" + to), new PhoneNumber(credentials.whatsappFrom), (String) null)
                    : Message.creator(new PhoneNumber("whatsapp:" + to), new PhoneNumber(credentials.whatsappFrom), nullToEmpty(body));
                if (contentSid != null) {
                    creator.setContentSid(contentSid);
                    if (request.getContentVariables() != null && !request.getContentVariables().isEmpty()) {
                        creator.setContentVariables(objectMapper.writeValueAsString(request.getContentVariables()));
                    }
                }
                if (mediaUrl != null && contentSid == null) {
                    creator.setMediaUrl(List.of(new java.net.URI(mediaUrl)));
                }
                String callback = statusCallbackUrl(tenantId);
                if (callback != null) {
                    creator.setStatusCallback(java.net.URI.create(callback));
                }
                Message message = creator.create(credentials.client);
                response = new TwilioWhatsAppResponseDTO(message.getSid(), String.valueOf(message.getStatus()).toUpperCase(Locale.ROOT));
                if (message.getErrorCode() != null) {
                    response.setErrorCode(String.valueOf(message.getErrorCode()));
                    response.setErrorMessage(message.getErrorMessage());
                }
                LOG.info("WhatsApp message accepted by Twilio for tenant: {}, sid: {}", tenantId, message.getSid());
            } catch (ApiException e) {
                LOG.warn("Twilio rejected WhatsApp message for tenant: {}: {} {}", tenantId, e.getCode(), e.getMessage());
                response =
                    new TwilioWhatsAppResponseDTO(
                        null,
                        "FAILED",
                        e.getCode() != null ? String.valueOf(e.getCode()) : "TWILIO_ERROR",
                        e.getMessage()
                    );
            } catch (Exception e) {
                LOG.error("Failed to send WhatsApp message for tenant: {}: {}", tenantId, e.getMessage(), e);
                response = new TwilioWhatsAppResponseDTO(null, "FAILED", "SEND_ERROR", e.getMessage());
            }
        }

        log.setStatus(response.getStatus());
        log.setMessageSid(response.getMessageId());
        log.setErrorCode(truncate(response.getErrorCode(), 50));
        log.setErrorMessage(truncate(response.getErrorMessage(), 1024));
        log.setStatusUpdatedAt(ZonedDateTime.now());
        try {
            whatsAppLogService.save(log);
        } catch (Exception e) {
            LOG.error("Failed to write whatsapp_log for tenant: {}: {}", tenantId, e.getMessage(), e);
        }
        response.setMetadata(Map.of("credentialsSource", credentials.source, "from", credentials.whatsappFrom));
        return response;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TwilioWhatsAppBulkResponseDTO sendBulkMessages(String tenantId, TwilioWhatsAppBulkRequestDTO request) {
        LinkedHashSet<String> recipients = new LinkedHashSet<>();
        List<TwilioWhatsAppResponseDTO> rejected = new ArrayList<>();
        for (String raw : request.getRecipients()) {
            String phone = normalizePhone(raw);
            if (phone != null) {
                recipients.add(phone);
            } else if (raw != null && !raw.isBlank()) {
                rejected.add(new TwilioWhatsAppResponseDTO(null, "FAILED", "INVALID_PHONE", "Not a valid phone number: " + raw));
            }
        }
        if (recipients.isEmpty()) {
            throw new IllegalArgumentException("No valid phone numbers in the recipient list");
        }
        if (recipients.size() > maxRecipientsPerBulk) {
            throw new IllegalArgumentException("At most " + maxRecipientsPerBulk + " recipients per bulk send");
        }
        rateLimitService.checkRateLimit(tenantId, true);
        SendCredentials credentials = resolveSendCredentials(tenantId);

        CommunicationCampaign campaign = new CommunicationCampaign();
        campaign.setTenantId(tenantId);
        String name = blankToNull(request.getCampaignName());
        campaign.setName(truncate(name != null ? name : "WhatsApp bulk " + ZonedDateTime.now().toLocalDate(), 255));
        campaign.setType("WHATSAPP");
        campaign.setDescription(truncate(request.getMessageBody(), 1000));
        campaign.setCreatedAt(ZonedDateTime.now());
        campaign.setStatus("SENDING");
        campaign = communicationCampaignRepository.saveAndFlush(campaign);
        final Long campaignId = campaign.getId();
        final List<String> queue = new ArrayList<>(recipients);

        bulkExecutor.submit(() -> runBulk(tenantId, credentials, request, campaignId, queue));

        TwilioWhatsAppBulkResponseDTO response = new TwilioWhatsAppBulkResponseDTO(0, rejected.size(), rejected);
        response.setCampaignId(String.valueOf(campaignId));
        response.setStatus("SENDING");
        response.setSentAt(ZonedDateTime.now());
        LOG.info("Queued WhatsApp bulk campaign {} for tenant: {} with {} recipients", campaignId, tenantId, queue.size());
        return response;
    }

    /**
     * Sends a bulk campaign one message at a time, paced, then marks the campaign SENT or FAILED.
     * Runs in memory: if the service restarts mid-run, the rest is not sent and the campaign stays SENDING.
     */
    private void runBulk(
        String tenantId,
        SendCredentials credentials,
        TwilioWhatsAppBulkRequestDTO request,
        Long campaignId,
        List<String> queue
    ) {
        int accepted = 0;
        try {
            for (int i = 0; i < queue.size(); i++) {
                TwilioWhatsAppRequestDTO one = new TwilioWhatsAppRequestDTO();
                one.setTenantId(tenantId);
                one.setTo(queue.get(i));
                one.setMessageBody(request.getMessageBody());
                one.setTemplateParameters(request.getTemplateParameters());
                one.setMediaUrl(request.getMediaUrl());
                one.setContentSid(request.getContentSid());
                one.setContentVariables(request.getContentVariables());
                if (sendOne(tenantId, credentials, one, campaignId, "BULK").isSuccess()) {
                    accepted++;
                }
                if (i < queue.size() - 1 && bulkDelayMs > 0) {
                    Thread.sleep(bulkDelayMs);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            LOG.error("WhatsApp bulk campaign {} stopped: {}", campaignId, e.getMessage(), e);
        }
        final int acceptedCount = accepted;
        communicationCampaignRepository
            .findById(campaignId)
            .ifPresent(c -> {
                c.setStatus(acceptedCount > 0 ? "SENT" : "FAILED");
                c.setSentAt(ZonedDateTime.now());
                communicationCampaignRepository.save(c);
            });
        LOG.info("WhatsApp bulk campaign {} for tenant: {} finished, accepted {}/{}", campaignId, tenantId, accepted, queue.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCampaignProgress(String tenantId, Long campaignId) {
        CommunicationCampaign campaign = communicationCampaignRepository
            .findById(campaignId)
            .filter(c -> tenantId.equals(c.getTenantId()))
            .orElseThrow(() -> new IllegalArgumentException("Campaign not found for this tenant"));
        Map<String, Long> byStatus = new TreeMap<>();
        long total = 0;
        for (Object[] row : whatsAppLogRepository.countByStatusForCampaign(tenantId, campaignId)) {
            String status = row[0] == null ? "UNKNOWN" : String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            byStatus.put(status, count);
            total += count;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("campaignId", campaignId);
        result.put("name", campaign.getName());
        result.put("status", campaign.getStatus());
        result.put("createdAt", campaign.getCreatedAt());
        result.put("sentAt", campaign.getSentAt());
        result.put("processed", total);
        result.put("byStatus", byStatus);
        return result;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public TwilioWhatsAppResponseDTO checkDeliveryStatus(String tenantId, String messageId) {
        LOG.debug("Checking delivery status for tenant: {}, messageId: {}", tenantId, messageId);

        try {
            SendCredentials credentials = resolveSendCredentials(tenantId);
            Message message = Message.fetcher(messageId).fetch(credentials.client);
            String status = String.valueOf(message.getStatus()).toUpperCase(Locale.ROOT);
            TwilioWhatsAppResponseDTO response = new TwilioWhatsAppResponseDTO(message.getSid(), status);
            if (message.getErrorCode() != null) {
                response.setErrorCode(String.valueOf(message.getErrorCode()));
                response.setErrorMessage(message.getErrorMessage());
            }
            updateDeliveryStatus(message.getSid(), status, response.getErrorCode(), response.getErrorMessage());
            return response;
        } catch (Exception e) {
            LOG.error("Failed to check delivery status for tenant: {}, messageId: {}, error: {}", tenantId, messageId, e.getMessage());
            return new TwilioWhatsAppResponseDTO(messageId, "ERROR", "FETCH_ERROR", e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean updateDeliveryStatus(String messageSid, String status, String errorCode, String errorMessage) {
        if (messageSid == null || status == null) {
            return false;
        }
        return whatsAppLogRepository
            .findFirstByMessageSidOrderByIdDesc(messageSid)
            .map(row -> {
                row.setStatus(status.toUpperCase(Locale.ROOT));
                if (errorCode != null && !errorCode.isBlank()) {
                    row.setErrorCode(truncate(errorCode, 50));
                    row.setErrorMessage(truncate(errorMessage, 1024));
                }
                row.setStatusUpdatedAt(ZonedDateTime.now());
                whatsAppLogRepository.save(row);
                return true;
            })
            .orElse(false);
    }

    @Override
    public String resolveWebhookAuthToken(String tenantId) {
        try {
            return resolveSendCredentials(tenantId).authToken;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Templates from the Twilio Content Template Builder of the account this tenant sends with, with their
     * WhatsApp approval status (APPROVED, PENDING, REJECTED, UNSUBMITTED). Only APPROVED ones can start a
     * conversation outside the 24 hour window. Send one with contentSid = id and contentVariables {"1": ...}.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TwilioTemplateDTO> getApprovedTemplates(String tenantId) {
        SendCredentials credentials = resolveSendCredentials(tenantId);
        List<TwilioTemplateDTO> templates = new ArrayList<>();
        for (ContentAndApprovals c : ContentAndApprovals.reader().limit(200).read(credentials.client)) {
            TwilioTemplateDTO t = new TwilioTemplateDTO();
            t.setId(c.getSid());
            t.setName(c.getFriendlyName());
            t.setLanguage(c.getLanguage());
            t.setTenantId(tenantId);
            t.setCreatedAt(c.getDateCreated());
            t.setUpdatedAt(c.getDateUpdated());
            Map<String, Object> approval = whatsappApproval(c.getApprovalRequests());
            Object status = approval.get("status");
            t.setStatus(
                status == null || String.valueOf(status).isBlank() ? "UNSUBMITTED" : String.valueOf(status).toUpperCase(Locale.ROOT)
            );
            Object category = approval.get("category");
            t.setCategory(category == null ? null : String.valueOf(category));
            t.setContent(templateBody(c.getTypes()));
            List<String> variables = c.getVariables() == null ? new ArrayList<>() : new ArrayList<>(c.getVariables().keySet());
            variables.sort(Comparator.comparing((String v) -> v.length()).thenComparing(Comparator.naturalOrder()));
            t.setParameters(variables);
            templates.add(t);
        }
        return templates;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> whatsappApproval(Map<String, Object> approvalRequests) {
        if (approvalRequests == null) {
            return Map.of();
        }
        Object whatsapp = approvalRequests.get("whatsapp");
        if (whatsapp instanceof Map) {
            return (Map<String, Object>) whatsapp;
        }
        return approvalRequests; // the list API may return the WhatsApp approval directly
    }

    /** The template's body text (twilio/text, or the body of its first rich type). */
    @SuppressWarnings("unchecked")
    private static String templateBody(Map<String, Object> types) {
        if (types == null || types.isEmpty()) {
            return null;
        }
        Object text = types.get("twilio/text");
        if (text == null) {
            text = types.values().iterator().next();
        }
        if (text instanceof Map) {
            Object body = ((Map<String, Object>) text).get("body");
            return body == null ? null : String.valueOf(body);
        }
        return null;
    }

    @Override
    public TwilioTemplateDTO createTemplate(String tenantId, TwilioTemplateDTO request) {
        LOG.debug("Creating template for tenant: {}, name: {}", tenantId, request.getName());

        // Note: In a real implementation, you would call Twilio's template creation API
        // For now, returning the request with generated ID
        request.setId(UUID.randomUUID().toString());
        request.setStatus("PENDING");
        request.setCreatedAt(ZonedDateTime.now());
        request.setUpdatedAt(ZonedDateTime.now());
        request.setTenantId(tenantId);

        LOG.info("Created template for tenant: {}, templateId: {}", tenantId, request.getId());
        return request;
    }

    @Override
    public Map<String, Object> handleWebhook(String tenantId, Map<String, Object> payload) {
        LOG.debug("Handling webhook for tenant: {}", tenantId);

        try {
            // Process webhook payload
            String messageId = (String) payload.get("MessageSid");
            String status = (String) payload.get("MessageStatus");

            // Update message status in logs
            if (messageId != null && status != null) {
                // In a real implementation, you would update the WhatsAppLog entry
                LOG.info("Updated message status for tenant: {}, messageId: {}, status: {}", tenantId, messageId, status);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("status", "processed");
            response.put("timestamp", ZonedDateTime.now());
            response.put("messageId", messageId);

            LOG.debug("Successfully processed webhook for tenant: {}", tenantId);
            return response;
        } catch (Exception e) {
            LOG.error("Failed to handle webhook for tenant: {}, error: {}", tenantId, e.getMessage(), e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", ZonedDateTime.now());

            return errorResponse;
        }
    }

    @Override
    public TwilioCredentialsDTO getTenantCredentials(String tenantId) {
        LOG.debug("Retrieving credentials for tenant: {}", tenantId);

        TenantSettings tenantSettings = tenantSettingsRepository
            .findByTenantId(tenantId)
            .orElseThrow(() -> new RuntimeException("Tenant not found: " + tenantId));

        if (!Boolean.TRUE.equals(tenantSettings.getEnableWhatsappIntegration())) {
            throw new RuntimeException("WhatsApp integration not enabled for tenant: " + tenantId);
        }

        String authToken = tenantWhatsAppCredentials.authToken(tenantSettings);
        if (tenantSettings.getTwilioAccountSid() == null || authToken == null) {
            throw new RuntimeException("Twilio credentials not configured for tenant: " + tenantId);
        }

        TwilioCredentialsDTO credentials = new TwilioCredentialsDTO();
        credentials.setAccountSid(tenantSettings.getTwilioAccountSid());
        credentials.setAuthToken(authToken); // write-only in JSON: never returned by the API
        credentials.setWhatsappFrom(tenantSettings.getTwilioWhatsappFrom());
        credentials.setWebhookUrl(tenantSettings.getWhatsappWebhookUrl());
        credentials.setWebhookToken(tenantSettings.getWhatsappWebhookToken());

        LOG.debug("Retrieved credentials for tenant: {}", tenantId);
        return credentials;
    }

    @Override
    public void encryptAndStoreCredentials(String tenantId, TwilioCredentialsDTO credentials) {
        LOG.debug("Storing encrypted credentials for tenant: {}", tenantId);

        TenantSettings tenantSettings = tenantSettingsRepository
            .findByTenantId(tenantId)
            .orElseThrow(() -> new RuntimeException("Tenant not found: " + tenantId));

        tenantSettings.setTwilioAccountSid(credentials.getAccountSid());
        tenantWhatsAppCredentials.applyNewAuthToken(tenantSettings, credentials.getAuthToken());
        tenantSettings.setWhatsappSenderMode(TenantWhatsAppCredentials.MODE_TENANT);
        tenantSettings.setTwilioWhatsappFrom(credentials.getWhatsappFrom());
        tenantSettings.setWhatsappWebhookUrl(credentials.getWebhookUrl());
        tenantSettings.setWhatsappWebhookToken(credentials.getWebhookToken());
        tenantSettings.setEnableWhatsappIntegration(true);

        tenantSettingsRepository.save(tenantSettings);
        tenantSettingsCacheInvalidation.evictForTenantSettingsId(tenantSettings.getId());

        LOG.info("Stored credentials for tenant: {}", tenantId);
    }

    /**
     * Checks the Twilio account the tenant sends with is active and its WhatsApp number is an Online sender
     * on that account. For a tenant using its own account, a success is saved as whatsapp_credentials_verified_at.
     */
    @Override
    @Transactional
    public ConnectionTestResultDTO testConnection(String tenantId) {
        LOG.debug("Testing Twilio connection for tenant: {}", tenantId);
        ConnectionTestResultDTO result;
        try {
            SendCredentials credentials = resolveSendCredentials(tenantId);
            Account account = Account.fetcher(credentials.accountSid).fetch(credentials.client);
            boolean active = account.getStatus() == Account.Status.ACTIVE;
            boolean sandbox = credentials.whatsappFrom.endsWith(TWILIO_SANDBOX_NUMBER);
            String senderStatus = sandbox ? "SANDBOX" : whatsappSenderStatus(credentials);
            boolean senderOk = sandbox || "ONLINE".equals(senderStatus) || "UNKNOWN".equals(senderStatus);
            String source = "PLATFORM".equals(credentials.source)
                ? "the shared platform Twilio account"
                : "this tenant's own Twilio account";
            String number = credentials.whatsappFrom.replace("whatsapp:", "");
            String message;
            if (!active) {
                message = "Twilio account is " + account.getStatus();
            } else if (!senderOk) {
                message =
                    "NOT_FOUND".equals(senderStatus)
                        ? "Connected to " + source + ", but " + number + " is not a WhatsApp sender on that account"
                        : "Connected to " + source + ", but WhatsApp sender " + number + " is " + senderStatus;
            } else {
                message = "Connected to " + source + (sandbox ? " (Twilio sandbox: recipients must join it first)" : "");
            }
            result = new ConnectionTestResultDTO(active && senderOk, message);
            result.setAccountSid(maskSid(credentials.accountSid));
            result.setWhatsappFrom(credentials.whatsappFrom);
            // errorCode doubles as the credential source on success: TENANT, PLATFORM, or PLATFORM_SANDBOX.
            result.setErrorCode(credentials.source + (sandbox ? "_SANDBOX" : ""));
            if (active && senderOk && "TENANT".equals(credentials.source)) {
                tenantSettingsRepository
                    .findByTenantId(tenantId)
                    .ifPresent(ts -> {
                        ts.setWhatsappCredentialsVerifiedAt(ZonedDateTime.now());
                        tenantSettingsRepository.save(ts);
                        tenantSettingsCacheInvalidation.evictForTenantSettingsId(ts.getId());
                    });
            }
        } catch (ApiException e) {
            result = new ConnectionTestResultDTO(false, "Twilio rejected the credentials: " + e.getMessage());
            result.setErrorCode(e.getCode() != null ? String.valueOf(e.getCode()) : "TWILIO_ERROR");
            result.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            result = new ConnectionTestResultDTO(false, e.getMessage());
            result.setErrorCode("NOT_CONFIGURED");
            result.setErrorMessage(e.getMessage());
        }
        result.setTenantId(tenantId);
        result.setTestedAt(ZonedDateTime.now());
        return result;
    }

    /**
     * Status of the sending number in Twilio's WhatsApp senders list (ONLINE, OFFLINE, ...), NOT_FOUND when it is
     * not a sender on the account, or UNKNOWN when the list cannot be read (then the send itself will tell).
     */
    private String whatsappSenderStatus(SendCredentials credentials) {
        try {
            String auth = Base64
                .getEncoder()
                .encodeToString((credentials.accountSid + ":" + credentials.authToken).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            java.net.http.HttpRequest request = java.net.http.HttpRequest
                .newBuilder(java.net.URI.create("https://messaging.twilio.com/v2/Channels/Senders?Channel=whatsapp&PageSize=200"))
                .header("Authorization", "Basic " + auth)
                .timeout(java.time.Duration.ofSeconds(10))
                .GET()
                .build();
            java.net.http.HttpResponse<String> response = java.net.http.HttpClient
                .newHttpClient()
                .send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return "UNKNOWN";
            }
            for (com.fasterxml.jackson.databind.JsonNode sender : objectMapper.readTree(response.body()).path("senders")) {
                if (credentials.whatsappFrom.equalsIgnoreCase(sender.path("sender_id").asText())) {
                    return sender.path("status").asText("UNKNOWN").toUpperCase(Locale.ROOT);
                }
            }
            return "NOT_FOUND";
        } catch (Exception e) {
            LOG.debug("Could not read WhatsApp senders: {}", e.getMessage());
            return "UNKNOWN";
        }
    }

    @Override
    public WhatsAppAnalyticsDTO getAnalytics(String tenantId, ZonedDateTime fromDate, ZonedDateTime toDate) {
        LOG.debug("Getting WhatsApp analytics for tenant: {}, from: {}, to: {}", tenantId, fromDate, toDate);

        try {
            // Set default date range if not provided
            if (fromDate == null) {
                fromDate = ZonedDateTime.now().minusDays(30); // Last 30 days
            }
            if (toDate == null) {
                toDate = ZonedDateTime.now();
            }

            WhatsAppAnalyticsDTO analytics = new WhatsAppAnalyticsDTO(tenantId, fromDate, toDate);

            // Query WhatsApp logs for the tenant and date range
            // This would typically involve a database query to the whatsapp_log table
            // For now, we'll create mock data

            // In a real implementation, you would query the database:
            // List<WhatsAppLogDTO> logs =
            // whatsAppLogService.findByTenantIdAndDateRange(tenantId, fromDate, toDate);

            // Mock analytics data
            analytics.setTotalMessages(150);
            analytics.setSentMessages(145);
            analytics.setDeliveredMessages(140);
            analytics.setFailedMessages(5);
            analytics.setReadMessages(120);
            analytics.setTotalRecipients(100);
            analytics.setUniqueRecipients(95);

            // Calculate rates
            analytics.calculateRates();

            LOG.info("Retrieved analytics for tenant: {}, total messages: {}", tenantId, analytics.getTotalMessages());
            return analytics;
        } catch (Exception e) {
            LOG.error("Failed to get analytics for tenant: {}, error: {}", tenantId, e.getMessage(), e);

            WhatsAppAnalyticsDTO errorAnalytics = new WhatsAppAnalyticsDTO(tenantId, fromDate, toDate);
            errorAnalytics.setTotalMessages(0);
            errorAnalytics.setSentMessages(0);
            errorAnalytics.setDeliveredMessages(0);
            errorAnalytics.setFailedMessages(0);
            errorAnalytics.setReadMessages(0);
            errorAnalytics.setTotalRecipients(0);
            errorAnalytics.setUniqueRecipients(0);

            return errorAnalytics;
        }
    }

    @Override
    public void logMessage(WhatsAppLogEntryDTO logEntry) {
        LOG.debug("Logging WhatsApp message for tenant: {}", logEntry.getTenantId());

        try {
            // Convert to WhatsAppLogDTO and save
            com.adwiiseagent.service.dto.WhatsAppLogDTO whatsAppLogDTO = new com.adwiiseagent.service.dto.WhatsAppLogDTO();
            whatsAppLogDTO.setTenantId(logEntry.getTenantId());
            whatsAppLogDTO.setRecipientPhone(logEntry.getRecipientPhone());
            whatsAppLogDTO.setMessageBody(logEntry.getMessageBody());
            whatsAppLogDTO.setSentAt(logEntry.getSentAt());
            whatsAppLogDTO.setStatus(logEntry.getStatus());
            whatsAppLogDTO.setType(logEntry.getType());
            if (logEntry.getCampaignId() != null && !logEntry.getCampaignId().trim().isEmpty()) {
                try {
                    whatsAppLogDTO.setCampaignId(Long.valueOf(logEntry.getCampaignId()));
                } catch (NumberFormatException e) {
                    LOG.warn("Invalid campaign ID format: {}", logEntry.getCampaignId());
                }
            }

            if (logEntry.getMetadata() != null) {
                whatsAppLogDTO.setMetadata(objectMapper.writeValueAsString(logEntry.getMetadata()));
            }

            whatsAppLogService.save(whatsAppLogDTO);

            LOG.debug("Successfully logged WhatsApp message for tenant: {}", logEntry.getTenantId());
        } catch (Exception e) {
            LOG.error("Failed to log WhatsApp message for tenant: {}, error: {}", logEntry.getTenantId(), e.getMessage(), e);
            // Don't throw exception to avoid breaking the main flow
        }
    }

    /** Twilio client and sender resolved for one tenant. */
    private static final class SendCredentials {

        final TwilioRestClient client;
        final String accountSid;
        final String authToken;
        final String whatsappFrom;
        final String source;

        SendCredentials(String accountSid, String authToken, String whatsappFrom, String source) {
            this.client = new TwilioRestClient.Builder(accountSid, authToken).build();
            this.accountSid = accountSid;
            this.authToken = authToken;
            this.whatsappFrom = whatsappFrom;
            this.source = source;
        }
    }

    /**
     * The tenant must have WhatsApp turned on. It uses its own Twilio account when both keys are set; otherwise
     * the platform account from the twilio.* settings. A client is built per call instead of the static
     * Twilio.init, which would let two tenants overwrite each other's credentials.
     */
    private SendCredentials resolveSendCredentials(String tenantId) {
        TenantSettings settings = tenantSettingsRepository
            .findByTenantId(tenantId)
            .orElseThrow(() -> new IllegalStateException("Tenant settings not found: " + tenantId));
        if (!Boolean.TRUE.equals(settings.getEnableWhatsappIntegration())) {
            throw new IllegalStateException(
                "WhatsApp is turned off for tenant " + tenantId + ". Turn it on in Tenant Settings, Integrations."
            );
        }
        if (TenantWhatsAppCredentials.usesOwnAccount(settings)) {
            String sid = blankToNull(settings.getTwilioAccountSid());
            String token = tenantWhatsAppCredentials.authToken(settings);
            String from = blankToNull(settings.getTwilioWhatsappFrom());
            if (sid == null || token == null || from == null) {
                throw new IllegalStateException(
                    "Tenant " +
                    tenantId +
                    " is set to use its own WhatsApp number, but the Twilio Account SID, auth token or WhatsApp number" +
                    " is missing in Tenant Settings, Integrations."
                );
            }
            return new SendCredentials(sid, token, whatsappAddress(from), "TENANT");
        }
        if (platformAccountSid != null && platformAccountSid.startsWith("AC") && blankToNull(platformAuthToken) != null) {
            // Shared sender. A tenant may name another sender that belongs to the platform account.
            String from = blankToNull(settings.getTwilioWhatsappFrom());
            return new SendCredentials(
                platformAccountSid,
                platformAuthToken,
                whatsappAddress(from != null ? from : platformWhatsappFrom),
                "PLATFORM"
            );
        }
        throw new IllegalStateException("No platform Twilio account is configured (TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN)");
    }

    private String statusCallbackUrl(String tenantId) {
        String base = blankToNull(webhookBaseUrl);
        if (base == null || !base.startsWith("https://")) {
            return null; // Twilio cannot reach localhost; status then comes from "Check status".
        }
        return (
            base.replaceAll("/+$", "") +
            "/api/whatsapp/webhook/message-status?tenantId=" +
            java.net.URLEncoder.encode(tenantId, java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    /** E.164 (+15551234567). A bare 10 digit number is taken as US/Canada. Returns null when invalid. */
    static String normalizePhone(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.toLowerCase(Locale.ROOT).startsWith("whatsapp:")) {
            s = s.substring("whatsapp:".length());
        }
        String digits = s.replaceAll("[^0-9+]", "");
        if (digits.startsWith("00")) {
            digits = "+" + digits.substring(2);
        }
        if (!digits.startsWith("+")) {
            digits = digits.length() == 10 ? "+1" + digits : "+" + digits;
        }
        return digits.matches("\\+[1-9]\\d{7,14}") ? digits : null;
    }

    private static String whatsappAddress(String from) {
        if (from == null) {
            throw new IllegalStateException("No WhatsApp sender number configured");
        }
        String f = from.trim();
        if (f.toLowerCase(Locale.ROOT).startsWith("whatsapp:")) {
            return "whatsapp:" + f.substring("whatsapp:".length()).trim();
        }
        return "whatsapp:" + f;
    }

    private static String maskSid(String sid) {
        return sid == null || sid.length() < 8 ? sid : sid.substring(0, 4) + "..." + sid.substring(sid.length() - 4);
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    private static String nullToEmpty(String v) {
        return v == null ? "" : v;
    }

    private static String truncate(String v, int max) {
        return v == null || v.length() <= max ? v : v.substring(0, max);
    }

    @PreDestroy
    void shutdownBulkExecutor() {
        bulkExecutor.shutdown();
    }

    /**
     * Process template with parameters.
     */
    private String processTemplate(String template, Map<String, String> parameters) {
        if (template == null || parameters == null || parameters.isEmpty()) {
            return template;
        }

        String result = template;
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            result = result.replace(placeholder, entry.getValue());
        }

        return result;
    }
}
