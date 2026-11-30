package com.adwiiseagent.service;

import com.adwiiseagent.domain.*;
import com.adwiiseagent.domain.ProfileStat;
import com.adwiiseagent.repository.ProfileStatRepository;
import com.adwiiseagent.service.criteria.ProfileStatCriteria;
import com.adwiiseagent.service.dto.ProfileStatDTO;
import com.adwiiseagent.service.mapper.ProfileStatMapper;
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
public class ProfileStatQueryService extends QueryService<ProfileStat> {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileStatQueryService.class);

    private final ProfileStatRepository profileStatRepository;
    private final ProfileStatMapper profileStatMapper;

    public ProfileStatQueryService(ProfileStatRepository profileStatRepository, ProfileStatMapper profileStatMapper) {
        this.profileStatRepository = profileStatRepository;
        this.profileStatMapper = profileStatMapper;
    }

    public Page<ProfileStatDTO> findByCriteria(ProfileStatCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ProfileStat> specification = createSpecification(criteria);
        return profileStatRepository.findAll(specification, page).map(profileStatMapper::toDto);
    }

    public long countByCriteria(ProfileStatCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<ProfileStat> specification = createSpecification(criteria);
        return profileStatRepository.count(specification);
    }

    protected Specification<ProfileStat> createSpecification(ProfileStatCriteria criteria) {
        Specification<ProfileStat> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), ProfileStat_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), ProfileStat_.tenantId) : null,
                    criteria.getPublicProfileId() != null
                        ? buildRangeSpecification(criteria.getPublicProfileId(), ProfileStat_.publicProfileId)
                        : null,
                    criteria.getStatLabel() != null ? buildStringSpecification(criteria.getStatLabel(), ProfileStat_.statLabel) : null,
                    criteria.getSeasonLabel() != null
                        ? buildStringSpecification(criteria.getSeasonLabel(), ProfileStat_.seasonLabel)
                        : null,
                    criteria.getDisplayOrder() != null
                        ? buildRangeSpecification(criteria.getDisplayOrder(), ProfileStat_.displayOrder)
                        : null,
                    criteria.getIsFeatured() != null ? buildSpecification(criteria.getIsFeatured(), ProfileStat_.isFeatured) : null,
                    criteria.getCreatedAt() != null ? buildRangeSpecification(criteria.getCreatedAt(), ProfileStat_.createdAt) : null,
                    criteria.getUpdatedAt() != null ? buildRangeSpecification(criteria.getUpdatedAt(), ProfileStat_.updatedAt) : null,
                    null
                );
        }
        return specification;
    }
}
