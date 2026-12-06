package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.security.TenantContext;
import com.adwiiseagent.service.FacilityManualPaymentMethodService;
import com.adwiiseagent.service.dto.FacilityManualPaymentMethodDTO;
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
 * REST for facility space manual payment methods.
 *
 * GET  /api/facility-manual-payment-methods/space/{spaceId}
 * GET  /api/facility-manual-payment-methods/space/{spaceId}/checkout
 * PUT  /api/facility-manual-payment-methods/space/{spaceId}
 */
@RestController
@RequestMapping("/api/facility-manual-payment-methods")
public class FacilityManualPaymentMethodResource {

    private static final String ENTITY_NAME = "facilityManualPaymentMethod";

    private final Logger log = LoggerFactory.getLogger(FacilityManualPaymentMethodResource.class);

    private final FacilityManualPaymentMethodService service;

    public FacilityManualPaymentMethodResource(FacilityManualPaymentMethodService service) {
        this.service = service;
    }

    @GetMapping("/space/{spaceId}")
    public ResponseEntity<List<FacilityManualPaymentMethodDTO>> getForSpace(@PathVariable("spaceId") Long spaceId) {
        log.debug("REST request to get facility manual payment methods for space {}", spaceId);
        return ResponseEntity.ok(service.findForSpace(requireTenantId(), spaceId));
    }

    @GetMapping("/space/{spaceId}/checkout")
    public ResponseEntity<List<FacilityManualPaymentMethodDTO>> getForCheckout(@PathVariable("spaceId") Long spaceId) {
        log.debug("REST request to get checkout facility manual payment methods for space {}", spaceId);
        return ResponseEntity.ok(service.findAvailableForCheckout(requireTenantId(), spaceId));
    }

    @PutMapping("/space/{spaceId}")
    public ResponseEntity<List<FacilityManualPaymentMethodDTO>> replaceForSpace(
        @PathVariable("spaceId") Long spaceId,
        @Valid @RequestBody List<FacilityManualPaymentMethodDTO> methods
    ) {
        log.debug("REST request to replace facility manual payment methods for space {}: {}", spaceId, methods);
        return ResponseEntity.ok(service.replaceForSpace(requireTenantId(), spaceId, methods));
    }

    private String requireTenantId() {
        String tenantId = TenantContext.getCurrentTenant();
        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantIdRequired");
        }
        return tenantId;
    }
}
