package com.adwiiseagent.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for {@link com.adwiiseagent.domain.ProfileBookingIntegration}. Read only. The access token and webhook signing key are never returned.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfileBookingIntegrationDTO implements Serializable {

    private Long id;

    @Size(max = 255)
    private String tenantId;

    private Long publicProfileId;

    @Size(max = 32)
    private String provider;

    @Size(max = 32)
    private String status;

    @Size(max = 255)
    private String accountEmail;

    @Size(max = 64)
    private String accountTimeZone;

    @Size(max = 1024)
    private String externalUserUri;

    @Size(max = 1024)
    private String externalOrganizationUri;

    @Size(max = 1024)
    private String webhookSubscriptionUri;

    private ZonedDateTime lastSyncedAt;

    @Size(max = 1000)
    private String lastError;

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
        if (!(o instanceof ProfileBookingIntegrationDTO)) {
            return false;
        }
        ProfileBookingIntegrationDTO other = (ProfileBookingIntegrationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "ProfileBookingIntegrationDTO{id=" + getId() + ", tenantId='" + getTenantId() + "'}";
    }
}
