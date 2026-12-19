package com.adwiiseagent.repository;

import com.adwiiseagent.domain.TenantVcard;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link TenantVcard} entity.
 */
@Repository
public interface TenantVcardRepository extends JpaRepository<TenantVcard, Long>, JpaSpecificationExecutor<TenantVcard> {
    Optional<TenantVcard> findFirstByTenantIdAndIsPrimaryTrueAndIsActiveTrue(String tenantId);

    Optional<TenantVcard> findFirstByTenantIdAndSlugIgnoreCaseAndIsActiveTrue(String tenantId, String slug);

    Optional<TenantVcard> findFirstByTenantIdAndSlugIgnoreCase(String tenantId, String slug);

    @Modifying(clearAutomatically = false, flushAutomatically = true)
    @Query(
        "update TenantVcard v set v.isPrimary = false where v.tenantId = :tenantId and v.isPrimary = true and (:excludeId is null or v.id <> :excludeId)"
    )
    int clearPrimaryForTenant(@Param("tenantId") String tenantId, @Param("excludeId") Long excludeId);
}
