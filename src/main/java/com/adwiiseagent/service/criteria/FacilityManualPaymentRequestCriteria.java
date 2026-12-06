package com.adwiiseagent.service.criteria;

import com.adwiiseagent.domain.enumeration.FacilityManualPaymentStatus;
import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityManualPaymentRequestCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    public static class FacilityManualPaymentStatusFilter extends Filter<FacilityManualPaymentStatus> {

        public FacilityManualPaymentStatusFilter() {}

        public FacilityManualPaymentStatusFilter(FacilityManualPaymentStatusFilter filter) {
            super(filter);
        }

        @Override
        public FacilityManualPaymentStatusFilter copy() {
            return new FacilityManualPaymentStatusFilter(this);
        }
    }

    public static class ManualPaymentMethodTypeFilter extends Filter<ManualPaymentMethodType> {

        public ManualPaymentMethodTypeFilter() {}

        public ManualPaymentMethodTypeFilter(ManualPaymentMethodTypeFilter filter) {
            super(filter);
        }

        @Override
        public ManualPaymentMethodTypeFilter copy() {
            return new ManualPaymentMethodTypeFilter(this);
        }
    }

    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter facilitySpaceId;
    private LongFilter facilityBookingId;
    private StringFilter requesterEmail;
    private StringFilter search;
    private RangeFilter<java.math.BigDecimal> amountDue;
    private ManualPaymentMethodTypeFilter paymentMethodType;
    private FacilityManualPaymentStatusFilter status;
    private ZonedDateTimeFilter createdAt;
    private ZonedDateTimeFilter updatedAt;
    private Boolean distinct;

    public FacilityManualPaymentRequestCriteria() {}

    public FacilityManualPaymentRequestCriteria(FacilityManualPaymentRequestCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.facilitySpaceId = other.facilitySpaceId == null ? null : other.facilitySpaceId.copy();
        this.facilityBookingId = other.facilityBookingId == null ? null : other.facilityBookingId.copy();
        this.requesterEmail = other.requesterEmail == null ? null : other.requesterEmail.copy();
        this.search = other.search == null ? null : other.search.copy();
        this.amountDue = other.amountDue == null ? null : other.amountDue.copy();
        this.paymentMethodType = other.paymentMethodType == null ? null : other.paymentMethodType.copy();
        this.status = other.status == null ? null : other.status.copy();
        this.createdAt = other.createdAt == null ? null : other.createdAt.copy();
        this.updatedAt = other.updatedAt == null ? null : other.updatedAt.copy();
        this.distinct = other.distinct;
    }

    @Override
    public FacilityManualPaymentRequestCriteria copy() {
        return new FacilityManualPaymentRequestCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTenantId() {
        return tenantId;
    }

    public void setTenantId(StringFilter tenantId) {
        this.tenantId = tenantId;
    }

    public LongFilter getFacilitySpaceId() {
        return facilitySpaceId;
    }

    public void setFacilitySpaceId(LongFilter facilitySpaceId) {
        this.facilitySpaceId = facilitySpaceId;
    }

    public LongFilter getFacilityBookingId() {
        return facilityBookingId;
    }

    public void setFacilityBookingId(LongFilter facilityBookingId) {
        this.facilityBookingId = facilityBookingId;
    }

    public StringFilter getRequesterEmail() {
        return requesterEmail;
    }

    public void setRequesterEmail(StringFilter requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public StringFilter getSearch() {
        return search;
    }

    public void setSearch(StringFilter search) {
        this.search = search;
    }

    public RangeFilter<java.math.BigDecimal> getAmountDue() {
        return amountDue;
    }

    public void setAmountDue(RangeFilter<java.math.BigDecimal> amountDue) {
        this.amountDue = amountDue;
    }

    public ManualPaymentMethodTypeFilter getPaymentMethodType() {
        return paymentMethodType;
    }

    public void setPaymentMethodType(ManualPaymentMethodTypeFilter paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public FacilityManualPaymentStatusFilter getStatus() {
        return status;
    }

    public void setStatus(FacilityManualPaymentStatusFilter status) {
        this.status = status;
    }

    public ZonedDateTimeFilter getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTimeFilter createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTimeFilter getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(ZonedDateTimeFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FacilityManualPaymentRequestCriteria)) return false;
        FacilityManualPaymentRequestCriteria that = (FacilityManualPaymentRequestCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(facilitySpaceId, that.facilitySpaceId) &&
            Objects.equals(facilityBookingId, that.facilityBookingId) &&
            Objects.equals(status, that.status)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tenantId, facilitySpaceId, facilityBookingId, status);
    }
}
