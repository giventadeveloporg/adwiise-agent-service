package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.FacilityAmenityCatalog;
import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.domain.FacilitySpaceAmenity;
import com.adwiiseagent.domain.GalleryAlbum;
import com.adwiiseagent.repository.FacilityAmenityCatalogRepository;
import com.adwiiseagent.repository.FacilitySpaceAmenityRepository;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.repository.GalleryAlbumRepository;
import com.adwiiseagent.service.FacilitySpaceService;
import com.adwiiseagent.service.S3Service;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import com.adwiiseagent.service.mapper.FacilitySpaceMapper;
import com.adwiiseagent.service.storage.MediaUploadLimits;
import jakarta.persistence.EntityNotFoundException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class FacilitySpaceServiceImpl implements FacilitySpaceService {

    private static final Logger LOG = LoggerFactory.getLogger(FacilitySpaceServiceImpl.class);
    private final FacilitySpaceRepository repository;
    private final FacilitySpaceMapper mapper;
    private final S3Service s3Service;
    private final GalleryAlbumRepository galleryAlbumRepository;
    private final FacilityAmenityCatalogRepository amenityCatalogRepository;
    private final FacilitySpaceAmenityRepository spaceAmenityRepository;

    public FacilitySpaceServiceImpl(
        FacilitySpaceRepository repository,
        FacilitySpaceMapper mapper,
        S3Service s3Service,
        GalleryAlbumRepository galleryAlbumRepository,
        FacilityAmenityCatalogRepository amenityCatalogRepository,
        FacilitySpaceAmenityRepository spaceAmenityRepository
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.s3Service = s3Service;
        this.galleryAlbumRepository = galleryAlbumRepository;
        this.amenityCatalogRepository = amenityCatalogRepository;
        this.spaceAmenityRepository = spaceAmenityRepository;
    }

    @Override
    public FacilitySpaceDTO save(FacilitySpaceDTO dto) {
        LOG.debug("Request to save FacilitySpace : {}", dto);
        validateGalleryAlbumTenant(dto.getGalleryAlbumId(), dto.getTenantId());
        FacilitySpace entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        if (entity.getPaymentFlowMode() == null) {
            entity.setPaymentFlowMode(com.adwiiseagent.domain.enumeration.PaymentFlowMode.OFF);
        }
        if (entity.getManualPaymentEnabled() == null) {
            entity.setManualPaymentEnabled(false);
        }
        entity = repository.save(entity);
        syncAmenities(entity, dto.getAmenityCodes());
        return toDtoWithAmenities(entity);
    }

    @Override
    public FacilitySpaceDTO update(FacilitySpaceDTO dto) {
        LOG.debug("Request to update FacilitySpace : {}", dto);
        FacilitySpace existing = repository
            .findById(dto.getId())
            .orElseThrow(() -> new EntityNotFoundException("Facility space not found: " + dto.getId()));
        String tenantId = dto.getTenantId() != null ? dto.getTenantId() : existing.getTenantId();
        validateGalleryAlbumTenant(dto.getGalleryAlbumId(), tenantId);
        FacilitySpace entity = mapper.toEntity(dto);
        if (entity.getTenantId() == null) {
            entity.setTenantId(existing.getTenantId());
        }
        entity = repository.save(entity);
        syncAmenities(entity, dto.getAmenityCodes());
        return toDtoWithAmenities(entity);
    }

    @Override
    public Optional<FacilitySpaceDTO> partialUpdate(FacilitySpaceDTO dto) {
        LOG.debug("Request to partially update FacilitySpace : {}", dto);
        return repository
            .findById(dto.getId())
            .map(existing -> {
                if (dto.getGalleryAlbumId() != null || (dto.getAmenityCodes() != null && !dto.getAmenityCodes().isEmpty())) {
                    // galleryAlbumId may be explicitly cleared via null in full update; partial keeps existing unless set
                }
                if (dto.getGalleryAlbumId() != null) {
                    validateGalleryAlbumTenant(dto.getGalleryAlbumId(), existing.getTenantId());
                }
                mapper.partialUpdate(existing, dto);
                FacilitySpace saved = repository.save(existing);
                if (dto.getAmenityCodes() != null) {
                    syncAmenities(saved, dto.getAmenityCodes());
                }
                return toDtoWithAmenities(saved);
            });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FacilitySpaceDTO> findOne(Long id) {
        return repository.findById(id).map(this::toDtoWithAmenities);
    }

    @Override
    public void delete(Long id) {
        spaceAmenityRepository.deleteByFacilitySpaceId(id);
        repository.deleteById(id);
    }

    @Override
    public FacilitySpaceDTO uploadEmailHeaderImage(Long facilitySpaceId, MultipartFile file) {
        LOG.debug("Request to upload email header image for facility space: {}", facilitySpaceId);

        FacilitySpace space = repository
            .findById(facilitySpaceId)
            .orElseThrow(() -> new EntityNotFoundException("Facility space not found: " + facilitySpaceId));

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        String filename = file.getOriginalFilename();
        boolean validExtension = false;
        if (filename != null && !filename.isBlank()) {
            String lowerFilename = filename.toLowerCase();
            validExtension =
                lowerFilename.endsWith(".png") ||
                lowerFilename.endsWith(".jpg") ||
                lowerFilename.endsWith(".jpeg") ||
                lowerFilename.endsWith(".gif") ||
                lowerFilename.endsWith(".webp");
        }

        String contentType = file.getContentType();
        boolean validContentType = contentType != null && contentType.toLowerCase().startsWith("image/");
        // Staged S3 uploads sometimes arrive as application/octet-stream — allow when extension is valid.
        if (!validContentType && !validExtension) {
            throw new IllegalArgumentException("File must be an image (PNG, JPG, JPEG, GIF, or WEBP)");
        }

        // Canonical image max (240MB), shared with every admin image uploader
        MediaUploadLimits.validateImageSize(file);

        String s3Path = s3Service.generateFacilitySpaceEmailHeaderImagePath(space.getTenantId(), space.getId(), file.getOriginalFilename());
        String s3Url = s3Service.uploadFile(s3Path, file);
        LOG.debug("Uploaded facility space email header image to S3: {}", s3Url);

        space.setEmailHeaderImageUrl(s3Url);
        space.setUpdatedAt(ZonedDateTime.now());
        FacilitySpace saved = repository.save(space);
        return toDtoWithAmenities(saved);
    }

    private FacilitySpaceDTO toDtoWithAmenities(FacilitySpace entity) {
        FacilitySpaceDTO dto = mapper.toDto(entity);
        dto.setAmenityCodes(spaceAmenityRepository.findAmenityCodesBySpaceId(entity.getId()));
        return dto;
    }

    private void validateGalleryAlbumTenant(Long galleryAlbumId, String tenantId) {
        if (galleryAlbumId == null) {
            return;
        }
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("tenantId is required when galleryAlbumId is set");
        }
        GalleryAlbum album = galleryAlbumRepository
            .findById(galleryAlbumId)
            .orElseThrow(() -> new IllegalArgumentException("Gallery album not found: " + galleryAlbumId));
        if (!Objects.equals(tenantId, album.getTenantId())) {
            throw new IllegalArgumentException(
                "Gallery album " + galleryAlbumId + " belongs to tenant " + album.getTenantId() + ", not " + tenantId
            );
        }
    }

    /**
     * Brings facility_space_amenity in line with the requested codes by diffing, not delete-all + insert.
     * Hibernate flushes inserts before deletes, so re-inserting an unchanged amenity in the same
     * transaction hit ux_facility_space_amenity__space_amenity and made every Update space on a space
     * with amenities fail.
     */
    private void syncAmenities(FacilitySpace space, List<String> amenityCodes) {
        if (amenityCodes == null) {
            return;
        }
        Set<String> uniqueCodes = new LinkedHashSet<>();
        for (String code : amenityCodes) {
            if (code != null && !code.isBlank()) {
                uniqueCodes.add(code.trim().toUpperCase());
            }
        }
        Set<Long> wantedCatalogIds = new LinkedHashSet<>();
        for (String code : uniqueCodes) {
            wantedCatalogIds.add(resolveCatalog(code, space.getTenantId()).getId());
        }

        List<FacilitySpaceAmenity> existing = spaceAmenityRepository.findByFacilitySpaceId(space.getId());
        Set<Long> keptCatalogIds = new LinkedHashSet<>();
        List<FacilitySpaceAmenity> toDelete = new ArrayList<>();
        for (FacilitySpaceAmenity row : existing) {
            Long catalogId = row.getAmenityCatalogId();
            if (catalogId != null && wantedCatalogIds.contains(catalogId) && keptCatalogIds.add(catalogId)) {
                continue;
            }
            toDelete.add(row);
        }
        if (!toDelete.isEmpty()) {
            spaceAmenityRepository.deleteAll(toDelete);
            spaceAmenityRepository.flush();
        }

        List<FacilitySpaceAmenity> rows = new ArrayList<>();
        for (Long catalogId : wantedCatalogIds) {
            if (keptCatalogIds.contains(catalogId)) {
                continue;
            }
            FacilitySpaceAmenity row = new FacilitySpaceAmenity();
            row.setTenantId(space.getTenantId());
            row.setFacilitySpaceId(space.getId());
            row.setAmenityCatalogId(catalogId);
            rows.add(row);
        }
        if (!rows.isEmpty()) {
            spaceAmenityRepository.saveAll(rows);
        }
    }

    private FacilityAmenityCatalog resolveCatalog(String code, String tenantId) {
        Optional<FacilityAmenityCatalog> tenantOverride = amenityCatalogRepository.findFirstByCodeAndTenantId(code, tenantId);
        if (tenantOverride.isPresent()) {
            return tenantOverride.orElseThrow();
        }
        return amenityCatalogRepository
            .findFirstByCodeAndTenantIdIsNull(code)
            .orElseThrow(() -> new IllegalArgumentException("Unknown amenity code: " + code));
    }
}
