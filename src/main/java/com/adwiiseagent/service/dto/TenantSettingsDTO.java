package com.adwiiseagent.service.dto;

import com.adwiiseagent.service.validation.TenantOrganizationProfileValidator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;

/**
 * A DTO for the {@link com.adwiiseagent.domain.TenantSettings} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TenantSettingsDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String tenantId;

    /** Product archetype for this website: EVENT_ORG | SPORTS_TEAM | … | RETAIL | SCHOOL. */
    @NotNull
    @Size(max = 64)
    private String siteType = "EVENT_ORG";

    private Boolean allowUserRegistration;

    private Boolean requireAdminApproval;

    private Boolean enableWhatsappIntegration;

    private Boolean enableEmailMarketing;

    private Boolean isMembershipSubscriptionEnabled;

    @Size(max = 500)
    private String whatsappApiKey;

    @Size(max = 2048)
    private String emailProviderConfig;

    private Integer maxEventsPerMonth;

    private Integer maxAttendeesPerEvent;

    private Boolean enableGuestRegistration;

    private Integer maxGuestsPerAttendee;

    private Integer defaultEventCapacity;

    private BigDecimal platformFeePercentage;

    @Size(max = 8192)
    private String customCss;

    @Size(max = 16384)
    private String customJs;

    private Boolean showEventsSectionInHomePage;

    private Boolean showTeamMembersSectionInHomePage;

    private Boolean showSponsorsSectionInHomePage;

    private Boolean showAssociateOrBusinessPartnersSectionInHomePage;

    @Size(max = 500)
    private String twilioAccountSid;

    /**
     * Write-only: a new token to store (encrypted). Never returned. null = keep the saved token,
     * empty string = remove it. See {@link #getTwilioAuthTokenSet()}.
     */
    @Size(max = 1048)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String twilioAuthToken;

    /** Read-only: whether a Twilio auth token is saved for this tenant. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean twilioAuthTokenSet;

    /** PLATFORM (shared sender) or TENANT (own Twilio account). */
    @Size(max = 20)
    private String whatsappSenderMode;

    /** PLATFORM (platform Stripe account) or TENANT (tenant's own Stripe account) for membership payments. */
    @Size(max = 20)
    private String membershipStripeAccountMode;

    /** Read-only: last successful check of the tenant's own Twilio account and sender. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private ZonedDateTime whatsappCredentialsVerifiedAt;

    @Size(max = 50)
    private String twilioWhatsappFrom;

    @Size(max = 1048)
    private String whatsappWebhookUrl;

    @Size(max = 1048)
    private String whatsappWebhookToken;

    @Size(max = 2048)
    private String emailFooterHtmlUrl;

    @Size(max = 2048)
    private String emailHeaderImageUrl;

    @Size(max = 2048)
    private String facilityRentalsHeroImageUrl;

    @Size(max = 2048)
    private String logoImageUrl;

    @Size(max = 7)
    private String primaryColor;

    @Size(max = 7)
    private String secondaryColor;

    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = TenantOrganizationProfileValidator.MAX_DESCRIPTION_LENGTH)
    @Schema(deprecated = true, description = "Deprecated v2.0 — use tenant-organization identity fields")
    private String description;

    @Size(max = 255)
    private String city;

    @JsonIgnore
    private boolean descriptionSet;

    @JsonIgnore
    private boolean citySet;

    @JsonIgnore
    private boolean addressLine1Set;

    @JsonIgnore
    private boolean addressLine2Set;

    @JsonIgnore
    private boolean stateProvinceSet;

    @JsonIgnore
    private boolean zipCodeSet;

    @JsonIgnore
    private boolean countrySet;

    @Size(max = 50)
    private String phoneNumber;

    @Size(max = 20)
    private String zipCode;

    @Size(max = 100)
    private String country;

    @Size(max = 255)
    private String stateProvince;

    @Size(max = 255)
    private String email;

    @Schema(description = "Registrar name, domain, name servers, and URL or domain forwarding notes copied from onboarding")
    private String registrarNotes;

    @Size(max = 1024)
    private String facebookUrl;

    @Size(max = 1024)
    private String instagramUrl;

    @Size(max = 1024)
    private String twitterUrl;

    @Size(max = 1024)
    private String linkedinUrl;

    @Size(max = 1024)
    private String youtubeUrl;

    @Size(max = 1024)
    private String tiktokUrl;

    @Size(max = 255)
    private String tenantName;

    @Size(max = 1024)
    private String whatsappUrl;

    /** Git repository URL for the project that belongs to this tenant. */
    @Size(max = 1024)
    private String repositoryUrl;

    /** Local project folder path or folder name for this tenant. */
    @Size(max = 1024)
    private String repositoryProjectFolder;

    private Long homepageCacheVersion;

    @Schema(
        description = "JSON array of HTTPS URLs for default homepage hero slides",
        example = "[\"https://eventapp-media-bucket.s3.us-east-2.amazonaws.com/tenants/x/hero-defaults/slide-01.webp\"]"
    )
    @Size(max = 16384)
    private String defaultHeroImageUrlsJson;

    @Schema(
        description = "How tenant default hero URLs are presented on the homepage",
        example = "slideshow",
        allowableValues = { "slideshow", "random", "single" }
    )
    @Size(max = 32)
    private String defaultHeroDisplayMode;

    @Schema(description = "When true, tenant default slides may appear alongside event hero images", example = "true")
    private Boolean defaultHeroIncludeWithEvents;

    @Schema(description = "Maximum number of tenant default hero slides to show on the homepage; null means no limit", example = "5")
    private Integer defaultHeroMaxDisplayCount;

    @Schema(description = "When true, show event hero images on the homepage hero section", example = "true")
    private Boolean displayEventHeroImages;

    @Schema(description = "When true, render Google AdSense regions configured for this tenant", example = "false")
    private Boolean enableGoogleAdsense;

    @Schema(
        description = "AdSense publisher ID (ca-pub-...); required when enableGoogleAdsense is true",
        example = "ca-pub-1234567890123456"
    )
    @Size(max = 32)
    private String googleAdsensePublisherId;

    @Schema(
        description = "JSON map of layout region id to AdSense ad slot id",
        example = "{\"sidebar\":\"1234567890\",\"between_sections\":\"0987654321\",\"footer_strip\":\"1122334455\"}"
    )
    private String googleAdsensePlacementsJson;

    private Boolean showPublicProfileHeroSection;

    private Boolean showProfileWritingsSection;

    private Boolean showProfileAchievementsSection;

    private Boolean showProfileAffiliationsSection;

    private Boolean showProfileMediaDownloadsSection;

    private Boolean showProfileContactSection;

    private Boolean showProfileProjectsSection;

    private Boolean showProfileServicesSection;

    private Boolean showProfileFamilySection;

    private Boolean showProfilePortfolioSection;

    private Boolean showProfileStatsSection;

    private Boolean showProfileBookingSection;

    /** Header menu visibility (null = app default: ON for legacy items) */
    private Boolean showHeaderHome;

    private Boolean showHeaderAbout;

    private Boolean showHeaderEvents;

    private Boolean showHeaderFeatures;

    private Boolean showHeaderCalendar;

    private Boolean showHeaderGallery;

    private Boolean showHeaderContact;

    /** Header menu: News / Perspectives (null = OFF) */
    private Boolean showHeaderNews;

    /** Header menu: Downloads (null = OFF) */
    private Boolean showHeaderDownloads;

    /** Header menu: Links (null = OFF) */
    private Boolean showHeaderLinks;

    /** Header menu: Services (null = OFF) */
    private Boolean showHeaderServices;

    /** Header menu: Achievements (null = OFF) */
    private Boolean showHeaderAchievements;

    /** Header menu: Affiliations (null = OFF) */
    private Boolean showHeaderAffiliations;

    /** Header menu: Associates (null = OFF) */
    private Boolean showHeaderAssociateOrBusinessPartners;

    /** Header menu: Client Testimonials (null = OFF) */
    private Boolean showHeaderClientTestimonials;

    /** Header menu: Projects (null = OFF) */
    private Boolean showHeaderProjects;

    /** Header menu: Family (null = OFF) */
    private Boolean showHeaderFamily;

    /** Header menu: Book an appointment (null = OFF) */
    private Boolean showHeaderBooking;

    /** Header menu: featured tournament edition (null = OFF). Sports tenants. */
    private Boolean showHeaderTournament;

    private Boolean showLeagueStandingsSectionInHomePage;

    private Boolean showHeaderLeagues;

    /** News page advertisements. True until an admin turns them off. */
    private Boolean showNewsAdvertisements;

    private Boolean enableGasStationModule;

    @Size(max = 1024)
    private String gasAiEngineBaseUrl;

    @Size(max = 512)
    private String gasAiEngineApiKeyRef;

    @Size(max = 1048)
    private String gasAiEngineWebhookToken;

    private Integer gasDailyBriefHourLocal;

    private Boolean enableRetailModule;
    private Boolean enableVcard;

    @Size(max = 1024)
    private String retailAiEngineBaseUrl;

    @Size(max = 512)
    private String retailAiEngineApiKeyRef;

    @Size(max = 1048)
    private String retailAiEngineWebhookToken;

    private Integer retailDailyBriefHourLocal;

    @Schema(
        description = "Parsed default hero image URLs (GET only; computed from defaultHeroImageUrlsJson)",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<String> defaultHeroImageUrls;

    @NotNull
    private ZonedDateTime createdAt;

    @NotNull
    private ZonedDateTime updatedAt;

    private TenantOrganizationDTO tenantOrganization;

    /** Platform super admin turned off the public website. */
    private Boolean websiteSuspended;

    /** Platform super admin turned off admin and retail dashboard access. */
    private Boolean dashboardSuspended;

    @Size(max = 500)
    private String suspensionReason;

    private ZonedDateTime suspendedAt;

    /** Super admin switch: public Facility Rentals booking for this tenant ID. */
    private Boolean facilityRentalsEnabled;

    /** Super admin switch: guest (no sign-in) card checkout for event tickets. */
    private Boolean guestCheckoutEnabled;

    public Boolean getFacilityRentalsEnabled() {
        return facilityRentalsEnabled;
    }

    public void setFacilityRentalsEnabled(Boolean facilityRentalsEnabled) {
        this.facilityRentalsEnabled = facilityRentalsEnabled;
    }

    public Boolean getGuestCheckoutEnabled() {
        return guestCheckoutEnabled;
    }

    public void setGuestCheckoutEnabled(Boolean guestCheckoutEnabled) {
        this.guestCheckoutEnabled = guestCheckoutEnabled;
    }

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

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getSiteType() {
        return siteType;
    }

    public void setSiteType(String siteType) {
        this.siteType = siteType;
    }

    public Boolean getAllowUserRegistration() {
        return allowUserRegistration;
    }

    public void setAllowUserRegistration(Boolean allowUserRegistration) {
        this.allowUserRegistration = allowUserRegistration;
    }

    public Boolean getRequireAdminApproval() {
        return requireAdminApproval;
    }

    public void setRequireAdminApproval(Boolean requireAdminApproval) {
        this.requireAdminApproval = requireAdminApproval;
    }

    public Boolean getEnableWhatsappIntegration() {
        return enableWhatsappIntegration;
    }

    public void setEnableWhatsappIntegration(Boolean enableWhatsappIntegration) {
        this.enableWhatsappIntegration = enableWhatsappIntegration;
    }

    public Boolean getEnableEmailMarketing() {
        return enableEmailMarketing;
    }

    public void setEnableEmailMarketing(Boolean enableEmailMarketing) {
        this.enableEmailMarketing = enableEmailMarketing;
    }

    public Boolean getIsMembershipSubscriptionEnabled() {
        return isMembershipSubscriptionEnabled;
    }

    public void setIsMembershipSubscriptionEnabled(Boolean isMembershipSubscriptionEnabled) {
        this.isMembershipSubscriptionEnabled = isMembershipSubscriptionEnabled;
    }

    public String getWhatsappApiKey() {
        return whatsappApiKey;
    }

    public void setWhatsappApiKey(String whatsappApiKey) {
        this.whatsappApiKey = whatsappApiKey;
    }

    public String getEmailProviderConfig() {
        return emailProviderConfig;
    }

    public void setEmailProviderConfig(String emailProviderConfig) {
        this.emailProviderConfig = emailProviderConfig;
    }

    public Integer getMaxEventsPerMonth() {
        return maxEventsPerMonth;
    }

    public void setMaxEventsPerMonth(Integer maxEventsPerMonth) {
        this.maxEventsPerMonth = maxEventsPerMonth;
    }

    public Integer getMaxAttendeesPerEvent() {
        return maxAttendeesPerEvent;
    }

    public void setMaxAttendeesPerEvent(Integer maxAttendeesPerEvent) {
        this.maxAttendeesPerEvent = maxAttendeesPerEvent;
    }

    public Boolean getEnableGuestRegistration() {
        return enableGuestRegistration;
    }

    public void setEnableGuestRegistration(Boolean enableGuestRegistration) {
        this.enableGuestRegistration = enableGuestRegistration;
    }

    public Integer getMaxGuestsPerAttendee() {
        return maxGuestsPerAttendee;
    }

    public void setMaxGuestsPerAttendee(Integer maxGuestsPerAttendee) {
        this.maxGuestsPerAttendee = maxGuestsPerAttendee;
    }

    public Integer getDefaultEventCapacity() {
        return defaultEventCapacity;
    }

    public void setDefaultEventCapacity(Integer defaultEventCapacity) {
        this.defaultEventCapacity = defaultEventCapacity;
    }

    public BigDecimal getPlatformFeePercentage() {
        return platformFeePercentage;
    }

    public void setPlatformFeePercentage(BigDecimal platformFeePercentage) {
        this.platformFeePercentage = platformFeePercentage;
    }

    public String getCustomCss() {
        return customCss;
    }

    public void setCustomCss(String customCss) {
        this.customCss = customCss;
    }

    public String getCustomJs() {
        return customJs;
    }

    public void setCustomJs(String customJs) {
        this.customJs = customJs;
    }

    public Boolean getShowEventsSectionInHomePage() {
        return showEventsSectionInHomePage;
    }

    public void setShowEventsSectionInHomePage(Boolean showEventsSectionInHomePage) {
        this.showEventsSectionInHomePage = showEventsSectionInHomePage;
    }

    public Boolean getShowTeamMembersSectionInHomePage() {
        return showTeamMembersSectionInHomePage;
    }

    public void setShowTeamMembersSectionInHomePage(Boolean showTeamMembersSectionInHomePage) {
        this.showTeamMembersSectionInHomePage = showTeamMembersSectionInHomePage;
    }

    public Boolean getShowSponsorsSectionInHomePage() {
        return showSponsorsSectionInHomePage;
    }

    public void setShowSponsorsSectionInHomePage(Boolean showSponsorsSectionInHomePage) {
        this.showSponsorsSectionInHomePage = showSponsorsSectionInHomePage;
    }

    public Boolean getShowAssociateOrBusinessPartnersSectionInHomePage() {
        return showAssociateOrBusinessPartnersSectionInHomePage;
    }

    public void setShowAssociateOrBusinessPartnersSectionInHomePage(Boolean showAssociateOrBusinessPartnersSectionInHomePage) {
        this.showAssociateOrBusinessPartnersSectionInHomePage = showAssociateOrBusinessPartnersSectionInHomePage;
    }

    public String getTwilioAccountSid() {
        return twilioAccountSid;
    }

    public void setTwilioAccountSid(String twilioAccountSid) {
        this.twilioAccountSid = twilioAccountSid;
    }

    public String getTwilioAuthToken() {
        return twilioAuthToken;
    }

    public void setTwilioAuthToken(String twilioAuthToken) {
        this.twilioAuthToken = twilioAuthToken;
    }

    public Boolean getTwilioAuthTokenSet() {
        return this.twilioAuthTokenSet;
    }

    public void setTwilioAuthTokenSet(Boolean twilioAuthTokenSet) {
        this.twilioAuthTokenSet = twilioAuthTokenSet;
    }

    public String getMembershipStripeAccountMode() {
        return this.membershipStripeAccountMode;
    }

    public void setMembershipStripeAccountMode(String membershipStripeAccountMode) {
        this.membershipStripeAccountMode = membershipStripeAccountMode;
    }

    public String getWhatsappSenderMode() {
        return this.whatsappSenderMode;
    }

    public void setWhatsappSenderMode(String whatsappSenderMode) {
        this.whatsappSenderMode = whatsappSenderMode;
    }

    public ZonedDateTime getWhatsappCredentialsVerifiedAt() {
        return this.whatsappCredentialsVerifiedAt;
    }

    public void setWhatsappCredentialsVerifiedAt(ZonedDateTime whatsappCredentialsVerifiedAt) {
        this.whatsappCredentialsVerifiedAt = whatsappCredentialsVerifiedAt;
    }

    public String getTwilioWhatsappFrom() {
        return twilioWhatsappFrom;
    }

    public void setTwilioWhatsappFrom(String twilioWhatsappFrom) {
        this.twilioWhatsappFrom = twilioWhatsappFrom;
    }

    public String getWhatsappWebhookUrl() {
        return whatsappWebhookUrl;
    }

    public void setWhatsappWebhookUrl(String whatsappWebhookUrl) {
        this.whatsappWebhookUrl = whatsappWebhookUrl;
    }

    public String getWhatsappWebhookToken() {
        return whatsappWebhookToken;
    }

    public void setWhatsappWebhookToken(String whatsappWebhookToken) {
        this.whatsappWebhookToken = whatsappWebhookToken;
    }

    public String getEmailFooterHtmlUrl() {
        return emailFooterHtmlUrl;
    }

    public void setEmailFooterHtmlUrl(String emailFooterHtmlUrl) {
        this.emailFooterHtmlUrl = emailFooterHtmlUrl;
    }

    public String getEmailHeaderImageUrl() {
        return emailHeaderImageUrl;
    }

    public void setEmailHeaderImageUrl(String emailHeaderImageUrl) {
        this.emailHeaderImageUrl = emailHeaderImageUrl;
    }

    public String getFacilityRentalsHeroImageUrl() {
        return facilityRentalsHeroImageUrl;
    }

    public void setFacilityRentalsHeroImageUrl(String facilityRentalsHeroImageUrl) {
        this.facilityRentalsHeroImageUrl = facilityRentalsHeroImageUrl;
    }

    public String getLogoImageUrl() {
        return logoImageUrl;
    }

    public void setLogoImageUrl(String logoImageUrl) {
        this.logoImageUrl = logoImageUrl;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRegistrarNotes() {
        return registrarNotes;
    }

    public void setRegistrarNotes(String registrarNotes) {
        this.registrarNotes = registrarNotes;
    }

    public String getFacebookUrl() {
        return facebookUrl;
    }

    public void setFacebookUrl(String facebookUrl) {
        this.facebookUrl = facebookUrl;
    }

    public String getInstagramUrl() {
        return instagramUrl;
    }

    public void setInstagramUrl(String instagramUrl) {
        this.instagramUrl = instagramUrl;
    }

    public String getTwitterUrl() {
        return twitterUrl;
    }

    public void setTwitterUrl(String twitterUrl) {
        this.twitterUrl = twitterUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getYoutubeUrl() {
        return youtubeUrl;
    }

    public void setYoutubeUrl(String youtubeUrl) {
        this.youtubeUrl = youtubeUrl;
    }

    public String getTiktokUrl() {
        return tiktokUrl;
    }

    public void setTiktokUrl(String tiktokUrl) {
        this.tiktokUrl = tiktokUrl;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getWhatsappUrl() {
        return whatsappUrl;
    }

    public void setWhatsappUrl(String whatsappUrl) {
        this.whatsappUrl = whatsappUrl;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public String getRepositoryProjectFolder() {
        return repositoryProjectFolder;
    }

    public void setRepositoryProjectFolder(String repositoryProjectFolder) {
        this.repositoryProjectFolder = repositoryProjectFolder;
    }

    public Long getHomepageCacheVersion() {
        return homepageCacheVersion;
    }

    public void setHomepageCacheVersion(Long homepageCacheVersion) {
        this.homepageCacheVersion = homepageCacheVersion;
    }

    public String getDefaultHeroImageUrlsJson() {
        return defaultHeroImageUrlsJson;
    }

    public void setDefaultHeroImageUrlsJson(String defaultHeroImageUrlsJson) {
        this.defaultHeroImageUrlsJson = defaultHeroImageUrlsJson;
    }

    public String getDefaultHeroDisplayMode() {
        return defaultHeroDisplayMode;
    }

    public void setDefaultHeroDisplayMode(String defaultHeroDisplayMode) {
        this.defaultHeroDisplayMode = defaultHeroDisplayMode;
    }

    public Boolean getDefaultHeroIncludeWithEvents() {
        return defaultHeroIncludeWithEvents;
    }

    public void setDefaultHeroIncludeWithEvents(Boolean defaultHeroIncludeWithEvents) {
        this.defaultHeroIncludeWithEvents = defaultHeroIncludeWithEvents;
    }

    public Integer getDefaultHeroMaxDisplayCount() {
        return defaultHeroMaxDisplayCount;
    }

    public void setDefaultHeroMaxDisplayCount(Integer defaultHeroMaxDisplayCount) {
        this.defaultHeroMaxDisplayCount = defaultHeroMaxDisplayCount;
    }

    public Boolean getDisplayEventHeroImages() {
        return displayEventHeroImages;
    }

    public void setDisplayEventHeroImages(Boolean displayEventHeroImages) {
        this.displayEventHeroImages = displayEventHeroImages;
    }

    public Boolean getEnableGoogleAdsense() {
        return enableGoogleAdsense;
    }

    public void setEnableGoogleAdsense(Boolean enableGoogleAdsense) {
        this.enableGoogleAdsense = enableGoogleAdsense;
    }

    public String getGoogleAdsensePublisherId() {
        return googleAdsensePublisherId;
    }

    public void setGoogleAdsensePublisherId(String googleAdsensePublisherId) {
        this.googleAdsensePublisherId = googleAdsensePublisherId;
    }

    public String getGoogleAdsensePlacementsJson() {
        return googleAdsensePlacementsJson;
    }

    public void setGoogleAdsensePlacementsJson(String googleAdsensePlacementsJson) {
        this.googleAdsensePlacementsJson = googleAdsensePlacementsJson;
    }

    public Boolean getShowPublicProfileHeroSection() {
        return showPublicProfileHeroSection;
    }

    public void setShowPublicProfileHeroSection(Boolean showPublicProfileHeroSection) {
        this.showPublicProfileHeroSection = showPublicProfileHeroSection;
    }

    public Boolean getShowProfileWritingsSection() {
        return showProfileWritingsSection;
    }

    public void setShowProfileWritingsSection(Boolean showProfileWritingsSection) {
        this.showProfileWritingsSection = showProfileWritingsSection;
    }

    public Boolean getShowProfileAchievementsSection() {
        return showProfileAchievementsSection;
    }

    public void setShowProfileAchievementsSection(Boolean showProfileAchievementsSection) {
        this.showProfileAchievementsSection = showProfileAchievementsSection;
    }

    public Boolean getShowProfileAffiliationsSection() {
        return showProfileAffiliationsSection;
    }

    public void setShowProfileAffiliationsSection(Boolean showProfileAffiliationsSection) {
        this.showProfileAffiliationsSection = showProfileAffiliationsSection;
    }

    public Boolean getShowProfileMediaDownloadsSection() {
        return showProfileMediaDownloadsSection;
    }

    public void setShowProfileMediaDownloadsSection(Boolean showProfileMediaDownloadsSection) {
        this.showProfileMediaDownloadsSection = showProfileMediaDownloadsSection;
    }

    public Boolean getShowProfileContactSection() {
        return showProfileContactSection;
    }

    public void setShowProfileContactSection(Boolean showProfileContactSection) {
        this.showProfileContactSection = showProfileContactSection;
    }

    public Boolean getShowProfileProjectsSection() {
        return showProfileProjectsSection;
    }

    public void setShowProfileProjectsSection(Boolean showProfileProjectsSection) {
        this.showProfileProjectsSection = showProfileProjectsSection;
    }

    public Boolean getShowProfileServicesSection() {
        return showProfileServicesSection;
    }

    public void setShowProfileServicesSection(Boolean showProfileServicesSection) {
        this.showProfileServicesSection = showProfileServicesSection;
    }

    public Boolean getShowProfileFamilySection() {
        return showProfileFamilySection;
    }

    public void setShowProfileFamilySection(Boolean showProfileFamilySection) {
        this.showProfileFamilySection = showProfileFamilySection;
    }

    public Boolean getShowProfilePortfolioSection() {
        return showProfilePortfolioSection;
    }

    public void setShowProfilePortfolioSection(Boolean showProfilePortfolioSection) {
        this.showProfilePortfolioSection = showProfilePortfolioSection;
    }

    public Boolean getShowProfileStatsSection() {
        return showProfileStatsSection;
    }

    public void setShowProfileStatsSection(Boolean showProfileStatsSection) {
        this.showProfileStatsSection = showProfileStatsSection;
    }

    public Boolean getShowProfileBookingSection() {
        return showProfileBookingSection;
    }

    public void setShowProfileBookingSection(Boolean showProfileBookingSection) {
        this.showProfileBookingSection = showProfileBookingSection;
    }

    public Boolean getShowHeaderHome() {
        return showHeaderHome;
    }

    public void setShowHeaderHome(Boolean showHeaderHome) {
        this.showHeaderHome = showHeaderHome;
    }

    public Boolean getShowHeaderAbout() {
        return showHeaderAbout;
    }

    public void setShowHeaderAbout(Boolean showHeaderAbout) {
        this.showHeaderAbout = showHeaderAbout;
    }

    public Boolean getShowHeaderEvents() {
        return showHeaderEvents;
    }

    public void setShowHeaderEvents(Boolean showHeaderEvents) {
        this.showHeaderEvents = showHeaderEvents;
    }

    public Boolean getShowHeaderFeatures() {
        return showHeaderFeatures;
    }

    public void setShowHeaderFeatures(Boolean showHeaderFeatures) {
        this.showHeaderFeatures = showHeaderFeatures;
    }

    public Boolean getShowHeaderCalendar() {
        return showHeaderCalendar;
    }

    public void setShowHeaderCalendar(Boolean showHeaderCalendar) {
        this.showHeaderCalendar = showHeaderCalendar;
    }

    public Boolean getShowHeaderGallery() {
        return showHeaderGallery;
    }

    public void setShowHeaderGallery(Boolean showHeaderGallery) {
        this.showHeaderGallery = showHeaderGallery;
    }

    public Boolean getShowHeaderContact() {
        return showHeaderContact;
    }

    public void setShowHeaderContact(Boolean showHeaderContact) {
        this.showHeaderContact = showHeaderContact;
    }

    public Boolean getShowHeaderNews() {
        return showHeaderNews;
    }

    public void setShowHeaderNews(Boolean showHeaderNews) {
        this.showHeaderNews = showHeaderNews;
    }

    public Boolean getShowHeaderDownloads() {
        return showHeaderDownloads;
    }

    public void setShowHeaderDownloads(Boolean showHeaderDownloads) {
        this.showHeaderDownloads = showHeaderDownloads;
    }

    public Boolean getShowHeaderLinks() {
        return showHeaderLinks;
    }

    public void setShowHeaderLinks(Boolean showHeaderLinks) {
        this.showHeaderLinks = showHeaderLinks;
    }

    public Boolean getShowHeaderServices() {
        return showHeaderServices;
    }

    public void setShowHeaderServices(Boolean showHeaderServices) {
        this.showHeaderServices = showHeaderServices;
    }

    public Boolean getShowHeaderAchievements() {
        return showHeaderAchievements;
    }

    public void setShowHeaderAchievements(Boolean showHeaderAchievements) {
        this.showHeaderAchievements = showHeaderAchievements;
    }

    public Boolean getShowHeaderAffiliations() {
        return showHeaderAffiliations;
    }

    public void setShowHeaderAffiliations(Boolean showHeaderAffiliations) {
        this.showHeaderAffiliations = showHeaderAffiliations;
    }

    public Boolean getShowHeaderAssociateOrBusinessPartners() {
        return showHeaderAssociateOrBusinessPartners;
    }

    public void setShowHeaderAssociateOrBusinessPartners(Boolean showHeaderAssociateOrBusinessPartners) {
        this.showHeaderAssociateOrBusinessPartners = showHeaderAssociateOrBusinessPartners;
    }

    public Boolean getShowHeaderClientTestimonials() {
        return showHeaderClientTestimonials;
    }

    public void setShowHeaderClientTestimonials(Boolean showHeaderClientTestimonials) {
        this.showHeaderClientTestimonials = showHeaderClientTestimonials;
    }

    public Boolean getShowHeaderProjects() {
        return showHeaderProjects;
    }

    public void setShowHeaderProjects(Boolean showHeaderProjects) {
        this.showHeaderProjects = showHeaderProjects;
    }

    public Boolean getShowHeaderFamily() {
        return showHeaderFamily;
    }

    public void setShowHeaderFamily(Boolean showHeaderFamily) {
        this.showHeaderFamily = showHeaderFamily;
    }

    public Boolean getShowHeaderBooking() {
        return showHeaderBooking;
    }

    public void setShowHeaderBooking(Boolean showHeaderBooking) {
        this.showHeaderBooking = showHeaderBooking;
    }

    public Boolean getShowHeaderTournament() {
        return showHeaderTournament;
    }

    public void setShowHeaderTournament(Boolean showHeaderTournament) {
        this.showHeaderTournament = showHeaderTournament;
    }

    public Boolean getShowLeagueStandingsSectionInHomePage() {
        return showLeagueStandingsSectionInHomePage;
    }

    public void setShowLeagueStandingsSectionInHomePage(Boolean showLeagueStandingsSectionInHomePage) {
        this.showLeagueStandingsSectionInHomePage = showLeagueStandingsSectionInHomePage;
    }

    public Boolean getShowHeaderLeagues() {
        return showHeaderLeagues;
    }

    public void setShowHeaderLeagues(Boolean showHeaderLeagues) {
        this.showHeaderLeagues = showHeaderLeagues;
    }

    public Boolean getShowNewsAdvertisements() {
        return showNewsAdvertisements;
    }

    public void setShowNewsAdvertisements(Boolean showNewsAdvertisements) {
        this.showNewsAdvertisements = showNewsAdvertisements;
    }

    public Boolean getEnableGasStationModule() {
        return enableGasStationModule;
    }

    public void setEnableGasStationModule(Boolean enableGasStationModule) {
        this.enableGasStationModule = enableGasStationModule;
    }

    public String getGasAiEngineBaseUrl() {
        return gasAiEngineBaseUrl;
    }

    public void setGasAiEngineBaseUrl(String gasAiEngineBaseUrl) {
        this.gasAiEngineBaseUrl = gasAiEngineBaseUrl;
    }

    public String getGasAiEngineApiKeyRef() {
        return gasAiEngineApiKeyRef;
    }

    public void setGasAiEngineApiKeyRef(String gasAiEngineApiKeyRef) {
        this.gasAiEngineApiKeyRef = gasAiEngineApiKeyRef;
    }

    public String getGasAiEngineWebhookToken() {
        return gasAiEngineWebhookToken;
    }

    public void setGasAiEngineWebhookToken(String gasAiEngineWebhookToken) {
        this.gasAiEngineWebhookToken = gasAiEngineWebhookToken;
    }

    public Integer getGasDailyBriefHourLocal() {
        return gasDailyBriefHourLocal;
    }

    public void setGasDailyBriefHourLocal(Integer gasDailyBriefHourLocal) {
        this.gasDailyBriefHourLocal = gasDailyBriefHourLocal;
    }

    public Boolean getEnableRetailModule() {
        return enableRetailModule;
    }

    public void setEnableRetailModule(Boolean enableRetailModule) {
        this.enableRetailModule = enableRetailModule;
    }

    public Boolean getEnableVcard() {
        return enableVcard;
    }

    public void setEnableVcard(Boolean enableVcard) {
        this.enableVcard = enableVcard;
    }

    public String getRetailAiEngineBaseUrl() {
        return retailAiEngineBaseUrl;
    }

    public void setRetailAiEngineBaseUrl(String retailAiEngineBaseUrl) {
        this.retailAiEngineBaseUrl = retailAiEngineBaseUrl;
    }

    public String getRetailAiEngineApiKeyRef() {
        return retailAiEngineApiKeyRef;
    }

    public void setRetailAiEngineApiKeyRef(String retailAiEngineApiKeyRef) {
        this.retailAiEngineApiKeyRef = retailAiEngineApiKeyRef;
    }

    public String getRetailAiEngineWebhookToken() {
        return retailAiEngineWebhookToken;
    }

    public void setRetailAiEngineWebhookToken(String retailAiEngineWebhookToken) {
        this.retailAiEngineWebhookToken = retailAiEngineWebhookToken;
    }

    public Integer getRetailDailyBriefHourLocal() {
        return retailDailyBriefHourLocal;
    }

    public void setRetailDailyBriefHourLocal(Integer retailDailyBriefHourLocal) {
        this.retailDailyBriefHourLocal = retailDailyBriefHourLocal;
    }

    public List<String> getDefaultHeroImageUrls() {
        return defaultHeroImageUrls;
    }

    public void setDefaultHeroImageUrls(List<String> defaultHeroImageUrls) {
        this.defaultHeroImageUrls = defaultHeroImageUrls;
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

    public TenantOrganizationDTO getTenantOrganization() {
        return tenantOrganization;
    }

    public void setTenantOrganization(TenantOrganizationDTO tenantOrganization) {
        this.tenantOrganization = tenantOrganization;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TenantSettingsDTO)) {
            return false;
        }

        TenantSettingsDTO tenantSettingsDTO = (TenantSettingsDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tenantSettingsDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TenantSettingsDTO{" +
                "id=" + getId() +
                ", tenantId='" + getTenantId() + "'" +
                ", allowUserRegistration='" + getAllowUserRegistration() + "'" +
                ", requireAdminApproval='" + getRequireAdminApproval() + "'" +
                ", enableWhatsappIntegration='" + getEnableWhatsappIntegration() + "'" +
                ", enableEmailMarketing='" + getEnableEmailMarketing() + "'" +
                ", isMembershipSubscriptionEnabled='" + getIsMembershipSubscriptionEnabled() + "'" +
                ", whatsappApiKey='" + getWhatsappApiKey() + "'" +
                ", emailProviderConfig='" + getEmailProviderConfig() + "'" +
                ", maxEventsPerMonth=" + getMaxEventsPerMonth() +
                ", maxAttendeesPerEvent=" + getMaxAttendeesPerEvent() +
                ", enableGuestRegistration='" + getEnableGuestRegistration() + "'" +
                ", maxGuestsPerAttendee=" + getMaxGuestsPerAttendee() +
                ", defaultEventCapacity=" + getDefaultEventCapacity() +
                ", platformFeePercentage=" + getPlatformFeePercentage() +
                ", customCss='" + getCustomCss() + "'" +
                ", customJs='" + getCustomJs() + "'" +
                ", showEventsSectionInHomePage='" + getShowEventsSectionInHomePage() + "'" +
                ", showTeamMembersSectionInHomePage='" + getShowTeamMembersSectionInHomePage() + "'" +
                ", showSponsorsSectionInHomePage='" + getShowSponsorsSectionInHomePage() + "'" +
                ", showAssociateOrBusinessPartnersSectionInHomePage='" + getShowAssociateOrBusinessPartnersSectionInHomePage() + "'" +
                ", twilioAccountSid='" + getTwilioAccountSid() + "'" +
                ", twilioAuthToken='" + getTwilioAuthToken() + "'" +
                ", twilioWhatsappFrom='" + getTwilioWhatsappFrom() + "'" +
                ", whatsappSenderMode='" + getWhatsappSenderMode() + "'" +
            ", membershipStripeAccountMode='" + getMembershipStripeAccountMode() + "'" +
                ", whatsappWebhookUrl='" + getWhatsappWebhookUrl() + "'" +
                ", whatsappWebhookToken='" + getWhatsappWebhookToken() + "'" +
                ", emailFooterHtmlUrl='" + getEmailFooterHtmlUrl() + "'" +
                ", emailHeaderImageUrl='" + getEmailHeaderImageUrl() + "'" +
                ", facilityRentalsHeroImageUrl='" + getFacilityRentalsHeroImageUrl() + "'" +
                ", logoImageUrl='" + getLogoImageUrl() + "'" +
                ", primaryColor='" + getPrimaryColor() + "'" +
                ", secondaryColor='" + getSecondaryColor() + "'" +
                ", addressLine1='" + getAddressLine1() + "'" +
                ", addressLine2='" + getAddressLine2() + "'" +
                ", description='" + getDescription() + "'" +
                ", city='" + getCity() + "'" +
                ", phoneNumber='" + getPhoneNumber() + "'" +
                ", zipCode='" + getZipCode() + "'" +
                ", country='" + getCountry() + "'" +
                ", stateProvince='" + getStateProvince() + "'" +
                ", email='" + getEmail() + "'" +
                ", registrarNotes='" + getRegistrarNotes() + "'" +
                ", facebookUrl='" + getFacebookUrl() + "'" +
                ", instagramUrl='" + getInstagramUrl() + "'" +
                ", twitterUrl='" + getTwitterUrl() + "'" +
                ", linkedinUrl='" + getLinkedinUrl() + "'" +
                ", youtubeUrl='" + getYoutubeUrl() + "'" +
                ", tiktokUrl='" + getTiktokUrl() + "'" +
                ", tenantName='" + getTenantName() + "'" +
                ", whatsappUrl='" + getWhatsappUrl() + "'" +
                ", repositoryUrl='" + getRepositoryUrl() + "'" +
                ", repositoryProjectFolder='" + getRepositoryProjectFolder() + "'" +
                ", homepageCacheVersion=" + getHomepageCacheVersion() +
                ", defaultHeroImageUrlsJson='" + getDefaultHeroImageUrlsJson() + "'" +
                ", defaultHeroDisplayMode='" + getDefaultHeroDisplayMode() + "'" +
                ", defaultHeroIncludeWithEvents='" + getDefaultHeroIncludeWithEvents() + "'" +
                ", defaultHeroMaxDisplayCount=" + getDefaultHeroMaxDisplayCount() +
                ", displayEventHeroImages='" + getDisplayEventHeroImages() + "'" +
                ", enableGoogleAdsense='" + getEnableGoogleAdsense() + "'" +
                ", googleAdsensePublisherId='" + getGoogleAdsensePublisherId() + "'" +
                ", googleAdsensePlacementsJson='" + getGoogleAdsensePlacementsJson() + "'" +
                ", showHeaderHome='" + getShowHeaderHome() + "'" +
                ", showHeaderAbout='" + getShowHeaderAbout() + "'" +
                ", showHeaderEvents='" + getShowHeaderEvents() + "'" +
                ", showHeaderFeatures='" + getShowHeaderFeatures() + "'" +
                ", showHeaderCalendar='" + getShowHeaderCalendar() + "'" +
                ", showHeaderGallery='" + getShowHeaderGallery() + "'" +
                ", showHeaderContact='" + getShowHeaderContact() + "'" +
                ", showHeaderNews='" + getShowHeaderNews() + "'" +
                ", showHeaderDownloads='" + getShowHeaderDownloads() + "'" +
                ", showHeaderLinks='" + getShowHeaderLinks() + "'" +
                ", showHeaderServices='" + getShowHeaderServices() + "'" +
                ", showHeaderAchievements='" + getShowHeaderAchievements() + "'" +
                ", showHeaderAffiliations='" + getShowHeaderAffiliations() + "'" +
                ", showHeaderAssociateOrBusinessPartners='" + getShowHeaderAssociateOrBusinessPartners() + "'" +
                ", showHeaderProjects='" + getShowHeaderProjects() + "'" +
                ", showHeaderFamily='" + getShowHeaderFamily() + "'" +
                ", showHeaderTournament='" + getShowHeaderTournament() + "'" +
                ", showLeagueStandingsSectionInHomePage='" + getShowLeagueStandingsSectionInHomePage() + "'" +
                ", showHeaderLeagues='" + getShowHeaderLeagues() + "'" +
                ", showNewsAdvertisements='" + getShowNewsAdvertisements() + "'" +
                ", defaultHeroImageUrls=" + getDefaultHeroImageUrls() +
                ", createdAt='" + getCreatedAt() + "'" +
                ", updatedAt='" + getUpdatedAt() + "'" +
                ", tenantOrganization=" + getTenantOrganization() +
                "}";
    }
}
