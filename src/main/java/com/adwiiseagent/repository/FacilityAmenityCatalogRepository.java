package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilityAmenityCatalog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityAmenityCatalogRepository
    extends JpaRepository<FacilityAmenityCatalog, Long>, JpaSpecificationExecutor<FacilityAmenityCatalog> {
    List<FacilityAmenityCatalog> findByTenantIdIsNullAndIsActiveTrueOrderBySortOrderAsc();

    List<FacilityAmenityCatalog> findByTenantIdAndIsActiveTrueOrderBySortOrderAsc(String tenantId);

    Optional<FacilityAmenityCatalog> findByIdAndTenantIdIsNull(Long id);

    Optional<FacilityAmenityCatalog> findFirstByCodeAndTenantIdIsNull(String code);

    Optional<FacilityAmenityCatalog> findFirstByCodeAndTenantId(String code, String tenantId);
}
