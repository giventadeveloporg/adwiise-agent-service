package com.adwiiseagent.service;

import com.adwiiseagent.domain.TenantClientTestimonial;
import com.adwiiseagent.domain.TenantClientTestimonial_;
import com.adwiiseagent.repository.TenantClientTestimonialRepository;
import com.adwiiseagent.service.criteria.TenantClientTestimonialCriteria;
import com.adwiiseagent.service.dto.TenantClientTestimonialDTO;
import com.adwiiseagent.service.mapper.TenantClientTestimonialMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TenantClientTestimonial} entities in the database.
 */
@Service
@Transactional(readOnly = true)
public class TenantClientTestimonialQueryService extends QueryService<TenantClientTestimonial> {

    private final Logger log = LoggerFactory.getLogger(TenantClientTestimonialQueryService.class);

    private final TenantClientTestimonialRepository tenantClientTestimonialRepository;
    private final TenantClientTestimonialMapper tenantClientTestimonialMapper;

    public TenantClientTestimonialQueryService(
        TenantClientTestimonialRepository tenantClientTestimonialRepository,
        TenantClientTestimonialMapper tenantClientTestimonialMapper
    ) {
        this.tenantClientTestimonialRepository = tenantClientTestimonialRepository;
        this.tenantClientTestimonialMapper = tenantClientTestimonialMapper;
    }

    @Transactional(readOnly = true)
    public Page<TenantClientTestimonialDTO> findByCriteria(TenantClientTestimonialCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TenantClientTestimonial> specification = createSpecification(criteria);
        return tenantClientTestimonialRepository.findAll(specification, page).map(tenantClientTestimonialMapper::toDto);
    }

    @Transactional(readOnly = true)
    public long countByCriteria(TenantClientTestimonialCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<TenantClientTestimonial> specification = createSpecification(criteria);
        return tenantClientTestimonialRepository.count(specification);
    }

    protected Specification<TenantClientTestimonial> createSpecification(TenantClientTestimonialCriteria criteria) {
        Specification<TenantClientTestimonial> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), TenantClientTestimonial_.id) : null,
                    criteria.getTenantId() != null
                        ? buildStringSpecification(criteria.getTenantId(), TenantClientTestimonial_.tenantId)
                        : null,
                    criteria.getClientName() != null
                        ? buildStringSpecification(criteria.getClientName(), TenantClientTestimonial_.clientName)
                        : null,
                    criteria.getServiceFocus() != null
                        ? buildStringSpecification(criteria.getServiceFocus(), TenantClientTestimonial_.serviceFocus)
                        : null,
                    criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), TenantClientTestimonial_.isActive) : null,
                    criteria.getIsFeatured() != null
                        ? buildSpecification(criteria.getIsFeatured(), TenantClientTestimonial_.isFeatured)
                        : null,
                    criteria.getPriorityRanking() != null
                        ? buildRangeSpecification(criteria.getPriorityRanking(), TenantClientTestimonial_.priorityRanking)
                        : null
                );
        }
        return specification;
    }
}
