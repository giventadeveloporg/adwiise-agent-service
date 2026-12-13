package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.adwiiseagent.domain.TenantAssociateOrBusinessPartner} entity.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantAssociateOrBusinessPartnerCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;
    private StringFilter tenantId;
    private StringFilter name;
    private StringFilter associateOrBusinessPartnerType;
    private BooleanFilter isActive;
    private IntegerFilter priorityRanking;
    private Boolean distinct;

    public TenantAssociateOrBusinessPartnerCriteria() {}

    public TenantAssociateOrBusinessPartnerCriteria(TenantAssociateOrBusinessPartnerCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.name = other.name == null ? null : other.name.copy();
        this.associateOrBusinessPartnerType =
            other.associateOrBusinessPartnerType == null ? null : other.associateOrBusinessPartnerType.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.priorityRanking = other.priorityRanking == null ? null : other.priorityRanking.copy();
        this.distinct = other.distinct;
    }

    @Override
    public TenantAssociateOrBusinessPartnerCriteria copy() {
        return new TenantAssociateOrBusinessPartnerCriteria(this);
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

    public StringFilter getName() {
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getAssociateOrBusinessPartnerType() {
        return associateOrBusinessPartnerType;
    }

    public void setAssociateOrBusinessPartnerType(StringFilter associateOrBusinessPartnerType) {
        this.associateOrBusinessPartnerType = associateOrBusinessPartnerType;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public IntegerFilter getPriorityRanking() {
        return priorityRanking;
    }

    public void setPriorityRanking(IntegerFilter priorityRanking) {
        this.priorityRanking = priorityRanking;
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
        if (o == null || getClass() != o.getClass()) return false;
        TenantAssociateOrBusinessPartnerCriteria that = (TenantAssociateOrBusinessPartnerCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(name, that.name) &&
            Objects.equals(associateOrBusinessPartnerType, that.associateOrBusinessPartnerType) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(priorityRanking, that.priorityRanking) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tenantId, name, associateOrBusinessPartnerType, isActive, priorityRanking, distinct);
    }

    @Override
    public String toString() {
        return (
            "TenantAssociateOrBusinessPartnerCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (tenantId != null ? "tenantId=" + tenantId + ", " : "") +
            (name != null ? "name=" + name + ", " : "") +
            (associateOrBusinessPartnerType != null ? "associateOrBusinessPartnerType=" + associateOrBusinessPartnerType + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (priorityRanking != null ? "priorityRanking=" + priorityRanking + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}"
        );
    }
}
