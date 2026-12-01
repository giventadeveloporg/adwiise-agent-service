package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * Membership Stripe webhook received by the service. stripe_event_id is unique, so a
 * redelivered event is processed once.
 */
@Entity
@Table(name = "stripe_webhook_event")
public class StripeWebhookEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_RECEIVED = "RECEIVED";
    public static final String STATUS_PROCESSED = "PROCESSED";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_SKIPPED = "SKIPPED";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stripeWebhookEventSeq")
    @SequenceGenerator(name = "stripeWebhookEventSeq", sequenceName = "public.stripe_webhook_event_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Size(max = 255)
    @Column(name = "tenant_id", length = 255)
    private String tenantId;

    @NotNull
    @Size(max = 255)
    @Column(name = "stripe_event_id", length = 255, nullable = false, unique = true)
    private String stripeEventId;

    @NotNull
    @Size(max = 100)
    @Column(name = "event_type", length = 100, nullable = false)
    private String eventType;

    @Size(max = 20)
    @Column(name = "stripe_account_mode", length = 20)
    private String stripeAccountMode;

    @Size(max = 255)
    @Column(name = "stripe_object_id", length = 255)
    private String stripeObjectId;

    @NotNull
    @Size(max = 20)
    @Column(name = "processing_status", length = 20, nullable = false)
    private String processingStatus = STATUS_RECEIVED;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "received_at", nullable = false)
    private ZonedDateTime receivedAt = ZonedDateTime.now();

    @Column(name = "processed_at")
    private ZonedDateTime processedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt = ZonedDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = ZonedDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getStripeEventId() {
        return stripeEventId;
    }

    public void setStripeEventId(String stripeEventId) {
        this.stripeEventId = stripeEventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getStripeAccountMode() {
        return stripeAccountMode;
    }

    public void setStripeAccountMode(String stripeAccountMode) {
        this.stripeAccountMode = stripeAccountMode;
    }

    public String getStripeObjectId() {
        return stripeObjectId;
    }

    public void setStripeObjectId(String stripeObjectId) {
        this.stripeObjectId = stripeObjectId;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public ZonedDateTime getReceivedAt() {
        return receivedAt;
    }

    public ZonedDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(ZonedDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
