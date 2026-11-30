package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.PublicProfile;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfilePackRepository;
import com.adwiiseagent.repository.PublicProfileRepository;
import com.adwiiseagent.service.PublicProfileService;
import com.adwiiseagent.service.dto.PublicProfileDTO;
import com.adwiiseagent.service.mapper.PublicProfileMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PublicProfileServiceImpl implements PublicProfileService {

    private static final Logger LOG = LoggerFactory.getLogger(PublicProfileServiceImpl.class);
    private static final String ENTITY_NAME = "publicProfile";

    private final PublicProfileRepository publicProfileRepository;
    private final PublicProfileMapper publicProfileMapper;
    private final ProfilePackRepository profilePackRepository;

    public PublicProfileServiceImpl(
        PublicProfileRepository publicProfileRepository,
        PublicProfileMapper publicProfileMapper,
        ProfilePackRepository profilePackRepository
    ) {
        this.publicProfileRepository = publicProfileRepository;
        this.publicProfileMapper = publicProfileMapper;
        this.profilePackRepository = profilePackRepository;
    }

    /** Blank pack means the generic profile; any other value must be an active profile_pack code for the tenant. */
    private void normalizeProfilePack(PublicProfileDTO dto, String tenantId) {
        String code = dto.getProfilePackCode();
        if (code == null) {
            return;
        }
        code = code.trim().toUpperCase();
        if (code.isEmpty()) {
            dto.setProfilePackCode(null);
            return;
        }
        if (profilePackRepository.findActiveForTenant(code, tenantId).isEmpty()) {
            throw new BadRequestAlertException("Unknown profile pack " + code, ENTITY_NAME, "unknownprofilepack");
        }
        dto.setProfilePackCode(code);
    }

    @Override
    public PublicProfileDTO save(PublicProfileDTO publicProfileDTO) {
        LOG.debug("Request to save PublicProfile : {}", publicProfileDTO);
        if (publicProfileDTO.getTenantId() != null && publicProfileRepository.existsByTenantId(publicProfileDTO.getTenantId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A public profile already exists for tenantId " + publicProfileDTO.getTenantId()
            );
        }

        normalizeProfilePack(publicProfileDTO, publicProfileDTO.getTenantId());
        PublicProfile publicProfile = publicProfileMapper.toEntity(publicProfileDTO);
        if (publicProfile.getId() != null) {
            LOG.warn(
                "PublicProfile has ID {} set during create operation. Clearing ID to force sequence generation.",
                publicProfile.getId()
            );
            publicProfile.setId(null);
        }

        try {
            publicProfile = publicProfileRepository.save(publicProfile);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A public profile already exists for this tenant", ex);
        }

        return publicProfileMapper.toDto(publicProfile);
    }

    @Override
    public PublicProfileDTO update(PublicProfileDTO publicProfileDTO) {
        LOG.debug("Request to update PublicProfile : {}", publicProfileDTO);
        normalizeProfilePack(publicProfileDTO, publicProfileDTO.getTenantId());
        PublicProfile publicProfile = publicProfileMapper.toEntity(publicProfileDTO);
        publicProfile = publicProfileRepository.save(publicProfile);
        return publicProfileMapper.toDto(publicProfile);
    }

    @Override
    public Optional<PublicProfileDTO> partialUpdate(PublicProfileDTO publicProfileDTO) {
        LOG.debug("Request to partially update PublicProfile : {}", publicProfileDTO);

        return publicProfileRepository
            .findById(publicProfileDTO.getId())
            .map(existing -> {
                // A patch that sends "" clears the pack; the mapper skips nulls, so clear it here.
                boolean clearPack = publicProfileDTO.getProfilePackCode() != null && publicProfileDTO.getProfilePackCode().isBlank();
                normalizeProfilePack(publicProfileDTO, existing.getTenantId());
                publicProfileMapper.partialUpdate(existing, publicProfileDTO);
                if (clearPack) {
                    existing.setProfilePackCode(null);
                }
                return existing;
            })
            .map(publicProfileRepository::save)
            .map(publicProfileMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PublicProfileDTO> findOne(Long id) {
        LOG.debug("Request to get PublicProfile : {}", id);
        return publicProfileRepository.findById(id).map(publicProfileMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete PublicProfile : {}", id);
        publicProfileRepository.deleteById(id);
    }
}
