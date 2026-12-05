package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.FacilityBookingDTO;
import java.util.Optional;

public interface FacilityBookingService {
    FacilityBookingDTO save(FacilityBookingDTO dto);
    FacilityBookingDTO update(FacilityBookingDTO dto);
    Optional<FacilityBookingDTO> partialUpdate(FacilityBookingDTO dto);
    Optional<FacilityBookingDTO> findOne(Long id);
    void delete(Long id);
}
