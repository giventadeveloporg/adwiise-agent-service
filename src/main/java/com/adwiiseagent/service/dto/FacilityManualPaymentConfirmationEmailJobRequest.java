package com.adwiiseagent.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Mirrors batch-jobs FacilityManualPaymentConfirmationEmailJobRequest.
 */
public class FacilityManualPaymentConfirmationEmailJobRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long paymentRequestId;
    private Long facilitySpaceId;
    private Long facilityBookingId;
    private String recipientEmail;
    private String recipientName;
    private String paymentMethod;
    private BigDecimal amount;
    private String currency;
    private String paymentHandle;
    private String paymentInstructions;
    private String spaceName;
    private String spaceAddressText;
    private String tenantId;
    private String transactionReference;
    private String bookingStartAt;
    private String bookingEndAt;

    public Long getPaymentRequestId() {
        return paymentRequestId;
    }

    public void setPaymentRequestId(Long paymentRequestId) {
        this.paymentRequestId = paymentRequestId;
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

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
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

    public String getSpaceName() {
        return spaceName;
    }

    public void setSpaceName(String spaceName) {
        this.spaceName = spaceName;
    }

    public String getSpaceAddressText() {
        return spaceAddressText;
    }

    public void setSpaceAddressText(String spaceAddressText) {
        this.spaceAddressText = spaceAddressText;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getBookingStartAt() {
        return bookingStartAt;
    }

    public void setBookingStartAt(String bookingStartAt) {
        this.bookingStartAt = bookingStartAt;
    }

    public String getBookingEndAt() {
        return bookingEndAt;
    }

    public void setBookingEndAt(String bookingEndAt) {
        this.bookingEndAt = bookingEndAt;
    }
}
