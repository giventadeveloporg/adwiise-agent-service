package com.adwiiseagent.web.rest;

import com.adwiiseagent.service.payment.MembershipBillingService;
import com.adwiiseagent.service.payment.MembershipBillingService.MembershipBillingException;
import com.adwiiseagent.service.payment.MembershipStripeWebhookService;
import com.adwiiseagent.service.payment.MembershipStripeWebhookService.InvalidMembershipWebhookException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Membership billing through the platform Stripe account or the tenant's own account.
 *
 * Called server-to-server by the Next.js apps with the service JWT; the apps decide who the signed-in
 * member is and pass their user profile id.
 */
@RestController
@RequestMapping("/api/membership-billing")
public class MembershipBillingResource {

    private static final Logger log = LoggerFactory.getLogger(MembershipBillingResource.class);

    private final MembershipBillingService membershipBillingService;
    private final MembershipStripeWebhookService membershipStripeWebhookService;

    public MembershipBillingResource(
        MembershipBillingService membershipBillingService,
        MembershipStripeWebhookService membershipStripeWebhookService
    ) {
        this.membershipBillingService = membershipBillingService;
        this.membershipStripeWebhookService = membershipStripeWebhookService;
    }

    public record CheckoutRequest(String tenantId, Long userProfileId, Long membershipPlanId, String successUrl, String cancelUrl) {}

    public record ConfirmRequest(String tenantId, String sessionId) {}

    public record PortalRequest(String tenantId, Long userProfileId, String returnUrl) {}

    public record StripeAccountRequest(String tenantId, String publishableKey, String secretKey, String webhookSecret) {}

    /** {@code POST /api/membership-billing/checkout-session}: start Stripe Checkout; returns sessionId and url. */
    @PostMapping("/checkout-session")
    public ResponseEntity<Map<String, Object>> createCheckoutSession(@RequestBody CheckoutRequest request) {
        if (blank(request.tenantId()) || request.userProfileId() == null || request.membershipPlanId() == null) {
            return error(HttpStatus.BAD_REQUEST, "missingfields", "tenantId, userProfileId and membershipPlanId are required");
        }
        if (blank(request.successUrl()) || blank(request.cancelUrl())) {
            return error(HttpStatus.BAD_REQUEST, "missingfields", "successUrl and cancelUrl are required");
        }
        try {
            return ResponseEntity.ok(
                membershipBillingService.createCheckoutSession(
                    request.tenantId(),
                    request.userProfileId(),
                    request.membershipPlanId(),
                    request.successUrl(),
                    request.cancelUrl()
                )
            );
        } catch (MembershipBillingException e) {
            return billingError(e);
        }
    }

    /** {@code POST /api/membership-billing/confirm-checkout}: record the subscription of a finished checkout. */
    @PostMapping("/confirm-checkout")
    public ResponseEntity<Map<String, Object>> confirmCheckout(@RequestBody ConfirmRequest request) {
        if (blank(request.tenantId()) || blank(request.sessionId())) {
            return error(HttpStatus.BAD_REQUEST, "missingfields", "tenantId and sessionId are required");
        }
        try {
            return ResponseEntity.ok(membershipBillingService.confirmCheckout(request.tenantId(), request.sessionId()));
        } catch (MembershipBillingException e) {
            return billingError(e);
        }
    }

    /** {@code GET /api/membership-billing/status?tenantId=&userProfileId=}: is this person a member. */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(@RequestParam String tenantId, @RequestParam Long userProfileId) {
        return ResponseEntity.ok(membershipBillingService.status(tenantId, userProfileId));
    }

    /** {@code POST /api/membership-billing/billing-portal}: Stripe billing portal URL for the member. */
    @PostMapping("/billing-portal")
    public ResponseEntity<Map<String, Object>> billingPortal(@RequestBody PortalRequest request) {
        if (blank(request.tenantId()) || request.userProfileId() == null || blank(request.returnUrl())) {
            return error(HttpStatus.BAD_REQUEST, "missingfields", "tenantId, userProfileId and returnUrl are required");
        }
        try {
            String url = membershipBillingService.billingPortalUrl(request.tenantId(), request.userProfileId(), request.returnUrl());
            return ResponseEntity.ok(Map.of("url", url));
        } catch (MembershipBillingException e) {
            return billingError(e);
        }
    }

    /** {@code GET /api/membership-billing/stripe-account?tenantId=}: account mode and the tenant's keys (no secrets). */
    @GetMapping("/stripe-account")
    public ResponseEntity<Map<String, Object>> getStripeAccount(@RequestParam String tenantId) {
        return ResponseEntity.ok(membershipBillingService.stripeAccountView(tenantId));
    }

    /** {@code PUT /api/membership-billing/stripe-account}: save the tenant's keys. null keeps, "" removes. */
    @PutMapping("/stripe-account")
    public ResponseEntity<Map<String, Object>> saveStripeAccount(@RequestBody StripeAccountRequest request) {
        if (blank(request.tenantId())) {
            return error(HttpStatus.BAD_REQUEST, "missingfields", "tenantId is required");
        }
        try {
            return ResponseEntity.ok(
                membershipBillingService.saveStripeAccount(
                    request.tenantId(),
                    request.publishableKey(),
                    request.secretKey(),
                    request.webhookSecret()
                )
            );
        } catch (MembershipBillingException e) {
            return billingError(e);
        }
    }

    /** {@code POST /api/membership-billing/stripe-account/test?tenantId=}: check the saved key with Stripe. */
    @PostMapping("/stripe-account/test")
    public ResponseEntity<Map<String, Object>> testStripeAccount(@RequestParam String tenantId) {
        try {
            return ResponseEntity.ok(membershipBillingService.testStripeAccount(tenantId));
        } catch (MembershipBillingException e) {
            return billingError(e);
        }
    }

    /**
     * {@code POST /api/membership-billing/webhook?tenantId=}: Stripe membership webhook forwarded by the
     * Next.js route with the raw body and Stripe-Signature. tenantId is set for a tenant's own account.
     */
    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> webhook(
        @RequestBody String payload,
        @RequestHeader(value = "Stripe-Signature", required = false) String signature,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        if (blank(signature)) {
            return error(HttpStatus.BAD_REQUEST, "missingsignature", "Stripe-Signature header is required");
        }
        try {
            return ResponseEntity.ok(membershipStripeWebhookService.handle(payload, signature, tenantId));
        } catch (InvalidMembershipWebhookException e) {
            return error(HttpStatus.BAD_REQUEST, "badsignature", e.getMessage());
        } catch (RuntimeException e) {
            log.error("Membership webhook failed: {}", e.getMessage(), e);
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "webhookfailed", e.getMessage());
        }
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static ResponseEntity<Map<String, Object>> billingError(MembershipBillingException e) {
        HttpStatus status =
            switch (e.getCode()) {
                case "activesubscriptionexists" -> HttpStatus.CONFLICT;
                case "tenantnotfound", "profilenotfound", "plannotfound", "sessionnotfound", "nobilling" -> HttpStatus.NOT_FOUND;
                case "stripeerror" -> HttpStatus.BAD_GATEWAY;
                default -> HttpStatus.BAD_REQUEST;
            };
        return error(status, e.getCode(), e.getMessage());
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String code, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "error." + code);
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
