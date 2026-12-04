package com.adwiiseagent.domain;

import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A manual payment method an event accepts (Zelle, Venmo, Cash App, cash, check, other),
 * with the pay-to details shown to the buyer at checkout.
 */
@Entity
@Table(name = "event_manual_payment_method")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EventManualPaymentMethod implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "eventManualPaymentMethodSeq")
    @SequenceGenerator(name = "eventManualPaymentMethodSeq", sequenceName = "public.event_manual_payment_method_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method_type", length = 70, nullable = false)
    private ManualPaymentMethodType paymentMethodType;

    @NotNull
    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true;

    @NotNull
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Size(max = 255)
    @Column(name = "payee_name", length = 255)
    private String payeeName;

    @Size(max = 255)
    @Column(name = "payment_handle", length = 255)
    private String paymentHandle;

    @Size(max = 1000)
    @Column(name = "instructions", length = 1000)
    private String instructions;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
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
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EventManualPaymentMethod)) {
            return false;
        }
        return getId() != null && getId().equals(((EventManualPaymentMethod) o).getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }

    @Override
    public String toString() {
        return (
            "EventManualPaymentMethod{id=" +
            id +
            ", tenantId='" +
            tenantId +
            "', eventId=" +
            eventId +
            ", paymentMethodType=" +
            paymentMethodType +
            ", isEnabled=" +
            isEnabled +
            ", displayOrder=" +
            displayOrder +
            "}"
        );
    }
}
