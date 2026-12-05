package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityBookingCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;
    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter facilitySpaceId;
    private LongFilter ratePlanId;
    private StringFilter requesterEmail;
    private StringFilter status;
    private ZonedDateTimeFilter startAt;
    private ZonedDateTimeFilter endAt;
    private StringFilter stripePaymentIntentId;
    private Boolean distinct;

    public FacilityBookingCriteria() {}

    public FacilityBookingCriteria(FacilityBookingCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.tenantId = other.optionalTenantId().map(StringFilter::copy).orElse(null);
        this.facilitySpaceId = other.optionalFacilitySpaceId().map(LongFilter::copy).orElse(null);
        this.ratePlanId = other.optionalRatePlanId().map(LongFilter::copy).orElse(null);
        this.requesterEmail = other.optionalRequesterEmail().map(StringFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(StringFilter::copy).orElse(null);
        this.startAt = other.optionalStartAt().map(ZonedDateTimeFilter::copy).orElse(null);
        this.endAt = other.optionalEndAt().map(ZonedDateTimeFilter::copy).orElse(null);
        this.stripePaymentIntentId = other.optionalStripePaymentIntentId().map(StringFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public FacilityBookingCriteria copy() {
        return new FacilityBookingCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTenantId() {
        return tenantId;
    }

    public Optional<StringFilter> optionalTenantId() {
        return Optional.ofNullable(tenantId);
    }

    public void setTenantId(StringFilter tenantId) {
        this.tenantId = tenantId;
    }

    public LongFilter getFacilitySpaceId() {
        return facilitySpaceId;
    }

    public Optional<LongFilter> optionalFacilitySpaceId() {
        return Optional.ofNullable(facilitySpaceId);
    }

    public void setFacilitySpaceId(LongFilter facilitySpaceId) {
        this.facilitySpaceId = facilitySpaceId;
    }

    public LongFilter getRatePlanId() {
        return ratePlanId;
    }

    public Optional<LongFilter> optionalRatePlanId() {
        return Optional.ofNullable(ratePlanId);
    }

    public void setRatePlanId(LongFilter ratePlanId) {
        this.ratePlanId = ratePlanId;
    }

    public StringFilter getRequesterEmail() {
        return requesterEmail;
    }

    public Optional<StringFilter> optionalRequesterEmail() {
        return Optional.ofNullable(requesterEmail);
    }

    public void setRequesterEmail(StringFilter requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public StringFilter getStatus() {
        return status;
    }

    public Optional<StringFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public void setStatus(StringFilter status) {
        this.status = status;
    }

    public ZonedDateTimeFilter getStartAt() {
        return startAt;
    }

    public Optional<ZonedDateTimeFilter> optionalStartAt() {
        return Optional.ofNullable(startAt);
    }

    public void setStartAt(ZonedDateTimeFilter startAt) {
        this.startAt = startAt;
    }

    public ZonedDateTimeFilter getEndAt() {
        return endAt;
    }

    public Optional<ZonedDateTimeFilter> optionalEndAt() {
        return Optional.ofNullable(endAt);
    }

    public void setEndAt(ZonedDateTimeFilter endAt) {
        this.endAt = endAt;
    }

    public StringFilter getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public Optional<StringFilter> optionalStripePaymentIntentId() {
        return Optional.ofNullable(stripePaymentIntentId);
    }

    public void setStripePaymentIntentId(StringFilter stripePaymentIntentId) {
        this.stripePaymentIntentId = stripePaymentIntentId;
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
        if (!(o instanceof FacilityBookingCriteria)) return false;
        return Objects.equals(id, ((FacilityBookingCriteria) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
