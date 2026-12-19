package com.adwiiseagent.service;

import com.adwiiseagent.domain.TenantVcard;
import com.adwiiseagent.domain.TenantVcard_;
import com.adwiiseagent.repository.TenantVcardRepository;
import com.adwiiseagent.service.criteria.TenantVcardCriteria;
import com.adwiiseagent.service.dto.TenantVcardDTO;
import com.adwiiseagent.service.mapper.TenantVcardMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TenantVcard} entities.
 */
@Service
@Transactional(readOnly = true)
public class TenantVcardQueryService extends QueryService<TenantVcard> {

    private final Logger log = LoggerFactory.getLogger(TenantVcardQueryService.class);

    private final TenantVcardRepository tenantVcardRepository;
    private final TenantVcardMapper tenantVcardMapper;

    public TenantVcardQueryService(TenantVcardRepository tenantVcardRepository, TenantVcardMapper tenantVcardMapper) {
        this.tenantVcardRepository = tenantVcardRepository;
        this.tenantVcardMapper = tenantVcardMapper;
    }

    public Page<TenantVcardDTO> findByCriteria(TenantVcardCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TenantVcard> specification = createSpecification(criteria);
        return tenantVcardRepository.findAll(specification, page).map(tenantVcardMapper::toDto);
    }

    public long countByCriteria(TenantVcardCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<TenantVcard> specification = createSpecification(criteria);
        return tenantVcardRepository.count(specification);
    }

    protected Specification<TenantVcard> createSpecification(TenantVcardCriteria criteria) {
        Specification<TenantVcard> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), TenantVcard_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), TenantVcard_.tenantId) : null,
                    criteria.getSlug() != null ? buildStringSpecification(criteria.getSlug(), TenantVcard_.slug) : null,
                    criteria.getIsPrimary() != null ? buildSpecification(criteria.getIsPrimary(), TenantVcard_.isPrimary) : null,
                    criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), TenantVcard_.isActive) : null,
                    criteria.getDisplayName() != null
                        ? buildStringSpecification(criteria.getDisplayName(), TenantVcard_.displayName)
                        : null,
                    criteria.getEmail() != null ? buildStringSpecification(criteria.getEmail(), TenantVcard_.email) : null
                );
        }
        return specification;
    }
}
