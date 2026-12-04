package com.adwiiseagent.service.dto;

import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * DTO for {@link com.adwiiseagent.domain.EventManualPaymentMethod}: a manual payment method an event
 * accepts and the pay-to details shown at checkout.
 *
 * {@code source} is filled on checkout reads: {@code EVENT} when the row is the event's own setting,
 * {@code TENANT} when it falls back to the tenant's manual methods in payment_provider_config.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EventManualPaymentMethodDTO implements Serializable {

    private Long id;

    @Size(max = 255)
    private String tenantId;

    private Long eventId;

    @NotNull
    private ManualPaymentMethodType paymentMethodType;

    private Boolean isEnabled = true;

    private Integer displayOrder = 0;

    @Size(max = 255)
    private String payeeName;

    @Size(max = 255)
    private String paymentHandle;

    @Size(max = 1000)
    private String instructions;

    private String source;

    private ZonedDateTime createdAt;

    private ZonedDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public ManualPaymentMethodType getPaymentMethodType() {
        return paymentMethodType;
    }

    public void setPaymentMethodType(ManualPaymentMethodType paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getPayeeName() {
        return payeeName;
    }

    public void setPayeeName(String payeeName) {
        this.payeeName = payeeName;
    }

    public String getPaymentHandle() {
        return paymentHandle;
    }

    public void setPaymentHandle(String paymentHandle) {
        this.paymentHandle = paymentHandle;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(ZonedDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return (
            "EventManualPaymentMethodDTO{id=" +
            id +
            ", eventId=" +
            eventId +
            ", paymentMethodType=" +
            paymentMethodType +
            ", isEnabled=" +
            isEnabled +
            ", source='" +
            source +
            "'}"
        );
    }
}
