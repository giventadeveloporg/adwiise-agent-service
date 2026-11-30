package com.adwiiseagent.service.booking;

import com.adwiiseagent.domain.ProfileAppointment;
import com.adwiiseagent.domain.ProfileAudienceContact;
import com.adwiiseagent.domain.ProfileBookingIntegration;
import com.adwiiseagent.domain.ProfileService;
import com.adwiiseagent.domain.PublicProfile;
import com.adwiiseagent.domain.enumeration.ProfileAudienceContactOptInStatus;
import com.adwiiseagent.domain.enumeration.ProfileAudienceContactSource;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfileAppointmentRepository;
import com.adwiiseagent.repository.ProfileAudienceContactRepository;
import com.adwiiseagent.repository.ProfileBookingIntegrationRepository;
import com.adwiiseagent.repository.ProfileServiceRepository;
import com.adwiiseagent.repository.PublicProfileRepository;
import com.adwiiseagent.service.EmailSubscriptionTokenService;
import com.adwiiseagent.service.booking.CalendlyApiClient.CalendlyApiException;
import com.adwiiseagent.service.dto.ProfileBookingIntegrationDTO;
import com.adwiiseagent.service.mapper.ProfileBookingIntegrationMapper;
import com.adwiiseagent.service.payment.encryption.PaymentCredentialEncryptionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Connects a site owner's own Calendly account and copies its bookings into profile_appointment.
 *
 * <p>The owner pastes one personal access token in the admin. The service then reads the account, creates a webhook
 * subscription for invitee.created / invitee.canceled, and syncs the next 60 days at once. The nightly reconcile
 * (called by adwiise-agent-batch-jobs) repairs any missed webhook and marks past appointments COMPLETED.
 */
@Service
@Transactional
public class CalendlyBookingService {

    private static final Logger LOG = LoggerFactory.getLogger(CalendlyBookingService.class);
    private static final String ENTITY_NAME = "profileBookingIntegration";
    private static final String PROVIDER = "CALENDLY";
    private static final long SIGNATURE_TOLERANCE_SECONDS = 300;

    private final ProfileBookingIntegrationRepository integrationRepository;
    private final ProfileAppointmentRepository appointmentRepository;
    private final PublicProfileRepository publicProfileRepository;
    private final ProfileServiceRepository profileServiceRepository;
    private final ProfileAudienceContactRepository audienceContactRepository;
    private final EmailSubscriptionTokenService emailSubscriptionTokenService;
    private final PaymentCredentialEncryptionService encryptionService;
    private final CalendlyApiClient calendly;
    private final AppointmentNotificationSender notificationSender;
    private final ProfileBookingIntegrationMapper integrationMapper;
    private final ObjectMapper objectMapper;
    private final String webhookBaseUrl;
    private final SecureRandom random = new SecureRandom();

    public CalendlyBookingService(
        ProfileBookingIntegrationRepository integrationRepository,
        ProfileAppointmentRepository appointmentRepository,
        PublicProfileRepository publicProfileRepository,
        ProfileServiceRepository profileServiceRepository,
        ProfileAudienceContactRepository audienceContactRepository,
        EmailSubscriptionTokenService emailSubscriptionTokenService,
        PaymentCredentialEncryptionService encryptionService,
        CalendlyApiClient calendly,
        AppointmentNotificationSender notificationSender,
        ProfileBookingIntegrationMapper integrationMapper,
        ObjectMapper objectMapper,
        @Value("${profile-booking.webhook-base-url:http://localhost:8080}") String webhookBaseUrl
    ) {
        this.integrationRepository = integrationRepository;
        this.appointmentRepository = appointmentRepository;
        this.publicProfileRepository = publicProfileRepository;
        this.profileServiceRepository = profileServiceRepository;
        this.audienceContactRepository = audienceContactRepository;
        this.emailSubscriptionTokenService = emailSubscriptionTokenService;
        this.encryptionService = encryptionService;
        this.calendly = calendly;
        this.notificationSender = notificationSender;
        this.integrationMapper = integrationMapper;
        this.objectMapper = objectMapper;
        this.webhookBaseUrl = webhookBaseUrl.endsWith("/") ? webhookBaseUrl.substring(0, webhookBaseUrl.length() - 1) : webhookBaseUrl;
    }

