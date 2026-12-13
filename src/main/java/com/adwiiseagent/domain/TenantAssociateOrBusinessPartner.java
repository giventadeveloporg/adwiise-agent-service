package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A TenantAssociateOrBusinessPartner.
 */
@Entity
@Table(name = "tenant_associate_or_business_partner")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantAssociateOrBusinessPartner implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tenantAssociateOrBusinessPartnerSeq")
    @SequenceGenerator(
        name = "tenantAssociateOrBusinessPartnerSeq",
        sequenceName = "public.tenant_associate_or_business_partner_id_seq",
        allocationSize = 1
    )
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Size(max = 255)
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @NotNull
    @Size(max = 100)
    @Column(name = "associate_or_business_partner_type", length = 100, nullable = false)
    private String associateOrBusinessPartnerType;

    @Size(max = 255)
    @Column(name = "company_name", length = 255)
    private String companyName;

    @Size(max = 500)
    @Column(name = "tagline", length = 500)
    private String tagline;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "search_text", columnDefinition = "text")
    private String searchText;

    @Size(max = 1024)
    @Column(name = "website_url", length = 1024)
    private String websiteUrl;

    @Size(max = 255)
    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Size(max = 50)
    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Size(max = 1024)
    @Column(name = "logo_url", length = 1024)
    private String logoUrl;

    @Size(max = 1024)
    @Column(name = "hero_image_url", length = 1024)
    private String heroImageUrl;

    @Size(max = 1024)
    @Column(name = "banner_image_url", length = 1024)
    private String bannerImageUrl;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Min(value = 0)
    @Column(name = "priority_ranking", nullable = false)
    private Integer priorityRanking = 0;

    @Size(max = 1024)
    @Column(name = "facebook_url", length = 1024)
    private String facebookUrl;

    @Size(max = 1024)
    @Column(name = "instagram_url", length = 1024)
    private String instagramUrl;

    @Size(max = 1024)
    @Column(name = "twitter_url", length = 1024)
    private String twitterUrl;

    @Size(max = 1024)
    @Column(name = "linkedin_url", length = 1024)
    private String linkedinUrl;

    @Size(max = 1024)
    @Column(name = "youtube_url", length = 1024)
    private String youtubeUrl;

    @Size(max = 1024)
    @Column(name = "tiktok_url", length = 1024)
    private String tiktokUrl;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    public Long getId() {
        return this.id;
    }

    public TenantAssociateOrBusinessPartner id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTenantId() {
        return this.tenantId;
    }

    public TenantAssociateOrBusinessPartner tenantId(String tenantId) {
        this.setTenantId(tenantId);
        return this;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getName() {
        return this.name;
    }

    public TenantAssociateOrBusinessPartner name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAssociateOrBusinessPartnerType() {
        return this.associateOrBusinessPartnerType;
    }

    public TenantAssociateOrBusinessPartner associateOrBusinessPartnerType(String associateOrBusinessPartnerType) {
        this.setAssociateOrBusinessPartnerType(associateOrBusinessPartnerType);
        return this;
    }

    public void setAssociateOrBusinessPartnerType(String associateOrBusinessPartnerType) {
        this.associateOrBusinessPartnerType = associateOrBusinessPartnerType;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public TenantAssociateOrBusinessPartner companyName(String companyName) {
        this.setCompanyName(companyName);
        return this;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getTagline() {
        return this.tagline;
    }

    public TenantAssociateOrBusinessPartner tagline(String tagline) {
        this.setTagline(tagline);
        return this;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public String getDescription() {
        return this.description;
    }

    public TenantAssociateOrBusinessPartner description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSearchText() {
        return this.searchText;
    }

    public TenantAssociateOrBusinessPartner searchText(String searchText) {
        this.setSearchText(searchText);
        return this;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public String getWebsiteUrl() {
        return this.websiteUrl;
    }

    public TenantAssociateOrBusinessPartner websiteUrl(String websiteUrl) {
        this.setWebsiteUrl(websiteUrl);
        return this;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getContactEmail() {
        return this.contactEmail;
    }

    public TenantAssociateOrBusinessPartner contactEmail(String contactEmail) {
        this.setContactEmail(contactEmail);
        return this;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return this.contactPhone;
    }

    public TenantAssociateOrBusinessPartner contactPhone(String contactPhone) {
        this.setContactPhone(contactPhone);
        return this;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getLogoUrl() {
        return this.logoUrl;
    }

    public TenantAssociateOrBusinessPartner logoUrl(String logoUrl) {
        this.setLogoUrl(logoUrl);
        return this;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getHeroImageUrl() {
        return this.heroImageUrl;
    }

    public TenantAssociateOrBusinessPartner heroImageUrl(String heroImageUrl) {
        this.setHeroImageUrl(heroImageUrl);
        return this;
    }

    public void setHeroImageUrl(String heroImageUrl) {
        this.heroImageUrl = heroImageUrl;
    }

    public String getBannerImageUrl() {
        return this.bannerImageUrl;
    }

    public TenantAssociateOrBusinessPartner bannerImageUrl(String bannerImageUrl) {
        this.setBannerImageUrl(bannerImageUrl);
        return this;
    }

    public void setBannerImageUrl(String bannerImageUrl) {
        this.bannerImageUrl = bannerImageUrl;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public TenantAssociateOrBusinessPartner isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriorityRanking() {
        return this.priorityRanking;
    }

    public TenantAssociateOrBusinessPartner priorityRanking(Integer priorityRanking) {
        this.setPriorityRanking(priorityRanking);
        return this;
    }

    public void setPriorityRanking(Integer priorityRanking) {
        this.priorityRanking = priorityRanking;
    }

    public String getFacebookUrl() {
        return this.facebookUrl;
    }

    public TenantAssociateOrBusinessPartner facebookUrl(String facebookUrl) {
        this.setFacebookUrl(facebookUrl);
        return this;
    }

    public void setFacebookUrl(String facebookUrl) {
        this.facebookUrl = facebookUrl;
    }

    public String getInstagramUrl() {
        return this.instagramUrl;
    }

    public TenantAssociateOrBusinessPartner instagramUrl(String instagramUrl) {
        this.setInstagramUrl(instagramUrl);
        return this;
    }

    public void setInstagramUrl(String instagramUrl) {
        this.instagramUrl = instagramUrl;
    }

    public String getTwitterUrl() {
        return this.twitterUrl;
    }

    public TenantAssociateOrBusinessPartner twitterUrl(String twitterUrl) {
        this.setTwitterUrl(twitterUrl);
        return this;
    }

    public void setTwitterUrl(String twitterUrl) {
        this.twitterUrl = twitterUrl;
    }

    public String getLinkedinUrl() {
        return this.linkedinUrl;
    }

    public TenantAssociateOrBusinessPartner linkedinUrl(String linkedinUrl) {
        this.setLinkedinUrl(linkedinUrl);
        return this;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getYoutubeUrl() {
        return this.youtubeUrl;
    }

    public TenantAssociateOrBusinessPartner youtubeUrl(String youtubeUrl) {
        this.setYoutubeUrl(youtubeUrl);
        return this;
    }

    public void setYoutubeUrl(String youtubeUrl) {
        this.youtubeUrl = youtubeUrl;
    }

    public String getTiktokUrl() {
        return this.tiktokUrl;
    }

    public TenantAssociateOrBusinessPartner tiktokUrl(String tiktokUrl) {
        this.setTiktokUrl(tiktokUrl);
        return this;
    }

    public void setTiktokUrl(String tiktokUrl) {
        this.tiktokUrl = tiktokUrl;
    }

    public ZonedDateTime getCreatedAt() {
        return this.createdAt;
    }

    public TenantAssociateOrBusinessPartner createdAt(ZonedDateTime createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public TenantAssociateOrBusinessPartner updatedAt(ZonedDateTime updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(ZonedDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantAssociateOrBusinessPartner)) {
            return false;
        }
        return getId() != null && getId().equals(((TenantAssociateOrBusinessPartner) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "TenantAssociateOrBusinessPartner{" +
            "id=" +
            getId() +
            ", tenantId='" +
            getTenantId() +
            "'" +
            ", name='" +
            getName() +
            "'" +
            ", associateOrBusinessPartnerType='" +
            getAssociateOrBusinessPartnerType() +
            "'" +
            ", companyName='" +
            getCompanyName() +
            "'" +
            ", tagline='" +
            getTagline() +
            "'" +
            ", description='" +
            getDescription() +
            "'" +
            ", searchText='" +
            getSearchText() +
            "'" +
            ", websiteUrl='" +
            getWebsiteUrl() +
            "'" +
            ", contactEmail='" +
            getContactEmail() +
            "'" +
            ", contactPhone='" +
            getContactPhone() +
            "'" +
            ", logoUrl='" +
            getLogoUrl() +
            "'" +
            ", heroImageUrl='" +
            getHeroImageUrl() +
            "'" +
            ", bannerImageUrl='" +
            getBannerImageUrl() +
            "'" +
            ", isActive='" +
            getIsActive() +
            "'" +
            ", priorityRanking=" +
            getPriorityRanking() +
            ", facebookUrl='" +
            getFacebookUrl() +
            "'" +
            ", instagramUrl='" +
            getInstagramUrl() +
            "'" +
            ", twitterUrl='" +
            getTwitterUrl() +
            "'" +
            ", linkedinUrl='" +
            getLinkedinUrl() +
            "'" +
            ", youtubeUrl='" +
            getYoutubeUrl() +
            "'" +
            ", tiktokUrl='" +
            getTiktokUrl() +
            "'" +
            ", createdAt='" +
            getCreatedAt() +
            "'" +
            ", updatedAt='" +
            getUpdatedAt() +
            "'" +
            "}"
        );
    }
}
