package com.adwiiseagent.service.payment;

import com.adwiiseagent.domain.MembershipPlan;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.Customer;
import com.stripe.model.Price;
import com.stripe.model.Product;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.CustomerSearchParams;
import com.stripe.param.PriceCreateParams;
import com.stripe.param.ProductCreateParams;
import com.stripe.param.SubscriptionCancelParams;
import com.stripe.param.SubscriptionCreateParams;
import com.stripe.param.SubscriptionUpdateParams;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionRetrieveParams;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Stripe calls for membership subscriptions.
 *
 * Every method takes the Stripe account mode (PLATFORM or TENANT, see {@link MembershipStripeAccountResolver})
 * and sends its own API key with the request, so concurrent tenants on different accounts never share
 * the global {@code Stripe.apiKey}.
 */
@Service
public class StripeSubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(StripeSubscriptionService.class);

    private final MembershipStripeAccountResolver accountResolver;

    @Value("${stripe.membership.environment:local}")
    private String membershipEnvironment;

    public StripeSubscriptionService(MembershipStripeAccountResolver accountResolver) {
        this.accountResolver = accountResolver;
    }

    private RequestOptions options(String tenantId, String mode) throws PaymentException {
        return accountResolver.requestOptions(tenantId, mode);
    }

    // ==================== CUSTOMER MANAGEMENT ====================

    /** Find the Stripe customer with this email in the account, or create one. */
    public String createOrRetrieveCustomer(String tenantId, String mode, String email, String name, Long userProfileId)
        throws PaymentException {
        try {
            RequestOptions opts = options(tenantId, mode);

            CustomerSearchParams searchParams = CustomerSearchParams
                .builder()
                .setQuery("email:'" + email.replace("'", "\\'") + "'")
                .setLimit(1L)
                .build();
            var searchResult = Customer.search(searchParams, opts);
            if (!searchResult.getData().isEmpty()) {
                String existingCustomerId = searchResult.getData().get(0).getId();
                log.info("Found existing Stripe customer {} for tenant {}", existingCustomerId, tenantId);
                return existingCustomerId;
            }

            CustomerCreateParams.Builder customerParams = CustomerCreateParams.builder().setEmail(email);
            if (name != null && !name.isEmpty()) {
                customerParams.setName(name);
            }
            Map<String, String> metadata = new HashMap<>();
            metadata.put("tenantId", tenantId);
            if (userProfileId != null) {
                metadata.put("userProfileId", userProfileId.toString());
            }
            customerParams.putAllMetadata(metadata);

            Customer customer = Customer.create(customerParams.build(), opts);
            log.info("Created Stripe customer {} for tenant {}", customer.getId(), tenantId);
            return customer.getId();
        } catch (StripeException e) {
            log.error("Failed to create/retrieve Stripe customer for tenant {}: {}", tenantId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to create Stripe customer: " + e.getMessage(), e);
        }
    }

    public Customer retrieveCustomer(String tenantId, String mode, String customerId) throws PaymentException {
        try {
            return Customer.retrieve(customerId, options(tenantId, mode));
        } catch (StripeException e) {
            log.error("Failed to retrieve Stripe customer {}: {}", customerId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to retrieve Stripe customer: " + e.getMessage(), e);
        }
    }

    // ==================== PRODUCT/PRICE MANAGEMENT ====================

    /**
     * Create a Stripe Product and Price for a membership plan in the given account.
     *
     * @return map with stripeProductId and stripePriceId
     */
    public Map<String, String> createProductAndPrice(String tenantId, String mode, MembershipPlan plan) throws PaymentException {
        try {
            RequestOptions opts = options(tenantId, mode);

            ProductCreateParams.Builder productParams = ProductCreateParams
                .builder()
                .setName(plan.getPlanName())
                .putMetadata("tenantId", tenantId)
                .putMetadata("planCode", plan.getPlanCode());
            if (plan.getDescription() != null && !plan.getDescription().isBlank()) {
                productParams.setDescription(plan.getDescription());
            }
            Product product = Product.create(productParams.build(), opts);
            log.info("Created Stripe product {} for plan {} ({})", product.getId(), plan.getPlanCode(), mode);

            PriceCreateParams.Builder priceParamsBuilder = PriceCreateParams
                .builder()
                .setProduct(product.getId())
                .setUnitAmount(convertToStripeAmount(plan.getPrice(), plan.getCurrency()))
                .setCurrency(plan.getCurrency().toLowerCase())
                .putMetadata("tenantId", tenantId)
                .putMetadata("planId", plan.getId().toString());

            if (!"ONE_TIME".equals(plan.getBillingInterval())) {
                PriceCreateParams.Recurring.Builder recurring = PriceCreateParams.Recurring
                    .builder()
                    .setInterval(mapBillingIntervalToStripe(plan.getBillingInterval()));
                if ("QUARTERLY".equalsIgnoreCase(plan.getBillingInterval())) {
                    recurring.setIntervalCount(3L);
                }
                priceParamsBuilder.setRecurring(recurring.build());
            }

            Price price = Price.create(priceParamsBuilder.build(), opts);
            log.info("Created Stripe price {} for plan {} ({})", price.getId(), plan.getPlanCode(), mode);

            Map<String, String> result = new HashMap<>();
            result.put("stripeProductId", product.getId());
            result.put("stripePriceId", price.getId());
            return result;
        } catch (StripeException e) {
            log.error("Failed to create Stripe product/price for plan {}: {}", plan.getPlanCode(), e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to create Stripe product/price: " + e.getMessage(), e);
        }
    }

    // ==================== SUBSCRIPTION MANAGEMENT ====================

    public Subscription createSubscription(
        String tenantId,
        String mode,
        String customerId,
        String priceId,
        int trialDays,
        Map<String, String> metadata
    ) throws PaymentException {
        try {
            SubscriptionCreateParams.Builder subscriptionParams = SubscriptionCreateParams
                .builder()
                .setCustomer(customerId)
                .addItem(SubscriptionCreateParams.Item.builder().setPrice(priceId).build());
            if (trialDays > 0) {
                subscriptionParams.setTrialPeriodDays((long) trialDays);
            }
            Map<String, String> md = metadata == null ? new HashMap<>() : new HashMap<>(metadata);
            md.put("tenantId", tenantId);
            subscriptionParams.putAllMetadata(md);

            Subscription subscription = Subscription.create(subscriptionParams.build(), options(tenantId, mode));
            log.info("Created Stripe subscription {} for customer {}", subscription.getId(), customerId);
            return subscription;
        } catch (StripeException e) {
            log.error("Failed to create Stripe subscription for customer {}: {}", customerId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to create Stripe subscription: " + e.getMessage(), e);
        }
    }

    /**
     * Create a subscription-mode Checkout Session. The metadata is copied to both the session and the
     * subscription, so every later webhook (subscription.updated, invoice.*) still names the tenant,
     * member, plan and account.
     *
     * @param customerId existing Stripe customer, or null to let Checkout create one for customerEmail
     */
    public Session createCheckoutSession(
        String tenantId,
        String mode,
        String customerId,
        String customerEmail,
        String priceId,
        String successUrl,
        String cancelUrl,
        int trialDays,
        Map<String, String> metadata
    ) throws PaymentException {
        try {
            Map<String, String> md = metadata == null ? new HashMap<>() : new HashMap<>(metadata);
            md.put("tenantId", tenantId);
            md.put("stripeAccountMode", MembershipStripeAccountResolver.normalize(mode));
            md.put("appEnvironment", membershipEnvironment);

            SessionCreateParams.SubscriptionData.Builder subscriptionData = SessionCreateParams.SubscriptionData
                .builder()
                .putAllMetadata(md);
            if (trialDays > 0) {
                subscriptionData.setTrialPeriodDays((long) trialDays);
            }

            SessionCreateParams.Builder sessionParams = SessionCreateParams
                .builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.AUTO)
                .addLineItem(SessionCreateParams.LineItem.builder().setPrice(priceId).setQuantity(1L).build())
                .setSubscriptionData(subscriptionData.build())
                .putAllMetadata(md);
            if (md.get("userProfileId") != null) {
                sessionParams.setClientReferenceId(md.get("userProfileId"));
            }

            if (customerId != null && !customerId.isEmpty()) {
                sessionParams.setCustomer(customerId);
            } else if (customerEmail != null && !customerEmail.isBlank()) {
                sessionParams.setCustomerEmail(customerEmail);
            }

            Session session = Session.create(sessionParams.build(), options(tenantId, mode));
            log.info("Created membership Checkout Session {} for tenant {} ({})", session.getId(), tenantId, md.get("stripeAccountMode"));
            return session;
        } catch (StripeException e) {
            log.error("Failed to create Stripe Checkout Session: {}", e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to create Stripe Checkout Session: " + e.getMessage(), e);
        }
    }

    /** Retrieve a Checkout Session with its subscription expanded. */
    public Session retrieveCheckoutSession(String tenantId, String mode, String sessionId) throws PaymentException {
        try {
            SessionRetrieveParams params = SessionRetrieveParams.builder().addExpand("subscription").build();
            return Session.retrieve(sessionId, params, options(tenantId, mode));
        } catch (StripeException e) {
            log.error("Failed to retrieve Checkout Session {}: {}", sessionId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to retrieve Checkout Session: " + e.getMessage(), e);
        }
    }

    /** Stripe Customer Portal session where the member updates the card or cancels. Returns the portal URL. */
    public String createBillingPortalSession(String tenantId, String mode, String customerId, String returnUrl) throws PaymentException {
        try {
            com.stripe.param.billingportal.SessionCreateParams params = com.stripe.param.billingportal.SessionCreateParams
                .builder()
                .setCustomer(customerId)
                .setReturnUrl(returnUrl)
                .build();
            return com.stripe.model.billingportal.Session.create(params, options(tenantId, mode)).getUrl();
        } catch (StripeException e) {
            log.error("Failed to create billing portal session for customer {}: {}", customerId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to open Stripe billing portal: " + e.getMessage(), e);
        }
    }

    public Subscription retrieveSubscription(String tenantId, String mode, String subscriptionId) throws PaymentException {
        try {
            return Subscription.retrieve(subscriptionId, options(tenantId, mode));
        } catch (StripeException e) {
            log.error("Failed to retrieve Stripe subscription {}: {}", subscriptionId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to retrieve Stripe subscription: " + e.getMessage(), e);
        }
    }

    /**
     * Move a Stripe subscription to a new price (upgrade/downgrade).
     *
     * @param prorationBehavior create_prorations, none, or always_invoice
     */
    public Subscription updateSubscriptionPrice(
        String tenantId,
        String mode,
        String subscriptionId,
        String newPriceId,
        String prorationBehavior
    ) throws PaymentException {
        try {
            RequestOptions opts = options(tenantId, mode);
            Subscription subscription = Subscription.retrieve(subscriptionId, opts);
            String currentItemId = subscription.getItems().getData().get(0).getId();

            SubscriptionUpdateParams.Builder updateParams = SubscriptionUpdateParams
                .builder()
                .addItem(SubscriptionUpdateParams.Item.builder().setId(currentItemId).setPrice(newPriceId).build());
            if (prorationBehavior != null) {
                switch (prorationBehavior.toLowerCase()) {
                    case "none" -> updateParams.setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.NONE);
                    case "always_invoice" -> updateParams.setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.ALWAYS_INVOICE);
                    default -> updateParams.setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.CREATE_PRORATIONS);
                }
            }

            Subscription updated = subscription.update(updateParams.build(), opts);
            log.info("Updated Stripe subscription {} to price {}", subscriptionId, newPriceId);
            return updated;
        } catch (StripeException e) {
            log.error("Failed to update Stripe subscription {}: {}", subscriptionId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to update Stripe subscription: " + e.getMessage(), e);
        }
    }

    /** Cancel now, or at the end of the paid period when cancelAtPeriodEnd is true. */
    public Subscription cancelSubscription(String tenantId, String mode, String subscriptionId, boolean cancelAtPeriodEnd)
        throws PaymentException {
        try {
            RequestOptions opts = options(tenantId, mode);
            Subscription subscription = Subscription.retrieve(subscriptionId, opts);
            if (cancelAtPeriodEnd) {
                Subscription updated = subscription.update(SubscriptionUpdateParams.builder().setCancelAtPeriodEnd(true).build(), opts);
                log.info("Set Stripe subscription {} to cancel at period end", subscriptionId);
                return updated;
            }
            Subscription cancelled = subscription.cancel(SubscriptionCancelParams.builder().build(), opts);
            log.info("Cancelled Stripe subscription {} immediately", subscriptionId);
            return cancelled;
        } catch (StripeException e) {
            log.error("Failed to cancel Stripe subscription {}: {}", subscriptionId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to cancel Stripe subscription: " + e.getMessage(), e);
        }
    }

    /** Undo a cancel-at-period-end. */
    public Subscription resumeSubscription(String tenantId, String mode, String subscriptionId) throws PaymentException {
        try {
            RequestOptions opts = options(tenantId, mode);
            Subscription subscription = Subscription.retrieve(subscriptionId, opts);
            Subscription updated = subscription.update(SubscriptionUpdateParams.builder().setCancelAtPeriodEnd(false).build(), opts);
            log.info("Resumed Stripe subscription {}", subscriptionId);
            return updated;
        } catch (StripeException e) {
            log.error("Failed to resume Stripe subscription {}: {}", subscriptionId, e.getMessage(), e);
            throw new PaymentException("STRIPE_ERROR", "Failed to resume Stripe subscription: " + e.getMessage(), e);
        }
    }

    // ==================== ACCOUNT CHECK ====================

    /** Read the account a secret key belongs to (connection check for a tenant's own keys). */
    public Account retrieveAccount(String secretKey) throws PaymentException {
        try {
            return Account.retrieve(RequestOptions.builder().setApiKey(secretKey).build());
        } catch (StripeException e) {
            throw new PaymentException("STRIPE_ERROR", "Stripe rejected the key: " + e.getMessage(), e);
        }
    }

    public String getPublishableKey(String tenantId, String mode) throws PaymentException {
        String publishableKey = accountResolver.publishableKey(tenantId, mode);
        if (publishableKey == null || publishableKey.isEmpty()) {
            throw new PaymentException("STRIPE_CONFIG_ERROR", "Stripe publishable key not configured for tenant: " + tenantId);
        }
        return publishableKey;
    }

    // ==================== HELPER METHODS ====================

    private Long convertToStripeAmount(BigDecimal amount, String currency) {
        return amount.multiply(BigDecimal.valueOf(100)).longValue();
    }

    private PriceCreateParams.Recurring.Interval mapBillingIntervalToStripe(String billingInterval) {
        return switch (billingInterval.toUpperCase()) {
            case "YEARLY" -> PriceCreateParams.Recurring.Interval.YEAR;
            default -> PriceCreateParams.Recurring.Interval.MONTH;
        };
    }
}
