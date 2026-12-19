package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.TenantOrganization;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.domain.TenantVcard;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.repository.TenantVcardRepository;
import com.adwiiseagent.service.S3Service;
import com.adwiiseagent.service.TenantVcardService;
import com.adwiiseagent.service.dto.TenantVcardDTO;
import com.adwiiseagent.service.mapper.TenantVcardMapper;
import com.adwiiseagent.service.util.VcardGenerator;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import jakarta.persistence.EntityNotFoundException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service Implementation for managing {@link TenantVcard}.
 */
@Service
@Transactional
public class TenantVcardServiceImpl implements TenantVcardService {

    private static final String ENTITY_NAME = "tenantVcard";
    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("^(?i)https?://.*");
    private static final long MAX_VCF_BYTES = 1024L * 1024L; // 1 MB

    private final Logger log = LoggerFactory.getLogger(TenantVcardServiceImpl.class);

    private final TenantVcardRepository tenantVcardRepository;
    private final TenantVcardMapper tenantVcardMapper;
    private final TenantSettingsRepository tenantSettingsRepository;
    private final S3Service s3Service;

    public TenantVcardServiceImpl(
        TenantVcardRepository tenantVcardRepository,
        TenantVcardMapper tenantVcardMapper,
        TenantSettingsRepository tenantSettingsRepository,
        S3Service s3Service
    ) {
        this.tenantVcardRepository = tenantVcardRepository;
        this.tenantVcardMapper = tenantVcardMapper;
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.s3Service = s3Service;
    }

    @Override
    public TenantVcardDTO save(TenantVcardDTO dto) {
        log.debug("Request to save TenantVcard : {}", dto);
        TenantVcard entity = tenantVcardMapper.toEntity(dto);
        ZonedDateTime now = ZonedDateTime.now();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        normalizeAndValidate(entity, null);
        if (Boolean.TRUE.equals(entity.getIsPrimary())) {
            tenantVcardRepository.clearPrimaryForTenant(entity.getTenantId(), null);
        }
        entity = tenantVcardRepository.save(entity);
        return tenantVcardMapper.toDto(entity);
    }

    @Override
    public TenantVcardDTO update(TenantVcardDTO dto) {
        log.debug("Request to update TenantVcard : {}", dto);
        TenantVcard existing = tenantVcardRepository
            .findById(dto.getId())
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        TenantVcard entity = tenantVcardMapper.toEntity(dto);
        entity.setCreatedAt(existing.getCreatedAt());
        entity.setUpdatedAt(ZonedDateTime.now());
        normalizeAndValidate(entity, existing.getId());
        if (Boolean.TRUE.equals(entity.getIsPrimary())) {
            tenantVcardRepository.clearPrimaryForTenant(entity.getTenantId(), existing.getId());
        }
        entity = tenantVcardRepository.save(entity);
        return tenantVcardMapper.toDto(entity);
    }

