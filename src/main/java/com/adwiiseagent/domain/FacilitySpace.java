package com.adwiiseagent.domain;

import com.adwiiseagent.domain.enumeration.PaymentFlowMode;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "facility_space")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FacilitySpace implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "facilitySpaceSeq")
    @SequenceGenerator(name = "facilitySpaceSeq", sequenceName = "public.facility_space_id_seq", allocationSize = 1)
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
    @Size(max = 128)
    @Column(name = "slug", length = 128, nullable = false)
    private String slug;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "capacity")
    private Integer capacity;

    @Size(max = 1024)
    @Column(name = "address_text", length = 1024)
    private String addressText;

    @Column(name = "image_urls_json", columnDefinition = "text")
    private String imageUrlsJson;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "is_public")
    private Boolean isPublic = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "school_facility_id")
    private Long schoolFacilityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_flow_mode", length = 30)
    private PaymentFlowMode paymentFlowMode = PaymentFlowMode.OFF;

    @Column(name = "manual_payment_enabled")
    private Boolean manualPaymentEnabled = false;

    @Size(max = 2048)
    @Column(name = "email_header_image_url", length = 2048)
    private String emailHeaderImageUrl;

    @Size(max = 50)
    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Size(max = 255)
    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "gallery_album_id")
    private Long galleryAlbumId;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "updated_at")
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
        if (!(o instanceof FacilitySpace)) return false;
        return id != null && id.equals(((FacilitySpace) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "FacilitySpace{id=" + id + "}";
    }
}
