package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilityBlackout;
import com.adwiiseagent.domain.FacilityBlackout_;
import com.adwiiseagent.repository.FacilityBlackoutRepository;
import com.adwiiseagent.service.criteria.FacilityBlackoutCriteria;
import com.adwiiseagent.service.dto.FacilityBlackoutDTO;
import com.adwiiseagent.service.mapper.FacilityBlackoutMapper;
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
public class FacilityBlackoutQueryService extends QueryService<FacilityBlackout> {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityBlackoutQueryService.class);
    private final FacilityBlackoutRepository repository;
    private final FacilityBlackoutMapper mapper;

    public FacilityBlackoutQueryService(FacilityBlackoutRepository repository, FacilityBlackoutMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<FacilityBlackoutDTO> findByCriteria(FacilityBlackoutCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        return repository.findAll(createSpecification(criteria), page).map(mapper::toDto);
    }

    public long countByCriteria(FacilityBlackoutCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    protected Specification<FacilityBlackout> createSpecification(FacilityBlackoutCriteria criteria) {
        Specification<FacilityBlackout> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilityBlackout_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilityBlackout_.tenantId) : null,
                    criteria.getFacilitySpaceId() != null
                        ? buildRangeSpecification(criteria.getFacilitySpaceId(), FacilityBlackout_.facilitySpaceId)
                        : null,
                    criteria.getStartAt() != null ? buildRangeSpecification(criteria.getStartAt(), FacilityBlackout_.startAt) : null,
                    criteria.getEndAt() != null ? buildRangeSpecification(criteria.getEndAt(), FacilityBlackout_.endAt) : null,
                    criteria.getAllDay() != null ? buildSpecification(criteria.getAllDay(), FacilityBlackout_.allDay) : null,
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null
                );
        }
        return specification;
    }
}
