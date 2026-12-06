package com.adwiiseagent.domain.enumeration;

/**
 * The PaymentFlowMode enumeration.
 * Event/facility-level configuration for enabling Stripe and/or Manual flows.
 * OFF = payments not configured (facility spaces default).
 */
public enum PaymentFlowMode {
    OFF,
    STRIPE_ONLY,
    MANUAL_ONLY,
    HYBRID,
}
