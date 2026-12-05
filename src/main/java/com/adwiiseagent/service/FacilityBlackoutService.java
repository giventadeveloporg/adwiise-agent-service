package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.FacilityBlackoutDTO;
import java.util.Optional;

public interface FacilityBlackoutService {
    FacilityBlackoutDTO save(FacilityBlackoutDTO dto);
    FacilityBlackoutDTO update(FacilityBlackoutDTO dto);
    Optional<FacilityBlackoutDTO> partialUpdate(FacilityBlackoutDTO dto);
    Optional<FacilityBlackoutDTO> findOne(Long id);
    void delete(Long id);
}
