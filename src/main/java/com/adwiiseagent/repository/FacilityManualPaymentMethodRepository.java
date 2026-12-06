package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilityManualPaymentMethod;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityManualPaymentMethodRepository extends JpaRepository<FacilityManualPaymentMethod, Long> {
    List<FacilityManualPaymentMethod> findByTenantIdAndFacilitySpaceIdOrderByDisplayOrderAscIdAsc(String tenantId, Long facilitySpaceId);
}
