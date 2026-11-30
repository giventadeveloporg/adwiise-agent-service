package com.adwiiseagent.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Filters for GET /api/profile-stats, e.g. {@code ?tenantId.equals=x&publicProfileId.equals=5&sort=displayOrder,asc}.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileStatCriteria implements Serializable, Criteria {

    private LongFilter id;
    private StringFilter tenantId;
    private LongFilter publicProfileId;
    private StringFilter statLabel;
    private StringFilter seasonLabel;
    private IntegerFilter displayOrder;
    private BooleanFilter isFeatured;
    private ZonedDateTimeFilter createdAt;
    private ZonedDateTimeFilter updatedAt;

    private Boolean distinct;

    public ProfileStatCriteria() {}

    public ProfileStatCriteria(ProfileStatCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.tenantId = other.tenantId == null ? null : other.tenantId.copy();
        this.publicProfileId = other.publicProfileId == null ? null : other.publicProfileId.copy();
        this.statLabel = other.statLabel == null ? null : other.statLabel.copy();
        this.seasonLabel = other.seasonLabel == null ? null : other.seasonLabel.copy();
        this.displayOrder = other.displayOrder == null ? null : other.displayOrder.copy();
        this.isFeatured = other.isFeatured == null ? null : other.isFeatured.copy();
        this.createdAt = other.createdAt == null ? null : other.createdAt.copy();
        this.updatedAt = other.updatedAt == null ? null : other.updatedAt.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ProfileStatCriteria copy() {
        return new ProfileStatCriteria(this);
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

    public LongFilter getPublicProfileId() {
        return publicProfileId;
    }

    public void setPublicProfileId(LongFilter publicProfileId) {
        this.publicProfileId = publicProfileId;
    }

    public StringFilter getStatLabel() {
        return statLabel;
    }

    public void setStatLabel(StringFilter statLabel) {
        this.statLabel = statLabel;
    }

    public StringFilter getSeasonLabel() {
        return seasonLabel;
    }

    public void setSeasonLabel(StringFilter seasonLabel) {
        this.seasonLabel = seasonLabel;
    }

    public IntegerFilter getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(IntegerFilter displayOrder) {
        this.displayOrder = displayOrder;
    }

    public BooleanFilter getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(BooleanFilter isFeatured) {
        this.isFeatured = isFeatured;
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
        if (o == null || getClass() != o.getClass()) return false;
        ProfileStatCriteria that = (ProfileStatCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(publicProfileId, that.publicProfileId) &&
            Objects.equals(statLabel, that.statLabel) &&
            Objects.equals(seasonLabel, that.seasonLabel) &&
            Objects.equals(displayOrder, that.displayOrder) &&
            Objects.equals(isFeatured, that.isFeatured) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            tenantId,
            publicProfileId,
            statLabel,
            seasonLabel,
            displayOrder,
            isFeatured,
            createdAt,
            updatedAt,
            distinct
        );
    }
}
