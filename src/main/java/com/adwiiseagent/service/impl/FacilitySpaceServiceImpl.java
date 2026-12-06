package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.FacilitySpaceService;
import com.adwiiseagent.service.S3Service;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import com.adwiiseagent.service.mapper.FacilitySpaceMapper;
import jakarta.persistence.EntityNotFoundException;
import java.time.ZonedDateTime;
import java.util.Optional;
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

    public FacilitySpaceServiceImpl(FacilitySpaceRepository repository, FacilitySpaceMapper mapper, S3Service s3Service) {
        this.repository = repository;
        this.mapper = mapper;
        this.s3Service = s3Service;
    }

    @Override
    public FacilitySpaceDTO save(FacilitySpaceDTO dto) {
        LOG.debug("Request to save FacilitySpace : {}", dto);
        FacilitySpace entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        if (entity.getPaymentFlowMode() == null) {
            entity.setPaymentFlowMode(com.adwiiseagent.domain.enumeration.PaymentFlowMode.OFF);
        }
        if (entity.getManualPaymentEnabled() == null) {
            entity.setManualPaymentEnabled(false);
        }
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public FacilitySpaceDTO update(FacilitySpaceDTO dto) {
        LOG.debug("Request to update FacilitySpace : {}", dto);
        FacilitySpace entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public Optional<FacilitySpaceDTO> partialUpdate(FacilitySpaceDTO dto) {
        LOG.debug("Request to partially update FacilitySpace : {}", dto);
        return repository
            .findById(dto.getId())
            .map(existing -> {
                mapper.partialUpdate(existing, dto);
                return existing;
            })
            .map(repository::save)
            .map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FacilitySpaceDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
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

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image");
        }

        String filename = file.getOriginalFilename();
        if (filename != null) {
            String lowerFilename = filename.toLowerCase();
            boolean isValidImageType =
                lowerFilename.endsWith(".png") ||
                lowerFilename.endsWith(".jpg") ||
                lowerFilename.endsWith(".jpeg") ||
                lowerFilename.endsWith(".gif") ||
                lowerFilename.endsWith(".webp");
            if (!isValidImageType) {
                throw new IllegalArgumentException("File must be an image (PNG, JPG, JPEG, GIF, or WEBP)");
            }
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("File size must be less than 5MB");
        }

        String s3Path = s3Service.generateFacilitySpaceEmailHeaderImagePath(space.getTenantId(), space.getId(), file.getOriginalFilename());
        String s3Url = s3Service.uploadFile(s3Path, file);
        LOG.debug("Uploaded facility space email header image to S3: {}", s3Url);

        space.setEmailHeaderImageUrl(s3Url);
        space.setUpdatedAt(ZonedDateTime.now());
        FacilitySpace saved = repository.save(space);
        return mapper.toDto(saved);
    }
}
