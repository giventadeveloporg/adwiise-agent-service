package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.TenantClientTestimonial;
import com.adwiiseagent.repository.TenantClientTestimonialRepository;
import com.adwiiseagent.service.S3Service;
import com.adwiiseagent.service.TenantClientTestimonialService;
import com.adwiiseagent.service.dto.TenantClientTestimonialDTO;
import com.adwiiseagent.service.mapper.TenantClientTestimonialMapper;
import com.adwiiseagent.service.storage.MediaUploadLimits;
import jakarta.persistence.EntityNotFoundException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service Implementation for managing {@link TenantClientTestimonial}.
 */
@Service
@Transactional
public class TenantClientTestimonialServiceImpl implements TenantClientTestimonialService {

    private final Logger log = LoggerFactory.getLogger(TenantClientTestimonialServiceImpl.class);

    private final TenantClientTestimonialRepository tenantClientTestimonialRepository;
    private final TenantClientTestimonialMapper tenantClientTestimonialMapper;
    private final S3Service s3Service;

    public TenantClientTestimonialServiceImpl(
        TenantClientTestimonialRepository tenantClientTestimonialRepository,
        TenantClientTestimonialMapper tenantClientTestimonialMapper,
        S3Service s3Service
    ) {
        this.tenantClientTestimonialRepository = tenantClientTestimonialRepository;
        this.tenantClientTestimonialMapper = tenantClientTestimonialMapper;
        this.s3Service = s3Service;
    }

    @Override
    public TenantClientTestimonialDTO save(TenantClientTestimonialDTO tenantClientTestimonialDTO) {
        log.debug("Request to save TenantClientTestimonial : {}", tenantClientTestimonialDTO);
        TenantClientTestimonial entity = tenantClientTestimonialMapper.toEntity(tenantClientTestimonialDTO);
        ZonedDateTime now = ZonedDateTime.now();
        if (entity.getId() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        fillSearchTextIfBlank(entity);
        entity = tenantClientTestimonialRepository.save(entity);
        return tenantClientTestimonialMapper.toDto(entity);
    }

    @Override
    public TenantClientTestimonialDTO update(TenantClientTestimonialDTO tenantClientTestimonialDTO) {
        log.debug("Request to update TenantClientTestimonial : {}", tenantClientTestimonialDTO);
        TenantClientTestimonial entity = tenantClientTestimonialMapper.toEntity(tenantClientTestimonialDTO);
        entity.setUpdatedAt(ZonedDateTime.now());
        fillSearchTextIfBlank(entity);
        entity = tenantClientTestimonialRepository.save(entity);
        return tenantClientTestimonialMapper.toDto(entity);
    }

    @Override
    public Optional<TenantClientTestimonialDTO> partialUpdate(TenantClientTestimonialDTO tenantClientTestimonialDTO) {
        log.debug("Request to partially update TenantClientTestimonial : {}", tenantClientTestimonialDTO);
        return tenantClientTestimonialRepository
            .findById(tenantClientTestimonialDTO.getId())
            .map(existing -> {
                tenantClientTestimonialMapper.partialUpdate(existing, tenantClientTestimonialDTO);
                existing.setUpdatedAt(ZonedDateTime.now());
                fillSearchTextIfBlank(existing);
                return existing;
            })
            .map(tenantClientTestimonialRepository::save)
            .map(tenantClientTestimonialMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantClientTestimonialDTO> findOne(Long id) {
        log.debug("Request to get TenantClientTestimonial : {}", id);
        return tenantClientTestimonialRepository.findById(id).map(tenantClientTestimonialMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete TenantClientTestimonial : {}", id);
        tenantClientTestimonialRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantClientTestimonialDTO> findByIsActive(Boolean isActive) {
        return tenantClientTestimonialRepository
            .findByIsActive(isActive)
            .stream()
            .map(tenantClientTestimonialMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantClientTestimonialDTO> findAllOrderByPriorityRanking() {
        return tenantClientTestimonialRepository
            .findAllOrderByPriorityRanking()
            .stream()
            .map(tenantClientTestimonialMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantClientTestimonialDTO> findByIsActiveOrderByPriorityRanking(Boolean isActive) {
        return tenantClientTestimonialRepository
            .findByIsActiveOrderByPriorityRanking(isActive)
            .stream()
            .map(tenantClientTestimonialMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantClientTestimonialDTO> findByIsActiveAndIsFeaturedOrderByPriorityRanking(Boolean isActive, Boolean isFeatured) {
        return tenantClientTestimonialRepository
            .findByIsActiveAndIsFeaturedOrderByPriorityRanking(isActive, isFeatured)
            .stream()
            .map(tenantClientTestimonialMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    public TenantClientTestimonialDTO uploadPhoto(Long testimonialId, String tenantId, MultipartFile file) {
        TenantClientTestimonial entity = loadForUpload(testimonialId, tenantId, file);
        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : entity.getTenantId();
        String s3Path = s3Service.generateTenantClientTestimonialPhotoPath(resolvedTenantId, testimonialId, file.getOriginalFilename());
        String photoUrl = s3Service.uploadFile(s3Path, file);
        entity.setPhotoUrl(photoUrl);
        entity.setUpdatedAt(ZonedDateTime.now());
        return tenantClientTestimonialMapper.toDto(tenantClientTestimonialRepository.save(entity));
    }

    @Override
    public TenantClientTestimonialDTO uploadBanner(Long testimonialId, String tenantId, MultipartFile file) {
        TenantClientTestimonial entity = loadForUpload(testimonialId, tenantId, file);
        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : entity.getTenantId();
        String s3Path = s3Service.generateTenantClientTestimonialBannerPath(resolvedTenantId, testimonialId, file.getOriginalFilename());
        String bannerUrl = s3Service.uploadFile(s3Path, file);
        entity.setBannerImageUrl(bannerUrl);
        entity.setUpdatedAt(ZonedDateTime.now());
        return tenantClientTestimonialMapper.toDto(tenantClientTestimonialRepository.save(entity));
    }

    private TenantClientTestimonial loadForUpload(Long testimonialId, String tenantId, MultipartFile file) {
        TenantClientTestimonial entity = tenantClientTestimonialRepository
            .findById(testimonialId)
            .orElseThrow(() -> new EntityNotFoundException("TenantClientTestimonial not found: " + testimonialId));
        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : entity.getTenantId();
        if (!StringUtils.hasText(resolvedTenantId)) {
            throw new IllegalArgumentException("tenantId is required");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        if (!MediaUploadLimits.isImage(file)) {
            throw new IllegalArgumentException("File must be an image");
        }
        MediaUploadLimits.validateImageSize(file);
        return entity;
    }

    private void fillSearchTextIfBlank(TenantClientTestimonial entity) {
        if (StringUtils.hasText(entity.getSearchText())) {
            return;
        }
        entity.setSearchText(buildSearchText(entity));
    }

    private String buildSearchText(TenantClientTestimonial entity) {
        StringBuilder sb = new StringBuilder();
        appendPart(sb, entity.getClientName());
        appendPart(sb, entity.getClientRoleTitle());
        appendPart(sb, entity.getCompanyName());
        appendPart(sb, entity.getQuote());
        appendPart(sb, entity.getStoryBody());
        appendPart(sb, entity.getServiceFocus());
        return sb.toString().trim();
    }

    private void appendPart(StringBuilder sb, String value) {
        if (!StringUtils.hasText(value)) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(value.trim());
    }
}
