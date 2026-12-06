package com.adwiiseagent.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for bulk QR ticket email job (proxied to batch-jobs).
 */
public class EventTicketQrBulkEmailRequest {

    @JsonProperty("eventId")
    @NotNull(message = "eventId is required")
    private Long eventId;

    @JsonProperty("tenantId")
    private String tenantId;

    @JsonProperty("jobId")
    private String jobId;

    @JsonProperty("emailHostUrlPrefix")
    private String emailHostUrlPrefix;

    /** Optional EVENT_PROMOTION template for ticket email branding wrap. */
    @JsonProperty("templateId")
    private Long templateId;

    public EventTicketQrBulkEmailRequest() {}

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getEmailHostUrlPrefix() {
        return emailHostUrlPrefix;
    }

    public void setEmailHostUrlPrefix(String emailHostUrlPrefix) {
        this.emailHostUrlPrefix = emailHostUrlPrefix;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    @Override
    public String toString() {
        return (
            "EventTicketQrBulkEmailRequest{" +
            "eventId=" +
            eventId +
            ", tenantId='" +
            tenantId +
            '\'' +
            ", jobId='" +
            jobId +
            '\'' +
            ", emailHostUrlPrefix='" +
            emailHostUrlPrefix +
            '\'' +
            ", templateId=" +
            templateId +
            '}'
        );
    }
}
