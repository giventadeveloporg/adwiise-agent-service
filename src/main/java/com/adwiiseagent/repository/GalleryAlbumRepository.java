package com.adwiiseagent.repository;

import com.adwiiseagent.domain.GalleryAlbum;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the GalleryAlbum entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GalleryAlbumRepository extends JpaRepository<GalleryAlbum, Long>, JpaSpecificationExecutor<GalleryAlbum> {
    /**
     * Find all public albums for a specific tenant
     */
    @Query("SELECT ga FROM GalleryAlbum ga WHERE ga.tenantId = :tenantId AND ga.isPublic = true")
    Page<GalleryAlbum> findPublicAlbumsByTenant(@Param("tenantId") String tenantId, Pageable pageable);

    /**
     * Count public media items for a specific album
     */
    @Query("SELECT COUNT(em) FROM EventMedia em WHERE em.album.id = :albumId AND em.isPublic = true")
    Long countPublicMediaByAlbum(@Param("albumId") Long albumId);

    /**
     * True when another album of the tenant already uses this share-link slug.
     * Flush mode COMMIT: the entity being saved may already carry the new slug, and an auto-flush here would hit the unique index.
     */
    @QueryHints(@jakarta.persistence.QueryHint(name = "org.hibernate.flushMode", value = "COMMIT"))
    @Query(
        "SELECT COUNT(e) > 0 FROM GalleryAlbum e WHERE e.slug = :slug AND " +
        "((:tenantId IS NULL AND e.tenantId IS NULL) OR e.tenantId = :tenantId) AND " +
        "(:excludeId IS NULL OR e.id <> :excludeId)"
    )
    boolean existsSlugInTenant(@Param("tenantId") String tenantId, @Param("slug") String slug, @Param("excludeId") Long excludeId);
}
