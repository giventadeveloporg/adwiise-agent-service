package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilityRatePlanCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;
    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter facilitySpaceId;
    private StringFilter rateType;
    private BooleanFilter isActive;
    private Boolean distinct;

    public FacilityRatePlanCriteria() {}

    public FacilityRatePlanCriteria(FacilityRatePlanCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.tenantId = other.optionalTenantId().map(StringFilter::copy).orElse(null);
        this.facilitySpaceId = other.optionalFacilitySpaceId().map(LongFilter::copy).orElse(null);
        this.rateType = other.optionalRateType().map(StringFilter::copy).orElse(null);
        this.isActive = other.optionalIsActive().map(BooleanFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public FacilityRatePlanCriteria copy() {
        return new FacilityRatePlanCriteria(this);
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

    public StringFilter getRateType() {
        return rateType;
    }

    public Optional<StringFilter> optionalRateType() {
        return Optional.ofNullable(rateType);
    }

    public void setRateType(StringFilter rateType) {
        this.rateType = rateType;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public Optional<BooleanFilter> optionalIsActive() {
        return Optional.ofNullable(isActive);
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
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
        if (!(o instanceof FacilityRatePlanCriteria)) return false;
        return Objects.equals(id, ((FacilityRatePlanCriteria) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
