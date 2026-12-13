package com.adwiiseagent.repository;

import com.adwiiseagent.domain.EventPoll;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the EventPoll entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EventPollRepository extends JpaRepository<EventPoll, Long>, JpaSpecificationExecutor<EventPoll> {
    /**
     * True when another poll of the tenant already uses this share-link slug.
     * Flush mode COMMIT: the entity being saved may already carry the new slug, and an auto-flush here would hit the unique index.
     */
    @QueryHints(@jakarta.persistence.QueryHint(name = "org.hibernate.flushMode", value = "COMMIT"))
    @Query(
        "SELECT COUNT(e) > 0 FROM EventPoll e WHERE e.slug = :slug AND " +
        "((:tenantId IS NULL AND e.tenantId IS NULL) OR e.tenantId = :tenantId) AND " +
        "(:excludeId IS NULL OR e.id <> :excludeId)"
    )
    boolean existsSlugInTenant(@Param("tenantId") String tenantId, @Param("slug") String slug, @Param("excludeId") Long excludeId);
}
