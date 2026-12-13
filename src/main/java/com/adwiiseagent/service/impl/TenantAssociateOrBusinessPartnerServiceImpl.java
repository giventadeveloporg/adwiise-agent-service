package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.TenantAssociateOrBusinessPartner;
import com.adwiiseagent.repository.TenantAssociateOrBusinessPartnerRepository;
import com.adwiiseagent.service.S3Service;
import com.adwiiseagent.service.TenantAssociateOrBusinessPartnerService;
import com.adwiiseagent.service.dto.TenantAssociateOrBusinessPartnerDTO;
import com.adwiiseagent.service.mapper.TenantAssociateOrBusinessPartnerMapper;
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
 * Service Implementation for managing {@link TenantAssociateOrBusinessPartner}.
 */
@Service
@Transactional
public class TenantAssociateOrBusinessPartnerServiceImpl implements TenantAssociateOrBusinessPartnerService {

    private final Logger log = LoggerFactory.getLogger(TenantAssociateOrBusinessPartnerServiceImpl.class);

    private final TenantAssociateOrBusinessPartnerRepository tenantAssociateOrBusinessPartnerRepository;

    private final TenantAssociateOrBusinessPartnerMapper tenantAssociateOrBusinessPartnerMapper;

    private final S3Service s3Service;

    public TenantAssociateOrBusinessPartnerServiceImpl(
        TenantAssociateOrBusinessPartnerRepository tenantAssociateOrBusinessPartnerRepository,
        TenantAssociateOrBusinessPartnerMapper tenantAssociateOrBusinessPartnerMapper,
        S3Service s3Service
    ) {
        this.tenantAssociateOrBusinessPartnerRepository = tenantAssociateOrBusinessPartnerRepository;
        this.tenantAssociateOrBusinessPartnerMapper = tenantAssociateOrBusinessPartnerMapper;
        this.s3Service = s3Service;
    }

    @Override
    public TenantAssociateOrBusinessPartnerDTO save(TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO) {
        log.debug("Request to save TenantAssociateOrBusinessPartner : {}", tenantAssociateOrBusinessPartnerDTO);
        TenantAssociateOrBusinessPartner tenantAssociateOrBusinessPartner = tenantAssociateOrBusinessPartnerMapper.toEntity(
            tenantAssociateOrBusinessPartnerDTO
        );

        ZonedDateTime now = ZonedDateTime.now();
        if (tenantAssociateOrBusinessPartner.getId() == null) {
            tenantAssociateOrBusinessPartner.setCreatedAt(now);
        }
        tenantAssociateOrBusinessPartner.setUpdatedAt(now);
        fillSearchTextIfBlank(tenantAssociateOrBusinessPartner);

        tenantAssociateOrBusinessPartner = tenantAssociateOrBusinessPartnerRepository.save(tenantAssociateOrBusinessPartner);
        return tenantAssociateOrBusinessPartnerMapper.toDto(tenantAssociateOrBusinessPartner);
    }

    @Override
    public TenantAssociateOrBusinessPartnerDTO update(TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO) {
        log.debug("Request to update TenantAssociateOrBusinessPartner : {}", tenantAssociateOrBusinessPartnerDTO);
        TenantAssociateOrBusinessPartner tenantAssociateOrBusinessPartner = tenantAssociateOrBusinessPartnerMapper.toEntity(
            tenantAssociateOrBusinessPartnerDTO
        );
        tenantAssociateOrBusinessPartner.setUpdatedAt(ZonedDateTime.now());
        fillSearchTextIfBlank(tenantAssociateOrBusinessPartner);

        tenantAssociateOrBusinessPartner = tenantAssociateOrBusinessPartnerRepository.save(tenantAssociateOrBusinessPartner);
        return tenantAssociateOrBusinessPartnerMapper.toDto(tenantAssociateOrBusinessPartner);
    }

