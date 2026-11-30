package com.adwiiseagent.service.booking;

import com.adwiiseagent.domain.ProfileAppointment;
import com.adwiiseagent.properties.BatchJobProperties;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Asks adwiise-agent-batch-jobs to email the site owner about a booking, a cancellation or a reschedule.
 * Fire and forget: a failed email never fails the Calendly webhook.
 */
@Component
public class AppointmentNotificationSender {

    private static final Logger LOG = LoggerFactory.getLogger(AppointmentNotificationSender.class);
    private static final String ENDPOINT = "/api/batch-jobs/appointment-notification-email";

    private final WebClient webClient;
    private final BatchJobProperties batchJobProperties;

    public AppointmentNotificationSender(
        @Qualifier("batchJobsWebClient") WebClient batchJobsWebClient,
        BatchJobProperties batchJobProperties
    ) {
        this.webClient = batchJobsWebClient;
        this.batchJobProperties = batchJobProperties;
    }

    /**
     * @param eventType BOOKED, CANCELLED or RESCHEDULED
     * @param ownerEmail public_profile.contact_email; empty lets batch-jobs use the tenant's contact inbox
     * @param ownerTimeZone the owner's Calendly time zone, or null
     */
    public void send(ProfileAppointment appointment, String eventType, String ownerEmail, String ownerName, String ownerTimeZone) {
        if (!Boolean.TRUE.equals(batchJobProperties.getEnabled())) {
            LOG.debug("Batch jobs disabled; no appointment email for {}", appointment.getId());
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("tenantId", appointment.getTenantId());
        body.put("appointmentId", appointment.getId());
        body.put("eventType", eventType);
        body.put("toEmail", ownerEmail);
        body.put("ownerName", ownerName);
        body.put("ownerTimeZone", ownerTimeZone);
        body.put("inviteeName", appointment.getInviteeName());
        body.put("inviteeEmail", appointment.getInviteeEmail());
        body.put("inviteePhone", appointment.getInviteePhone());
        body.put("inviteeTimeZone", appointment.getInviteeTimeZone());
        body.put("eventTypeName", appointment.getEventTypeName());
        body.put("startAt", appointment.getStartAt() == null ? null : appointment.getStartAt().toOffsetDateTime().toString());
        body.put("endAt", appointment.getEndAt() == null ? null : appointment.getEndAt().toOffsetDateTime().toString());
        body.put("locationValue", appointment.getLocationValue());
        body.put("answersJson", appointment.getAnswersJson());
        body.put("cancelReason", appointment.getCancelReason());
        webClient
            .post()
            .uri(ENDPOINT)
            .bodyValue(body)
            .retrieve()
            .toBodilessEntity()
            .timeout(Duration.ofMillis(batchJobProperties.getTimeout()))
            .subscribe(
                ok -> LOG.info("Appointment {} email ({}) handed to batch jobs", appointment.getId(), eventType),
                err -> LOG.warn("Appointment {} email ({}) not sent: {}", appointment.getId(), eventType, err.getMessage())
            );
    }
}
