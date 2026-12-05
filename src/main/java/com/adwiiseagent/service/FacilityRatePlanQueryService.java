package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilityRatePlan;
import com.adwiiseagent.domain.FacilityRatePlan_;
import com.adwiiseagent.repository.FacilityRatePlanRepository;
import com.adwiiseagent.service.criteria.FacilityRatePlanCriteria;
import com.adwiiseagent.service.dto.FacilityRatePlanDTO;
import com.adwiiseagent.service.mapper.FacilityRatePlanMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

@Service
@Transactional(readOnly = true)
public class FacilityRatePlanQueryService extends QueryService<FacilityRatePlan> {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityRatePlanQueryService.class);
    private final FacilityRatePlanRepository repository;
    private final FacilityRatePlanMapper mapper;

    public FacilityRatePlanQueryService(FacilityRatePlanRepository repository, FacilityRatePlanMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<FacilityRatePlanDTO> findByCriteria(FacilityRatePlanCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        return repository.findAll(createSpecification(criteria), page).map(mapper::toDto);
    }

    public long countByCriteria(FacilityRatePlanCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    protected Specification<FacilityRatePlan> createSpecification(FacilityRatePlanCriteria criteria) {
        Specification<FacilityRatePlan> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilityRatePlan_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilityRatePlan_.tenantId) : null,
                    criteria.getFacilitySpaceId() != null
                        ? buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityRatePlan_.facilitySpaceId)
                        : null,
                    criteria.getRateType() != null ? buildStringSpecification(criteria.getRateType(), FacilityRatePlan_.rateType) : null,
                    criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), FacilityRatePlan_.isActive) : null,
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null
                );
        }
        return specification;
    }
}
