package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.service.TwilioWhatsAppService;
import com.adwiiseagent.service.dto.ConnectionTestResultDTO;
import com.adwiiseagent.service.dto.MessageTemplateDTO;
import com.adwiiseagent.service.dto.TwilioTemplateDTO;
import com.adwiiseagent.service.dto.TwilioWhatsAppBulkRequestDTO;
import com.adwiiseagent.service.dto.TwilioWhatsAppBulkResponseDTO;
import com.adwiiseagent.service.dto.TwilioWhatsAppRequestDTO;
import com.adwiiseagent.service.dto.TwilioWhatsAppResponseDTO;
import com.adwiiseagent.service.dto.WhatsAppAnalyticsDTO;
import com.adwiiseagent.service.exception.WhatsAppRateLimitException;
import jakarta.validation.Valid;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing WhatsApp message operations.
 */
@RestController
@RequestMapping("/api/whatsapp")
public class WhatsAppResource {

    private static final Logger LOG = LoggerFactory.getLogger(WhatsAppResource.class);
    private static final String ENTITY_NAME = "whatsapp";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TwilioWhatsAppService twilioWhatsAppService;

    public WhatsAppResource(TwilioWhatsAppService twilioWhatsAppService) {
        this.twilioWhatsAppService = twilioWhatsAppService;
    }

    /**
     * {@code POST /api/whatsapp/send-message} : Send a WhatsApp message.
     *
     * @param request The message request containing tenantId and message details
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the
     *         response in body
     */
    @PostMapping("/send-message")
    public ResponseEntity<?> sendMessage(@Valid @RequestBody TwilioWhatsAppRequestDTO request) {
        LOG.debug("REST request to send WhatsApp message for tenant: {}", request.getTenantId());
        if (isBlank(request.getTenantId())) {
            return badRequest("Tenant ID is required");
        }
        if (isBlank(request.getTo())) {
            return badRequest("Recipient phone number is required");
        }
        if (isBlank(request.getMessageBody()) && isBlank(request.getMediaUrl()) && isBlank(request.getContentSid())) {
            return badRequest("Enter a message, an image, or a template");
        }
        try {
            return ResponseEntity.ok(twilioWhatsAppService.sendMessage(request.getTenantId(), request));
        } catch (WhatsAppRateLimitException e) {
            return ResponseEntity.status(429).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return badRequest(e.getMessage());
        }
    }

    /**
     * {@code POST /api/whatsapp/send-bulk} : Queue a bulk WhatsApp send. Returns at once with the campaign id;
     * the service sends one message at a time in the background (see GET /campaigns/{id}/progress).
     */
    @PostMapping("/send-bulk")
    public ResponseEntity<?> sendBulkMessages(@Valid @RequestBody TwilioWhatsAppBulkRequestDTO request) {
        LOG.debug("REST request to send bulk WhatsApp messages for tenant: {}", request.getTenantId());
        if (isBlank(request.getTenantId())) {
            return badRequest("Tenant ID is required");
        }
        if (request.getRecipients() == null || request.getRecipients().isEmpty()) {
            return badRequest("Add at least one recipient");
        }
        if (isBlank(request.getMessageBody()) && isBlank(request.getMediaUrl()) && isBlank(request.getContentSid())) {
            return badRequest("Enter a message, an image, or a template");
        }
        try {
            return ResponseEntity.ok(twilioWhatsAppService.sendBulkMessages(request.getTenantId(), request));
        } catch (WhatsAppRateLimitException e) {
            return ResponseEntity.status(429).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return badRequest(e.getMessage());
        }
    }

