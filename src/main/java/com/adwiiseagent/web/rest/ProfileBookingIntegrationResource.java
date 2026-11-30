package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.service.booking.CalendlyBookingService;
import com.adwiiseagent.service.dto.ProfileBookingIntegrationDTO;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * The site owner's Calendly connection. The tenant comes from {@code tenantId} (query or body) or the X-Tenant-ID header.
 * Responses never contain the access token or the webhook signing key.
 */
@RestController
@RequestMapping("/api/profile-booking-integrations")
public class ProfileBookingIntegrationResource {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileBookingIntegrationResource.class);
    private static final String ENTITY_NAME = "profileBookingIntegration";

    private final CalendlyBookingService calendlyBookingService;

    public ProfileBookingIntegrationResource(CalendlyBookingService calendlyBookingService) {
        this.calendlyBookingService = calendlyBookingService;
    }

    /** Body of the connect call: the owner's Calendly personal access token. */
    public static class CalendlyConnectRequest {

        private String tenantId;
        private String accessToken;

        public String getTenantId() {
            return tenantId;
        }

        public void setTenantId(String tenantId) {
            this.tenantId = tenantId;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        @Override
        public String toString() {
            return "CalendlyConnectRequest{tenantId='" + tenantId + "'}";
        }
    }

    private static String tenant(String tenantId, String header) {
        String value = tenantId != null && !tenantId.isBlank() ? tenantId : header;
        if (value == null || value.isBlank()) {
            throw new BadRequestAlertException("tenantId is required", ENTITY_NAME, "tenantidrequired");
        }
        return value.trim();
    }

    /** GET /calendly : the connection status, or 204 when Calendly was never connected. */
    @GetMapping("/calendly")
    public ResponseEntity<ProfileBookingIntegrationDTO> getCalendly(
        @RequestParam(value = "tenantId", required = false) String tenantId,
        @RequestHeader(value = "X-Tenant-ID", required = false) String tenantHeader
    ) {
        return calendlyBookingService
            .findForTenant(tenant(tenantId, tenantHeader))
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** POST /calendly/connect : validates the token, creates the webhook and copies the next 60 days of bookings. */
    @PostMapping("/calendly/connect")
    public ResponseEntity<ProfileBookingIntegrationDTO> connectCalendly(
        @RequestBody CalendlyConnectRequest request,
        @RequestHeader(value = "X-Tenant-ID", required = false) String tenantHeader
    ) {
        String tenantId = tenant(request.getTenantId(), tenantHeader);
        LOG.debug("REST request to connect Calendly for tenant {}", tenantId);
        return ResponseEntity.ok(calendlyBookingService.connect(tenantId, request.getAccessToken()));
    }

    /** POST /calendly/disconnect : deletes the webhook and forgets the token; copied appointments stay. */
    @PostMapping("/calendly/disconnect")
    public ResponseEntity<ProfileBookingIntegrationDTO> disconnectCalendly(
        @RequestParam(value = "tenantId", required = false) String tenantId,
        @RequestHeader(value = "X-Tenant-ID", required = false) String tenantHeader
    ) {
        return calendlyBookingService
            .disconnect(tenant(tenantId, tenantHeader))
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** POST /calendly/sync : copies the tenant's bookings now. */
    @PostMapping("/calendly/sync")
    public ResponseEntity<ProfileBookingIntegrationDTO> syncCalendly(
        @RequestParam(value = "tenantId", required = false) String tenantId,
        @RequestHeader(value = "X-Tenant-ID", required = false) String tenantHeader
    ) {
        return calendlyBookingService
            .syncTenant(tenant(tenantId, tenantHeader))
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** POST /calendly/reconcile-all : nightly job from adwiise-agent-batch-jobs (every tenant). */
    @PostMapping("/calendly/reconcile-all")
    public ResponseEntity<Map<String, Object>> reconcileAll() {
        LOG.info("REST request to reconcile every Calendly connection");
        return ResponseEntity.ok(calendlyBookingService.reconcileAll());
    }
}
