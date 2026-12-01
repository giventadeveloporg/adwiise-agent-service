package com.adwiiseagent.service.payment;

import com.adwiiseagent.domain.StripeWebhookEvent;
import com.adwiiseagent.repository.StripeWebhookEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * Membership webhooks from the platform Stripe account or a tenant's own account.
 *
 * The Next.js route /api/webhooks/stripe/membership forwards the raw body and Stripe-Signature here.
 * The signature is checked against the tenant's own webhook secret (when the URL names the tenant), the
 * platform membership webhook secret, and the tenant's payment_provider_config Stripe webhook secret; the
 * secret that matches says which account sent it. Each event id is processed once (stripe_webhook_event).
 */
@Service
public class MembershipStripeWebhookService {

    private static final Logger log = LoggerFactory.getLogger(MembershipStripeWebhookService.class);

    private static final Set<String> HANDLED_TYPES = Set.of(
        "checkout.session.completed",
        "customer.subscription.created",
        "customer.subscription.updated",
        "customer.subscription.deleted",
        "invoice.payment_succeeded",
        "invoice.payment_failed"
    );

    private final MembershipStripeAccountResolver accountResolver;
    private final StripeSubscriptionWebhookHandler subscriptionWebhookHandler;
    private final StripeWebhookEventRepository stripeWebhookEventRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${stripe.membership.environment:local}")
    private String membershipEnvironment;

    public MembershipStripeWebhookService(
        MembershipStripeAccountResolver accountResolver,
        StripeSubscriptionWebhookHandler subscriptionWebhookHandler,
        StripeWebhookEventRepository stripeWebhookEventRepository
    ) {
        this.accountResolver = accountResolver;
        this.subscriptionWebhookHandler = subscriptionWebhookHandler;
        this.stripeWebhookEventRepository = stripeWebhookEventRepository;
    }

    /** Signature did not match any secret we know; Stripe should see 400. */
    public static class InvalidMembershipWebhookException extends RuntimeException {

        public InvalidMembershipWebhookException(String message) {
            super(message);
        }
    }

    public Map<String, Object> handle(String payload, String signature, String tenantIdHint) {
        String tenantId = tenantIdHint != null && !tenantIdHint.isBlank() ? tenantIdHint.trim() : unverifiedTenantId(payload);

        Event event = null;
        String mode = null;
        List<MembershipStripeAccountResolver.WebhookSecret> secrets = accountResolver.webhookSecrets(tenantId);
        for (MembershipStripeAccountResolver.WebhookSecret candidate : secrets) {
            try {
                event = Webhook.constructEvent(payload, signature, candidate.secret());
                mode = candidate.mode();
                break;
            } catch (SignatureVerificationException e) {
                // try the next secret
            }
        }
        if (event == null) {
            log.warn("Membership webhook signature did not match any of {} secrets (tenant hint {})", secrets.size(), tenantId);
            throw new InvalidMembershipWebhookException("Webhook signature does not match a known membership signing secret");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("eventId", event.getId());
        result.put("eventType", event.getType());
        result.put("stripeAccountMode", mode);

        Optional<StripeWebhookEvent> seen = stripeWebhookEventRepository.findByStripeEventId(event.getId());
        if (seen.map(e -> !StripeWebhookEvent.STATUS_FAILED.equals(e.getProcessingStatus())).orElse(false)) {
            result.put("duplicate", true);
            result.put("processed", false);
            return result;
        }

        StripeWebhookEvent record = seen.orElseGet(StripeWebhookEvent::new);
        record.setStripeEventId(event.getId());
        record.setEventType(event.getType());
        record.setTenantId(tenantId);
        record.setStripeAccountMode(mode);
        record.setStripeObjectId(objectId(payload));
        record.setProcessingStatus(StripeWebhookEvent.STATUS_RECEIVED);
        try {
            record = stripeWebhookEventRepository.saveAndFlush(record);
        } catch (DataIntegrityViolationException e) {
            // Another delivery of the same event got here first.
            result.put("duplicate", true);
            result.put("processed", false);
            return result;
        }

        if (!HANDLED_TYPES.contains(event.getType()) || !isMembershipObject(payload, event.getType()) || isOtherEnvironment(payload)) {
            finish(record, StripeWebhookEvent.STATUS_SKIPPED, null);
            result.put("processed", false);
            return result;
        }

        try {
            boolean handled = subscriptionWebhookHandler.handleSubscriptionEvent(event, result);
            Object error = result.get("error");
            if (error != null) {
                finish(record, StripeWebhookEvent.STATUS_FAILED, String.valueOf(error));
            } else {
                finish(record, handled ? StripeWebhookEvent.STATUS_PROCESSED : StripeWebhookEvent.STATUS_SKIPPED, null);
            }
            result.put("processed", handled && error == null);
        } catch (RuntimeException e) {
            log.error("Membership webhook {} ({}) failed: {}", event.getId(), event.getType(), e.getMessage(), e);
            finish(record, StripeWebhookEvent.STATUS_FAILED, e.getMessage());
            throw e;
        }
        return result;
    }

    private void finish(StripeWebhookEvent record, String status, String error) {
        record.setProcessingStatus(status);
        record.setErrorMessage(error);
        record.setProcessedAt(ZonedDateTime.now());
        stripeWebhookEventRepository.save(record);
    }

    /**
     * Checkout sessions and subscriptions carry our membership metadata; other subscriptions in the same
     * account (platform fees, school fees) are skipped. Invoices are matched by subscription id downstream.
     */
    private boolean isMembershipObject(String payload, String type) {
        if (type.startsWith("invoice.")) {
            return true;
        }
        JsonNode metadata = object(payload).path("metadata");
        return metadata.hasNonNull("membershipPlanId");
    }

    /**
     * Dev and prod share the live platform Stripe account and each has its own webhook endpoint, so both
     * receive every event. A checkout tagged for the other environment's backend is skipped here.
     */
    private boolean isOtherEnvironment(String payload) {
        JsonNode node = object(payload);
        String tag = node.path("metadata").path("appEnvironment").asText(null);
        if (tag == null || tag.isBlank()) {
            tag = node.path("subscription_details").path("metadata").path("appEnvironment").asText(null);
        }
        return tag != null && !tag.isBlank() && !tag.equals(membershipEnvironment);
    }

    private String unverifiedTenantId(String payload) {
        JsonNode node = object(payload);
        String fromMetadata = node.path("metadata").path("tenantId").asText(null);
        if (fromMetadata != null && !fromMetadata.isBlank()) {
            return fromMetadata;
        }
        String fromSubscription = node.path("subscription_details").path("metadata").path("tenantId").asText(null);
        return fromSubscription != null && !fromSubscription.isBlank() ? fromSubscription : null;
    }

    private String objectId(String payload) {
        return object(payload).path("id").asText(null);
    }

    private JsonNode object(String payload) {
        try {
            return objectMapper.readTree(payload).path("data").path("object");
        } catch (Exception e) {
            return objectMapper.missingNode();
        }
    }
}
