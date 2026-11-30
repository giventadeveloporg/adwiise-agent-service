package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * The site owner's own Calendly account, connected once so bookings are copied into profile_appointment.
 */
@Entity
@Table(name = "profile_booking_integration")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileBookingIntegration implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "profileBookingIntegrationSeq")
    @SequenceGenerator(
        name = "profileBookingIntegrationSeq",
        sequenceName = "public.profile_booking_integration_id_seq",
        allocationSize = 1
    )
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "public_profile_id", nullable = false)
    private Long publicProfileId;

    @NotNull
    @Size(max = 32)
    @Column(name = "provider", length = 32, nullable = false)
    private String provider = "CALENDLY";

    @NotNull
    @Size(max = 32)
    @Column(name = "status", length = 32, nullable = false)
    private String status = "CONNECTED";

    @Size(max = 255)
    @Column(name = "account_email", length = 255)
    private String accountEmail;

    @Size(max = 64)
    @Column(name = "account_time_zone", length = 64)
    private String accountTimeZone;

    @Size(max = 1024)
    @Column(name = "external_user_uri", length = 1024)
    private String externalUserUri;

    @Size(max = 1024)
    @Column(name = "external_organization_uri", length = 1024)
    private String externalOrganizationUri;

    @Size(max = 1024)
    @Column(name = "webhook_subscription_uri", length = 1024)
    private String webhookSubscriptionUri;

    @Column(name = "webhook_signing_key_encrypted", columnDefinition = "text")
    private String webhookSigningKeyEncrypted;

    @Column(name = "access_token_encrypted", columnDefinition = "text")
    private String accessTokenEncrypted;

    @Column(name = "last_synced_at")
    private ZonedDateTime lastSyncedAt;

    @Size(max = 1000)
    @Column(name = "last_error", length = 1000)
    private String lastError;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @NotNull
    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @PrePersist
    void onCreate() {
        ZonedDateTime now = ZonedDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (provider == null) {
            provider = "CALENDLY";
        }
        if (status == null) {
            status = "CONNECTED";
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = ZonedDateTime.now();
        if (provider == null) {
            provider = "CALENDLY";
        }
        if (status == null) {
            status = "CONNECTED";
        }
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

    public Long getPublicProfileId() {
        return publicProfileId;
    }

    public void setPublicProfileId(Long publicProfileId) {
        this.publicProfileId = publicProfileId;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAccountEmail() {
        return accountEmail;
    }

    public void setAccountEmail(String accountEmail) {
        this.accountEmail = accountEmail;
    }

    public String getAccountTimeZone() {
        return accountTimeZone;
    }

    public void setAccountTimeZone(String accountTimeZone) {
        this.accountTimeZone = accountTimeZone;
    }

    public String getExternalUserUri() {
        return externalUserUri;
    }

    public void setExternalUserUri(String externalUserUri) {
        this.externalUserUri = externalUserUri;
    }

    public String getExternalOrganizationUri() {
        return externalOrganizationUri;
    }

    public void setExternalOrganizationUri(String externalOrganizationUri) {
        this.externalOrganizationUri = externalOrganizationUri;
    }

    public String getWebhookSubscriptionUri() {
        return webhookSubscriptionUri;
    }

    public void setWebhookSubscriptionUri(String webhookSubscriptionUri) {
        this.webhookSubscriptionUri = webhookSubscriptionUri;
    }

    public String getWebhookSigningKeyEncrypted() {
        return webhookSigningKeyEncrypted;
    }

    public void setWebhookSigningKeyEncrypted(String webhookSigningKeyEncrypted) {
        this.webhookSigningKeyEncrypted = webhookSigningKeyEncrypted;
    }

    public String getAccessTokenEncrypted() {
        return accessTokenEncrypted;
    }

    public void setAccessTokenEncrypted(String accessTokenEncrypted) {
        this.accessTokenEncrypted = accessTokenEncrypted;
    }

    public ZonedDateTime getLastSyncedAt() {
        return lastSyncedAt;
    }

    public void setLastSyncedAt(ZonedDateTime lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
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
        if (!(o instanceof ProfileBookingIntegration)) {
            return false;
        }
        return getId() != null && getId().equals(((ProfileBookingIntegration) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ProfileBookingIntegration{id=" + getId() + ", tenantId='" + getTenantId() + "'}";
    }
}
