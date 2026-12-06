package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;

public interface FacilitySpaceService {
    FacilitySpaceDTO save(FacilitySpaceDTO dto);
    FacilitySpaceDTO update(FacilitySpaceDTO dto);
    Optional<FacilitySpaceDTO> partialUpdate(FacilitySpaceDTO dto);
    Optional<FacilitySpaceDTO> findOne(Long id);
    void delete(Long id);

    /**
     * Upload email header image for a facility space and persist the S3 URL.
     */
    FacilitySpaceDTO uploadEmailHeaderImage(Long facilitySpaceId, MultipartFile file);
}
