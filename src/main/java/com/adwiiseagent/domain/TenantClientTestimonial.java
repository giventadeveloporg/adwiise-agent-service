package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A TenantClientTestimonial.
 */
@Entity
@Table(name = "tenant_client_testimonial")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantClientTestimonial implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tenantClientTestimonialSeq")
    @SequenceGenerator(name = "tenantClientTestimonialSeq", sequenceName = "public.tenant_client_testimonial_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Size(max = 255)
    @Column(name = "client_name", length = 255, nullable = false)
    private String clientName;

    @Size(max = 255)
    @Column(name = "client_role_title", length = 255)
    private String clientRoleTitle;

    @Size(max = 255)
    @Column(name = "company_name", length = 255)
    private String companyName;

    @NotNull
    @Column(name = "quote", columnDefinition = "text", nullable = false)
    private String quote;

    @Column(name = "story_body", columnDefinition = "text")
    private String storyBody;

    @Size(max = 100)
    @Column(name = "service_focus", length = 100)
    private String serviceFocus;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "rating")
    private Integer rating;

    @Size(max = 1024)
    @Column(name = "photo_url", length = 1024)
    private String photoUrl;

    @Size(max = 1024)
    @Column(name = "banner_image_url", length = 1024)
    private String bannerImageUrl;

    @Size(max = 255)
    @Column(name = "source_label", length = 255)
    private String sourceLabel;

    @Size(max = 1024)
    @Column(name = "source_url", length = 1024)
    private String sourceUrl;

    @Column(name = "testimonial_date")
    private LocalDate testimonialDate;

    @NotNull
    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Min(value = 0)
    @Column(name = "priority_ranking", nullable = false)
    private Integer priorityRanking = 0;

    @Column(name = "search_text", columnDefinition = "text")
    private String searchText;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenantId() {
        return this.tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getClientName() {
        return this.clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientRoleTitle() {
        return this.clientRoleTitle;
    }

    public void setClientRoleTitle(String clientRoleTitle) {
        this.clientRoleTitle = clientRoleTitle;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getQuote() {
        return this.quote;
    }

    public void setQuote(String quote) {
        this.quote = quote;
    }

    public String getStoryBody() {
        return this.storyBody;
    }

    public void setStoryBody(String storyBody) {
        this.storyBody = storyBody;
    }

    public String getServiceFocus() {
        return this.serviceFocus;
    }

    public void setServiceFocus(String serviceFocus) {
        this.serviceFocus = serviceFocus;
    }

    public Integer getRating() {
        return this.rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getPhotoUrl() {
        return this.photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getBannerImageUrl() {
        return this.bannerImageUrl;
    }

    public void setBannerImageUrl(String bannerImageUrl) {
        this.bannerImageUrl = bannerImageUrl;
    }

    public String getSourceLabel() {
        return this.sourceLabel;
    }

    public void setSourceLabel(String sourceLabel) {
        this.sourceLabel = sourceLabel;
    }

    public String getSourceUrl() {
        return this.sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public LocalDate getTestimonialDate() {
        return this.testimonialDate;
    }

    public void setTestimonialDate(LocalDate testimonialDate) {
        this.testimonialDate = testimonialDate;
    }

    public Boolean getIsFeatured() {
        return this.isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriorityRanking() {
        return this.priorityRanking;
    }

    public void setPriorityRanking(Integer priorityRanking) {
        this.priorityRanking = priorityRanking;
    }

    public String getSearchText() {
        return this.searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public ZonedDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(ZonedDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantClientTestimonial)) {
            return false;
        }
        return getId() != null && getId().equals(((TenantClientTestimonial) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "TenantClientTestimonial{" +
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
