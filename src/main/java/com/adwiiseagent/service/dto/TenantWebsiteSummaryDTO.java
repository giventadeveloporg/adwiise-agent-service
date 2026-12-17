package com.adwiiseagent.service.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * Lightweight per-tenant website/domain summary derived from {@link com.adwiiseagent.domain.SatelliteDomain}.
 */
public class TenantWebsiteSummaryDTO implements Serializable {

    private String tenantId;
    private String hostname;
    private String domain;
    private String displayName;
    private Boolean enabled;

    public TenantWebsiteSummaryDTO() {}

    public TenantWebsiteSummaryDTO(String tenantId, String hostname, String domain, String displayName, Boolean enabled) {
        this.tenantId = tenantId;
        this.hostname = hostname;
        this.domain = domain;
        this.displayName = displayName;
        this.enabled = enabled;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TenantWebsiteSummaryDTO that)) return false;
        return (
            Objects.equals(tenantId, that.tenantId) &&
            Objects.equals(hostname, that.hostname) &&
            Objects.equals(domain, that.domain) &&
            Objects.equals(displayName, that.displayName) &&
            Objects.equals(enabled, that.enabled)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenantId, hostname, domain, displayName, enabled);
    }

    @Override
    public String toString() {
        return (
            "TenantWebsiteSummaryDTO{" +
            "tenantId='" +
            tenantId +
            "'" +
            ", hostname='" +
            hostname +
            "'" +
            ", domain='" +
            domain +
            "'" +
            ", displayName='" +
            displayName +
            "'" +
            ", enabled=" +
            enabled +
            "}"
        );
    }
}
