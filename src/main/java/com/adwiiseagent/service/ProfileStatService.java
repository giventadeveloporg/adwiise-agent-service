package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.ProfileStatDTO;
import java.util.Optional;

public interface ProfileStatService {
    ProfileStatDTO save(ProfileStatDTO profileStatDTO);
    ProfileStatDTO update(ProfileStatDTO profileStatDTO);
    Optional<ProfileStatDTO> partialUpdate(ProfileStatDTO profileStatDTO);
    Optional<ProfileStatDTO> findOne(Long id);
    void delete(Long id);
}
