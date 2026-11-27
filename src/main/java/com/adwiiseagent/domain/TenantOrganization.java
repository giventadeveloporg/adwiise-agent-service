package com.adwiiseagent.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * TenantOrganization and TenantSettings JDL Entities
 * Generated from Java domain classes
 */
@Entity
@Table(name = "tenant_organization")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantOrganization implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tenantOrganizationSeq")
    @SequenceGenerator(name = "tenantOrganizationSeq", sequenceName = "public.tenant_organization_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "organization_name", length = 255, nullable = false)
    private String organizationName;

    @Size(max = 255)
    @Column(name = "domain", length = 255, unique = true)
    private String domain;

    @Size(max = 7)
    @Column(name = "primary_color", length = 7)
    private String primaryColor;

    @Size(max = 7)
    @Column(name = "secondary_color", length = 7)
    private String secondaryColor;

    @Size(max = 1024)
    @Column(name = "logo_url", length = 1024)
    private String logoUrl;

    @NotNull
    @Size(max = 255)
    @Column(name = "contact_email", length = 255, nullable = false)
    private String contactEmail;

    @Size(max = 50)
    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @NotNull
    @Size(max = 255)
    @Column(name = "contact_person_name", length = 255, nullable = false)
    private String contactPersonName;

    @Size(max = 1000)
    @Column(name = "description", length = 1000)
    private String description;

    @Size(max = 255)
    @Column(name = "address_line_1", length = 255)
    private String addressLine1;

    @Size(max = 255)
    @Column(name = "address_line_2", length = 255)
    private String addressLine2;

    @Size(max = 255)
    @Column(name = "city", length = 255)
    private String city;

    @Size(max = 255)
    @Column(name = "state_province", length = 255)
    private String stateProvince;

    @Size(max = 20)
    @Column(name = "zip_code", length = 20)
    private String zipCode;

    @Size(max = 100)
    @Column(name = "country", length = 100)
    private String country;

    @Size(max = 1024)
    @Column(name = "website_url", length = 1024)
    private String websiteUrl;

    @Size(max = 64)
    @Column(name = "subscription_plan", length = 64)
    private String subscriptionPlan;

    @Size(max = 20)
    @Column(name = "subscription_status", length = 20)
    private String subscriptionStatus;

    @Column(name = "subscription_start_date")
    private LocalDate subscriptionStartDate;

    @Column(name = "subscription_end_date")
    private LocalDate subscriptionEndDate;

    @Column(name = "monthly_fee_usd", precision = 21, scale = 2)
    private BigDecimal monthlyFeeUsd;

    @Size(max = 255)
    @Column(name = "stripe_customer_id", length = 255)
    private String stripeCustomerId;

    @Size(max = 255)
    @Column(name = "stripe_subscription_id", length = 255)
    private String stripeSubscriptionId;

    @NotNull
    @Size(max = 20)
    @Column(name = "billing_scope", length = 20, nullable = false)
    private String billingScope = "PER_TENANT";

    @Column(name = "is_active")
    private Boolean isActive;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @OneToMany(mappedBy = "tenantOrganization", fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "tenantOrganization" }, allowSetters = true)
    private Set<TenantSettings> tenantSettings = new HashSet<>();

    @NotNull
    @Size(max = 64)
    @Column(name = "site_type", length = 64, nullable = false)
    private String siteType = "EVENT_ORG";

    @Size(max = 64)
    @Column(name = "retailer_type_code", length = 64)
    private String retailerTypeCode;

    @Size(max = 64)
    @Column(name = "retailer_size_band_code", length = 64)
    private String retailerSizeBandCode;

    @Size(max = 32)
    @Column(name = "site_template_version", length = 32)
    private String siteTemplateVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_organization_id")
    @JsonIgnoreProperties(value = { "parentOrganization", "tenantSettings" }, allowSetters = true)
    private TenantOrganization parentOrganization;

    /** Platform super admin turned off the public website (every tenant ID this organization owns). */
    @NotNull
    @Column(name = "website_suspended", nullable = false)
    private Boolean websiteSuspended = Boolean.FALSE;

    /** Platform super admin turned off admin and retail dashboard access (every tenant ID this organization owns). */
    @NotNull
    @Column(name = "dashboard_suspended", nullable = false)
    private Boolean dashboardSuspended = Boolean.FALSE;

    /** Internal note for platform super admins. Never shown to visitors or tenant admins. */
    @Size(max = 500)
    @Column(name = "suspension_reason", length = 500)
    private String suspensionReason;

    @Column(name = "suspended_at")
    private ZonedDateTime suspendedAt;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public TenantOrganization id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrganizationName() {
        return this.organizationName;
    }

    public TenantOrganization organizationName(String organizationName) {
        this.setOrganizationName(organizationName);
        return this;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDomain() {
        return this.domain;
    }

    public TenantOrganization domain(String domain) {
        this.setDomain(domain);
        return this;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPrimaryColor() {
        return this.primaryColor;
    }

    public TenantOrganization primaryColor(String primaryColor) {
        this.setPrimaryColor(primaryColor);
        return this;
    }

    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }

    public String getSecondaryColor() {
        return this.secondaryColor;
    }

    public TenantOrganization secondaryColor(String secondaryColor) {
        this.setSecondaryColor(secondaryColor);
        return this;
    }

    public void setSecondaryColor(String secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    public String getLogoUrl() {
        return this.logoUrl;
    }

    public TenantOrganization logoUrl(String logoUrl) {
        this.setLogoUrl(logoUrl);
        return this;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getContactEmail() {
        return this.contactEmail;
    }

    public TenantOrganization contactEmail(String contactEmail) {
        this.setContactEmail(contactEmail);
        return this;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return this.contactPhone;
    }

    public TenantOrganization contactPhone(String contactPhone) {
        this.setContactPhone(contactPhone);
        return this;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactPersonName() {
        return this.contactPersonName;
    }

    public TenantOrganization contactPersonName(String contactPersonName) {
        this.setContactPersonName(contactPersonName);
        return this;
    }

    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TenantOrganization description(String description) {
        this.setDescription(description);
        return this;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public TenantOrganization addressLine1(String addressLine1) {
        this.setAddressLine1(addressLine1);
        return this;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public TenantOrganization addressLine2(String addressLine2) {
        this.setAddressLine2(addressLine2);
        return this;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public TenantOrganization city(String city) {
        this.setCity(city);
        return this;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public TenantOrganization stateProvince(String stateProvince) {
        this.setStateProvince(stateProvince);
        return this;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public TenantOrganization zipCode(String zipCode) {
        this.setZipCode(zipCode);
        return this;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public TenantOrganization country(String country) {
        this.setCountry(country);
        return this;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public TenantOrganization websiteUrl(String websiteUrl) {
        this.setWebsiteUrl(websiteUrl);
        return this;
    }

    public String getSubscriptionPlan() {
        return this.subscriptionPlan;
    }

    public TenantOrganization subscriptionPlan(String subscriptionPlan) {
        this.setSubscriptionPlan(subscriptionPlan);
        return this;
    }

    public void setSubscriptionPlan(String subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
    }

    public String getSubscriptionStatus() {
        return this.subscriptionStatus;
    }

    public TenantOrganization subscriptionStatus(String subscriptionStatus) {
        this.setSubscriptionStatus(subscriptionStatus);
        return this;
    }

    public void setSubscriptionStatus(String subscriptionStatus) {
        this.subscriptionStatus = subscriptionStatus;
    }

    public LocalDate getSubscriptionStartDate() {
        return this.subscriptionStartDate;
    }

    public TenantOrganization subscriptionStartDate(LocalDate subscriptionStartDate) {
        this.setSubscriptionStartDate(subscriptionStartDate);
        return this;
    }

    public void setSubscriptionStartDate(LocalDate subscriptionStartDate) {
        this.subscriptionStartDate = subscriptionStartDate;
    }

    public LocalDate getSubscriptionEndDate() {
        return this.subscriptionEndDate;
    }

    public TenantOrganization subscriptionEndDate(LocalDate subscriptionEndDate) {
        this.setSubscriptionEndDate(subscriptionEndDate);
        return this;
    }

    public void setSubscriptionEndDate(LocalDate subscriptionEndDate) {
        this.subscriptionEndDate = subscriptionEndDate;
    }

    public BigDecimal getMonthlyFeeUsd() {
        return this.monthlyFeeUsd;
    }

    public TenantOrganization monthlyFeeUsd(BigDecimal monthlyFeeUsd) {
        this.setMonthlyFeeUsd(monthlyFeeUsd);
        return this;
    }

    public void setMonthlyFeeUsd(BigDecimal monthlyFeeUsd) {
        this.monthlyFeeUsd = monthlyFeeUsd;
    }

    public String getStripeCustomerId() {
        return this.stripeCustomerId;
    }

    public TenantOrganization stripeCustomerId(String stripeCustomerId) {
        this.setStripeCustomerId(stripeCustomerId);
        return this;
    }

    public void setStripeCustomerId(String stripeCustomerId) {
        this.stripeCustomerId = stripeCustomerId;
    }

    public String getStripeSubscriptionId() {
        return this.stripeSubscriptionId;
    }

    public TenantOrganization stripeSubscriptionId(String stripeSubscriptionId) {
        this.setStripeSubscriptionId(stripeSubscriptionId);
        return this;
    }

    public void setStripeSubscriptionId(String stripeSubscriptionId) {
        this.stripeSubscriptionId = stripeSubscriptionId;
    }

    public String getBillingScope() {
        return this.billingScope;
    }

    public TenantOrganization billingScope(String billingScope) {
        this.setBillingScope(billingScope);
        return this;
    }

    public void setBillingScope(String billingScope) {
        this.billingScope = billingScope;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public TenantOrganization isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public ZonedDateTime getCreatedAt() {
        return this.createdAt;
    }

    public TenantOrganization createdAt(ZonedDateTime createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public TenantOrganization updatedAt(ZonedDateTime updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(ZonedDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getSiteType() {
        return this.siteType;
    }

    public TenantOrganization siteType(String siteType) {
        this.setSiteType(siteType);
        return this;
    }

    public void setSiteType(String siteType) {
        this.siteType = siteType;
    }

    public String getRetailerTypeCode() {
        return this.retailerTypeCode;
    }

    public TenantOrganization retailerTypeCode(String retailerTypeCode) {
        this.setRetailerTypeCode(retailerTypeCode);
        return this;
    }

    public void setRetailerTypeCode(String retailerTypeCode) {
        this.retailerTypeCode = retailerTypeCode;
    }

    public String getRetailerSizeBandCode() {
        return this.retailerSizeBandCode;
    }

    public TenantOrganization retailerSizeBandCode(String retailerSizeBandCode) {
        this.setRetailerSizeBandCode(retailerSizeBandCode);
        return this;
    }

    public void setRetailerSizeBandCode(String retailerSizeBandCode) {
        this.retailerSizeBandCode = retailerSizeBandCode;
    }

    public String getSiteTemplateVersion() {
        return this.siteTemplateVersion;
    }

    public TenantOrganization siteTemplateVersion(String siteTemplateVersion) {
        this.setSiteTemplateVersion(siteTemplateVersion);
        return this;
    }

    public void setSiteTemplateVersion(String siteTemplateVersion) {
        this.siteTemplateVersion = siteTemplateVersion;
    }

    public TenantOrganization getParentOrganization() {
        return parentOrganization;
    }

    public void setParentOrganization(TenantOrganization parentOrganization) {
        this.parentOrganization = parentOrganization;
    }

    public Set<TenantSettings> getTenantSettings() {
        return this.tenantSettings;
    }

    public void setTenantSettings(Set<TenantSettings> tenantSettings) {
        this.tenantSettings = tenantSettings;
    }

    public Boolean getWebsiteSuspended() {
        return this.websiteSuspended;
    }

    public void setWebsiteSuspended(Boolean websiteSuspended) {
        this.websiteSuspended = websiteSuspended;
    }

    public Boolean getDashboardSuspended() {
        return this.dashboardSuspended;
    }

    public void setDashboardSuspended(Boolean dashboardSuspended) {
        this.dashboardSuspended = dashboardSuspended;
    }

    public String getSuspensionReason() {
        return this.suspensionReason;
    }

    public void setSuspensionReason(String suspensionReason) {
        this.suspensionReason = suspensionReason;
    }

    public ZonedDateTime getSuspendedAt() {
        return this.suspendedAt;
    }

    public void setSuspendedAt(ZonedDateTime suspendedAt) {
        this.suspendedAt = suspendedAt;
    }

    /** A create that omits the suspension flags stores false, never null. */
    @PrePersist
    @PreUpdate
    void applySuspensionDefaults() {
        if (this.websiteSuspended == null) {
            this.websiteSuspended = Boolean.FALSE;
        }
        if (this.dashboardSuspended == null) {
            this.dashboardSuspended = Boolean.FALSE;
        }
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and
    // setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantOrganization)) {
            return false;
        }
        return getId() != null && getId().equals(((TenantOrganization) o).getId());
    }

    @Override
    public int hashCode() {
        // see
        // https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TenantOrganization{" +
                "id=" + getId() +
                ", organizationName='" + getOrganizationName() + "'" +
                ", domain='" + getDomain() + "'" +
                ", primaryColor='" + getPrimaryColor() + "'" +
                ", secondaryColor='" + getSecondaryColor() + "'" +
                ", logoUrl='" + getLogoUrl() + "'" +
                ", contactEmail='" + getContactEmail() + "'" +
                ", contactPhone='" + getContactPhone() + "'" +
                ", contactPersonName='" + getContactPersonName() + "'" +
                ", description='" + getDescription() + "'" +
                ", addressLine1='" + getAddressLine1() + "'" +
                ", city='" + getCity() + "'" +
                ", stateProvince='" + getStateProvince() + "'" +
                ", zipCode='" + getZipCode() + "'" +
                ", country='" + getCountry() + "'" +
                ", websiteUrl='" + getWebsiteUrl() + "'" +
                ", subscriptionPlan='" + getSubscriptionPlan() + "'" +
                ", subscriptionStatus='" + getSubscriptionStatus() + "'" +
                ", subscriptionStartDate='" + getSubscriptionStartDate() + "'" +
                ", subscriptionEndDate='" + getSubscriptionEndDate() + "'" +
                ", monthlyFeeUsd=" + getMonthlyFeeUsd() +
                ", billingScope='" + getBillingScope() + "'" +
                ", stripeCustomerId='" + getStripeCustomerId() + "'" +
                ", isActive='" + getIsActive() + "'" +
                ", createdAt='" + getCreatedAt() + "'" +
                ", updatedAt='" + getUpdatedAt() + "'" +
                "}";
    }
}
