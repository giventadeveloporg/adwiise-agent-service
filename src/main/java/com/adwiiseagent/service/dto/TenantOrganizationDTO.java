package com.adwiiseagent.service.dto;

import com.adwiiseagent.service.validation.TenantOrganizationProfileValidator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A DTO for the {@link com.adwiiseagent.domain.TenantOrganization} entity.
 */
@Schema(description = "TenantOrganization and TenantSettings JDL Entities\nGenerated from Java domain classes")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantOrganizationDTO implements Serializable {

    private Long id;

    /** Website tenant ids stored on tenant_settings for this organization. */
    private List<String> websiteTenantIds = new ArrayList<>();

    /** Per-tenant website domain summaries derived from satellite_domain. */
    private List<TenantWebsiteSummaryDTO> websiteSites = new ArrayList<>();

    @NotNull
    @Size(max = 255)
    private String organizationName;

    @Size(max = 255)
    private String domain;

    @Size(max = 7)
    private String primaryColor;

    @Size(max = 7)
    private String secondaryColor;

    @Size(max = 1024)
    private String logoUrl;

    @NotNull
    @Size(max = 255)
    private String contactEmail;

    @Size(max = 50)
    private String contactPhone;

    @NotNull
    @Size(max = 255)
    private String contactPersonName;

    @Size(max = TenantOrganizationProfileValidator.MAX_DESCRIPTION_LENGTH)
    private String description;

    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = 255)
    private String city;

    @Size(max = 255)
    private String stateProvince;

    @Size(max = 20)
    private String zipCode;

    @Size(max = 100)
    private String country;

    @Size(max = 1024)
    private String websiteUrl;

    @JsonIgnore
    private boolean descriptionSet;

    @JsonIgnore
    private boolean addressLine1Set;

    @JsonIgnore
    private boolean addressLine2Set;

    @JsonIgnore
    private boolean citySet;

    @JsonIgnore
    private boolean stateProvinceSet;

    @JsonIgnore
    private boolean zipCodeSet;

    @JsonIgnore
    private boolean countrySet;

    @JsonIgnore
    private boolean websiteUrlSet;

    @Size(max = 64)
    private String subscriptionPlan;

    @Size(max = 20)
    private String subscriptionStatus;

    private LocalDate subscriptionStartDate;

    private LocalDate subscriptionEndDate;

    private BigDecimal monthlyFeeUsd;
    private String billingScope;

    @Size(max = 255)
    private String stripeCustomerId;

    private String stripeSubscriptionId;

    private Boolean isActive;

    @NotNull
    private ZonedDateTime createdAt;

    @NotNull
    private ZonedDateTime updatedAt;

    @Size(max = 64)
    private String retailerTypeCode;

    private String retailerSizeBandCode;

    @Size(max = 32)
    private String siteTemplateVersion;

    private Long parentOrganizationId;

    /** Platform super admin turned off the public website. */
    private Boolean websiteSuspended;

    /** Platform super admin turned off admin and retail dashboard access. */
    private Boolean dashboardSuspended;

    @Size(max = 500)
    private String suspensionReason;

    private ZonedDateTime suspendedAt;

    public Boolean getWebsiteSuspended() {
        return websiteSuspended;
    }

    public void setWebsiteSuspended(Boolean websiteSuspended) {
        this.websiteSuspended = websiteSuspended;
    }

    public Boolean getDashboardSuspended() {
        return dashboardSuspended;
    }

    public void setDashboardSuspended(Boolean dashboardSuspended) {
        this.dashboardSuspended = dashboardSuspended;
    }

    public String getSuspensionReason() {
        return suspensionReason;
    }

    public void setSuspensionReason(String suspensionReason) {
        this.suspensionReason = suspensionReason;
    }

    public ZonedDateTime getSuspendedAt() {
        return suspendedAt;
    }

    public void setSuspendedAt(ZonedDateTime suspendedAt) {
        this.suspendedAt = suspendedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<String> getWebsiteTenantIds() {
        return websiteTenantIds;
    }

    public void setWebsiteTenantIds(List<String> websiteTenantIds) {
        this.websiteTenantIds = websiteTenantIds == null ? new ArrayList<>() : websiteTenantIds;
    }

    public List<TenantWebsiteSummaryDTO> getWebsiteSites() {
        return websiteSites;
    }

    public void setWebsiteSites(List<TenantWebsiteSummaryDTO> websiteSites) {
        this.websiteSites = websiteSites == null ? new ArrayList<>() : websiteSites;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }

    public String getSecondaryColor() {
        return secondaryColor;
    }

    public void setSecondaryColor(String secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactPersonName() {
        return contactPersonName;
    }

    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionSet = true;
    }

    @JsonIgnore
    public boolean isDescriptionSet() {
        return descriptionSet;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
        this.addressLine1Set = true;
    }

    @JsonIgnore
    public boolean isAddressLine1Set() {
        return addressLine1Set;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
        this.addressLine2Set = true;
    }

    @JsonIgnore
    public boolean isAddressLine2Set() {
        return addressLine2Set;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.citySet = true;
    }

    @JsonIgnore
    public boolean isCitySet() {
        return citySet;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
        this.stateProvinceSet = true;
    }

    @JsonIgnore
    public boolean isStateProvinceSet() {
        return stateProvinceSet;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
        this.zipCodeSet = true;
    }

    @JsonIgnore
    public boolean isZipCodeSet() {
        return zipCodeSet;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
        this.countrySet = true;
    }

    @JsonIgnore
    public boolean isCountrySet() {
        return countrySet;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
        this.websiteUrlSet = true;
    }

    @JsonIgnore
    public boolean isWebsiteUrlSet() {
        return websiteUrlSet;
    }

    public String getSubscriptionPlan() {
        return subscriptionPlan;
    }

    public void setSubscriptionPlan(String subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
    }

    public String getSubscriptionStatus() {
        return subscriptionStatus;
    }

    public void setSubscriptionStatus(String subscriptionStatus) {
        this.subscriptionStatus = subscriptionStatus;
    }

    public LocalDate getSubscriptionStartDate() {
        return subscriptionStartDate;
    }

    public void setSubscriptionStartDate(LocalDate subscriptionStartDate) {
        this.subscriptionStartDate = subscriptionStartDate;
    }

    public LocalDate getSubscriptionEndDate() {
        return subscriptionEndDate;
    }

    public void setSubscriptionEndDate(LocalDate subscriptionEndDate) {
        this.subscriptionEndDate = subscriptionEndDate;
    }

    public BigDecimal getMonthlyFeeUsd() {
        return monthlyFeeUsd;
    }

    public void setMonthlyFeeUsd(BigDecimal monthlyFeeUsd) {
        this.monthlyFeeUsd = monthlyFeeUsd;
    }

    public String getBillingScope() {
        return billingScope;
    }

    public void setBillingScope(String billingScope) {
        this.billingScope = billingScope;
    }

    public String getStripeCustomerId() {
        return stripeCustomerId;
    }

    public void setStripeCustomerId(String stripeCustomerId) {
        this.stripeCustomerId = stripeCustomerId;
    }

    public String getStripeSubscriptionId() {
        return stripeSubscriptionId;
    }

    public void setStripeSubscriptionId(String stripeSubscriptionId) {
        this.stripeSubscriptionId = stripeSubscriptionId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public String getRetailerTypeCode() {
        return retailerTypeCode;
    }

    public void setRetailerTypeCode(String retailerTypeCode) {
        this.retailerTypeCode = retailerTypeCode;
    }

    public String getRetailerSizeBandCode() {
        return retailerSizeBandCode;
    }

    public void setRetailerSizeBandCode(String retailerSizeBandCode) {
        this.retailerSizeBandCode = retailerSizeBandCode;
    }

    public String getSiteTemplateVersion() {
        return siteTemplateVersion;
    }

    public void setSiteTemplateVersion(String siteTemplateVersion) {
        this.siteTemplateVersion = siteTemplateVersion;
    }

    public Long getParentOrganizationId() {
        return parentOrganizationId;
    }

    public void setParentOrganizationId(Long parentOrganizationId) {
        this.parentOrganizationId = parentOrganizationId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantOrganizationDTO)) {
            return false;
        }

        TenantOrganizationDTO tenantOrganizationDTO = (TenantOrganizationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tenantOrganizationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TenantOrganizationDTO{" +
            "id=" + getId() +
            ", websiteTenantIds=" + getWebsiteTenantIds() +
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
            ", stripeCustomerId='" + getStripeCustomerId() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
