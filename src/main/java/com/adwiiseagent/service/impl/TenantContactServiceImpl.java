package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.TenantContact;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantContactRepository;
import com.adwiiseagent.service.TenantContactService;
import com.adwiiseagent.service.dto.TenantContactDTO;
import com.adwiiseagent.service.mapper.TenantContactMapper;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link TenantContact}.
 */
@Service
@Transactional
public class TenantContactServiceImpl implements TenantContactService {

    private static final String ENTITY_NAME = "tenantContact";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("^(?i)https?://.*");

    private final Logger log = LoggerFactory.getLogger(TenantContactServiceImpl.class);

    private final TenantContactRepository tenantContactRepository;
    private final TenantContactMapper tenantContactMapper;

    public TenantContactServiceImpl(TenantContactRepository tenantContactRepository, TenantContactMapper tenantContactMapper) {
        this.tenantContactRepository = tenantContactRepository;
        this.tenantContactMapper = tenantContactMapper;
    }

    @Override
    public TenantContactDTO save(TenantContactDTO tenantContactDTO) {
        log.debug("Request to save TenantContact : {}", tenantContactDTO);
        TenantContact entity = tenantContactMapper.toEntity(tenantContactDTO);
        ZonedDateTime now = ZonedDateTime.now();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        applyDefaultsAndValidate(entity);
        entity = tenantContactRepository.save(entity);
        return tenantContactMapper.toDto(entity);
    }

    @Override
    public TenantContactDTO update(TenantContactDTO tenantContactDTO) {
        log.debug("Request to update TenantContact : {}", tenantContactDTO);
        TenantContact existing = tenantContactRepository
            .findById(tenantContactDTO.getId())
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        TenantContact entity = tenantContactMapper.toEntity(tenantContactDTO);
        entity.setCreatedAt(existing.getCreatedAt());
        entity.setUpdatedAt(ZonedDateTime.now());
        applyDefaultsAndValidate(entity);
        entity = tenantContactRepository.save(entity);
        return tenantContactMapper.toDto(entity);
    }

    @Override
    public Optional<TenantContactDTO> partialUpdate(TenantContactDTO tenantContactDTO) {
        log.debug("Request to partially update TenantContact : {}", tenantContactDTO);
        return tenantContactRepository
            .findById(tenantContactDTO.getId())
            .map(existing -> {
                tenantContactMapper.partialUpdate(existing, tenantContactDTO);
                existing.setUpdatedAt(ZonedDateTime.now());
                applyDefaultsAndValidate(existing);
                return existing;
            })
            .map(tenantContactRepository::save)
            .map(tenantContactMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantContactDTO> findOne(Long id) {
        log.debug("Request to get TenantContact : {}", id);
        return tenantContactRepository.findById(id).map(tenantContactMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete TenantContact : {}", id);
        tenantContactRepository.deleteById(id);
    }

    private void applyDefaultsAndValidate(TenantContact entity) {
        entity.setTenantId(trimToNull(entity.getTenantId()));
        entity.setDepartmentName(trimToNull(entity.getDepartmentName()));
        String contactType = trimToNull(entity.getContactType());
        entity.setContactType(contactType != null ? contactType.toUpperCase() : "DEPARTMENT");
        entity.setContactPersonName(trimToNull(entity.getContactPersonName()));
        entity.setDescription(trimToNull(entity.getDescription()));
        entity.setEmail(trimToNull(entity.getEmail()));
        entity.setPhone(trimToNull(entity.getPhone()));
        entity.setTollFreePhone(trimToNull(entity.getTollFreePhone()));
        entity.setWhatsappUrl(trimToNull(entity.getWhatsappUrl()));
        entity.setChatUrl(trimToNull(entity.getChatUrl()));
        entity.setChatLabel(trimToNull(entity.getChatLabel()));
        entity.setWebsiteUrl(trimToNull(entity.getWebsiteUrl()));
        entity.setAddress(trimToNull(entity.getAddress()));
        entity.setHoursText(trimToNull(entity.getHoursText()));

        if (entity.getIsPublic() == null) {
            entity.setIsPublic(Boolean.TRUE);
        }
        if (entity.getIsActive() == null) {
            entity.setIsActive(Boolean.TRUE);
        }
        if (entity.getPriorityRanking() == null) {
            entity.setPriorityRanking(0);
        }
        if (entity.getPriorityRanking() < 0) {
            throw new BadRequestAlertException("Priority ranking must be 0 or greater", ENTITY_NAME, "invalidpriority");
        }
        if (entity.getTenantId() == null) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
        }
        if (entity.getDepartmentName() == null) {
            throw new BadRequestAlertException("Department name is required", ENTITY_NAME, "departmentnamerequired");
        }

        if (entity.getEmail() != null && !EMAIL_PATTERN.matcher(entity.getEmail()).matches()) {
            throw new BadRequestAlertException("Email must be a valid email address", ENTITY_NAME, "invalidemail");
        }
        validateHttpUrl(entity.getWhatsappUrl(), "WhatsApp URL", "invalidwhatsappurl");
        validateHttpUrl(entity.getChatUrl(), "Chat URL", "invalidchaturl");
        validateHttpUrl(entity.getWebsiteUrl(), "Website URL", "invalidwebsiteurl");

        boolean hasChannel =
            entity.getEmail() != null ||
            entity.getPhone() != null ||
            entity.getTollFreePhone() != null ||
            entity.getWhatsappUrl() != null ||
            entity.getChatUrl() != null ||
            entity.getWebsiteUrl() != null;

        if (!hasChannel) {
            throw new BadRequestAlertException(
                "At least one contact channel (email, phone, toll-free phone, WhatsApp URL, chat URL, or website URL) is required",
                ENTITY_NAME,
                "channelrequired"
            );
        }
    }

    private void validateHttpUrl(String value, String label, String errorKey) {
        if (value != null && !HTTP_URL_PATTERN.matcher(value).matches()) {
            throw new BadRequestAlertException(label + " must start with http:// or https://", ENTITY_NAME, errorKey);
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
