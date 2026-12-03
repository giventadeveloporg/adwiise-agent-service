package com.adwiiseagent.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for bulk QR ticket email job (from batch-jobs).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class EventTicketQrBulkEmailResponse {

    @JsonProperty("jobId")
    private String jobId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("eventId")
    private Long eventId;

    @JsonProperty("tenantId")
    private String tenantId;

    @JsonProperty("estimatedRecords")
    private Long estimatedRecords;

    @JsonProperty("message")
    private String message;

    @JsonProperty("success")
    private Boolean success;

    @JsonProperty("jobExecutionId")
    private Long jobExecutionId;

    @JsonProperty("processedCount")
    private Long processedCount;

    @JsonProperty("successCount")
    private Long successCount;

    @JsonProperty("failedCount")
    private Long failedCount;

    @JsonProperty("skippedCount")
    private Long skippedCount;

    public EventTicketQrBulkEmailResponse() {}

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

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

    public Long getEstimatedRecords() {
        return estimatedRecords;
    }

    public void setEstimatedRecords(Long estimatedRecords) {
        this.estimatedRecords = estimatedRecords;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Long getJobExecutionId() {
        return jobExecutionId;
    }

    public void setJobExecutionId(Long jobExecutionId) {
        this.jobExecutionId = jobExecutionId;
    }

    public Long getProcessedCount() {
        return processedCount;
    }

    public void setProcessedCount(Long processedCount) {
        this.processedCount = processedCount;
    }

    public Long getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Long successCount) {
        this.successCount = successCount;
    }

    public Long getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(Long failedCount) {
        this.failedCount = failedCount;
    }

    public Long getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(Long skippedCount) {
        this.skippedCount = skippedCount;
    }
}
