package com.adwiiseagent.service;

import com.adwiiseagent.domain.*;
import com.adwiiseagent.domain.ProfileAppointment;
import com.adwiiseagent.repository.ProfileAppointmentRepository;
import com.adwiiseagent.service.criteria.ProfileAppointmentCriteria;
import com.adwiiseagent.service.dto.ProfileAppointmentDTO;
import com.adwiiseagent.service.mapper.ProfileAppointmentMapper;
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
public class ProfileAppointmentQueryService extends QueryService<ProfileAppointment> {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileAppointmentQueryService.class);

    private final ProfileAppointmentRepository profileAppointmentRepository;
    private final ProfileAppointmentMapper profileAppointmentMapper;

    public ProfileAppointmentQueryService(
        ProfileAppointmentRepository profileAppointmentRepository,
        ProfileAppointmentMapper profileAppointmentMapper
    ) {
        this.profileAppointmentRepository = profileAppointmentRepository;
        this.profileAppointmentMapper = profileAppointmentMapper;
    }

    public Page<ProfileAppointmentDTO> findByCriteria(ProfileAppointmentCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ProfileAppointment> specification = createSpecification(criteria);
        return profileAppointmentRepository.findAll(specification, page).map(profileAppointmentMapper::toDto);
    }

    public long countByCriteria(ProfileAppointmentCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<ProfileAppointment> specification = createSpecification(criteria);
        return profileAppointmentRepository.count(specification);
    }

    protected Specification<ProfileAppointment> createSpecification(ProfileAppointmentCriteria criteria) {
        Specification<ProfileAppointment> specification = Specification.where(null);
        if (criteria != null) {
            specification =
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                    criteria.getId() != null ? buildRangeSpecification(criteria.getId(), ProfileAppointment_.id) : null,
                    criteria.getTenantId() != null ? buildStringSpecification(criteria.getTenantId(), ProfileAppointment_.tenantId) : null,
                    criteria.getPublicProfileId() != null
                        ? buildRangeSpecification(criteria.getPublicProfileId(), ProfileAppointment_.publicProfileId)
                        : null,
                    criteria.getProfileServiceId() != null
                        ? buildRangeSpecification(criteria.getProfileServiceId(), ProfileAppointment_.profileServiceId)
                        : null,
                    criteria.getSource() != null ? buildStringSpecification(criteria.getSource(), ProfileAppointment_.source) : null,
                    criteria.getStatus() != null ? buildStringSpecification(criteria.getStatus(), ProfileAppointment_.status) : null,
                    criteria.getInviteeEmail() != null
                        ? buildStringSpecification(criteria.getInviteeEmail(), ProfileAppointment_.inviteeEmail)
                        : null,
                    criteria.getInviteeName() != null
                        ? buildStringSpecification(criteria.getInviteeName(), ProfileAppointment_.inviteeName)
                        : null,
                    criteria.getEventTypeName() != null
                        ? buildStringSpecification(criteria.getEventTypeName(), ProfileAppointment_.eventTypeName)
                        : null,
                    criteria.getStartAt() != null ? buildRangeSpecification(criteria.getStartAt(), ProfileAppointment_.startAt) : null,
                    criteria.getEndAt() != null ? buildRangeSpecification(criteria.getEndAt(), ProfileAppointment_.endAt) : null,
                    criteria.getCreatedAt() != null
                        ? buildRangeSpecification(criteria.getCreatedAt(), ProfileAppointment_.createdAt)
                        : null,
                    criteria.getUpdatedAt() != null
                        ? buildRangeSpecification(criteria.getUpdatedAt(), ProfileAppointment_.updatedAt)
                        : null,
                    null
                );
        }
        return specification;
    }
}
