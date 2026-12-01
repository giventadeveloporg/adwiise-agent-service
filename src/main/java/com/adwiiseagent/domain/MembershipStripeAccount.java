package com.adwiiseagent.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * A tenant's own Stripe account for membership payments, used when
 * tenant_settings.membership_stripe_account_mode = TENANT. Keys are AES-256-GCM encrypted
 * and never returned by the API.
 */
@Entity
@Table(name = "membership_stripe_account")
public class MembershipStripeAccount implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "membershipStripeAccountSeq")
    @SequenceGenerator(name = "membershipStripeAccountSeq", sequenceName = "public.membership_stripe_account_id_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "tenant_id", length = 255, nullable = false, unique = true)
    private String tenantId;

    @Size(max = 500)
    @Column(name = "publishable_key", length = 500)
    private String publishableKey;

    @Column(name = "secret_key_encrypted")
    private String secretKeyEncrypted;

    @Column(name = "webhook_secret_encrypted")
    private String webhookSecretEncrypted;

    @Size(max = 255)
    @Column(name = "stripe_account_id", length = 255)
    private String stripeAccountId;

    @Size(max = 255)
    @Column(name = "stripe_account_name", length = 255)
    private String stripeAccountName;

    @Column(name = "verified_at")
    private ZonedDateTime verifiedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt = ZonedDateTime.now();

    @PreUpdate
    void touch() {
        this.updatedAt = ZonedDateTime.now();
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

    public String getPublishableKey() {
        return publishableKey;
    }

    public void setPublishableKey(String publishableKey) {
        this.publishableKey = publishableKey;
    }

    public String getSecretKeyEncrypted() {
        return secretKeyEncrypted;
    }

    public void setSecretKeyEncrypted(String secretKeyEncrypted) {
        this.secretKeyEncrypted = secretKeyEncrypted;
    }

    public String getWebhookSecretEncrypted() {
        return webhookSecretEncrypted;
    }

    public void setWebhookSecretEncrypted(String webhookSecretEncrypted) {
        this.webhookSecretEncrypted = webhookSecretEncrypted;
    }

    public String getStripeAccountId() {
        return stripeAccountId;
    }

    public void setStripeAccountId(String stripeAccountId) {
        this.stripeAccountId = stripeAccountId;
    }

    public String getStripeAccountName() {
        return stripeAccountName;
    }

    public void setStripeAccountName(String stripeAccountName) {
        this.stripeAccountName = stripeAccountName;
    }

    public ZonedDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(ZonedDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }
}
