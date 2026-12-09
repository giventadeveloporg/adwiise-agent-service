package com.adwiiseagent.service.dto;

import com.adwiiseagent.domain.enumeration.PaymentFlowMode;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilitySpaceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenantId;

    @NotNull
    @Size(max = 255)
    private String name;

    @NotNull
    @Size(max = 128)
    private String slug;

    private String description;
    private Integer capacity;

    @Size(max = 1024)
    private String addressText;

    private String imageUrlsJson;
    private Boolean isActive;
    private Boolean isPublic;
    private Integer sortOrder;
    private Long schoolFacilityId;
    private PaymentFlowMode paymentFlowMode;
    private Boolean manualPaymentEnabled;

    @Size(max = 2048)
    private String emailHeaderImageUrl;

    @Size(max = 50)
    private String contactPhone;

    @Size(max = 255)
    @Email
    private String contactEmail;

    private Long galleryAlbumId;

    /** Selected amenity catalog codes (DTO-only; persisted via facility_space_amenity). */
    private List<String> amenityCodes = new ArrayList<>();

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getAddressText() {
        return addressText;
    }

    public void setAddressText(String addressText) {
        this.addressText = addressText;
    }

    public String getImageUrlsJson() {
        return imageUrlsJson;
    }

    public void setImageUrlsJson(String imageUrlsJson) {
        this.imageUrlsJson = imageUrlsJson;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getSchoolFacilityId() {
        return schoolFacilityId;
    }

    public void setSchoolFacilityId(Long schoolFacilityId) {
        this.schoolFacilityId = schoolFacilityId;
    }

    public PaymentFlowMode getPaymentFlowMode() {
        return paymentFlowMode;
    }

    public void setPaymentFlowMode(PaymentFlowMode paymentFlowMode) {
        this.paymentFlowMode = paymentFlowMode;
    }

    public Boolean getManualPaymentEnabled() {
        return manualPaymentEnabled;
    }

    public void setManualPaymentEnabled(Boolean manualPaymentEnabled) {
        this.manualPaymentEnabled = manualPaymentEnabled;
    }

    public String getEmailHeaderImageUrl() {
        return emailHeaderImageUrl;
    }

    public void setEmailHeaderImageUrl(String emailHeaderImageUrl) {
        this.emailHeaderImageUrl = emailHeaderImageUrl;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public Long getGalleryAlbumId() {
        return galleryAlbumId;
    }

    public void setGalleryAlbumId(Long galleryAlbumId) {
        this.galleryAlbumId = galleryAlbumId;
    }

    public List<String> getAmenityCodes() {
        return amenityCodes;
    }

    public void setAmenityCodes(List<String> amenityCodes) {
        this.amenityCodes = amenityCodes != null ? amenityCodes : new ArrayList<>();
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
        if (!(o instanceof FacilitySpaceDTO)) return false;
        FacilitySpaceDTO that = (FacilitySpaceDTO) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "FacilitySpaceDTO{id=" + id + "}";
    }
}
