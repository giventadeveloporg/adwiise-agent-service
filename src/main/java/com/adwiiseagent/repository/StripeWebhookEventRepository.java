package com.adwiiseagent.repository;

import com.adwiiseagent.domain.StripeWebhookEvent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StripeWebhookEventRepository extends JpaRepository<StripeWebhookEvent, Long> {
    Optional<StripeWebhookEvent> findByStripeEventId(String stripeEventId);
}
