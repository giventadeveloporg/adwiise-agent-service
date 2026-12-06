package com.adwiiseagent.domain;

import com.adwiiseagent.domain.enumeration.FacilityManualPaymentStatus;
import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "facility_manual_payment_request")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityManualPaymentRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "facilityManualPaymentRequestSeq")
    @SequenceGenerator(
        name = "facilityManualPaymentRequestSeq",
        sequenceName = "public.facility_manual_payment_request_id_seq",
        allocationSize = 1
    )
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "facility_space_id", nullable = false)
    private Long facilitySpaceId;

    @Column(name = "facility_booking_id")
    private Long facilityBookingId;

    @Size(max = 255)
    @Column(name = "requester_email", length = 255)
    private String requesterEmail;

    @Size(max = 255)
    @Column(name = "requester_first_name", length = 255)
    private String requesterFirstName;

    @Size(max = 255)
    @Column(name = "requester_last_name", length = 255)
    private String requesterLastName;

    @Size(max = 100)
    @Column(name = "requester_phone", length = 100)
    private String requesterPhone;

    @NotNull
    @Column(name = "amount_due", precision = 21, scale = 2, nullable = false)
    private BigDecimal amountDue;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method_type", length = 70, nullable = false)
    private ManualPaymentMethodType paymentMethodType;

    @Size(max = 255)
    @Column(name = "payment_handle", length = 255)
    private String paymentHandle;

    @Column(name = "payment_instructions", columnDefinition = "TEXT")
    private String paymentInstructions;

    @Size(max = 1000)
    @Column(name = "buyer_notes", length = 1000)
    private String buyerNotes;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private FacilityManualPaymentStatus status = FacilityManualPaymentStatus.REQUESTED;

    @Size(max = 512)
    @Column(name = "proof_of_payment_file_key", length = 512)
    private String proofOfPaymentFileKey;

    @Size(max = 1024)
    @Column(name = "proof_of_payment_file_url", length = 1024)
    private String proofOfPaymentFileUrl;

    @Column(name = "proof_of_payment_uploaded_at")
    private ZonedDateTime proofOfPaymentUploadedAt;

    @Column(name = "received_at")
    private ZonedDateTime receivedAt;

    @Size(max = 255)
    @Column(name = "received_by", length = 255)
    private String receivedBy;

    @Column(name = "void_reason", columnDefinition = "TEXT")
    private String voidReason;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityManualPaymentRequest)) return false;
        return getId() != null && getId().equals(((FacilityManualPaymentRequest) o).getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }

    @Override
    public String toString() {
        return "FacilityManualPaymentRequest{id=" + id + ", facilitySpaceId=" + facilitySpaceId + ", status=" + status + "}";
    }
}
