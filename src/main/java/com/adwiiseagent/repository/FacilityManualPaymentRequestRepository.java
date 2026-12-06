package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilityManualPaymentRequest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityManualPaymentRequestRepository
    extends JpaRepository<FacilityManualPaymentRequest, Long>, JpaSpecificationExecutor<FacilityManualPaymentRequest> {
    List<FacilityManualPaymentRequest> findByTenantIdAndFacilityBookingId(String tenantId, Long facilityBookingId);
}
