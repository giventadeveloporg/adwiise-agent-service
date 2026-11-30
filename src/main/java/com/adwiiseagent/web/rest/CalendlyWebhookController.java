package com.adwiiseagent.web.rest;

import com.adwiiseagent.service.booking.CalendlyBookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Receives invitee.created / invitee.canceled from a site owner's Calendly account.
 * Public (no JWT): the Calendly-Webhook-Signature header is checked against the key the service gave Calendly.
 */
@RestController
@RequestMapping("/api/webhooks/calendly")
public class CalendlyWebhookController {

    private static final Logger LOG = LoggerFactory.getLogger(CalendlyWebhookController.class);

    private final CalendlyBookingService calendlyBookingService;

    public CalendlyWebhookController(CalendlyBookingService calendlyBookingService) {
        this.calendlyBookingService = calendlyBookingService;
    }

    @PostMapping("/{integrationId}")
    public ResponseEntity<Void> receive(
        @PathVariable("integrationId") Long integrationId,
        @RequestBody String rawBody,
        @RequestHeader(value = "Calendly-Webhook-Signature", required = false) String signature
    ) {
        boolean accepted;
        try {
            accepted = calendlyBookingService.handleWebhook(integrationId, rawBody, signature);
        } catch (RuntimeException ex) {
            Throwable root = ex;
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            // Calendly retries a failed delivery, and the nightly reconcile copies it anyway.
            LOG.error("Calendly webhook for integration {} failed: {}", integrationId, root.toString());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        if (!accepted) {
            LOG.warn("Rejected Calendly webhook for integration {}", integrationId);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().build();
    }
}
