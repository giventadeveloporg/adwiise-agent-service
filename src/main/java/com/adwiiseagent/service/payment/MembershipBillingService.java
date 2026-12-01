package com.adwiiseagent.service.payment;

import com.adwiiseagent.domain.MembershipPlan;
import com.adwiiseagent.domain.MembershipStripeAccount;
import com.adwiiseagent.domain.MembershipSubscription;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.domain.UserProfile;
import com.adwiiseagent.repository.MembershipPlanRepository;
import com.adwiiseagent.repository.MembershipStripeAccountRepository;
import com.adwiiseagent.repository.MembershipSubscriptionRepository;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.repository.UserProfileRepository;
import com.adwiiseagent.service.MembershipPlanService;
import com.adwiiseagent.service.MembershipSubscriptionService;
import com.adwiiseagent.service.payment.encryption.PaymentCredentialEncryptionService;
import com.stripe.model.Account;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Member-facing membership billing: Stripe Checkout, confirming a finished checkout, the Stripe billing
 * portal and "is this person a member". Also the tenant's own Stripe keys for memberships.
 *
 * New checkouts use the tenant's current account (tenant_settings.membership_stripe_account_mode).
 * Existing subscriptions keep using the account they were created in (membership_subscription.stripe_account_mode).
 */
@Service
public class MembershipBillingService {

    private static final Logger log = LoggerFactory.getLogger(MembershipBillingService.class);

    /** Statuses that count as a live membership. PAST_DUE stays a member while Stripe retries the card. */
    public static final List<String> LIVE_STATUSES = List.of("ACTIVE", "TRIAL", "PAST_DUE");

    private final MembershipStripeAccountResolver accountResolver;
    private final StripeSubscriptionService stripeSubscriptionService;
    private final MembershipPlanService membershipPlanService;
    private final MembershipSubscriptionService membershipSubscriptionService;
    private final MembershipPlanRepository membershipPlanRepository;
    private final MembershipSubscriptionRepository membershipSubscriptionRepository;
    private final MembershipStripeAccountRepository membershipStripeAccountRepository;
    private final TenantSettingsRepository tenantSettingsRepository;
    private final UserProfileRepository userProfileRepository;
    private final PaymentCredentialEncryptionService encryptionService;

    @Value("${stripe.platform.secret-key:}")
    private String platformSecretKey;

    @Value("${stripe.platform.membership-webhook-secret:}")
    private String platformMembershipWebhookSecret;

    public MembershipBillingService(
        MembershipStripeAccountResolver accountResolver,
        StripeSubscriptionService stripeSubscriptionService,
        MembershipPlanService membershipPlanService,
        MembershipSubscriptionService membershipSubscriptionService,
        MembershipPlanRepository membershipPlanRepository,
        MembershipSubscriptionRepository membershipSubscriptionRepository,
        MembershipStripeAccountRepository membershipStripeAccountRepository,
        TenantSettingsRepository tenantSettingsRepository,
        UserProfileRepository userProfileRepository,
        PaymentCredentialEncryptionService encryptionService
    ) {
        this.accountResolver = accountResolver;
        this.stripeSubscriptionService = stripeSubscriptionService;
        this.membershipPlanService = membershipPlanService;
        this.membershipSubscriptionService = membershipSubscriptionService;
        this.membershipPlanRepository = membershipPlanRepository;
        this.membershipSubscriptionRepository = membershipSubscriptionRepository;
        this.membershipStripeAccountRepository = membershipStripeAccountRepository;
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.userProfileRepository = userProfileRepository;
        this.encryptionService = encryptionService;
    }

    /** A request the caller can fix (shown to the user); maps to HTTP 400 or 409. */
    public static class MembershipBillingException extends RuntimeException {

        private final String code;

