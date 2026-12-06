package com.adwiiseagent.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Objects;

@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityBookingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenantId;

    @NotNull
    private Long facilitySpaceId;

    private Long ratePlanId;

    @NotNull
    @Size(max = 255)
    private String requesterName;

    @NotNull
    @Size(max = 255)
    private String requesterEmail;

    @Size(max = 64)
    private String requesterPhone;

    @Size(max = 255)
    private String organizationName;

    @Size(max = 1024)
    private String purpose;

    @NotNull
    private ZonedDateTime startAt;

    @NotNull
    private ZonedDateTime endAt;

    @NotNull
    @Size(max = 32)
    private String status;

    @NotNull
    private BigDecimal quotedAmount;

    @NotNull
    private BigDecimal depositAmount;

    @NotNull
    @Size(max = 3)
    private String currency;

    @Size(max = 255)
    private String stripePaymentIntentId;

    @Size(max = 255)
    private String stripeChargeId;

    private String adminNotes;
    private Long userProfileId;
    private String answersJson;
    private ZonedDateTime depositDueAt;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;

    /**
     * Transient: chosen offline method on public create (not a facility_booking column).
     * Used so REQUESTED staff notification email can show Zelle/Venmo/etc.
     */
    @Size(max = 64)
    private String manualPaymentMethodType;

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

    public Long getFacilitySpaceId() {
        return facilitySpaceId;
    }

    public void setFacilitySpaceId(Long facilitySpaceId) {
        this.facilitySpaceId = facilitySpaceId;
    }

    public Long getRatePlanId() {
        return ratePlanId;
    }

    public void setRatePlanId(Long ratePlanId) {
        this.ratePlanId = ratePlanId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getRequesterEmail() {
        return requesterEmail;
    }

    public void setRequesterEmail(String requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public String getRequesterPhone() {
        return requesterPhone;
    }

    public void setRequesterPhone(String requesterPhone) {
        this.requesterPhone = requesterPhone;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public ZonedDateTime getStartAt() {
        return startAt;
    }

    public void setStartAt(ZonedDateTime startAt) {
        this.startAt = startAt;
    }

    public ZonedDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(ZonedDateTime endAt) {
        this.endAt = endAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getQuotedAmount() {
        return quotedAmount;
    }

    public void setQuotedAmount(BigDecimal quotedAmount) {
        this.quotedAmount = quotedAmount;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setStripePaymentIntentId(String stripePaymentIntentId) {
        this.stripePaymentIntentId = stripePaymentIntentId;
    }

    public String getStripeChargeId() {
        return stripeChargeId;
    }

    public void setStripeChargeId(String stripeChargeId) {
        this.stripeChargeId = stripeChargeId;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public Long getUserProfileId() {
        return userProfileId;
    }

    public void setUserProfileId(Long userProfileId) {
        this.userProfileId = userProfileId;
    }

    public String getAnswersJson() {
        return answersJson;
    }

    public void setAnswersJson(String answersJson) {
        this.answersJson = answersJson;
    }

    public ZonedDateTime getDepositDueAt() {
        return depositDueAt;
    }

    public void setDepositDueAt(ZonedDateTime depositDueAt) {
        this.depositDueAt = depositDueAt;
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

    public String getManualPaymentMethodType() {
        return manualPaymentMethodType;
    }

    public void setManualPaymentMethodType(String manualPaymentMethodType) {
        this.manualPaymentMethodType = manualPaymentMethodType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityBookingDTO)) return false;
        FacilityBookingDTO that = (FacilityBookingDTO) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "FacilityBookingDTO{id=" + id + "}";
    }
}
