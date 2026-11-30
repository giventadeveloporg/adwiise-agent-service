package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.ProfileAppointment;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfileAppointmentRepository;
import com.adwiiseagent.repository.PublicProfileRepository;
import com.adwiiseagent.service.ProfileAppointmentService;
import com.adwiiseagent.service.dto.ProfileAppointmentDTO;
import com.adwiiseagent.service.mapper.ProfileAppointmentMapper;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProfileAppointmentServiceImpl implements ProfileAppointmentService {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileAppointmentServiceImpl.class);
    private static final String ENTITY_NAME = "profileAppointment";

    public static final Set<String> STATUSES = Set.of("SCHEDULED", "RESCHEDULED", "CANCELLED", "COMPLETED", "NO_SHOW");

    private final ProfileAppointmentRepository profileAppointmentRepository;
    private final ProfileAppointmentMapper profileAppointmentMapper;
    private final PublicProfileRepository publicProfileRepository;

    public ProfileAppointmentServiceImpl(
        ProfileAppointmentRepository profileAppointmentRepository,
        ProfileAppointmentMapper profileAppointmentMapper,
        PublicProfileRepository publicProfileRepository
    ) {
        this.profileAppointmentRepository = profileAppointmentRepository;
        this.profileAppointmentMapper = profileAppointmentMapper;
        this.publicProfileRepository = publicProfileRepository;
    }

    /** The appointment must belong to a public profile of the same tenant. */
    private void assertProfileOfTenant(Long publicProfileId, String tenantId) {
        boolean matches =
            publicProfileId != null &&
            publicProfileRepository.findById(publicProfileId).map(p -> p.getTenantId().equals(tenantId)).orElse(false);
        if (!matches) {
            throw new BadRequestAlertException("publicProfileId does not belong to this tenant", ENTITY_NAME, "profilemismatch");
        }
    }

    /** Upper-cases the status, rejects an unknown one, and refuses an end before the start. */
    private void validate(ProfileAppointment appointment) {
        if (appointment.getStatus() != null) {
            appointment.setStatus(appointment.getStatus().trim().toUpperCase(Locale.ROOT));
            if (!STATUSES.contains(appointment.getStatus())) {
                throw new BadRequestAlertException("Unknown status " + appointment.getStatus(), ENTITY_NAME, "unknownstatus");
            }
        }
        if (
            appointment.getStartAt() != null && appointment.getEndAt() != null && appointment.getEndAt().isBefore(appointment.getStartAt())
        ) {
            throw new BadRequestAlertException("endAt is before startAt", ENTITY_NAME, "endbeforestart");
        }
    }

    @Override
    public ProfileAppointmentDTO save(ProfileAppointmentDTO profileAppointmentDTO) {
        LOG.debug("Request to save ProfileAppointment : {}", profileAppointmentDTO);
        assertProfileOfTenant(profileAppointmentDTO.getPublicProfileId(), profileAppointmentDTO.getTenantId());
        ProfileAppointment appointment = profileAppointmentMapper.toEntity(profileAppointmentDTO);
        appointment.setId(null);
        // Calendly rows are written only by the webhook and the reconcile, never through this API.
        appointment.setSource("ADMIN_MANUAL");
        appointment.setExternalInviteeUri(null);
        appointment.setExternalEventUri(null);
        if (appointment.getStatus() == null) {
            appointment.setStatus("SCHEDULED");
        }
        validate(appointment);
        appointment = profileAppointmentRepository.save(appointment);
        return profileAppointmentMapper.toDto(appointment);
    }

    @Override
    public ProfileAppointmentDTO update(ProfileAppointmentDTO profileAppointmentDTO) {
        LOG.debug("Request to update ProfileAppointment : {}", profileAppointmentDTO);
        ProfileAppointment stored = profileAppointmentRepository
            .findById(profileAppointmentDTO.getId())
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        ProfileAppointment appointment = profileAppointmentMapper.toEntity(profileAppointmentDTO);
        // Tenant and origin never change.
        appointment.setTenantId(stored.getTenantId());
        appointment.setSource(stored.getSource());
        appointment.setExternalInviteeUri(stored.getExternalInviteeUri());
        appointment.setExternalEventUri(stored.getExternalEventUri());
        appointment.setCreatedAt(stored.getCreatedAt());
        if (appointment.getStatus() == null) {
            appointment.setStatus(stored.getStatus());
        }
        assertProfileOfTenant(appointment.getPublicProfileId(), appointment.getTenantId());
        validate(appointment);
        appointment = profileAppointmentRepository.save(appointment);
        return profileAppointmentMapper.toDto(appointment);
    }

    @Override
    public Optional<ProfileAppointmentDTO> partialUpdate(ProfileAppointmentDTO profileAppointmentDTO) {
        LOG.debug("Request to partially update ProfileAppointment : {}", profileAppointmentDTO);
        return profileAppointmentRepository
            .findById(profileAppointmentDTO.getId())
            .map(existing -> {
                String tenantId = existing.getTenantId();
                String source = existing.getSource();
                String inviteeUri = existing.getExternalInviteeUri();
                String eventUri = existing.getExternalEventUri();
                profileAppointmentMapper.partialUpdate(existing, profileAppointmentDTO);
                existing.setTenantId(tenantId);
                existing.setSource(source);
                existing.setExternalInviteeUri(inviteeUri);
                existing.setExternalEventUri(eventUri);
                assertProfileOfTenant(existing.getPublicProfileId(), existing.getTenantId());
                validate(existing);
                return existing;
            })
            .map(profileAppointmentRepository::save)
            .map(profileAppointmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfileAppointmentDTO> findOne(Long id) {
        LOG.debug("Request to get ProfileAppointment : {}", id);
        return profileAppointmentRepository.findById(id).map(profileAppointmentMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete ProfileAppointment : {}", id);
        profileAppointmentRepository.deleteById(id);
    }
}
