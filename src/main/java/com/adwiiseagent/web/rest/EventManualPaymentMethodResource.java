package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.security.TenantContext;
import com.adwiiseagent.service.EventManualPaymentMethodService;
import com.adwiiseagent.service.dto.EventManualPaymentMethodDTO;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the manual payment methods an event accepts.
 *
 * GET  /api/event-manual-payment-methods/event/{eventId}           every row, for the admin editor
 * GET  /api/event-manual-payment-methods/event/{eventId}/checkout  methods to show the buyer (with tenant fallback)
 * PUT  /api/event-manual-payment-methods/event/{eventId}           replace the event's methods
 *
 * The tenant comes from the X-Tenant-ID header (TenantContext).
 */
@RestController
@RequestMapping("/api/event-manual-payment-methods")
public class EventManualPaymentMethodResource {

    private static final String ENTITY_NAME = "eventManualPaymentMethod";

    private final Logger log = LoggerFactory.getLogger(EventManualPaymentMethodResource.class);

    private final EventManualPaymentMethodService service;

    public EventManualPaymentMethodResource(EventManualPaymentMethodService service) {
        this.service = service;
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<EventManualPaymentMethodDTO>> getForEvent(@PathVariable("eventId") Long eventId) {
        log.debug("REST request to get manual payment methods for event {}", eventId);
        return ResponseEntity.ok(service.findForEvent(requireTenantId(), eventId));
    }

    @GetMapping("/event/{eventId}/checkout")
    public ResponseEntity<List<EventManualPaymentMethodDTO>> getForCheckout(@PathVariable("eventId") Long eventId) {
        log.debug("REST request to get checkout manual payment methods for event {}", eventId);
        return ResponseEntity.ok(service.findAvailableForCheckout(requireTenantId(), eventId));
    }

    @PutMapping("/event/{eventId}")
    public ResponseEntity<List<EventManualPaymentMethodDTO>> replaceForEvent(
        @PathVariable("eventId") Long eventId,
        @Valid @RequestBody List<EventManualPaymentMethodDTO> methods
    ) {
        log.debug("REST request to replace manual payment methods for event {}: {}", eventId, methods);
        return ResponseEntity.ok(service.replaceForEvent(requireTenantId(), eventId, methods));
    }

    private String requireTenantId() {
        String tenantId = TenantContext.getCurrentTenant();
        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantIdRequired");
        }
        return tenantId;
    }
}
