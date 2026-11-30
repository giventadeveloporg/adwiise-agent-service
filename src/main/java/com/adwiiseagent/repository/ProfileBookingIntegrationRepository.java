package com.adwiiseagent.repository;

import com.adwiiseagent.domain.ProfileBookingIntegration;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileBookingIntegrationRepository extends JpaRepository<ProfileBookingIntegration, Long> {
    Optional<ProfileBookingIntegration> findByTenantIdAndProvider(String tenantId, String provider);

    List<ProfileBookingIntegration> findByStatusIn(List<String> statuses);
}
