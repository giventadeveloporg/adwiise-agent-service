package com.adwiiseagent.service.payment;

import com.adwiiseagent.domain.MembershipStripeAccount;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.domain.enumeration.PaymentProvider;
import com.adwiiseagent.repository.MembershipStripeAccountRepository;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.service.payment.encryption.PaymentCredentialEncryptionService;
import com.stripe.net.RequestOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Picks the Stripe account for membership payments.
 *
 * <ul>
 *   <li>PLATFORM: the platform account ({@code stripe.platform.secret-key}); when that is not set, the
 *   tenant's payment_provider_config STRIPE row, which holds the platform keys today.</li>
 *   <li>TENANT: the tenant's own account in membership_stripe_account.</li>
 * </ul>
 *
 * Every call gets its own {@link RequestOptions}, so tenants never share the global {@code Stripe.apiKey}.
 */
@Component
public class MembershipStripeAccountResolver {

    public static final String MODE_PLATFORM = "PLATFORM";
    public static final String MODE_TENANT = "TENANT";

    private static final Logger log = LoggerFactory.getLogger(MembershipStripeAccountResolver.class);

    private final TenantSettingsRepository tenantSettingsRepository;
    private final MembershipStripeAccountRepository membershipStripeAccountRepository;
    private final PaymentProviderConfigService paymentProviderConfigService;
    private final PaymentCredentialEncryptionService encryptionService;

    @Value("${stripe.platform.secret-key:}")
    private String platformSecretKey;

    @Value("${stripe.platform.publishable-key:}")
    private String platformPublishableKey;

    @Value("${stripe.platform.membership-webhook-secret:}")
    private String platformMembershipWebhookSecret;

    public MembershipStripeAccountResolver(
        TenantSettingsRepository tenantSettingsRepository,
        MembershipStripeAccountRepository membershipStripeAccountRepository,
        PaymentProviderConfigService paymentProviderConfigService,
        PaymentCredentialEncryptionService encryptionService
    ) {
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.membershipStripeAccountRepository = membershipStripeAccountRepository;
        this.paymentProviderConfigService = paymentProviderConfigService;
        this.encryptionService = encryptionService;
    }

    /** PLATFORM or TENANT; anything else (or null) is PLATFORM. */
    public static String normalize(String mode) {
        return mode != null && MODE_TENANT.equals(mode.trim().toUpperCase(Locale.ROOT)) ? MODE_TENANT : MODE_PLATFORM;
    }

    /** The account new membership checkouts use for this tenant. */
    public String currentMode(String tenantId) {
        return tenantSettingsRepository
            .findByTenantId(tenantId)
            .map(TenantSettings::getMembershipStripeAccountMode)
            .map(MembershipStripeAccountResolver::normalize)
            .orElse(MODE_PLATFORM);
    }

    /** Per-request Stripe options for the given account. */
    public RequestOptions requestOptions(String tenantId, String mode) throws PaymentException {
        return RequestOptions.builder().setApiKey(secretKey(tenantId, mode)).build();
    }

    public String secretKey(String tenantId, String mode) throws PaymentException {
        if (MODE_TENANT.equals(normalize(mode))) {
            MembershipStripeAccount account = membershipStripeAccountRepository
                .findByTenantId(tenantId)
                .orElseThrow(() ->
                    new PaymentException("STRIPE_CONFIG_ERROR", "Tenant " + tenantId + " has no Stripe account saved for memberships")
                );
            String key = decrypt(account.getSecretKeyEncrypted());
            if (key == null || key.isBlank()) {
                throw new PaymentException("STRIPE_CONFIG_ERROR", "Tenant " + tenantId + " has no Stripe secret key saved for memberships");
            }
            return key;
        }
        if (platformSecretKey != null && !platformSecretKey.isBlank()) {
            return platformSecretKey;
        }
        Map<String, Object> config = paymentProviderConfigService
            .getProviderConfig(tenantId, PaymentProvider.STRIPE)
            .orElseThrow(() ->
                new PaymentException(
                    "STRIPE_CONFIG_ERROR",
                    "Platform Stripe key not configured (STRIPE_PLATFORM_SECRET_KEY) and tenant " + tenantId + " has no Stripe config"
                )
            );
        String key = (String) config.get("secretKey");
        if (key == null || key.isBlank()) {
            throw new PaymentException("STRIPE_CONFIG_ERROR", "Stripe secret key not configured for tenant: " + tenantId);
        }
        return key;
    }

    /** Publishable key of the account, or null. */
    public String publishableKey(String tenantId, String mode) {
        if (MODE_TENANT.equals(normalize(mode))) {
            return membershipStripeAccountRepository.findByTenantId(tenantId).map(MembershipStripeAccount::getPublishableKey).orElse(null);
        }
        if (platformPublishableKey != null && !platformPublishableKey.isBlank()) {
            return platformPublishableKey;
        }
        return paymentProviderConfigService
            .getProviderConfig(tenantId, PaymentProvider.STRIPE)
            .map(c -> (String) c.get("publishableKey"))
            .orElse(null);
    }

    /** A webhook signing secret together with the account it belongs to. */
    public record WebhookSecret(String mode, String secret) {}

    /**
     * Signing secrets a membership webhook may be signed with, tenant account first. tenantId may be null
     * when Stripe did not tell us which tenant (platform endpoint); then only platform secrets are tried.
     */
    public List<WebhookSecret> webhookSecrets(String tenantId) {
        List<WebhookSecret> secrets = new ArrayList<>();
        if (tenantId != null && !tenantId.isBlank()) {
            membershipStripeAccountRepository
                .findByTenantId(tenantId)
                .map(MembershipStripeAccount::getWebhookSecretEncrypted)
                .map(this::decrypt)
                .filter(s -> !s.isBlank())
                .ifPresent(s -> secrets.add(new WebhookSecret(MODE_TENANT, s)));
        }
        if (platformMembershipWebhookSecret != null && !platformMembershipWebhookSecret.isBlank()) {
            secrets.add(new WebhookSecret(MODE_PLATFORM, platformMembershipWebhookSecret));
        }
        if (tenantId != null && !tenantId.isBlank()) {
            paymentProviderConfigService
                .getProviderConfig(tenantId, PaymentProvider.STRIPE)
                .map(c -> (String) c.get("webhookSecret"))
                .filter(s -> !s.isBlank())
                .ifPresent(s -> secrets.add(new WebhookSecret(MODE_PLATFORM, s)));
        }
        return secrets;
    }

    private String decrypt(String encrypted) {
        if (encrypted == null || encrypted.isBlank()) {
            return null;
        }
        try {
            return encryptionService.decrypt(encrypted);
        } catch (RuntimeException e) {
            log.error("Failed to decrypt membership Stripe credential: {}", e.getMessage());
            return null;
        }
    }
}