        public MembershipBillingException(String code, String message) {
            super(message);
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    // ==================== CHECKOUT ====================

    /**
     * Start Stripe Checkout for a member. Refuses when membership is off for the tenant, the plan is not
     * the tenant's active plan, or the member already has a live membership.
     *
     * @return sessionId, url, stripeAccountMode
     */
    @Transactional
    public Map<String, Object> createCheckoutSession(
        String tenantId,
        Long userProfileId,
        Long membershipPlanId,
        String successUrl,
        String cancelUrl
    ) {
        TenantSettings settings = tenantSettingsRepository
            .findByTenantId(tenantId)
            .orElseThrow(() -> new MembershipBillingException("tenantnotfound", "Tenant not found: " + tenantId));
        if (!Boolean.TRUE.equals(settings.getIsMembershipSubscriptionEnabled())) {
            throw new MembershipBillingException("membershipdisabled", "Memberships are not turned on for this site.");
        }

        UserProfile profile = userProfileRepository
            .findById(userProfileId)
            .filter(p -> tenantId.equals(p.getTenantId()))
            .orElseThrow(() -> new MembershipBillingException("profilenotfound", "Your profile was not found for this site."));

        MembershipPlan plan = membershipPlanRepository
            .findById(membershipPlanId)
            .filter(p -> tenantId.equals(p.getTenantId()) && Boolean.TRUE.equals(p.getIsActive()))
            .orElseThrow(() -> new MembershipBillingException("plannotfound", "This membership plan is not available."));

        if (
            membershipSubscriptionRepository
                .findFirstByTenantIdAndUserProfile_IdAndSubscriptionStatusInOrderByCreatedAtDesc(tenantId, userProfileId, LIVE_STATUSES)
                .isPresent()
        ) {
            throw new MembershipBillingException(
                "activesubscriptionexists",
                "You already have a membership. Manage it from your membership page."
            );
        }

        String mode = accountResolver.currentMode(tenantId);
        try {
            plan = membershipPlanService.ensureStripePrice(plan, mode);

            String customerId = null;
            if (profile.getEmail() != null && !profile.getEmail().isBlank()) {
                String name = String
                    .join(" ", Objects.toString(profile.getFirstName(), ""), Objects.toString(profile.getLastName(), ""))
                    .trim();
                customerId = stripeSubscriptionService.createOrRetrieveCustomer(tenantId, mode, profile.getEmail(), name, userProfileId);
            }

            Map<String, String> metadata = new HashMap<>();
            metadata.put("userProfileId", String.valueOf(userProfileId));
            metadata.put("membershipPlanId", String.valueOf(plan.getId()));
            metadata.put("metadataSource", "membership_checkout");
            if (profile.getUserId() != null) {
                metadata.put("userId", profile.getUserId());
            }

            int trialDays = plan.getTrialDays() == null ? 0 : plan.getTrialDays();
            Session session = stripeSubscriptionService.createCheckoutSession(
                tenantId,
                mode,
                customerId,
                profile.getEmail(),
                plan.getStripePriceId(),
                successUrl,
                cancelUrl,
                trialDays,
                metadata
            );

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("sessionId", session.getId());
            result.put("url", session.getUrl());
            result.put("stripeAccountMode", mode);
            return result;
        } catch (PaymentException e) {
            log.error("Membership checkout failed for tenant {} ({}): {}", tenantId, mode, e.getMessage());
            throw new MembershipBillingException("stripeerror", e.getMessage());
        }
    }

    /**
     * Record the subscription of a finished Checkout Session (the success page calls this; the webhook does
     * the same, whichever comes first wins and the other finds the row).
     */
    public Map<String, Object> confirmCheckout(String tenantId, String sessionId) {
        String current = accountResolver.currentMode(tenantId);
        String other = MembershipStripeAccountResolver.MODE_TENANT.equals(current)
            ? MembershipStripeAccountResolver.MODE_PLATFORM
            : MembershipStripeAccountResolver.MODE_TENANT;

        Session session = null;
        String mode = null;
        PaymentException lastError = null;
        for (String candidate : List.of(current, other)) {
            try {
                session = stripeSubscriptionService.retrieveCheckoutSession(tenantId, candidate, sessionId);
                mode = candidate;
                break;
            } catch (PaymentException e) {
                lastError = e;
            }
        }
        if (session == null) {
            throw new MembershipBillingException(
                "sessionnotfound",
                lastError != null ? lastError.getMessage() : "Checkout session not found"
            );
        }

        Map<String, String> md = session.getMetadata() == null ? Map.of() : session.getMetadata();
        if (!tenantId.equals(md.get("tenantId"))) {
            throw new MembershipBillingException("tenantmismatch", "This checkout belongs to another site.");
        }
        if (md.get("userProfileId") == null || md.get("membershipPlanId") == null) {
            throw new MembershipBillingException("notmembership", "This checkout is not a membership checkout.");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sessionId", session.getId());
        result.put("checkoutStatus", session.getStatus());
        result.put("paymentStatus", session.getPaymentStatus());
        result.put("stripeAccountMode", mode);

        Subscription stripeSubscription = session.getSubscriptionObject();
        String stripeSubscriptionId = stripeSubscription != null ? stripeSubscription.getId() : session.getSubscription();
        if (!"complete".equals(session.getStatus()) || stripeSubscriptionId == null) {
            result.put("recorded", false);
            return result;
        }

        MembershipSubscription subscription = membershipSubscriptionService.findOrCreateSubscription(
            stripeSubscriptionId,
            session.getCustomer(),
            tenantId,
            Long.parseLong(md.get("userProfileId")),
            Long.parseLong(md.get("membershipPlanId")),
            stripeSubscription,
            mode
        );
        result.put("recorded", true);
        result.put("subscriptionId", subscription.getId());
        result.put("subscriptionStatus", subscription.getSubscriptionStatus());
        return result;
    }

    // ==================== MEMBER STATUS / PORTAL ====================

    /** Whether the person has a live membership on this tenant, with the plan and dates. */
    @Transactional(readOnly = true)
    public Map<String, Object> status(String tenantId, Long userProfileId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenantId", tenantId);
        result.put("userProfileId", userProfileId);
        membershipSubscriptionRepository
            .findFirstByTenantIdAndUserProfile_IdAndSubscriptionStatusInOrderByCreatedAtDesc(tenantId, userProfileId, LIVE_STATUSES)
            .ifPresentOrElse(
                s -> {
                    result.put("member", true);
                    result.put("subscriptionId", s.getId());
                    result.put("status", s.getSubscriptionStatus());
                    result.put("currentPeriodEnd", s.getCurrentPeriodEnd());
                    result.put("cancelAtPeriodEnd", s.getCancelAtPeriodEnd());
                    result.put("stripeAccountMode", s.getStripeAccountMode());
                    result.put("canManageBilling", s.getStripeCustomerId() != null && !s.getStripeCustomerId().isBlank());
                    if (s.getMembershipPlan() != null) {
                        result.put("membershipPlanId", s.getMembershipPlan().getId());
                        result.put("planName", s.getMembershipPlan().getPlanName());
                    }
                },
                () -> result.put("member", false)
            );
        return result;
    }

    /** Stripe billing portal URL for the member's latest subscription, in the account it lives in. */
    @Transactional(readOnly = true)
    public String billingPortalUrl(String tenantId, Long userProfileId, String returnUrl) {
        MembershipSubscription subscription = membershipSubscriptionRepository
            .findFirstByTenantIdAndUserProfile_IdAndStripeCustomerIdIsNotNullOrderByCreatedAtDesc(tenantId, userProfileId)
            .orElseThrow(() -> new MembershipBillingException("nobilling", "No membership billing found for you on this site."));
        try {
            return stripeSubscriptionService.createBillingPortalSession(
                tenantId,
                subscription.getStripeAccountMode(),
                subscription.getStripeCustomerId(),
                returnUrl
            );
        } catch (PaymentException e) {
            throw new MembershipBillingException("stripeerror", e.getMessage());
        }
    }

    // ==================== TENANT'S OWN STRIPE ACCOUNT ====================

    /** What the admin screen shows. Secret and webhook keys are never returned, only whether they are set. */
    @Transactional(readOnly = true)
    public Map<String, Object> stripeAccountView(String tenantId) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("tenantId", tenantId);
        view.put("mode", accountResolver.currentMode(tenantId));
        view.put("platformKeyConfigured", platformSecretKey != null && !platformSecretKey.isBlank());
        view.put(
            "platformMembershipWebhookConfigured",
            platformMembershipWebhookSecret != null && !platformMembershipWebhookSecret.isBlank()
        );
        MembershipStripeAccount account = membershipStripeAccountRepository.findByTenantId(tenantId).orElse(null);
        view.put("publishableKey", account != null ? account.getPublishableKey() : null);
        view.put("secretKeySet", account != null && account.getSecretKeyEncrypted() != null && !account.getSecretKeyEncrypted().isBlank());
        view.put(
            "webhookSecretSet",
            account != null && account.getWebhookSecretEncrypted() != null && !account.getWebhookSecretEncrypted().isBlank()
        );
        view.put("stripeAccountId", account != null ? account.getStripeAccountId() : null);
        view.put("stripeAccountName", account != null ? account.getStripeAccountName() : null);
        view.put("verifiedAt", account != null ? account.getVerifiedAt() : null);
        return view;
    }

    /**
     * Save the tenant's own Stripe keys. For each key: null keeps the saved one, an empty string removes it.
     * A new secret key clears the last connection check.
     */
    @Transactional
    public Map<String, Object> saveStripeAccount(String tenantId, String publishableKey, String secretKey, String webhookSecret) {
        tenantSettingsRepository
            .findByTenantId(tenantId)
            .orElseThrow(() -> new MembershipBillingException("tenantnotfound", "Tenant not found: " + tenantId));
        MembershipStripeAccount account = membershipStripeAccountRepository
            .findByTenantId(tenantId)
            .orElseGet(() -> {
                MembershipStripeAccount a = new MembershipStripeAccount();
                a.setTenantId(tenantId);
                return a;
            });

        if (publishableKey != null) {
            String v = publishableKey.trim();
            if (!v.isEmpty() && !v.startsWith("pk_")) {
                throw new MembershipBillingException("badpublishablekey", "The publishable key should start with pk_.");
            }
            account.setPublishableKey(v.isEmpty() ? null : v);
        }
        if (secretKey != null) {
            String v = secretKey.trim();
            if (!v.isEmpty() && !(v.startsWith("sk_") || v.startsWith("rk_"))) {
                throw new MembershipBillingException("badsecretkey", "The secret key should start with sk_ (or rk_ for a restricted key).");
            }
            account.setSecretKeyEncrypted(v.isEmpty() ? null : encryptionService.encrypt(v));
            account.setStripeAccountId(null);
            account.setStripeAccountName(null);
            account.setVerifiedAt(null);
        }
        if (webhookSecret != null) {
            String v = webhookSecret.trim();
            if (!v.isEmpty() && !v.startsWith("whsec_")) {
                throw new MembershipBillingException("badwebhooksecret", "The webhook signing secret should start with whsec_.");
            }
            account.setWebhookSecretEncrypted(v.isEmpty() ? null : encryptionService.encrypt(v));
        }
        membershipStripeAccountRepository.save(account);
        return stripeAccountView(tenantId);
    }

    /** Check the saved secret key with Stripe and remember which account it belongs to. */
    @Transactional
    public Map<String, Object> testStripeAccount(String tenantId) {
        MembershipStripeAccount account = membershipStripeAccountRepository
            .findByTenantId(tenantId)
            .orElseThrow(() -> new MembershipBillingException("nostripeaccount", "Save the tenant's Stripe keys first."));
        String secret;
        try {
            secret = accountResolver.secretKey(tenantId, MembershipStripeAccountResolver.MODE_TENANT);
        } catch (PaymentException e) {
            throw new MembershipBillingException("nostripeaccount", e.getMessage());
        }
        try {
            Account stripeAccount = stripeSubscriptionService.retrieveAccount(secret);
            account.setStripeAccountId(stripeAccount.getId());
            String name = null;
            if (stripeAccount.getSettings() != null && stripeAccount.getSettings().getDashboard() != null) {
                name = stripeAccount.getSettings().getDashboard().getDisplayName();
            }
            if ((name == null || name.isBlank()) && stripeAccount.getBusinessProfile() != null) {
                name = stripeAccount.getBusinessProfile().getName();
            }
            account.setStripeAccountName(name);
            account.setVerifiedAt(ZonedDateTime.now());
            membershipStripeAccountRepository.save(account);
        } catch (PaymentException e) {
            account.setVerifiedAt(null);
            membershipStripeAccountRepository.save(account);
            throw new MembershipBillingException("stripeerror", e.getMessage());
        }
        return stripeAccountView(tenantId);
    }
}
