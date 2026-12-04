package com.adwiiseagent.repository;

import com.adwiiseagent.domain.EventManualPaymentMethod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link EventManualPaymentMethod}.
 */
@Repository
public interface EventManualPaymentMethodRepository extends JpaRepository<EventManualPaymentMethod, Long> {
    List<EventManualPaymentMethod> findByTenantIdAndEventIdOrderByDisplayOrderAscIdAsc(String tenantId, Long eventId);
}
