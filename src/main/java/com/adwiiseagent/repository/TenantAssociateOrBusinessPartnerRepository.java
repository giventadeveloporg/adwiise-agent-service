package com.adwiiseagent.repository;

import com.adwiiseagent.domain.TenantAssociateOrBusinessPartner;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TenantAssociateOrBusinessPartner entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TenantAssociateOrBusinessPartnerRepository
    extends JpaRepository<TenantAssociateOrBusinessPartner, Long>, JpaSpecificationExecutor<TenantAssociateOrBusinessPartner> {
    List<TenantAssociateOrBusinessPartner> findByIsActive(Boolean isActive);

    // Explicit @Query: Spring Data treats "Or" in method names as a keyword, so
    // findByAssociateOrBusinessPartnerType would be parsed as associate OR businessPartnerType.
    @Query("SELECT ta FROM TenantAssociateOrBusinessPartner ta WHERE ta.associateOrBusinessPartnerType = :associateOrBusinessPartnerType")
    List<TenantAssociateOrBusinessPartner> findByAssociateOrBusinessPartnerType(
        @Param("associateOrBusinessPartnerType") String associateOrBusinessPartnerType
    );

    @Query("SELECT ta FROM TenantAssociateOrBusinessPartner ta WHERE ta.isActive = :isActive ORDER BY ta.priorityRanking ASC")
    List<TenantAssociateOrBusinessPartner> findByIsActiveOrderByPriorityRanking(@Param("isActive") Boolean isActive);

    @Query("SELECT ta FROM TenantAssociateOrBusinessPartner ta ORDER BY ta.priorityRanking ASC")
    List<TenantAssociateOrBusinessPartner> findAllOrderByPriorityRanking();

    @Query(
        "SELECT ta FROM TenantAssociateOrBusinessPartner ta WHERE ta.associateOrBusinessPartnerType = :associateOrBusinessPartnerType ORDER BY ta.priorityRanking ASC"
    )
    List<TenantAssociateOrBusinessPartner> findByAssociateOrBusinessPartnerTypeOrderByPriorityRanking(
        @Param("associateOrBusinessPartnerType") String associateOrBusinessPartnerType
    );
}
