package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.FacilityRatePlanDTO;
import java.util.Optional;

public interface FacilityRatePlanService {
    FacilityRatePlanDTO save(FacilityRatePlanDTO dto);
    FacilityRatePlanDTO update(FacilityRatePlanDTO dto);
    Optional<FacilityRatePlanDTO> partialUpdate(FacilityRatePlanDTO dto);
    Optional<FacilityRatePlanDTO> findOne(Long id);
    void delete(Long id);
}