    @Override
    public Optional<TenantVcardDTO> partialUpdate(TenantVcardDTO dto) {
        log.debug("Request to partially update TenantVcard : {}", dto);
        return tenantVcardRepository
            .findById(dto.getId())
            .map(existing -> {
                tenantVcardMapper.partialUpdate(existing, dto);
                existing.setUpdatedAt(ZonedDateTime.now());
                normalizeAndValidate(existing, existing.getId());
                if (Boolean.TRUE.equals(existing.getIsPrimary())) {
                    tenantVcardRepository.clearPrimaryForTenant(existing.getTenantId(), existing.getId());
                }
                return existing;
            })
            .map(tenantVcardRepository::save)
            .map(tenantVcardMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantVcardDTO> findOne(Long id) {
        return tenantVcardRepository.findById(id).map(tenantVcardMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        tenantVcardRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantVcardDTO> findActivePrimary(String tenantId) {
        if (trimToNull(tenantId) == null) return Optional.empty();
        return tenantVcardRepository.findFirstByTenantIdAndIsPrimaryTrueAndIsActiveTrue(tenantId.trim()).map(tenantVcardMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VcardMeta> findActivePrimaryMeta(String tenantId) {
        if (!isVcardEnabledForTenant(tenantId)) return Optional.empty();
        return tenantVcardRepository
            .findFirstByTenantIdAndIsPrimaryTrueAndIsActiveTrue(tenantId.trim())
            .map(entity -> {
                TenantSettings settings = tenantSettingsRepository.findByTenantId(entity.getTenantId()).orElse(null);
                TenantOrganization org = settings != null ? settings.getTenantOrganization() : null;
                return new VcardMeta(
                    VcardGenerator.resolveFilename(entity, org),
                    VcardGenerator.resolveDisplayName(entity, org),
                    Boolean.TRUE.equals(entity.getEnableQrCode())
                );
            });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RenderedVcard> renderPrimary(String tenantId) {
        if (!isVcardEnabledForTenant(tenantId)) return Optional.empty();
        return tenantVcardRepository.findFirstByTenantIdAndIsPrimaryTrueAndIsActiveTrue(tenantId.trim()).map(this::renderEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RenderedVcard> renderBySlug(String tenantId, String slug) {
        if (!isVcardEnabledForTenant(tenantId) || trimToNull(slug) == null) return Optional.empty();
        return tenantVcardRepository
            .findFirstByTenantIdAndSlugIgnoreCaseAndIsActiveTrue(tenantId.trim(), slug.trim())
            .map(this::renderEntity);
    }

    private boolean isVcardEnabledForTenant(String tenantId) {
        String tid = trimToNull(tenantId);
        if (tid == null) return false;
        return tenantSettingsRepository.findByTenantId(tid).map(s -> Boolean.TRUE.equals(s.getEnableVcard())).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RenderedVcard> renderById(Long id) {
        return tenantVcardRepository.findById(id).map(this::renderEntity);
    }

    @Override
    public TenantVcardDTO uploadCustomVcf(Long id, String tenantId, MultipartFile file) {
        TenantVcard entity = tenantVcardRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("TenantVcard not found: " + id));

        if (trimToNull(tenantId) != null && !entity.getTenantId().equals(tenantId.trim())) {
            throw new BadRequestAlertException("vCard does not belong to the specified tenant", ENTITY_NAME, "tenantmismatch");
        }
        if (file == null || file.isEmpty()) {
            throw new BadRequestAlertException("A .vcf file is required", ENTITY_NAME, "fileempty");
        }
        if (file.getSize() > MAX_VCF_BYTES) {
            throw new BadRequestAlertException("vCard file must be 1 MB or smaller", ENTITY_NAME, "filetoolarge");
        }
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        boolean looksLikeVcf =
            originalFilename.toLowerCase().endsWith(".vcf") ||
            originalFilename.toLowerCase().endsWith(".vcard") ||
            contentType.contains("vcard");
        if (!looksLikeVcf) {
            throw new BadRequestAlertException("File must be a .vcf vCard file", ENTITY_NAME, "invalidfiletype");
        }
        try {
            String preview = new String(file.getBytes(), StandardCharsets.UTF_8);
            if (!preview.toUpperCase().contains("BEGIN:VCARD") || !preview.toUpperCase().contains("END:VCARD")) {
                throw new BadRequestAlertException(
                    "Uploaded file is not a valid vCard (missing BEGIN:VCARD / END:VCARD)",
                    ENTITY_NAME,
                    "invalidvcf"
                );
            }
        } catch (IOException e) {
            throw new BadRequestAlertException("Failed to read uploaded vCard file", ENTITY_NAME, "filereaderror");
        }

        String s3Path = s3Service.generateTenantVcardFilePath(entity.getTenantId(), entity.getId(), originalFilename);
        String s3Url = s3Service.uploadFile(s3Path, file);
        entity.setCustomVcfUrl(s3Url);
        entity.setUpdatedAt(ZonedDateTime.now());
        TenantVcard saved = tenantVcardRepository.save(entity);
        return tenantVcardMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateQrPng(String targetUrl, int size) {
        int clamped = Math.max(128, Math.min(size, 1024));
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 2);
        try {
            BitMatrix matrix = new QRCodeWriter().encode(targetUrl, BarcodeFormat.QR_CODE, clamped, clamped, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Failed to generate vCard QR code", e);
        }
    }

    private RenderedVcard renderEntity(TenantVcard entity) {
        TenantSettings settings = tenantSettingsRepository.findByTenantId(entity.getTenantId()).orElse(null);
        TenantOrganization org = settings != null ? settings.getTenantOrganization() : null;
        String displayName = VcardGenerator.resolveDisplayName(entity, org);
        String filename = VcardGenerator.resolveFilename(entity, org);
        boolean enableQr = Boolean.TRUE.equals(entity.getEnableQrCode());

        String customUrl = trimToNull(entity.getCustomVcfUrl());
        if (customUrl != null) {
            String customContent = s3Service.downloadHtmlFromUrl(customUrl);
            if (customContent != null && !customContent.trim().isEmpty()) {
                return new RenderedVcard(filename, customContent, displayName, enableQr);
            }
            log.warn(
                "Custom vCard URL for tenant {} id {} could not be downloaded from S3; falling back to dynamic generation",
                entity.getTenantId(),
                entity.getId()
            );
        }

        String generated = VcardGenerator.generate(entity, org, settings);
        return new RenderedVcard(filename, generated, displayName, enableQr);
    }

    private void normalizeAndValidate(TenantVcard entity, Long existingId) {
        String tenantId = trimToNull(entity.getTenantId());
        if (tenantId == null) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
        }
        entity.setTenantId(tenantId);

        String slug = trimToNull(entity.getSlug());
        slug = slug != null ? slug.toLowerCase() : "primary";
        if (!SLUG_PATTERN.matcher(slug).matches()) {
            throw new BadRequestAlertException(
                "Slug must contain only lowercase letters, numbers, and hyphens",
                ENTITY_NAME,
                "invalidslug"
            );
        }
        Optional<TenantVcard> duplicate = tenantVcardRepository.findFirstByTenantIdAndSlugIgnoreCase(tenantId, slug);
        if (duplicate.isPresent() && (existingId == null || !duplicate.orElseThrow().getId().equals(existingId))) {
            throw new BadRequestAlertException("A vCard with this slug already exists for the tenant", ENTITY_NAME, "slugexists");
        }
        entity.setSlug(slug);

        entity.setIsPrimary(Boolean.TRUE.equals(entity.getIsPrimary()));
        entity.setIsActive(entity.getIsActive() == null || Boolean.TRUE.equals(entity.getIsActive()));
        entity.setEnableQrCode(entity.getEnableQrCode() == null || Boolean.TRUE.equals(entity.getEnableQrCode()));
        entity.setIncludeSocialLinks(entity.getIncludeSocialLinks() == null || Boolean.TRUE.equals(entity.getIncludeSocialLinks()));

        entity.setFirstName(trimToNull(entity.getFirstName()));
        entity.setLastName(trimToNull(entity.getLastName()));
        entity.setDisplayName(trimToNull(entity.getDisplayName()));
        entity.setJobTitle(trimToNull(entity.getJobTitle()));
        entity.setOrganizationName(trimToNull(entity.getOrganizationName()));
        entity.setDepartment(trimToNull(entity.getDepartment()));
        entity.setWorkPhone(trimToNull(entity.getWorkPhone()));
        entity.setMobilePhone(trimToNull(entity.getMobilePhone()));
        entity.setEmail(trimToNull(entity.getEmail()));
        entity.setWebsiteUrl(trimToNull(entity.getWebsiteUrl()));
        entity.setAddressLine1(trimToNull(entity.getAddressLine1()));
        entity.setAddressLine2(trimToNull(entity.getAddressLine2()));
        entity.setCity(trimToNull(entity.getCity()));
        entity.setStateProvince(trimToNull(entity.getStateProvince()));
        entity.setZipCode(trimToNull(entity.getZipCode()));
        entity.setCountry(trimToNull(entity.getCountry()));
        entity.setPhotoUrl(trimToNull(entity.getPhotoUrl()));
        entity.setNote(trimToNull(entity.getNote()));
        entity.setDownloadFilename(trimToNull(entity.getDownloadFilename()));
        entity.setCustomVcfUrl(trimToNull(entity.getCustomVcfUrl()));

        if (entity.getEmail() != null && !EMAIL_PATTERN.matcher(entity.getEmail()).matches()) {
            throw new BadRequestAlertException("Invalid email format", ENTITY_NAME, "invalidemail");
        }
        validateHttpUrl(entity.getWebsiteUrl(), "websiteUrl");
        validateHttpUrl(entity.getPhotoUrl(), "photoUrl");
        validateHttpUrl(entity.getCustomVcfUrl(), "customVcfUrl");
    }

    private void validateHttpUrl(String value, String fieldName) {
        if (value != null && !HTTP_URL_PATTERN.matcher(value).matches()) {
            throw new BadRequestAlertException(fieldName + " must start with http:// or https://", ENTITY_NAME, "invalidurl");
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
