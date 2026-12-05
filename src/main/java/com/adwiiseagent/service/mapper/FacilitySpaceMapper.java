package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FacilitySpaceMapper extends EntityMapper<FacilitySpaceDTO, FacilitySpace> {}
