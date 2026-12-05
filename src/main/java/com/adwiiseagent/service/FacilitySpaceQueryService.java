package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.domain.FacilitySpace_;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.criteria.FacilitySpaceCriteria;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import com.adwiiseagent.service.mapper.FacilitySpaceMapper;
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
public class FacilitySpaceQueryService extends QueryService<FacilitySpace> {

    private static final Logger LOG = LoggerFactory.getLogger(FacilitySpaceQueryService.class);
    private final FacilitySpaceRepository repository;
    private final FacilitySpaceMapper mapper;

    public FacilitySpaceQueryService(FacilitySpaceRepository repository, FacilitySpaceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<FacilitySpaceDTO> findByCriteria(FacilitySpaceCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        return repository.findAll(createSpecification(criteria), page).map(mapper::toDto);
    }

    public long countByCriteria(FacilitySpaceCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    protected Specification<FacilitySpace> createSpecification(FacilitySpaceCriteria criteria) {
        Specification<FacilitySpace> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), FacilitySpace_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), FacilitySpace_.tenantId) : null,
                    criteria.getName() != null ? buildStringSpecification(criteria.getName(), FacilitySpace_.name) : null,
                    criteria.getSlug() != null ? buildStringSpecification(criteria.getSlug(), FacilitySpace_.slug) : null,
                    criteria.getCapacity() != null ? buildRangeSpecification(criteria.getCapacity(), FacilitySpace_.capacity) : null,
                    criteria.getIsActive() != null ? buildSpecification(criteria.getIsActive(), FacilitySpace_.isActive) : null,
                    criteria.getIsPublic() != null ? buildSpecification(criteria.getIsPublic(), FacilitySpace_.isPublic) : null,
                    criteria.getSortOrder() != null ? buildRangeSpecification(criteria.getSortOrder(), FacilitySpace_.sortOrder) : null,
                    criteria.getSchoolFacilityId() != null
                        ? buildRangeSpecification(criteria.getSchoolFacilityId(), FacilitySpace_.schoolFacilityId)
                        : null,
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null
                );
        }
        return specification;
    }
}
