package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityBlackoutCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;
    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter facilitySpaceId;
    private ZonedDateTimeFilter startAt;
    private ZonedDateTimeFilter endAt;
    private BooleanFilter allDay;
    private Boolean distinct;

    public FacilityBlackoutCriteria() {}

    public FacilityBlackoutCriteria(FacilityBlackoutCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.tenantId = other.optionalTenantId().map(StringFilter::copy).orElse(null);
        this.facilitySpaceId = other.optionalFacilitySpaceId().map(LongFilter::copy).orElse(null);
        this.startAt = other.optionalStartAt().map(ZonedDateTimeFilter::copy).orElse(null);
        this.endAt = other.optionalEndAt().map(ZonedDateTimeFilter::copy).orElse(null);
        this.allDay = other.optionalAllDay().map(BooleanFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public FacilityBlackoutCriteria copy() {
        return new FacilityBlackoutCriteria(this);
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

    public BooleanFilter getAllDay() {
        return allDay;
    }

    public Optional<BooleanFilter> optionalAllDay() {
        return Optional.ofNullable(allDay);
    }

    public void setAllDay(BooleanFilter allDay) {
        this.allDay = allDay;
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
        if (!(o instanceof FacilityBlackoutCriteria)) return false;
        return Objects.equals(id, ((FacilityBlackoutCriteria) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
