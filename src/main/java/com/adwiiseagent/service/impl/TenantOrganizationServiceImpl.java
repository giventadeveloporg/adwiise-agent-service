package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.SatelliteDomain;
import com.adwiiseagent.domain.TenantOrganization;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.SatelliteDomainRepository;
import com.adwiiseagent.repository.TenantOnboardingRequestRepository;
import com.adwiiseagent.repository.TenantOrganizationRepository;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.service.SatelliteDomainService;
import com.adwiiseagent.service.TenantOrganizationService;
import com.adwiiseagent.service.dto.OrganizationWebsiteDTO;
import com.adwiiseagent.service.dto.OrganizationWebsitesDTO;
import com.adwiiseagent.service.dto.TenantOrganizationDTO;
import com.adwiiseagent.service.dto.TenantWebsiteSummaryDTO;
import com.adwiiseagent.service.mapper.TenantOrganizationMapper;
import com.adwiiseagent.service.validation.TenantOrganizationProfileValidator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service Implementation for managing {@link com.adwiiseagent.domain.TenantOrganization}.
 */
@Service
@Transactional
public class TenantOrganizationServiceImpl implements TenantOrganizationService {

    private final Logger log = LoggerFactory.getLogger(TenantOrganizationServiceImpl.class);

    private final TenantOrganizationRepository tenantOrganizationRepository;

    private final TenantSettingsRepository tenantSettingsRepository;

    private final TenantOrganizationMapper tenantOrganizationMapper;

    private final TenantOrganizationProfileValidator tenantOrganizationProfileValidator;

    private final SatelliteDomainService satelliteDomainService;

    private final SatelliteDomainRepository satelliteDomainRepository;

    private final TenantOnboardingRequestRepository tenantOnboardingRequestRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TenantOrganizationServiceImpl(
        TenantOrganizationRepository tenantOrganizationRepository,
        TenantSettingsRepository tenantSettingsRepository,
        TenantOrganizationMapper tenantOrganizationMapper,
        TenantOrganizationProfileValidator tenantOrganizationProfileValidator,
        SatelliteDomainService satelliteDomainService,
        SatelliteDomainRepository satelliteDomainRepository,
        TenantOnboardingRequestRepository tenantOnboardingRequestRepository
    ) {
        this.tenantOrganizationRepository = tenantOrganizationRepository;
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.tenantOrganizationMapper = tenantOrganizationMapper;
        this.tenantOrganizationProfileValidator = tenantOrganizationProfileValidator;
        this.satelliteDomainService = satelliteDomainService;
        this.satelliteDomainRepository = satelliteDomainRepository;
        this.tenantOnboardingRequestRepository = tenantOnboardingRequestRepository;
    }

    @Override
    public TenantOrganizationDTO save(TenantOrganizationDTO tenantOrganizationDTO) {
        log.debug("Request to save TenantOrganization : {}", tenantOrganizationDTO);
        tenantOrganizationProfileValidator.validateAndNormalize(tenantOrganizationDTO);
        requireUniqueOrganizationName(tenantOrganizationDTO);
        requireUniqueDomain(tenantOrganizationDTO);
        TenantOrganization tenantOrganization = tenantOrganizationMapper.toEntity(tenantOrganizationDTO);
        tenantOrganization = tenantOrganizationRepository.save(tenantOrganization);
        return decorate(tenantOrganizationMapper.toDto(tenantOrganization));
    }

    @Override
    public TenantOrganizationDTO update(TenantOrganizationDTO tenantOrganizationDTO) {
        log.debug("Request to update TenantOrganization : {}", tenantOrganizationDTO);
        tenantOrganizationProfileValidator.validateAndNormalize(tenantOrganizationDTO);
        requireUniqueOrganizationName(tenantOrganizationDTO);
        requireUniqueDomain(tenantOrganizationDTO);
        keepStoredSuspensionWhenOmitted(tenantOrganizationDTO);
        TenantOrganization tenantOrganization = tenantOrganizationMapper.toEntity(tenantOrganizationDTO);
        tenantOrganization = tenantOrganizationRepository.save(tenantOrganization);
        return decorate(tenantOrganizationMapper.toDto(tenantOrganization));
    }

    /**
     * A full PUT that leaves out the suspension fields must not lift a suspension a platform
     * super admin set. Copy the stored values onto the DTO for any field it omits.
     */
    private void keepStoredSuspensionWhenOmitted(TenantOrganizationDTO dto) {
        if (dto.getId() == null) {
            return;
        }
        tenantOrganizationRepository
            .findById(dto.getId())
            .ifPresent(stored -> {
                if (dto.getWebsiteSuspended() == null) {
                    dto.setWebsiteSuspended(stored.getWebsiteSuspended());
                }
                if (dto.getDashboardSuspended() == null) {
                    dto.setDashboardSuspended(stored.getDashboardSuspended());
                }
                if (dto.getSuspensionReason() == null) {
                    dto.setSuspensionReason(stored.getSuspensionReason());
                }
                if (dto.getSuspendedAt() == null) {
                    dto.setSuspendedAt(stored.getSuspendedAt());
                }
            });
    }