    // ------------------------------------------------------------------ admin actions

    @Transactional(readOnly = true)
    public Optional<ProfileBookingIntegrationDTO> findForTenant(String tenantId) {
        return integrationRepository.findByTenantIdAndProvider(tenantId, PROVIDER).map(integrationMapper::toDto);
    }

    /**
     * Connects (or reconnects) the tenant's Calendly account with a personal access token.
     * Fills public_profile.booking_url with the owner's Calendly page when it is empty, so one paste is enough.
     */
    public ProfileBookingIntegrationDTO connect(String tenantId, String accessToken) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException("tenantId is required", ENTITY_NAME, "tenantidrequired");
        }
        String token = accessToken == null ? "" : accessToken.trim();
        if (token.isEmpty()) {
            throw new BadRequestAlertException("Paste your Calendly personal access token", ENTITY_NAME, "tokenrequired");
        }
        PublicProfile profile = publicProfileRepository
            .findFirstByTenantId(tenantId)
            .orElseThrow(() -> new BadRequestAlertException("Save the personal profile first", ENTITY_NAME, "noprofile"));

        JsonNode user;
        try {
            user = calendly.currentUser(token);
        } catch (CalendlyApiException ex) {
            LOG.warn("Calendly refused the token for tenant {}: {}", tenantId, ex.getMessage());
            // The error key (error.calendlytokenrefused / error.calendlyunreachable) is what the admin shows.
            if (ex.getStatus() == 401) {
                throw new BadRequestAlertException("Calendly did not accept this token", ENTITY_NAME, "calendlytokenrefused");
            }
            throw new BadRequestAlertException("Could not reach Calendly: " + ex.getMessage(), ENTITY_NAME, "calendlyunreachable");
        }

        ProfileBookingIntegration integration = integrationRepository
            .findByTenantIdAndProvider(tenantId, PROVIDER)
            .orElseGet(ProfileBookingIntegration::new);
        // A reconnect replaces the old webhook; remove it with the old token while we still have it.
        deleteWebhookQuietly(integration);

        integration.setTenantId(tenantId);
        integration.setPublicProfileId(profile.getId());
        integration.setProvider(PROVIDER);
        integration.setAccountEmail(text(user, "email"));
        integration.setAccountTimeZone(text(user, "timezone"));
        integration.setExternalUserUri(text(user, "uri"));
        integration.setExternalOrganizationUri(text(user, "current_organization"));
        integration.setAccessTokenEncrypted(encryptionService.encrypt(token));
        integration.setStatus("CONNECTED");
        integration.setLastError(null);
        integration.setWebhookSubscriptionUri(null);
        integration.setWebhookSigningKeyEncrypted(null);
        integration = integrationRepository.save(integration);

        String signingKey = randomHex(32);
        String callbackUrl = webhookBaseUrl + "/api/webhooks/calendly/" + integration.getId();
        try {
            String subscriptionUri = calendly.createWebhookSubscription(
                token,
                callbackUrl,
                integration.getExternalOrganizationUri(),
                integration.getExternalUserUri(),
                signingKey
            );
            integration.setWebhookSubscriptionUri(subscriptionUri);
            integration.setWebhookSigningKeyEncrypted(encryptionService.encrypt(signingKey));
        } catch (CalendlyApiException ex) {
            LOG.warn("Calendly webhook not created for tenant {}: {}", tenantId, ex.getMessage());
            integration.setLastError(
                "Calendly did not accept the instant booking notification (" +
                ex.getStatus() +
                "). Bookings are still copied every night. " +
                abbreviate(ex.getMessage(), 400)
            );
        }

        String schedulingUrl = text(user, "scheduling_url");
        if ((profile.getBookingUrl() == null || profile.getBookingUrl().isBlank()) && schedulingUrl != null) {
            profile.setBookingUrl(schedulingUrl);
        }
        if (profile.getBookingProvider() == null) {
            profile.setBookingProvider(PROVIDER);
        }
        publicProfileRepository.save(profile);

        integration = integrationRepository.save(integration);
        syncQuietly(integration, token);
        return integrationMapper.toDto(integrationRepository.save(integration));
    }

    /** Stops copying bookings: deletes the webhook and forgets the token. Appointments already copied stay. */
    public Optional<ProfileBookingIntegrationDTO> disconnect(String tenantId) {
        return integrationRepository
            .findByTenantIdAndProvider(tenantId, PROVIDER)
            .map(integration -> {
                deleteWebhookQuietly(integration);
                integration.setStatus("DISCONNECTED");
                integration.setAccessTokenEncrypted(null);
                integration.setWebhookSigningKeyEncrypted(null);
                integration.setWebhookSubscriptionUri(null);
                integration.setLastError(null);
                return integrationMapper.toDto(integrationRepository.save(integration));
            });
    }

    /** Syncs one tenant now (the admin's Sync now button). */
    public Optional<ProfileBookingIntegrationDTO> syncTenant(String tenantId) {
        return integrationRepository
            .findByTenantIdAndProvider(tenantId, PROVIDER)
            .map(integration -> {
                String token = decrypt(integration.getAccessTokenEncrypted());
                if (token == null) {
                    throw new BadRequestAlertException("Calendly is not connected", ENTITY_NAME, "notconnected");
                }
                syncQuietly(integration, token);
                return integrationMapper.toDto(integrationRepository.save(integration));
            });
    }

    /** Nightly job: sync every connected account, then mark past appointments COMPLETED. */
    public Map<String, Object> reconcileAll() {
        int synced = 0;
        int failed = 0;
        for (ProfileBookingIntegration integration : integrationRepository.findByStatusIn(List.of("CONNECTED", "ERROR"))) {
            String token = decrypt(integration.getAccessTokenEncrypted());
            if (token == null) {
                continue;
            }
            if (syncQuietly(integration, token)) {
                synced++;
            } else {
                failed++;
            }
            integrationRepository.save(integration);
        }
        int completed = appointmentRepository.markPastAsCompleted(ZonedDateTime.now());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("synced", synced);
        result.put("failed", failed);
        result.put("markedCompleted", completed);
        LOG.info("Calendly reconcile: {}", result);
        return result;
    }

    // ------------------------------------------------------------------ webhook

    /**
     * Handles a Calendly webhook delivery for one integration. Returns false when the signature is wrong.
     * Calendly-Webhook-Signature is {@code t=<unix seconds>,v1=<hex HMAC-SHA256 of "t.body">}.
     */
    public boolean handleWebhook(Long integrationId, String rawBody, String signatureHeader) {
        ProfileBookingIntegration integration = integrationRepository.findById(integrationId).orElse(null);
        if (integration == null || "DISCONNECTED".equals(integration.getStatus())) {
            return false;
        }
        String signingKey = decrypt(integration.getWebhookSigningKeyEncrypted());
        if (signingKey == null || !signatureMatches(rawBody, signatureHeader, signingKey)) {
            LOG.warn("Calendly webhook for integration {} has a bad signature", integrationId);
            return false;
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(rawBody);
        } catch (Exception ex) {
            LOG.warn("Calendly webhook for integration {} is not JSON", integrationId);
            return true;
        }
        String event = text(root, "event");
        JsonNode invitee = root.path("payload");
        if (!"invitee.created".equals(event) && !"invitee.canceled".equals(event)) {
            return true;
        }
        String token = decrypt(integration.getAccessTokenEncrypted());
        upsertInvitee(integration, token, invitee.path("scheduled_event"), invitee, new HashMap<>(), true);
        return true;
    }

    static boolean signatureMatches(String rawBody, String header, String signingKey) {
        if (header == null || rawBody == null) {
            return false;
        }
        String t = null;
        String v1 = null;
        for (String part : header.split(",")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length == 2 && "t".equals(kv[0])) {
                t = kv[1];
            } else if (kv.length == 2 && "v1".equals(kv[0])) {
                v1 = kv[1];
            }
        }
        if (t == null || v1 == null) {
            return false;
        }
        try {
            long sent = Long.parseLong(t);
            if (Math.abs(Instant.now().getEpochSecond() - sent) > SIGNATURE_TOLERANCE_SECONDS) {
                return false;
            }
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal((t + "." + rawBody).getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                v1.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception ex) {
            return false;
        }
    }

    // ------------------------------------------------------------------ sync

    /** Copies the past 2 days and next 60 days of bookings. Records the outcome on the integration; never throws. */
    private boolean syncQuietly(ProfileBookingIntegration integration, String token) {
        try {
            DateTimeFormatter iso = DateTimeFormatter.ISO_INSTANT;
            Instant now = Instant.now();
            String min = iso.format(now.minus(2, ChronoUnit.DAYS));
            String max = iso.format(now.plus(60, ChronoUnit.DAYS));
            Map<String, JsonNode> eventTypes = new HashMap<>();
            for (JsonNode event : calendly.listScheduledEvents(token, integration.getExternalUserUri(), min, max)) {
                for (JsonNode invitee : calendly.listInvitees(token, text(event, "uri"))) {
                    upsertInvitee(integration, token, event, invitee, eventTypes, false);
                }
            }
            integration.setLastSyncedAt(ZonedDateTime.now());
            if ("ERROR".equals(integration.getStatus())) {
                integration.setStatus("CONNECTED");
            }
            if (integration.getLastError() != null && integration.getLastError().startsWith("Sync failed")) {
                integration.setLastError(null);
            }
            return true;
        } catch (CalendlyApiException ex) {
            LOG.warn("Calendly sync failed for tenant {}: {}", integration.getTenantId(), ex.getMessage());
            if (ex.getStatus() == 401) {
                integration.setStatus("ERROR");
                integration.setLastError("Sync failed: Calendly no longer accepts the token. Paste a new personal access token.");
            } else {
                integration.setLastError("Sync failed: " + abbreviate(ex.getMessage(), 900));
            }
            return false;
        }
    }

    /**
     * Inserts or updates one appointment from a Calendly invitee and its scheduled event,
     * adds the booker to the audience list, and (for webhooks) emails the owner when something changed.
     */
    private void upsertInvitee(
        ProfileBookingIntegration integration,
        String token,
        JsonNode event,
        JsonNode invitee,
        Map<String, JsonNode> eventTypes,
        boolean notify
    ) {
        String inviteeUri = text(invitee, "uri");
        String email = text(invitee, "email");
        ZonedDateTime start = time(event, "start_time");
        ZonedDateTime end = time(event, "end_time");
        if (inviteeUri == null || email == null || start == null || end == null) {
            LOG.warn("Skipping Calendly invitee without uri, email or times for tenant {}", integration.getTenantId());
            return;
        }

        Optional<ProfileAppointment> stored = appointmentRepository.findBySourceAndExternalInviteeUri(PROVIDER, inviteeUri);
        ProfileAppointment appointment = stored.orElseGet(ProfileAppointment::new);
        String previousStatus = appointment.getStatus();
        boolean isNew = stored.isEmpty();

        boolean canceled = "canceled".equalsIgnoreCase(text(invitee, "status")) || "canceled".equalsIgnoreCase(text(event, "status"));
        String status;
        if (canceled) {
            status = invitee.path("rescheduled").asBoolean(false) ? "RESCHEDULED" : "CANCELLED";
        } else if ("COMPLETED".equals(previousStatus) || "NO_SHOW".equals(previousStatus)) {
            status = previousStatus;
        } else {
            status = "SCHEDULED";
        }

        appointment.setTenantId(integration.getTenantId());
        appointment.setPublicProfileId(integration.getPublicProfileId());
        appointment.setSource(PROVIDER);
        appointment.setStatus(status);
        appointment.setExternalInviteeUri(inviteeUri);
        appointment.setExternalEventUri(text(event, "uri"));
        appointment.setEventTypeUri(text(event, "event_type"));
        appointment.setEventTypeName(text(event, "name"));
        appointment.setInviteeName(clip(text(invitee, "name"), 255));
        appointment.setInviteeEmail(email.toLowerCase(Locale.ROOT));
        appointment.setInviteePhone(clip(text(invitee, "text_reminder_number"), 64));
        appointment.setInviteeTimeZone(clip(text(invitee, "timezone"), 64));
        appointment.setStartAt(start);
        appointment.setEndAt(end);
        JsonNode location = event.path("location");
        appointment.setLocationType(clip(locationType(text(location, "type")), 32));
        String where = text(location, "join_url") != null ? text(location, "join_url") : text(location, "location");
        appointment.setLocationValue(clip(where, 1024));
        appointment.setAnswersJson(answersJson(invitee.path("questions_and_answers")));
        appointment.setCancelUrl(clip(text(invitee, "cancel_url"), 1024));
        appointment.setRescheduleUrl(clip(text(invitee, "reschedule_url"), 1024));
        if (canceled) {
            JsonNode cancellation = invitee.path("cancellation").isMissingNode()
                ? event.path("cancellation")
                : invitee.path("cancellation");
            appointment.setCancelReason(clip(text(cancellation, "reason"), 1000));
            ZonedDateTime cancelledAt = time(cancellation, "created_at");
            appointment.setCancelledAt(cancelledAt != null ? cancelledAt : ZonedDateTime.now());
        }
        if (appointment.getProfileServiceId() == null) {
            appointment.setProfileServiceId(matchService(integration.getTenantId(), token, appointment.getEventTypeUri(), eventTypes));
        }
        appointment.setAudienceContactId(upsertContact(integration, email, text(invitee, "name")));
        appointment = appointmentRepository.save(appointment);

        if (!notify) {
            return;
        }
        String eventType = null;
        if (isNew && "SCHEDULED".equals(status)) {
            eventType = "BOOKED";
        } else if (!status.equals(previousStatus) && ("CANCELLED".equals(status) || "RESCHEDULED".equals(status))) {
            eventType = status;
        }
        if (eventType != null) {
            PublicProfile profile = publicProfileRepository.findById(integration.getPublicProfileId()).orElse(null);
            notificationSender.send(
                appointment,
                eventType,
                profile == null ? null : profile.getContactEmail(),
                profile == null ? null : profile.getDisplayName(),
                integration.getAccountTimeZone()
            );
        }
    }

    /** The tenant's active service whose Book link (cta_url) is this Calendly event type's page. */
    private Long matchService(String tenantId, String token, String eventTypeUri, Map<String, JsonNode> eventTypes) {
        if (token == null || eventTypeUri == null) {
            return null;
        }
        try {
            JsonNode eventType = eventTypes.computeIfAbsent(eventTypeUri, uri -> calendly.getResource(token, uri));
            String schedulingUrl = normalizeUrl(text(eventType, "scheduling_url"));
            if (schedulingUrl == null) {
                return null;
            }
            for (ProfileService service : profileServiceRepository.findByTenantId(tenantId)) {
                if (schedulingUrl.equals(normalizeUrl(service.getCtaUrl()))) {
                    return service.getId();
                }
            }
        } catch (CalendlyApiException ex) {
            LOG.debug("Could not read Calendly event type {}: {}", eventTypeUri, ex.getMessage());
        }
        return null;
    }

    /** Adds the booker to the owner's audience list (source BOOKING, opt-in PENDING: a booking is not a newsletter sign-up). */
    private Long upsertContact(ProfileBookingIntegration integration, String rawEmail, String name) {
        String email = rawEmail.trim().toLowerCase(Locale.ROOT);
        Optional<ProfileAudienceContact> existing = audienceContactRepository.findByTenantIdAndEmail(integration.getTenantId(), email);
        if (existing.isPresent()) {
            return existing.orElseThrow().getId();
        }
        ZonedDateTime now = ZonedDateTime.now();
        ProfileAudienceContact contact = new ProfileAudienceContact();
        contact.setTenantId(integration.getTenantId());
        contact.setPublicProfileId(integration.getPublicProfileId());
        contact.setEmail(email);
        if (name != null && !name.isBlank()) {
            String[] parts = name.trim().split("\\s+", 2);
            contact.setFirstName(clip(parts[0], 255));
            contact.setLastName(parts.length > 1 ? clip(parts[1], 255) : null);
        }
        contact.setSource(ProfileAudienceContactSource.BOOKING);
        contact.setOptInStatus(ProfileAudienceContactOptInStatus.PENDING);
        contact.setUnsubscribeToken(emailSubscriptionTokenService.generateEmailSubscriptionToken(email, integration.getTenantId()));
        contact.setCreatedAt(now);
        contact.setUpdatedAt(now);
        return audienceContactRepository.save(contact).getId();
    }

    // ------------------------------------------------------------------ helpers

    private void deleteWebhookQuietly(ProfileBookingIntegration integration) {
        String token = decrypt(integration.getAccessTokenEncrypted());
        if (token == null || integration.getWebhookSubscriptionUri() == null) {
            return;
        }
        try {
            calendly.deleteWebhookSubscription(token, integration.getWebhookSubscriptionUri());
        } catch (CalendlyApiException ex) {
            LOG.warn("Could not delete Calendly webhook {}: {}", integration.getWebhookSubscriptionUri(), ex.getMessage());
        }
    }

    private String decrypt(String encrypted) {
        if (encrypted == null || encrypted.isBlank()) {
            return null;
        }
        try {
            return encryptionService.decrypt(encrypted);
        } catch (RuntimeException ex) {
            LOG.warn("Could not decrypt a Calendly secret: {}", ex.getMessage());
            return null;
        }
    }

    private String answersJson(JsonNode questionsAndAnswers) {
        if (!questionsAndAnswers.isArray() || questionsAndAnswers.isEmpty()) {
            return null;
        }
        ArrayNode out = objectMapper.createArrayNode();
        for (JsonNode qa : questionsAndAnswers) {
            out.addObject().put("question", text(qa, "question")).put("answer", text(qa, "answer"));
        }
        return out.toString();
    }

    private static String locationType(String calendlyType) {
        if (calendlyType == null) {
            return null;
        }
        return switch (calendlyType) {
            case "physical", "ask_invitee" -> "IN_PERSON";
            case "outbound_call", "inbound_call" -> "PHONE";
            case "zoom", "zoom_conference", "google_conference", "microsoft_teams_conference", "webex_conference", "gotomeeting" -> "VIDEO";
            default -> "OTHER";
        };
    }

    private static String normalizeUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        String u = url.trim().toLowerCase(Locale.ROOT).replaceFirst("^https?://(www\\.)?", "");
        int query = u.indexOf('?');
        if (query >= 0) {
            u = u.substring(0, query);
        }
        return u.endsWith("/") ? u.substring(0, u.length() - 1) : u;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        if (value == null || value.isNull() || value.isMissingNode()) {
            return null;
        }
        String s = value.asText();
        return s.isBlank() ? null : s;
    }

    private static ZonedDateTime time(JsonNode node, String field) {
        String value = text(node, field);
        if (value == null) {
            return null;
        }
        try {
            return ZonedDateTime.parse(value).withZoneSameInstant(ZoneOffset.UTC);
        } catch (Exception ex) {
            return null;
        }
    }

    private static String clip(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() > max ? value.substring(0, max) : value;
    }

    private static String abbreviate(String value, int max) {
        return clip(value, max);
    }

    private String randomHex(int bytes) {
        byte[] buffer = new byte[bytes];
        random.nextBytes(buffer);
        return HexFormat.of().formatHex(buffer);
    }
}
