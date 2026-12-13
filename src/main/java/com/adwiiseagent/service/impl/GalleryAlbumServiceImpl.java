package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.GalleryAlbum;
import com.adwiiseagent.domain.GalleryCategory;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.GalleryAlbumRepository;
import com.adwiiseagent.service.GalleryAlbumService;
import com.adwiiseagent.service.dto.GalleryAlbumDTO;
import com.adwiiseagent.service.mapper.GalleryAlbumMapper;
import com.adwiiseagent.service.validation.EventSlugs;
import com.adwiiseagent.service.validation.GalleryAlbumCategoryValidator;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.adwiiseagent.domain.GalleryAlbum}.
 */
@Service
@Transactional
public class GalleryAlbumServiceImpl implements GalleryAlbumService {

    private final Logger log = LoggerFactory.getLogger(GalleryAlbumServiceImpl.class);

    private final GalleryAlbumRepository galleryAlbumRepository;

    private final GalleryAlbumMapper galleryAlbumMapper;

    private final GalleryAlbumCategoryValidator galleryAlbumCategoryValidator;

    public GalleryAlbumServiceImpl(
        GalleryAlbumRepository galleryAlbumRepository,
        GalleryAlbumMapper galleryAlbumMapper,
        GalleryAlbumCategoryValidator galleryAlbumCategoryValidator
    ) {
        this.galleryAlbumRepository = galleryAlbumRepository;
        this.galleryAlbumMapper = galleryAlbumMapper;
        this.galleryAlbumCategoryValidator = galleryAlbumCategoryValidator;
    }

    @Override
    public GalleryAlbumDTO save(GalleryAlbumDTO galleryAlbumDTO) {
        log.debug("Request to save GalleryAlbum : {}", galleryAlbumDTO);
        galleryAlbumCategoryValidator.validateAlbumYear(galleryAlbumDTO.getAlbumYear());
        galleryAlbumCategoryValidator.validateAndNormalizeEventFields(galleryAlbumDTO);

        GalleryAlbum galleryAlbum = galleryAlbumMapper.toEntity(galleryAlbumDTO);
        applyGalleryCategory(galleryAlbum, galleryAlbumDTO, true);
        applyEventFields(galleryAlbum, galleryAlbumDTO);
        if (galleryAlbum.getIsFeatured() == null) {
            galleryAlbum.setIsFeatured(false);
        }

        // Set timestamps
        ZonedDateTime now = ZonedDateTime.now();
        if (galleryAlbum.getCreatedAt() == null) {
            galleryAlbum.setCreatedAt(now);
        }
        galleryAlbum.setUpdatedAt(now);

        // Set defaults
        if (galleryAlbum.getIsPublic() == null) {
            galleryAlbum.setIsPublic(true);
        }
        if (galleryAlbum.getDisplayOrder() == null) {
            galleryAlbum.setDisplayOrder(0);
        }

        assignSlug(galleryAlbum);
        galleryAlbum = galleryAlbumRepository.save(galleryAlbum);
        return galleryAlbumMapper.toDto(galleryAlbum);
    }

    @Override
    public GalleryAlbumDTO update(GalleryAlbumDTO galleryAlbumDTO) {
        log.debug("Request to update GalleryAlbum : {}", galleryAlbumDTO);
        galleryAlbumCategoryValidator.validateAlbumYear(galleryAlbumDTO.getAlbumYear());
        galleryAlbumCategoryValidator.validateAndNormalizeEventFields(galleryAlbumDTO);

        GalleryAlbum galleryAlbum = galleryAlbumMapper.toEntity(galleryAlbumDTO);
        applyGalleryCategory(galleryAlbum, galleryAlbumDTO, true);
        applyEventFields(galleryAlbum, galleryAlbumDTO);
        if (galleryAlbum.getIsFeatured() == null) {
            // Callers that do not know about featured albums keep the stored value.
            galleryAlbum.setIsFeatured(
                galleryAlbumRepository.findById(galleryAlbumDTO.getId()).map(GalleryAlbum::getIsFeatured).orElse(false)
            );
        }

        galleryAlbum.setUpdatedAt(ZonedDateTime.now());

        assignSlug(galleryAlbum);
        galleryAlbum = galleryAlbumRepository.save(galleryAlbum);
        return galleryAlbumMapper.toDto(galleryAlbum);
    }

