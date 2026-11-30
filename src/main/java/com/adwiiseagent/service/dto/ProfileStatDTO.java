package com.adwiiseagent.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for {@link com.adwiiseagent.domain.ProfileStat}. createdAt and updatedAt are set by the server when omitted.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileStatDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenantId;

    @NotNull
    private Long publicProfileId;

    private Long sportsCategoryId;

    @Size(max = 64)
    private String seasonLabel;

    @NotNull
    @Size(max = 100)
    private String statLabel;

    @NotNull
    @Size(max = 64)
    private String statValue;

    private Integer displayOrder;

    private Boolean isFeatured;

    private ZonedDateTime createdAt;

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

    public Long getPublicProfileId() {
        return publicProfileId;
    }

    public void setPublicProfileId(Long publicProfileId) {
        this.publicProfileId = publicProfileId;
    }

    public Long getSportsCategoryId() {
        return sportsCategoryId;
    }

    public void setSportsCategoryId(Long sportsCategoryId) {
        this.sportsCategoryId = sportsCategoryId;
    }

    public String getSeasonLabel() {
        return seasonLabel;
    }

    public void setSeasonLabel(String seasonLabel) {
        this.seasonLabel = seasonLabel;
    }

    public String getStatLabel() {
        return statLabel;
    }

    public void setStatLabel(String statLabel) {
        this.statLabel = statLabel;
    }

    public String getStatValue() {
        return statValue;
    }

    public void setStatValue(String statValue) {
        this.statValue = statValue;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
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
        if (!(o instanceof ProfileStatDTO)) return false;
        ProfileStatDTO that = (ProfileStatDTO) o;
        if (this.id == null) return false;
        return Objects.equals(this.id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "ProfileStatDTO{id=" +
            id +
            ", tenantId='" +
            tenantId +
            "', publicProfileId=" +
            publicProfileId +
            ", statLabel='" +
            statLabel +
            "'}"
        );
    }
}
