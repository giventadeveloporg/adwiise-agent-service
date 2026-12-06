package com.adwiiseagent.service.dto;

import com.adwiiseagent.domain.enumeration.FacilityManualPaymentStatus;
import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Objects;

@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityManualPaymentRequestDTO implements Serializable {

    private Long id;

    @Size(max = 255)
    private String tenantId;

    @NotNull
    private Long facilitySpaceId;

    private Long facilityBookingId;

    @Size(max = 255)
    private String requesterEmail;

    @Size(max = 255)
    private String requesterFirstName;

    @Size(max = 255)
    private String requesterLastName;

    @Size(max = 100)
    private String requesterPhone;

    @NotNull
    private BigDecimal amountDue;

    @NotNull
    @JsonProperty("manualPaymentMethodType")
    @JsonAlias({ "paymentMethodType", "manualPaymentMethodType" })
    private ManualPaymentMethodType paymentMethodType;

    @Size(max = 255)
    private String paymentHandle;

    private String paymentInstructions;

    @Size(max = 1000)
    private String buyerNotes;

    @NotNull
    private FacilityManualPaymentStatus status;

    @Size(max = 512)
    private String proofOfPaymentFileKey;

    @Size(max = 1024)
    private String proofOfPaymentFileUrl;

    private ZonedDateTime proofOfPaymentUploadedAt;
    private ZonedDateTime receivedAt;

    @Size(max = 255)
    private String receivedBy;

    private String voidReason;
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

    public Long getFacilitySpaceId() {
        return facilitySpaceId;
    }

    public void setFacilitySpaceId(Long facilitySpaceId) {
        this.facilitySpaceId = facilitySpaceId;
    }

    public Long getFacilityBookingId() {
        return facilityBookingId;
    }

    public void setFacilityBookingId(Long facilityBookingId) {
        this.facilityBookingId = facilityBookingId;
    }

    public String getRequesterEmail() {
        return requesterEmail;
    }

    public void setRequesterEmail(String requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public String getRequesterFirstName() {
        return requesterFirstName;
    }

    public void setRequesterFirstName(String requesterFirstName) {
        this.requesterFirstName = requesterFirstName;
    }

    public String getRequesterLastName() {
        return requesterLastName;
    }

    public void setRequesterLastName(String requesterLastName) {
        this.requesterLastName = requesterLastName;
    }

    public String getRequesterPhone() {
        return requesterPhone;
    }

    public void setRequesterPhone(String requesterPhone) {
        this.requesterPhone = requesterPhone;
    }

    public BigDecimal getAmountDue() {
        return amountDue;
    }

    public void setAmountDue(BigDecimal amountDue) {
        this.amountDue = amountDue;
    }

    public ManualPaymentMethodType getPaymentMethodType() {
        return paymentMethodType;
    }

    public void setPaymentMethodType(ManualPaymentMethodType paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public String getPaymentHandle() {
        return paymentHandle;
    }

    public void setPaymentHandle(String paymentHandle) {
        this.paymentHandle = paymentHandle;
    }

    public String getPaymentInstructions() {
        return paymentInstructions;
    }

    public void setPaymentInstructions(String paymentInstructions) {
        this.paymentInstructions = paymentInstructions;
    }

    public String getBuyerNotes() {
        return buyerNotes;
    }

    public void setBuyerNotes(String buyerNotes) {
        this.buyerNotes = buyerNotes;
    }

    public FacilityManualPaymentStatus getStatus() {
        return status;
    }

    public void setStatus(FacilityManualPaymentStatus status) {
        this.status = status;
    }

    public String getProofOfPaymentFileKey() {
        return proofOfPaymentFileKey;
    }

    public void setProofOfPaymentFileKey(String proofOfPaymentFileKey) {
        this.proofOfPaymentFileKey = proofOfPaymentFileKey;
    }

    public String getProofOfPaymentFileUrl() {
        return proofOfPaymentFileUrl;
    }

    public void setProofOfPaymentFileUrl(String proofOfPaymentFileUrl) {
        this.proofOfPaymentFileUrl = proofOfPaymentFileUrl;
    }

    public ZonedDateTime getProofOfPaymentUploadedAt() {
        return proofOfPaymentUploadedAt;
    }

    public void setProofOfPaymentUploadedAt(ZonedDateTime proofOfPaymentUploadedAt) {
        this.proofOfPaymentUploadedAt = proofOfPaymentUploadedAt;
    }

    public ZonedDateTime getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(ZonedDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }

    public String getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(String receivedBy) {
        this.receivedBy = receivedBy;
    }

    public String getVoidReason() {
        return voidReason;
    }

    public void setVoidReason(String voidReason) {
        this.voidReason = voidReason;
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

    @JsonProperty("requesterName")
    public String getRequesterName() {
        String first = requesterFirstName != null ? requesterFirstName.trim() : "";
        String last = requesterLastName != null ? requesterLastName.trim() : "";
        String combined = (first + " " + last).trim();
        return combined.isEmpty() ? null : combined;
    }

    @JsonProperty("requesterName")
    public void setRequesterName(String requesterName) {
        if (requesterName == null || requesterName.isBlank()) {
            return;
        }
        String trimmed = requesterName.trim();
        int space = trimmed.indexOf(' ');
        if (space < 0) {
            this.requesterFirstName = trimmed;
            this.requesterLastName = null;
        } else {
            this.requesterFirstName = trimmed.substring(0, space).trim();
            this.requesterLastName = trimmed.substring(space + 1).trim();
        }
    }

    @JsonIgnore
    public ManualPaymentMethodType getManualPaymentMethodType() {
        return paymentMethodType;
    }

    public void setManualPaymentMethodType(ManualPaymentMethodType type) {
        this.paymentMethodType = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityManualPaymentRequestDTO)) return false;
        return Objects.equals(id, ((FacilityManualPaymentRequestDTO) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
