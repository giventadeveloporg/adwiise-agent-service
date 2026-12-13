package com.adwiiseagent.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for the {@link com.adwiiseagent.domain.TenantClientTestimonial} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantClientTestimonialDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenantId;

    @NotNull
    @Size(max = 255)
    private String clientName;

    @Size(max = 255)
    private String clientRoleTitle;

    @Size(max = 255)
    private String companyName;

    @NotNull
    private String quote;

    private String storyBody;

    @Size(max = 100)
    private String serviceFocus;

    @Min(value = 1)
    @Max(value = 5)
    private Integer rating;

    @Size(max = 1024)
    private String photoUrl;

    @Size(max = 1024)
    private String bannerImageUrl;

    @Size(max = 255)
    private String sourceLabel;

    @Size(max = 1024)
    private String sourceUrl;

    private LocalDate testimonialDate;

    @NotNull
    private Boolean isFeatured = false;

    @NotNull
    private Boolean isActive = true;

    @Min(value = 0)
    private Integer priorityRanking = 0;

    private String searchText;

    @NotNull
    private ZonedDateTime createdAt;

    @NotNull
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

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientRoleTitle() {
        return clientRoleTitle;
    }

    public void setClientRoleTitle(String clientRoleTitle) {
        this.clientRoleTitle = clientRoleTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getQuote() {
        return quote;
    }

    public void setQuote(String quote) {
        this.quote = quote;
    }

    public String getStoryBody() {
        return storyBody;
    }

    public void setStoryBody(String storyBody) {
        this.storyBody = storyBody;
    }

    public String getServiceFocus() {
        return serviceFocus;
    }

    public void setServiceFocus(String serviceFocus) {
        this.serviceFocus = serviceFocus;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getBannerImageUrl() {
        return bannerImageUrl;
    }

    public void setBannerImageUrl(String bannerImageUrl) {
        this.bannerImageUrl = bannerImageUrl;
    }

    public String getSourceLabel() {
        return sourceLabel;
    }

    public void setSourceLabel(String sourceLabel) {
        this.sourceLabel = sourceLabel;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public LocalDate getTestimonialDate() {
        return testimonialDate;
    }

    public void setTestimonialDate(LocalDate testimonialDate) {
        this.testimonialDate = testimonialDate;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriorityRanking() {
        return priorityRanking;
    }

    public void setPriorityRanking(Integer priorityRanking) {
        this.priorityRanking = priorityRanking;
    }

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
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
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantClientTestimonialDTO)) {
            return false;
        }
        TenantClientTestimonialDTO that = (TenantClientTestimonialDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "TenantClientTestimonialDTO{" +
            "id=" +
            getId() +
            ", tenantId='" +
            getTenantId() +
            "'" +
            ", clientName='" +
            getClientName() +
            "'" +
            ", isFeatured='" +
            getIsFeatured() +
            "'" +
            ", isActive='" +
            getIsActive() +
            "'" +
            ", priorityRanking=" +
            getPriorityRanking() +
            "}"
        );
    }
}