    @Override
    public Optional<TenantOrganizationDTO> partialUpdate(TenantOrganizationDTO tenantOrganizationDTO) {
        log.debug("Request to partially update TenantOrganization : {}", tenantOrganizationDTO);
        tenantOrganizationProfileValidator.validatePresentFields(tenantOrganizationDTO);

        return tenantOrganizationRepository
            .findById(tenantOrganizationDTO.getId())
            .map(existingTenantOrganization -> {
                tenantOrganizationMapper.partialUpdate(existingTenantOrganization, tenantOrganizationDTO);
                tenantOrganizationProfileValidator.applyPartialNullableFields(existingTenantOrganization, tenantOrganizationDTO);
                tenantOrganizationProfileValidator.validateEntityFields(existingTenantOrganization);
                if (existingTenantOrganization.getOrganizationName() != null) {
                    existingTenantOrganization.setOrganizationName(existingTenantOrganization.getOrganizationName().trim());
                }
                requireUniqueOrganizationName(existingTenantOrganization.getOrganizationName(), existingTenantOrganization.getId());
                if (tenantOrganizationDTO.getDomain() != null) {
                    String domain = tenantOrganizationDTO.getDomain().trim();
                    existingTenantOrganization.setDomain(domain.isEmpty() ? null : domain);
                }
                requireUniqueDomain(existingTenantOrganization.getDomain(), existingTenantOrganization.getId());

                return existingTenantOrganization;
            })
            .map(tenantOrganizationRepository::save)
            .map(tenantOrganizationMapper::toDto)
            .map(this::decorate);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TenantOrganizationDTO> findAll(Pageable pageable) {
        log.debug("Request to get all TenantOrganizations");
        Page<TenantOrganizationDTO> page = tenantOrganizationRepository.findAll(pageable).map(tenantOrganizationMapper::toDto);
        decorate(page.getContent());
        return page;
    }

    /**
     *  Get all the tenantOrganizations where TenantSettings is {@code null}.
     *  @return the list of entities.
     */
    /* @Transactional(readOnly = true)
    public List<TenantOrganizationDTO> findAllWhereTenantSettingsIsNull() {
        log.debug("Request to get all tenantOrganizations where TenantSettings is null");
        return StreamSupport
            .stream(tenantOrganizationRepository.findAll().spliterator(), false)
            .filter(tenantOrganization -> tenantOrganization.getTenantSettings() == null)
            .map(tenantOrganizationMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }*/

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantOrganizationDTO> findOne(Long id) {
        log.debug("Request to get TenantOrganization : {}", id);
        if (id == null || !organizationRowExists(id)) {
            evictOrganizationCache(id);
            return Optional.empty();
        }
        return tenantOrganizationRepository.findById(id).map(tenantOrganizationMapper::toDto).map(this::decorate);
    }

    /**
     * The local profile keeps a read-write second-level cache. A delete can commit in the
     * database while a concurrent read puts the old entity back into that cache, so
     * {@code findById} still returns an organization the list no longer contains.
     * A native count reads the table and bypasses that cache.
     */
    private boolean organizationRowExists(Long id) {
        Number count = (Number) entityManager
            .createNativeQuery("SELECT COUNT(*) FROM public.tenant_organization WHERE id = :id")
            .setParameter("id", id)
            .getSingleResult();
        return count != null && count.longValue() > 0;
    }

    private void evictOrganizationCache(Long id) {
        if (id == null) {
            return;
        }
        entityManager.getEntityManagerFactory().getCache().evict(TenantOrganization.class, id);
    }

    private TenantOrganizationDTO decorate(TenantOrganizationDTO dto) {
        if (dto == null) {
            return null;
        }
        decorate(List.of(dto));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TenantOrganizationDTO> searchWorkspace(
        String query,
        Boolean isActive,
        Boolean suspended,
        Boolean hasTenantId,
        String siteType,
        Pageable pageable
    ) {
        String trimmed = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        if (trimmed.startsWith("https://")) {
            trimmed = trimmed.substring("https://".length());
        } else if (trimmed.startsWith("http://")) {
            trimmed = trimmed.substring("http://".length());
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        String escaped = trimmed.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        String pattern = "%" + escaped + "%";
        String prefix = escaped + "%";
        String active = isActive == null ? "" : isActive.toString();
        String suspendedFilter = suspended == null ? "" : suspended.toString();
        String tenantIdFilter = hasTenantId == null ? "" : hasTenantId.toString();
        String site = siteType == null ? "" : siteType.trim();

        long total = tenantOrganizationRepository.countWorkspaceOrganizations(pattern, active, suspendedFilter, tenantIdFilter, site);
        if (total == 0) {
            return new org.springframework.data.domain.PageImpl<>(List.of(), pageable, 0);
        }
        List<Long> ids = tenantOrganizationRepository.searchWorkspaceOrganizationIds(
            pattern,
            trimmed,
            prefix,
            active,
            suspendedFilter,
            tenantIdFilter,
            site,
            pageable.getPageSize(),
            pageable.getOffset()
        );
        Map<Long, TenantOrganization> byId = new HashMap<>();
        for (TenantOrganization organization : tenantOrganizationRepository.findAllById(ids)) {
            byId.put(organization.getId(), organization);
        }
        List<TenantOrganizationDTO> rows = new ArrayList<>();
        for (Long id : ids) {
            TenantOrganization organization = byId.get(id);
            if (organization != null) rows.add(tenantOrganizationMapper.toDto(organization));
        }
        decorate(rows);
        return new org.springframework.data.domain.PageImpl<>(rows, pageable, total);
    }

    @Override
    public void attachWebsiteTenantIds(List<TenantOrganizationDTO> organizations) {
        decorate(organizations);
    }

    private void decorate(List<TenantOrganizationDTO> dtos) {
        List<Long> ids = dtos.stream().map(TenantOrganizationDTO::getId).filter(id -> id != null).toList();
        Map<Long, List<String>> tenantIds = new HashMap<>();
        Set<String> allTenantIds = new LinkedHashSet<>();
        if (!ids.isEmpty()) {
            for (Object[] row : tenantSettingsRepository.findTenantIdsByOrganizationIds(ids)) {
                Long organizationId = (Long) row[0];
                String tenantId = (String) row[1];
                tenantIds.computeIfAbsent(organizationId, key -> new ArrayList<>()).add(tenantId);
                if (tenantId != null && !tenantId.isEmpty()) {
                    allTenantIds.add(tenantId);
                }
            }
        }
        Map<String, List<TenantWebsiteSummaryDTO>> sitesByTenantId = new HashMap<>();
        if (!allTenantIds.isEmpty()) {
            List<SatelliteDomain> satellites = new ArrayList<>(satelliteDomainRepository.findAllByTenantIdIn(allTenantIds));
            satellites.sort(
                Comparator
                    .comparing((SatelliteDomain sd) -> !Boolean.TRUE.equals(sd.getEnabled()))
                    .thenComparing(SatelliteDomain::getHostname, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(SatelliteDomain::getId, Comparator.nullsLast(Long::compareTo))
            );
            for (SatelliteDomain sd : satellites) {
                String tid = sd.getTenantId();
                if (tid == null || tid.isEmpty()) continue;
                sitesByTenantId
                    .computeIfAbsent(tid, key -> new ArrayList<>())
                    .add(new TenantWebsiteSummaryDTO(tid, sd.getHostname(), sd.getDomain(), sd.getDisplayName(), sd.getEnabled()));
            }
        }
        for (TenantOrganizationDTO dto : dtos) {
            List<String> orgTenantIds = tenantIds.getOrDefault(dto.getId(), List.of());
            dto.setWebsiteTenantIds(orgTenantIds);
            List<TenantWebsiteSummaryDTO> orgSites = new ArrayList<>();
            for (String tid : orgTenantIds) {
                List<TenantWebsiteSummaryDTO> matched = sitesByTenantId.get(tid);
                if (matched != null) {
                    orgSites.addAll(matched);
                }
            }
            dto.setWebsiteSites(orgSites);
        }
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete TenantOrganization : {}", id);
        tenantOrganizationRepository
            .findById(id)
            .ifPresent(org -> {
                for (TenantOrganization child : tenantOrganizationRepository.findByParentOrganizationId(id)) {
                    child.setParentOrganization(null);
                    tenantOrganizationRepository.save(child);
                }
                for (TenantSettings site : tenantSettingsRepository.findByTenantOrganizationId(id)) {
                    satelliteDomainService.releaseForOrganization(site.getTenantId(), org.getDomain(), org.getWebsiteUrl());
                    tenantOnboardingRequestRepository.releaseAssignedTenantId(site.getTenantId());
                }
            });
        tenantOrganizationRepository.deleteById(id);
        entityManager.flush();
        evictOrganizationCache(id);
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationWebsitesDTO findWebsites(Long organizationId) {
        TenantOrganization viewed = tenantOrganizationRepository
            .findById(organizationId)
            .orElseThrow(() -> new BadRequestAlertException("Organization not found", "tenantOrganization", "idnotfound"));
        TenantOrganization client = viewed.getParentOrganization() != null ? viewed.getParentOrganization() : viewed;
        OrganizationWebsitesDTO result = new OrganizationWebsitesDTO();
        result.setClient(decorate(tenantOrganizationMapper.toDto(client)));
        result.setViewedIsClient(viewed.getParentOrganization() == null);
        List<TenantOrganizationDTO> websites = tenantOrganizationRepository
            .findByParentOrganizationId(client.getId())
            .stream()
            .map(tenantOrganizationMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
        decorate(websites);
        result.setWebsites(websites);
        List<OrganizationWebsiteDTO> settingsWebsites = new ArrayList<>();
        for (TenantSettings site : tenantSettingsRepository.findByTenantOrganizationId(viewed.getId())) {
            OrganizationWebsiteDTO row = new OrganizationWebsiteDTO();
            row.setSettingsId(site.getId());
            row.setTenantId(site.getTenantId());
            row.setOrganizationId(viewed.getId());
            settingsWebsites.add(row);
        }
        result.setSettingsWebsites(settingsWebsites);
        return result;
    }

    @Override
    public TenantOrganizationDTO assignParent(Long organizationId, Long parentOrganizationId) {
        TenantOrganization organization = tenantOrganizationRepository
            .findById(organizationId)
            .orElseThrow(() -> new BadRequestAlertException("Organization not found", "tenantOrganization", "idnotfound"));
        if (parentOrganizationId == null) {
            organization.setParentOrganization(null);
            return decorate(tenantOrganizationMapper.toDto(tenantOrganizationRepository.save(organization)));
        }
        if (parentOrganizationId.equals(organizationId)) {
            throw new BadRequestAlertException("An organization cannot be its own website", "tenantOrganization", "ownparent");
        }
        TenantOrganization parent = tenantOrganizationRepository
            .findById(parentOrganizationId)
            .orElseThrow(() -> new BadRequestAlertException("Client organization not found", "tenantOrganization", "parentnotfound"));
        if (parent.getParentOrganization() != null) {
            throw new BadRequestAlertException(
                "Websites belong to one client organization. Choose the client, not another website.",
                "tenantOrganization",
                "parentiswebsite"
            );
        }
        if (tenantOrganizationRepository.countByParentOrganizationId(organizationId) > 0) {
            throw new BadRequestAlertException(
                "This organization already owns websites, so it cannot be moved under another organization.",
                "tenantOrganization",
                "clienthaswebsites"
            );
        }
        organization.setParentOrganization(parent);
        return decorate(tenantOrganizationMapper.toDto(tenantOrganizationRepository.save(organization)));
    }

    private void requireUniqueDomain(TenantOrganizationDTO tenantOrganizationDTO) {
        if (!StringUtils.hasText(tenantOrganizationDTO.getDomain())) {
            tenantOrganizationDTO.setDomain(null);
            return;
        }
        requireUniqueDomain(tenantOrganizationDTO.getDomain(), tenantOrganizationDTO.getId());
    }

    private void requireUniqueDomain(String domain, Long excludeId) {
        if (!StringUtils.hasText(domain)) {
            return;
        }
        String trimmed = domain.trim();
        Long otherThan = excludeId == null ? -1L : excludeId;
        if (tenantOrganizationRepository.existsByDomainIgnoreCaseAndIdNot(trimmed, otherThan)) {
            throw new BadRequestAlertException(
                "An organization with this domain already exists. Use a different domain or leave Domain empty.",
                "tenantOrganization",
                "domainexists"
            );
        }
    }

    private void requireUniqueOrganizationName(TenantOrganizationDTO tenantOrganizationDTO) {
        if (tenantOrganizationDTO.getOrganizationName() != null) {
            tenantOrganizationDTO.setOrganizationName(tenantOrganizationDTO.getOrganizationName().trim());
        }
        requireUniqueOrganizationName(tenantOrganizationDTO.getOrganizationName(), tenantOrganizationDTO.getId());
    }

    private void requireUniqueOrganizationName(String organizationName, Long excludeId) {
        if (!StringUtils.hasText(organizationName)) {
            throw new BadRequestAlertException("Organization name is required", "tenantOrganization", "organizationnamerequired");
        }
        String trimmed = organizationName.trim();
        Long otherThan = excludeId == null ? -1L : excludeId;
        if (tenantOrganizationRepository.existsByOrganizationNameIgnoreCaseAndIdNot(trimmed, otherThan)) {
            throw new BadRequestAlertException(
                "An organization named " + trimmed + " already exists",
                "tenantOrganization",
                "organizationnameexists"
            );
        }
    }
}
