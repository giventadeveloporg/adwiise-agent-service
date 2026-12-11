package com.adwiiseagent.service;

import com.adwiiseagent.domain.ProfilePack;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfilePackRepository;
import com.adwiiseagent.repository.PublicProfileRepository;
import com.adwiiseagent.service.dto.ProfilePackDTO;
import com.adwiiseagent.service.mapper.ProfilePackMapper;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Profile pack catalog (ATHLETE, PHOTOGRAPHER, ...). Same rules as the retailer_type catalog:
 * a shared row has a null tenant, a tenant row adds a private option, and a code that a
 * public_profile uses cannot be renamed and is only deactivated on delete.
 */
@Service
@Transactional
public class ProfilePackService {

    private static final String ENTITY = "profilePack";
    private static final String DEFAULT_SITE_TYPE = "PERSONAL_PROFILE";

    private final ProfilePackRepository repository;
    private final ProfilePackMapper mapper;
    private final RosterCatalogGuard guard;
    private final PublicProfileRepository publicProfileRepository;
    private final SiteTypeCatalogLookup siteTypeCatalogLookup;

    public ProfilePackService(
        ProfilePackRepository repository,
        ProfilePackMapper mapper,
        RosterCatalogGuard guard,
        PublicProfileRepository publicProfileRepository,
        SiteTypeCatalogLookup siteTypeCatalogLookup
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.guard = guard;
        this.publicProfileRepository = publicProfileRepository;
        this.siteTypeCatalogLookup = siteTypeCatalogLookup;
    }

    public ProfilePackDTO save(ProfilePackDTO dto) {
        normalize(dto);
        guard.assertWrite(false, null, dto.getTenantId());
        assertCodeAvailable(dto.getCode(), dto.getTenantId(), null);
        ProfilePack entity = mapper.toEntity(dto);
        entity.setId(null);
        return mapper.toDto(repository.save(entity));
    }

    public ProfilePackDTO update(ProfilePackDTO dto) {
        normalize(dto);
        ProfilePack existing = repository
            .findById(dto.getId())
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY, "idnotfound"));
        guard.assertWrite(true, existing.getTenantId(), dto.getTenantId());
        if (!existing.getCode().equals(dto.getCode()) && isReferenced(existing)) {
            throw new BadRequestAlertException("This code is in use and cannot be renamed", ENTITY, "codeinuse");
        }
        assertCodeAvailable(dto.getCode(), dto.getTenantId(), existing.getId());
        ProfilePack entity = mapper.toEntity(dto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(existing.getCreatedAt());
        }
        return mapper.toDto(repository.save(entity));
    }

    public Optional<ProfilePackDTO> partialUpdate(ProfilePackDTO dto) {
        return repository
            .findById(dto.getId())
            .map(existing -> {
                String requestedTenant = dto.getTenantId() == null
                    ? existing.getTenantId()
                    : RosterCatalogGuard.normalizeTenant(dto.getTenantId());
                guard.assertWrite(true, existing.getTenantId(), requestedTenant);
                if (dto.getCode() != null) {
                    dto.setCode(RosterCatalogGuard.normalizeCode(dto.getCode()));
                }
                if (dto.getLabel() != null && dto.getLabel().isBlank()) {
                    throw new BadRequestAlertException("label is required", ENTITY, "labelrequired");
                }
                if (dto.getSiteTypeCode() != null) {
                    String parent = dto.getSiteTypeCode().trim().toUpperCase();
                    siteTypeCatalogLookup.requireAssignable(parent, requestedTenant);
                    dto.setSiteTypeCode(parent);
                }
                dto.setTenantId(requestedTenant);
                if (dto.getCode() != null && !existing.getCode().equals(dto.getCode()) && isReferenced(existing)) {
                    throw new BadRequestAlertException("This code is in use and cannot be renamed", ENTITY, "codeinuse");
                }
                if (dto.getCode() != null) {
                    assertCodeAvailable(dto.getCode(), requestedTenant, existing.getId());
                }
                mapper.partialUpdate(existing, dto);
                return mapper.toDto(repository.save(existing));
            });
    }

    @Transactional(readOnly = true)
    public Optional<ProfilePackDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    public void delete(Long id) {
        ProfilePack existing = repository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY, "idnotfound"));
        guard.assertWrite(true, existing.getTenantId(), existing.getTenantId());
        if (isReferenced(existing)) {
            existing.setIsActive(false);
            repository.save(existing);
            return;
        }
        repository.delete(existing);
    }

    private boolean isReferenced(ProfilePack existing) {
        return publicProfileRepository.existsByProfilePackCode(existing.getCode());
    }

    private void normalize(ProfilePackDTO dto) {
        dto.setTenantId(RosterCatalogGuard.normalizeTenant(dto.getTenantId()));
        dto.setCode(RosterCatalogGuard.normalizeCode(dto.getCode()));
        if (dto.getLabel() == null || dto.getLabel().isBlank()) {
            throw new BadRequestAlertException("label is required", ENTITY, "labelrequired");
        }
        dto.setLabel(dto.getLabel().trim());
        if (dto.getHint() != null) {
            dto.setHint(dto.getHint().trim());
        }
        dto.setDescription(RosterCatalogGuard.normalizeDescription(dto.getDescription()));
        if (dto.getSiteTypeCode() == null || dto.getSiteTypeCode().isBlank()) {
            dto.setSiteTypeCode(DEFAULT_SITE_TYPE);
        }
        dto.setSiteTypeCode(dto.getSiteTypeCode().trim().toUpperCase());
        siteTypeCatalogLookup.requireAssignable(dto.getSiteTypeCode(), dto.getTenantId());
        if (dto.getSortOrder() == null) {
            dto.setSortOrder(0);
        }
        if (dto.getIsActive() == null) {
            dto.setIsActive(true);
        }
    }

    private void assertCodeAvailable(String code, String tenantId, Long excludeId) {
        Optional<ProfilePack> found = tenantId == null
            ? repository.findByCodeAndTenantIdIsNull(code)
            : repository.findByCodeAndTenantId(code, tenantId);
        if (found.isPresent() && (excludeId == null || !found.orElseThrow().getId().equals(excludeId))) {
            throw new BadRequestAlertException("A catalog row with this code already exists", ENTITY, "codeexists");
        }
    }
}
