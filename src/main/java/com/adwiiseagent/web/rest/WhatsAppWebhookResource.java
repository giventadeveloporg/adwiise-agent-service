package com.adwiiseagent.web.rest;

import com.adwiiseagent.service.TwilioWhatsAppService;
import com.twilio.security.RequestValidator;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Twilio WhatsApp status callbacks. The service sets the callback URL on every message it sends when
 * {@code whatsapp.webhook.base-url} is a public https URL:
 * {@code <base>/api/whatsapp/webhook/message-status?tenantId=<tenant>}.
 * Requests are checked with Twilio's X-Twilio-Signature (HMAC of the URL and form fields, keyed by the
 * auth token of the Twilio account that sent the message), then the matching whatsapp_log row is updated.
 * The path is public in SecurityConfiguration because Twilio sends no JWT.
 */
@RestController
@RequestMapping("/api/whatsapp/webhook")
public class WhatsAppWebhookResource {

    private static final Logger LOG = LoggerFactory.getLogger(WhatsAppWebhookResource.class);

    private final TwilioWhatsAppService twilioWhatsAppService;

    @Value("${whatsapp.webhook.base-url:}")
    private String webhookBaseUrl;

    public WhatsAppWebhookResource(TwilioWhatsAppService twilioWhatsAppService) {
        this.twilioWhatsAppService = twilioWhatsAppService;
    }

    /** {@code POST /api/whatsapp/webhook/message-status} : Twilio message status callback. */
    @PostMapping("/message-status")
    public ResponseEntity<String> handleMessageStatus(HttpServletRequest request, @RequestParam(required = false) String tenantId) {
        return handle(request, tenantId);
    }

    /** {@code POST /api/whatsapp/webhook/delivery-status} : same as message-status (older callback path). */
    @PostMapping("/delivery-status")
    public ResponseEntity<String> handleDeliveryStatus(HttpServletRequest request, @RequestParam(required = false) String tenantId) {
        return handle(request, tenantId);
    }

    private ResponseEntity<String> handle(HttpServletRequest request, String tenantId) {
        if (tenantId == null || tenantId.isBlank()) {
            return ResponseEntity.badRequest().body("tenantId is required");
        }
        String authToken = twilioWhatsAppService.resolveWebhookAuthToken(tenantId);
        if (authToken == null) {
            LOG.warn("WhatsApp status callback for tenant {} without WhatsApp set up", tenantId);
            return ResponseEntity.badRequest().body("WhatsApp is not set up for this tenant");
        }
        if (!isValidTwilioSignature(request, authToken)) {
            LOG.warn("Invalid Twilio signature on WhatsApp status callback for tenant {}", tenantId);
            return ResponseEntity.status(403).body("Invalid signature");
        }

        String messageSid = request.getParameter("MessageSid");
        String status = request.getParameter("MessageStatus");
        boolean updated = twilioWhatsAppService.updateDeliveryStatus(
            messageSid,
            status,
            request.getParameter("ErrorCode"),
            request.getParameter("ErrorMessage")
        );
        LOG.debug("WhatsApp status callback tenant={} sid={} status={} updated={}", tenantId, messageSid, status, updated);
        // Always 200 for a signed request, so Twilio does not retry for a message we did not log.
        return ResponseEntity.ok("ok");
    }

    /**
     * Twilio signs the public URL it called (with its query string) plus the POST form fields. Behind a load
     * balancer the request arrives as http on another host, so the URL is rebuilt from whatsapp.webhook.base-url.
     */
    private boolean isValidTwilioSignature(HttpServletRequest request, String authToken) {
        String signature = request.getHeader("X-Twilio-Signature");
        if (signature == null || signature.isBlank()) {
            return false;
        }
        String base = webhookBaseUrl == null || webhookBaseUrl.isBlank()
            ? request.getRequestURL().toString().replace(request.getRequestURI(), "")
            : webhookBaseUrl.replaceAll("/+$", "");
        String query = request.getQueryString();
        String url = base + request.getRequestURI() + (query != null ? "?" + query : "");

        Set<String> queryNames = new HashSet<>();
        if (query != null) {
            for (String pair : query.split("&")) {
                int eq = pair.indexOf('=');
                queryNames.add(URLDecoder.decode(eq >= 0 ? pair.substring(0, eq) : pair, StandardCharsets.UTF_8));
            }
        }
        Map<String, String> form = new HashMap<>();
        request
            .getParameterMap()
            .forEach((name, values) -> {
                if (!queryNames.contains(name) && values != null && values.length > 0) {
                    form.put(name, values[0]);
                }
            });
        return new RequestValidator(authToken).validate(url, form, signature);
    }
}
