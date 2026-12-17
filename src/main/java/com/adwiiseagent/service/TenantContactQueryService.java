package com.adwiiseagent.service;

import com.adwiiseagent.domain.TenantContact;
import com.adwiiseagent.domain.TenantContact_;
import com.adwiiseagent.repository.TenantContactRepository;
import com.adwiiseagent.service.criteria.TenantContactCriteria;
import com.adwiiseagent.service.dto.TenantContactDTO;
import com.adwiiseagent.service.mapper.TenantContactMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TenantContact} entities in the database.
 */
@Service
@Transactional(readOnly = true)
public class TenantContactQueryService extends QueryService<TenantContact> {

    private final Logger log = LoggerFactory.getLogger(TenantContactQueryService.class);

    private final TenantContactRepository tenantContactRepository;
    private final TenantContactMapper tenantContactMapper;

    public TenantContactQueryService(TenantContactRepository tenantContactRepository, TenantContactMapper tenantContactMapper) {
        this.tenantContactRepository = tenantContactRepository;
        this.tenantContactMapper = tenantContactMapper;
    }

    @Transactional(readOnly = true)
    public Page<TenantContactDTO> findByCriteria(TenantContactCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TenantContact> specification = createSpecification(criteria);
        return tenantContactRepository.findAll(specification, page).map(tenantContactMapper::toDto);
    }

    @Transactional(readOnly = true)
    public long countByCriteria(TenantContactCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<TenantContact> specification = createSpecification(criteria);
        return tenantContactRepository.count(specification);
    }

    protected Specification<TenantContact> createSpecification(TenantContactCriteria criteria) {
        Specification<TenantContact> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), TenantContact_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), TenantContact_.tenantId) : null,
                    criteria.getDepartmentName() != null
                        ? buildStringSpecification(criteria.getDepartmentName(), TenantContact_.departmentName)
                        : null,
                    criteria.getContactType() != null
                        ? buildStringSpecification(criteria.getContactType(), TenantContact_.contactType)
                        : null,
                    criteria.getEmail() != null ? buildStringSpecification(criteria.getEmail(), TenantContact_.email) : null,
                    criteria.getPhone() != null ? buildStringSpecification(criteria.getPhone(), TenantContact_.phone) : null,
                    criteria.getIsPublic() != null ? buildSpecification(criteria.getIsPublic(), TenantContact_.isPublic) : null,
                    criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), TenantContact_.isActive) : null,
                    criteria.getPriorityRanking() != null
                        ? buildRangeSpecification(criteria.getPriorityRanking(), TenantContact_.priorityRanking)
                        : null
                );
        }
        return specification;
    }
}
