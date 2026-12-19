package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Tenant-scoped downloadable vCard (.vcf) contact card.
 * Blank contact fields fall back to tenant_organization and tenant_settings at generation time.
 */
@Entity
@Table(name = "tenant_vcard")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantVcard implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tenantVcardSeq")
    @SequenceGenerator(name = "tenantVcardSeq", sequenceName = "public.tenant_vcard_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Size(max = 120)
    @Column(name = "slug", length = 120, nullable = false)
    private String slug = "primary";

    @NotNull
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @NotNull
    @Column(name = "enable_qr_code", nullable = false)
    private Boolean enableQrCode = true;

    @NotNull
    @Column(name = "include_social_links", nullable = false)
    private Boolean includeSocialLinks = true;

    @Size(max = 120)
    @Column(name = "first_name", length = 120)
    private String firstName;

    @Size(max = 120)
    @Column(name = "last_name", length = 120)
    private String lastName;

    @Size(max = 255)
    @Column(name = "display_name", length = 255)
    private String displayName;

    @Size(max = 150)
    @Column(name = "job_title", length = 150)
    private String jobTitle;

    @Size(max = 255)
    @Column(name = "organization_name", length = 255)
    private String organizationName;

    @Size(max = 150)
    @Column(name = "department", length = 150)
    private String department;

    @Size(max = 50)
    @Column(name = "work_phone", length = 50)
    private String workPhone;

    @Size(max = 50)
    @Column(name = "mobile_phone", length = 50)
    private String mobilePhone;

    @Size(max = 255)
    @Column(name = "email", length = 255)
    private String email;

    @Size(max = 1024)
    @Column(name = "website_url", length = 1024)
    private String websiteUrl;

    @Size(max = 255)
    @Column(name = "address_line_1", length = 255)
    private String addressLine1;

    @Size(max = 255)
    @Column(name = "address_line_2", length = 255)
    private String addressLine2;

    @Size(max = 120)
    @Column(name = "city", length = 120)
    private String city;

    @Size(max = 120)
    @Column(name = "state_province", length = 120)
    private String stateProvince;

    @Size(max = 32)
    @Column(name = "zip_code", length = 32)
    private String zipCode;

    @Size(max = 120)
    @Column(name = "country", length = 120)
    private String country;

    @Size(max = 2048)
    @Column(name = "photo_url", length = 2048)
    private String photoUrl;

    @Size(max = 1000)
    @Column(name = "note", length = 1000)
    private String note;

    @Size(max = 160)
    @Column(name = "download_filename", length = 160)
    private String downloadFilename;

    @Size(max = 2048)
    @Column(name = "custom_vcf_url", length = 2048)
    private String customVcfUrl;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public Boolean getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getEnableQrCode() {
        return enableQrCode;
    }

    public void setEnableQrCode(Boolean enableQrCode) {
        this.enableQrCode = enableQrCode;
    }

    public Boolean getIncludeSocialLinks() {
        return includeSocialLinks;
    }

    public void setIncludeSocialLinks(Boolean includeSocialLinks) {
        this.includeSocialLinks = includeSocialLinks;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getWorkPhone() {
        return workPhone;
    }

    public void setWorkPhone(String workPhone) {
        this.workPhone = workPhone;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDownloadFilename() {
        return downloadFilename;
    }

    public void setDownloadFilename(String downloadFilename) {
        this.downloadFilename = downloadFilename;
    }

    public String getCustomVcfUrl() {
        return customVcfUrl;
    }

    public void setCustomVcfUrl(String customVcfUrl) {
        this.customVcfUrl = customVcfUrl;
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
        if (!(o instanceof TenantVcard)) return false;
        TenantVcard other = (TenantVcard) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "TenantVcard{id=" +
            id +
            ", tenantId='" +
            tenantId +
            "', slug='" +
            slug +
            "', isPrimary=" +
            isPrimary +
            ", isActive=" +
            isActive +
            "}"
        );
    }
}
