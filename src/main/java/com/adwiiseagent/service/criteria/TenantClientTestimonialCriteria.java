package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.adwiiseagent.domain.TenantClientTestimonial} entity.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantClientTestimonialCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;
    private StringFilter tenantId;
    private StringFilter clientName;
    private StringFilter serviceFocus;
    private BooleanFilter isActive;
    private BooleanFilter isFeatured;
    private IntegerFilter priorityRanking;
    private Boolean distinct;

    public TenantClientTestimonialCriteria() {}

    public TenantClientTestimonialCriteria(TenantClientTestimonialCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.clientName = other.clientName == null ? null : other.clientName.copy();
        this.serviceFocus = other.serviceFocus == null ? null : other.serviceFocus.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.isFeatured = other.isFeatured == null ? null : other.isFeatured.copy();
        this.priorityRanking = other.priorityRanking == null ? null : other.priorityRanking.copy();
        this.distinct = other.distinct;
    }

    @Override
    public TenantClientTestimonialCriteria copy() {
        return new TenantClientTestimonialCriteria(this);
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

    public StringFilter getClientName() {
        return clientName;
    }

    public void setClientName(StringFilter clientName) {
        this.clientName = clientName;
    }

    public StringFilter getServiceFocus() {
        return serviceFocus;
    }

    public void setServiceFocus(StringFilter serviceFocus) {
        this.serviceFocus = serviceFocus;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public BooleanFilter getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(BooleanFilter isFeatured) {
        this.isFeatured = isFeatured;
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
        TenantClientTestimonialCriteria that = (TenantClientTestimonialCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(clientName, that.clientName) &&
            Objects.equals(serviceFocus, that.serviceFocus) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(isFeatured, that.isFeatured) &&
            Objects.equals(priorityRanking, that.priorityRanking) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tenantId, clientName, serviceFocus, isActive, isFeatured, priorityRanking, distinct);
    }

    @Override
    public String toString() {
        return (
            "TenantClientTestimonialCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (tenantId != null ? "tenantId=" + tenantId + ", " : "") +
            (clientName != null ? "clientName=" + clientName + ", " : "") +
            (serviceFocus != null ? "serviceFocus=" + serviceFocus + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (isFeatured != null ? "isFeatured=" + isFeatured + ", " : "") +
            (priorityRanking != null ? "priorityRanking=" + priorityRanking + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}"
        );
    }
}
