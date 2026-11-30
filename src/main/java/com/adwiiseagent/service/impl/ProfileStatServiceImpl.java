package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.ProfileStat;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfileStatRepository;
import com.adwiiseagent.repository.PublicProfileRepository;
import com.adwiiseagent.service.ProfileStatService;
import com.adwiiseagent.service.dto.ProfileStatDTO;
import com.adwiiseagent.service.mapper.ProfileStatMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProfileStatServiceImpl implements ProfileStatService {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileStatServiceImpl.class);

    private final ProfileStatRepository profileStatRepository;
    private final ProfileStatMapper profileStatMapper;
    private final PublicProfileRepository publicProfileRepository;

    public ProfileStatServiceImpl(
        ProfileStatRepository profileStatRepository,
        ProfileStatMapper profileStatMapper,
        PublicProfileRepository publicProfileRepository
    ) {
        this.profileStatRepository = profileStatRepository;
        this.profileStatMapper = profileStatMapper;
        this.publicProfileRepository = publicProfileRepository;
    }

    /** The stat must belong to a public profile of the same tenant. */
    private void assertProfileOfTenant(Long publicProfileId, String tenantId) {
        boolean matches =
            publicProfileId != null &&
            publicProfileRepository.findById(publicProfileId).map(p -> p.getTenantId().equals(tenantId)).orElse(false);
        if (!matches) {
            throw new BadRequestAlertException("publicProfileId does not belong to this tenant", "profileStat", "profilemismatch");
        }
    }

    @Override
    public ProfileStatDTO save(ProfileStatDTO profileStatDTO) {
        LOG.debug("Request to save ProfileStat : {}", profileStatDTO);
        assertProfileOfTenant(profileStatDTO.getPublicProfileId(), profileStatDTO.getTenantId());
        ProfileStat profileStat = profileStatMapper.toEntity(profileStatDTO);
        if (profileStat.getId() != null) {
            LOG.warn("ProfileStat has ID {} set during create operation. Clearing ID to force sequence generation.", profileStat.getId());
            profileStat.setId(null);
        }

        profileStat = profileStatRepository.save(profileStat);
        return profileStatMapper.toDto(profileStat);
    }

    @Override
    public ProfileStatDTO update(ProfileStatDTO profileStatDTO) {
        LOG.debug("Request to update ProfileStat : {}", profileStatDTO);
        assertProfileOfTenant(profileStatDTO.getPublicProfileId(), profileStatDTO.getTenantId());
        ProfileStat profileStat = profileStatMapper.toEntity(profileStatDTO);
        if (profileStat.getCreatedAt() == null) {
            profileStat.setCreatedAt(profileStatRepository.findById(profileStatDTO.getId()).map(ProfileStat::getCreatedAt).orElse(null));
        }

        profileStat = profileStatRepository.save(profileStat);
        return profileStatMapper.toDto(profileStat);
    }

    @Override
    public Optional<ProfileStatDTO> partialUpdate(ProfileStatDTO profileStatDTO) {
        LOG.debug("Request to partially update ProfileStat : {}", profileStatDTO);

        return profileStatRepository
            .findById(profileStatDTO.getId())
            .map(existing -> {
                profileStatMapper.partialUpdate(existing, profileStatDTO);
                assertProfileOfTenant(existing.getPublicProfileId(), existing.getTenantId());

                return existing;
            })
            .map(profileStatRepository::save)
            .map(profileStatMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfileStatDTO> findOne(Long id) {
        LOG.debug("Request to get ProfileStat : {}", id);
        return profileStatRepository.findById(id).map(profileStatMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete ProfileStat : {}", id);
        profileStatRepository.deleteById(id);
    }
}
