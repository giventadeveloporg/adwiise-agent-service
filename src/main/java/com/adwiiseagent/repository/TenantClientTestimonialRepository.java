package com.adwiiseagent.repository;

import com.adwiiseagent.domain.TenantClientTestimonial;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TenantClientTestimonial entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TenantClientTestimonialRepository
    extends JpaRepository<TenantClientTestimonial, Long>, JpaSpecificationExecutor<TenantClientTestimonial> {
    List<TenantClientTestimonial> findByIsActive(Boolean isActive);

    @Query("SELECT t FROM TenantClientTestimonial t WHERE t.isActive = :isActive ORDER BY t.priorityRanking ASC")
    List<TenantClientTestimonial> findByIsActiveOrderByPriorityRanking(@Param("isActive") Boolean isActive);

    @Query(
        "SELECT t FROM TenantClientTestimonial t WHERE t.isActive = :isActive AND t.isFeatured = :isFeatured ORDER BY t.priorityRanking ASC"
    )
    List<TenantClientTestimonial> findByIsActiveAndIsFeaturedOrderByPriorityRanking(
        @Param("isActive") Boolean isActive,
        @Param("isFeatured") Boolean isFeatured
    );

    @Query("SELECT t FROM TenantClientTestimonial t ORDER BY t.priorityRanking ASC")
    List<TenantClientTestimonial> findAllOrderByPriorityRanking();
}
