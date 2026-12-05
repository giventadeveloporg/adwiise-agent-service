package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import java.util.Optional;

public interface FacilitySpaceService {
    FacilitySpaceDTO save(FacilitySpaceDTO dto);
    FacilitySpaceDTO update(FacilitySpaceDTO dto);
    Optional<FacilitySpaceDTO> partialUpdate(FacilitySpaceDTO dto);
    Optional<FacilitySpaceDTO> findOne(Long id);
    void delete(Long id);
}
