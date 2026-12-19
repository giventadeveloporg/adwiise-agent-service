package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for {@link com.adwiiseagent.domain.TenantVcard}.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantVcardCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;
    private StringFilter tenantId;
    private StringFilter slug;
    private BooleanFilter isPrimary;
    private BooleanFilter isActive;
    private StringFilter displayName;
    private StringFilter email;
    private Boolean distinct;

    public TenantVcardCriteria() {}

    public TenantVcardCriteria(TenantVcardCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.slug = other.slug == null ? null : other.slug.copy();
        this.isPrimary = other.isPrimary == null ? null : other.isPrimary.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.displayName = other.displayName == null ? null : other.displayName.copy();
        this.email = other.email == null ? null : other.email.copy();
        this.distinct = other.distinct;
    }

    @Override
    public TenantVcardCriteria copy() {
        return new TenantVcardCriteria(this);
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

    public StringFilter getSlug() {
        return slug;
    }

    public void setSlug(StringFilter slug) {
        this.slug = slug;
    }

    public BooleanFilter getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(BooleanFilter isPrimary) {
        this.isPrimary = isPrimary;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public StringFilter getDisplayName() {
        return displayName;
    }

    public void setDisplayName(StringFilter displayName) {
        this.displayName = displayName;
    }

    public StringFilter getEmail() {
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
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
        TenantVcardCriteria that = (TenantVcardCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(slug, that.slug) &&
            Objects.equals(isPrimary, that.isPrimary) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(displayName, that.displayName) &&
            Objects.equals(email, that.email) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, tenantId, slug, isPrimary, isActive, displayName, email, distinct);
    }
}