    @Override
    public Optional<GalleryAlbumDTO> partialUpdate(GalleryAlbumDTO galleryAlbumDTO) {
        log.debug("Request to partially update GalleryAlbum : {}", galleryAlbumDTO);

        if (galleryAlbumDTO.getAlbumYear() != null) {
            galleryAlbumCategoryValidator.validateAlbumYear(galleryAlbumDTO.getAlbumYear());
        }

        return galleryAlbumRepository
            .findById(galleryAlbumDTO.getId())
            .map(existingGalleryAlbum -> {
                galleryAlbumMapper.partialUpdate(existingGalleryAlbum, galleryAlbumDTO);

                if (galleryAlbumDTO.isGalleryCategoryIdSet()) {
                    applyGalleryCategory(existingGalleryAlbum, galleryAlbumDTO, true);
                }

                applyPartialEventFields(existingGalleryAlbum, galleryAlbumDTO);
                galleryAlbumCategoryValidator.validateEventDateFields(
                    existingGalleryAlbum.getAlbumYear(),
                    existingGalleryAlbum.getEventDateStart(),
                    existingGalleryAlbum.getEventDateEnd(),
                    existingGalleryAlbum.getEventLocation()
                );

                existingGalleryAlbum.setUpdatedAt(ZonedDateTime.now());
                assignSlug(existingGalleryAlbum);

                return existingGalleryAlbum;
            })
            .map(galleryAlbumRepository::save)
            .map(galleryAlbumMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GalleryAlbumDTO> findAll(Pageable pageable) {
        log.debug("Request to get all GalleryAlbums");
        return galleryAlbumRepository.findAll(pageable).map(galleryAlbumMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GalleryAlbumDTO> findOne(Long id) {
        log.debug("Request to get GalleryAlbum : {}", id);
        return galleryAlbumRepository.findById(id).map(galleryAlbumMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete GalleryAlbum : {}", id);
        galleryAlbumRepository.deleteById(id);
    }

    @Override
    public void updateCoverImageUrl(Long albumId, String coverImageUrl) {
        log.debug("Request to update cover image URL for GalleryAlbum : {}", albumId);
        GalleryAlbum album = galleryAlbumRepository
            .findById(albumId)
            .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Gallery album not found: " + albumId));
        album.setCoverImageUrl(coverImageUrl);
        album.setUpdatedAt(ZonedDateTime.now());
        galleryAlbumRepository.save(album);
    }

    private void applyGalleryCategory(GalleryAlbum galleryAlbum, GalleryAlbumDTO galleryAlbumDTO, boolean requireActiveCategory) {
        if (galleryAlbumDTO.getGalleryCategoryId() == null) {
            galleryAlbum.setGalleryCategory(null);
            return;
        }

        GalleryCategory category = galleryAlbumCategoryValidator.resolveCategory(
            galleryAlbum.getTenantId(),
            galleryAlbumDTO.getGalleryCategoryId(),
            requireActiveCategory
        );
        galleryAlbum.setGalleryCategory(category);
    }

    private void applyEventFields(GalleryAlbum galleryAlbum, GalleryAlbumDTO galleryAlbumDTO) {
        galleryAlbum.setEventDateStart(galleryAlbumDTO.getEventDateStart());
        galleryAlbum.setEventDateEnd(galleryAlbumDTO.getEventDateEnd());
        galleryAlbum.setEventLocation(galleryAlbumDTO.getEventLocation());
    }

    private void applyPartialEventFields(GalleryAlbum galleryAlbum, GalleryAlbumDTO galleryAlbumDTO) {
        if (galleryAlbumDTO.isEventDateStartSet()) {
            galleryAlbum.setEventDateStart(galleryAlbumDTO.getEventDateStart());
        }
        if (galleryAlbumDTO.isEventDateEndSet()) {
            galleryAlbum.setEventDateEnd(galleryAlbumDTO.getEventDateEnd());
        }
        if (galleryAlbumDTO.isEventLocationSet()) {
            galleryAlbum.setEventLocation(galleryAlbumCategoryValidator.normalizeEventLocation(galleryAlbumDTO.getEventLocation()));
        }
    }

    /**
     * Readable share-link slug (/gallery?album={slug}). Blank -> generated from the title and made
     * unique within the tenant (-2, -3, ...). An admin-entered slug is normalized; if another album
     * of the same tenant already uses it, the request is rejected.
     */
    private void assignSlug(GalleryAlbum galleryAlbum) {
        String tenantId = galleryAlbum.getTenantId();
        Long id = galleryAlbum.getId();
        String requested = EventSlugs.normalize(galleryAlbum.getSlug());
        if (requested != null) {
            if (galleryAlbumRepository.existsSlugInTenant(tenantId, requested, id)) {
                throw new BadRequestAlertException(
                    "Share link '" + requested + "' is already used by another album",
                    "galleryAlbum",
                    "slugexists"
                );
            }
            galleryAlbum.setSlug(requested);
            return;
        }
        String base = EventSlugs.normalize(galleryAlbum.getTitle());
        if (base == null) {
            base = "album";
        }
        String candidate = base;
        int n = 2;
        while (galleryAlbumRepository.existsSlugInTenant(tenantId, candidate, id)) {
            candidate = EventSlugs.withSuffix(base, n++);
        }
        galleryAlbum.setSlug(candidate);
    }
}
