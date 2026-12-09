package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.domain.FacilitySpace_;
import com.adwiiseagent.repository.FacilitySpaceAmenityRepository;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.criteria.FacilitySpaceCriteria;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import com.adwiiseagent.service.mapper.FacilitySpaceMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
    private final FacilitySpaceAmenityRepository spaceAmenityRepository;

    public FacilitySpaceQueryService(
        FacilitySpaceRepository repository,
        FacilitySpaceMapper mapper,
        FacilitySpaceAmenityRepository spaceAmenityRepository
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.spaceAmenityRepository = spaceAmenityRepository;
    }

    public Page<FacilitySpaceDTO> findByCriteria(FacilitySpaceCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        Page<FacilitySpace> entities = repository.findAll(createSpecification(criteria), page);
        Map<Long, List<String>> amenitiesBySpace = loadAmenityCodes(
            entities.getContent().stream().map(FacilitySpace::getId).collect(Collectors.toList())
        );
        return entities.map(entity -> {
            FacilitySpaceDTO dto = mapper.toDto(entity);
            dto.setAmenityCodes(amenitiesBySpace.getOrDefault(entity.getId(), List.of()));
            return dto;
        });
    }

    public long countByCriteria(FacilitySpaceCriteria criteria) {
        return repository.count(createSpecification(criteria));
    }

    private Map<Long, List<String>> loadAmenityCodes(List<Long> spaceIds) {
        Map<Long, List<String>> result = new HashMap<>();
        if (spaceIds == null || spaceIds.isEmpty()) {
            return result;
        }
        for (Object[] row : spaceAmenityRepository.findAmenityCodesBySpaceIds(spaceIds)) {
            Long spaceId = (Long) row[0];
            String code = (String) row[1];
            result.computeIfAbsent(spaceId, id -> new ArrayList<>()).add(code);
        }
        return result;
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
