package com.adwiiseagent.service.facility;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.properties.BatchJobProperties;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Asks adwiise-agent-batch-jobs to email about facility booking state changes.
 */
@Component
public class FacilityBookingNotificationSender {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityBookingNotificationSender.class);
    private static final String ENDPOINT = "/api/batch-jobs/facility-booking-notification-email";

    private final WebClient webClient;
    private final BatchJobProperties batchJobProperties;
    private final FacilitySpaceRepository spaceRepository;

    public FacilityBookingNotificationSender(
        @Qualifier("batchJobsWebClient") WebClient batchJobsWebClient,
        BatchJobProperties batchJobProperties,
        FacilitySpaceRepository spaceRepository
    ) {
        this.webClient = batchJobsWebClient;
        this.batchJobProperties = batchJobProperties;
        this.spaceRepository = spaceRepository;
    }

    public void send(FacilityBookingDTO booking, String eventType) {
        if (!Boolean.TRUE.equals(batchJobProperties.getEnabled())) {
            LOG.debug("Batch jobs disabled; no facility booking email for {}", booking.getId());
            return;
        }
        FacilitySpace space = null;
        if (booking.getFacilitySpaceId() != null) {
            space = spaceRepository.findById(booking.getFacilitySpaceId()).orElse(null);
        }
        Map<String, Object> body = new HashMap<>();
        body.put("tenantId", booking.getTenantId());
        body.put("bookingId", booking.getId());
        body.put("eventType", eventType);
        body.put("requesterName", booking.getRequesterName());
        body.put("requesterEmail", booking.getRequesterEmail());
        body.put("requesterPhone", booking.getRequesterPhone());
        body.put("organizationName", booking.getOrganizationName());
        body.put("purpose", booking.getPurpose());
        body.put("facilitySpaceId", booking.getFacilitySpaceId());
        body.put("spaceName", space != null ? space.getName() : null);
        body.put(
            "spaceAddressText",
            space != null && space.getAddressText() != null && !space.getAddressText().isBlank() ? space.getAddressText().trim() : null
        );
        body.put("status", booking.getStatus());
        body.put("quotedAmount", booking.getQuotedAmount());
        body.put("depositAmount", booking.getDepositAmount());
        body.put("currency", booking.getCurrency());
        body.put("startAt", booking.getStartAt() == null ? null : booking.getStartAt().toOffsetDateTime().toString());
        body.put("endAt", booking.getEndAt() == null ? null : booking.getEndAt().toOffsetDateTime().toString());
        if (booking.getManualPaymentMethodType() != null && !booking.getManualPaymentMethodType().isBlank()) {
            body.put("manualPaymentMethodType", booking.getManualPaymentMethodType().trim());
        }
        webClient
            .post()
            .uri(ENDPOINT)
            .bodyValue(body)
            .retrieve()
            .toBodilessEntity()
            .timeout(Duration.ofMillis(batchJobProperties.getTimeout()))
            .subscribe(
                ok -> LOG.info("Facility booking {} email ({}) handed to batch jobs", booking.getId(), eventType),
                err -> LOG.warn("Facility booking {} email ({}) not sent: {}", booking.getId(), eventType, err.getMessage())
            );
    }
}
