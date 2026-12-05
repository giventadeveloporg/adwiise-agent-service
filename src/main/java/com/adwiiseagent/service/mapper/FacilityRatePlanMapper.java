package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityRatePlan;
import com.adwiiseagent.service.dto.FacilityRatePlanDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FacilityRatePlanMapper extends EntityMapper<FacilityRatePlanDTO, FacilityRatePlan> {}