    private static ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("message", message == null ? "Bad request" : message));
    }

    /**
     * {@code GET /api/whatsapp/campaigns/{campaignId}/progress} : Progress of a bulk send (whatsapp_log counts by status).
     */
    @GetMapping("/campaigns/{campaignId}/progress")
    public ResponseEntity<Map<String, Object>> getCampaignProgress(@PathVariable Long campaignId, @RequestParam String tenantId) {
        try {
            return ResponseEntity.ok(twilioWhatsAppService.getCampaignProgress(tenantId, campaignId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * {@code GET /api/whatsapp/delivery-status/{messageId}} : Check message
     * delivery status.
     *
     * @param messageId The Twilio message ID
     * @param tenantId  The tenant ID (required for tenant isolation)
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the
     *         status in body
     */
    @GetMapping("/delivery-status/{messageId}")
    public ResponseEntity<TwilioWhatsAppResponseDTO> checkDeliveryStatus(@PathVariable String messageId, @RequestParam String tenantId) {
        LOG.debug("REST request to check delivery status for messageId: {}, tenantId: {}", messageId, tenantId);

        try {
            // Validate message ID
            if (messageId == null || messageId.trim().isEmpty()) {
                throw new BadRequestAlertException("Message ID is required", ENTITY_NAME, "messageidrequired");
            }

            // Validate tenant ID
            if (tenantId == null || tenantId.trim().isEmpty()) {
                throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
            }

            TwilioWhatsAppResponseDTO result = twilioWhatsAppService.checkDeliveryStatus(tenantId, messageId);

            LOG.debug("Retrieved delivery status for messageId: {}, tenantId: {}, status: {}", messageId, tenantId, result.getStatus());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            LOG.error("Failed to check delivery status for messageId: {}, tenantId: {}, error: {}", messageId, tenantId, e.getMessage(), e);
            throw new BadRequestAlertException(
                "Failed to check delivery status: " + e.getMessage(),
                ENTITY_NAME,
                "checkdeliverystatuserror"
            );
        }
    }

    /**
     * {@code GET /api/whatsapp/test-connection} : Test Twilio connection and
     * credentials.
     *
     * @param tenantId The tenant ID (required for tenant isolation)
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the
     *         connection test result in body
     */
    @GetMapping("/test-connection")
    public ResponseEntity<ConnectionTestResultDTO> testConnection(@RequestParam String tenantId) {
        LOG.debug("REST request to test Twilio connection for tenant: {}", tenantId);

        try {
            // Validate tenant ID
            if (tenantId == null || tenantId.trim().isEmpty()) {
                throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
            }

            ConnectionTestResultDTO result = twilioWhatsAppService.testConnection(tenantId);

            LOG.info("Connection test completed for tenant: {}, success: {}", tenantId, result.isSuccess());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            LOG.error("Failed to test connection for tenant: {}, error: {}", tenantId, e.getMessage(), e);
            throw new BadRequestAlertException("Failed to test connection: " + e.getMessage(), ENTITY_NAME, "testconnectionerror");
        }
    }

    /**
     * {@code GET /api/whatsapp/templates} : Get approved WhatsApp message
     * templates.
     *
     * @param tenantId The tenant ID (required for tenant isolation)
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the
     *         list of templates in body
     */
    @GetMapping("/templates")
    public ResponseEntity<List<TwilioTemplateDTO>> getTemplates(@RequestParam String tenantId) {
        LOG.debug("REST request to get WhatsApp templates for tenant: {}", tenantId);

        try {
            // Validate tenant ID
            if (tenantId == null || tenantId.trim().isEmpty()) {
                throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
            }

            List<TwilioTemplateDTO> templates = twilioWhatsAppService.getApprovedTemplates(tenantId);

            LOG.info("Retrieved {} templates for tenant: {}", templates.size(), tenantId);
            return ResponseEntity.ok(templates);
        } catch (RuntimeException e) {
            LOG.error("Failed to get templates for tenant: {}, error: {}", tenantId, e.getMessage(), e);
            throw new BadRequestAlertException("Failed to get templates: " + e.getMessage(), ENTITY_NAME, "gettemplateserror");
        }
    }

    /**
     * {@code POST /api/whatsapp/templates} : Create a new WhatsApp message
     * template.
     *
     * @param tenantId The tenant ID (required for tenant isolation)
     * @param request  The template creation request
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the
     *         created template in body
     */
    @PostMapping("/templates")
    public ResponseEntity<TwilioTemplateDTO> createTemplate(@RequestParam String tenantId, @Valid @RequestBody TwilioTemplateDTO request) {
        LOG.debug("REST request to create WhatsApp template for tenant: {}", tenantId);

        try {
            // Validate tenant ID
            if (tenantId == null || tenantId.trim().isEmpty()) {
                throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
            }

            // Validate template request
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                throw new BadRequestAlertException("Template name is required", ENTITY_NAME, "templatenamerequired");
            }

            if (request.getContent() == null || request.getContent().trim().isEmpty()) {
                throw new BadRequestAlertException("Template content is required", ENTITY_NAME, "templatecontentrequired");
            }

            TwilioTemplateDTO template = twilioWhatsAppService.createTemplate(tenantId, request);

            LOG.info("Created template for tenant: {}, templateId: {}", tenantId, template.getId());
            return ResponseEntity.ok(template);
        } catch (RuntimeException e) {
            LOG.error("Failed to create template for tenant: {}, error: {}", tenantId, e.getMessage(), e);
            throw new BadRequestAlertException("Failed to create template: " + e.getMessage(), ENTITY_NAME, "createtemplateerror");
        }
    }

    /**
     * {@code GET /api/whatsapp/analytics} : Get WhatsApp analytics for a tenant.
     *
     * @param tenantId The tenant ID (required for tenant isolation)
     * @param fromDate The start date for analytics (optional, defaults to 30 days
     *                 ago)
     * @param toDate   The end date for analytics (optional, defaults to now)
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the
     *         analytics data in body
     */
    @GetMapping("/analytics")
    public ResponseEntity<WhatsAppAnalyticsDTO> getAnalytics(
        @RequestParam String tenantId,
        @RequestParam(required = false) ZonedDateTime fromDate,
        @RequestParam(required = false) ZonedDateTime toDate
    ) {
        LOG.debug("REST request to get WhatsApp analytics for tenant: {}, from: {}, to: {}", tenantId, fromDate, toDate);

        try {
            // Validate tenant ID
            if (tenantId == null || tenantId.trim().isEmpty()) {
                throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
            }

            WhatsAppAnalyticsDTO analytics = twilioWhatsAppService.getAnalytics(tenantId, fromDate, toDate);

            LOG.info("Retrieved analytics for tenant: {}, total messages: {}", tenantId, analytics.getTotalMessages());
            return ResponseEntity.ok(analytics);
        } catch (RuntimeException e) {
            LOG.error("Failed to get analytics for tenant: {}, error: {}", tenantId, e.getMessage(), e);
            throw new BadRequestAlertException("Failed to get analytics: " + e.getMessage(), ENTITY_NAME, "getanalyticserror");
        }
    }
}
