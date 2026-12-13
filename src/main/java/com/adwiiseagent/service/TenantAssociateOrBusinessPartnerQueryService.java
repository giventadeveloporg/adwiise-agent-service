package com.adwiiseagent.service;

import com.adwiiseagent.domain.TenantAssociateOrBusinessPartner;
import com.adwiiseagent.domain.TenantAssociateOrBusinessPartner_;
import com.adwiiseagent.repository.TenantAssociateOrBusinessPartnerRepository;
import com.adwiiseagent.service.criteria.TenantAssociateOrBusinessPartnerCriteria;
import com.adwiiseagent.service.dto.TenantAssociateOrBusinessPartnerDTO;
import com.adwiiseagent.service.mapper.TenantAssociateOrBusinessPartnerMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TenantAssociateOrBusinessPartner} entities in the database.
 */
@Service
@Transactional(readOnly = true)
public class TenantAssociateOrBusinessPartnerQueryService extends QueryService<TenantAssociateOrBusinessPartner> {

    private final Logger log = LoggerFactory.getLogger(TenantAssociateOrBusinessPartnerQueryService.class);

    private final TenantAssociateOrBusinessPartnerRepository tenantAssociateOrBusinessPartnerRepository;
    private final TenantAssociateOrBusinessPartnerMapper tenantAssociateOrBusinessPartnerMapper;

    public TenantAssociateOrBusinessPartnerQueryService(
        TenantAssociateOrBusinessPartnerRepository tenantAssociateOrBusinessPartnerRepository,
        TenantAssociateOrBusinessPartnerMapper tenantAssociateOrBusinessPartnerMapper
    ) {
        this.tenantAssociateOrBusinessPartnerRepository = tenantAssociateOrBusinessPartnerRepository;
        this.tenantAssociateOrBusinessPartnerMapper = tenantAssociateOrBusinessPartnerMapper;
    }

    @Transactional(readOnly = true)
    public Page<TenantAssociateOrBusinessPartnerDTO> findByCriteria(TenantAssociateOrBusinessPartnerCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TenantAssociateOrBusinessPartner> specification = createSpecification(criteria);
        return tenantAssociateOrBusinessPartnerRepository.findAll(specification, page).map(tenantAssociateOrBusinessPartnerMapper::toDto);
    }

    @Transactional(readOnly = true)
    public long countByCriteria(TenantAssociateOrBusinessPartnerCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<TenantAssociateOrBusinessPartner> specification = createSpecification(criteria);
        return tenantAssociateOrBusinessPartnerRepository.count(specification);
    }

    protected Specification<TenantAssociateOrBusinessPartner> createSpecification(TenantAssociateOrBusinessPartnerCriteria criteria) {
        Specification<TenantAssociateOrBusinessPartner> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), TenantAssociateOrBusinessPartner_.id) : null,
                    criteria.getTenantId() != null
                        ? buildStringSpecification(criteria.getTenantId(), TenantAssociateOrBusinessPartner_.tenantId)
                        : null,
                    criteria.getName() != null
                        ? buildStringSpecification(criteria.getName(), TenantAssociateOrBusinessPartner_.name)
                        : null,
                    criteria.getAssociateOrBusinessPartnerType() != null
                        ? buildStringSpecification(
                            criteria.getAssociateOrBusinessPartnerType(),
                            TenantAssociateOrBusinessPartner_.associateOrBusinessPartnerType
                        )
                        : null,
                    criteria.getIsActive() != null
                        ? buildSpecification(criteria.getIsActive(), TenantAssociateOrBusinessPartner_.isActive)
                        : null,
                    criteria.getPriorityRanking() != null
                        ? buildRangeSpecification(criteria.getPriorityRanking(), TenantAssociateOrBusinessPartner_.priorityRanking)
                        : null
                );
        }
        return specification;
    }
}