    @Override
    public Optional<TenantAssociateOrBusinessPartnerDTO> partialUpdate(
        TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO
    ) {
        log.debug("Request to partially update TenantAssociateOrBusinessPartner : {}", tenantAssociateOrBusinessPartnerDTO);

        return tenantAssociateOrBusinessPartnerRepository
            .findById(tenantAssociateOrBusinessPartnerDTO.getId())
            .map(existing -> {
                tenantAssociateOrBusinessPartnerMapper.partialUpdate(existing, tenantAssociateOrBusinessPartnerDTO);
                existing.setUpdatedAt(ZonedDateTime.now());
                fillSearchTextIfBlank(existing);
                return existing;
            })
            .map(tenantAssociateOrBusinessPartnerRepository::save)
            .map(tenantAssociateOrBusinessPartnerMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantAssociateOrBusinessPartnerDTO> findOne(Long id) {
        log.debug("Request to get TenantAssociateOrBusinessPartner : {}", id);
        return tenantAssociateOrBusinessPartnerRepository.findById(id).map(tenantAssociateOrBusinessPartnerMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete TenantAssociateOrBusinessPartner : {}", id);
        tenantAssociateOrBusinessPartnerRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantAssociateOrBusinessPartnerDTO> findByIsActive(Boolean isActive) {
        log.debug("Request to get TenantAssociateOrBusinessPartners by active status : {}", isActive);
        return tenantAssociateOrBusinessPartnerRepository
            .findByIsActive(isActive)
            .stream()
            .map(tenantAssociateOrBusinessPartnerMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantAssociateOrBusinessPartnerDTO> findByAssociateOrBusinessPartnerType(String associateOrBusinessPartnerType) {
        log.debug("Request to get TenantAssociateOrBusinessPartners by associate type : {}", associateOrBusinessPartnerType);
        return tenantAssociateOrBusinessPartnerRepository
            .findByAssociateOrBusinessPartnerType(associateOrBusinessPartnerType)
            .stream()
            .map(tenantAssociateOrBusinessPartnerMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantAssociateOrBusinessPartnerDTO> findAllOrderByPriorityRanking() {
        log.debug("Request to get all TenantAssociateOrBusinessPartners ordered by priority ranking");
        return tenantAssociateOrBusinessPartnerRepository
            .findAllOrderByPriorityRanking()
            .stream()
            .map(tenantAssociateOrBusinessPartnerMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TenantAssociateOrBusinessPartnerDTO> findByIsActiveOrderByPriorityRanking(Boolean isActive) {
        log.debug("Request to get TenantAssociateOrBusinessPartners by active status {} ordered by priority", isActive);
        return tenantAssociateOrBusinessPartnerRepository
            .findByIsActiveOrderByPriorityRanking(isActive)
            .stream()
            .map(tenantAssociateOrBusinessPartnerMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    public TenantAssociateOrBusinessPartnerDTO uploadLogo(Long associateId, String tenantId, MultipartFile file) {
        log.debug("Request to upload logo for TenantAssociateOrBusinessPartner : {}", associateId);
        TenantAssociateOrBusinessPartner associate = loadAssociateForUpload(associateId, tenantId, file);
        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : associate.getTenantId();
        String s3Path = s3Service.generateTenantAssociateOrBusinessPartnerLogoPath(
            resolvedTenantId,
            associateId,
            file.getOriginalFilename()
        );
        String logoUrl = s3Service.uploadFile(s3Path, file);
        log.debug("Uploaded tenant associate or business partner logo to S3: {}", logoUrl);
        associate.setLogoUrl(logoUrl);
        associate.setUpdatedAt(ZonedDateTime.now());
        return tenantAssociateOrBusinessPartnerMapper.toDto(tenantAssociateOrBusinessPartnerRepository.save(associate));
    }

    @Override
    public TenantAssociateOrBusinessPartnerDTO uploadBanner(Long associateId, String tenantId, MultipartFile file) {
        log.debug("Request to upload banner for TenantAssociateOrBusinessPartner : {}", associateId);
        TenantAssociateOrBusinessPartner associate = loadAssociateForUpload(associateId, tenantId, file);
        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : associate.getTenantId();
        String s3Path = s3Service.generateTenantAssociateOrBusinessPartnerBannerPath(
            resolvedTenantId,
            associateId,
            file.getOriginalFilename()
        );
        String bannerUrl = s3Service.uploadFile(s3Path, file);
        log.debug("Uploaded tenant associate or business partner banner to S3: {}", bannerUrl);
        associate.setBannerImageUrl(bannerUrl);
        associate.setUpdatedAt(ZonedDateTime.now());
        return tenantAssociateOrBusinessPartnerMapper.toDto(tenantAssociateOrBusinessPartnerRepository.save(associate));
    }

    @Override
    public TenantAssociateOrBusinessPartnerDTO uploadHero(Long associateId, String tenantId, MultipartFile file) {
        log.debug("Request to upload hero for TenantAssociateOrBusinessPartner : {}", associateId);
        TenantAssociateOrBusinessPartner associate = loadAssociateForUpload(associateId, tenantId, file);
        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : associate.getTenantId();
        String s3Path = s3Service.generateTenantAssociateOrBusinessPartnerHeroPath(
            resolvedTenantId,
            associateId,
            file.getOriginalFilename()
        );
        String heroUrl = s3Service.uploadFile(s3Path, file);
        log.debug("Uploaded tenant associate or business partner hero to S3: {}", heroUrl);
        associate.setHeroImageUrl(heroUrl);
        associate.setUpdatedAt(ZonedDateTime.now());
        return tenantAssociateOrBusinessPartnerMapper.toDto(tenantAssociateOrBusinessPartnerRepository.save(associate));
    }

    private TenantAssociateOrBusinessPartner loadAssociateForUpload(Long associateId, String tenantId, MultipartFile file) {
        TenantAssociateOrBusinessPartner associate = tenantAssociateOrBusinessPartnerRepository
            .findById(associateId)
            .orElseThrow(() -> new EntityNotFoundException("TenantAssociateOrBusinessPartner not found: " + associateId));

        String resolvedTenantId = StringUtils.hasText(tenantId) ? tenantId : associate.getTenantId();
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
        return associate;
    }

    private void fillSearchTextIfBlank(TenantAssociateOrBusinessPartner entity) {
        if (StringUtils.hasText(entity.getSearchText())) {
            return;
        }
        entity.setSearchText(buildSearchText(entity));
    }

    private String buildSearchText(TenantAssociateOrBusinessPartner entity) {
        StringBuilder sb = new StringBuilder();
        appendPart(sb, entity.getName());
        appendPart(sb, entity.getCompanyName());
        appendPart(sb, entity.getDescription());
        appendPart(sb, entity.getTagline());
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
