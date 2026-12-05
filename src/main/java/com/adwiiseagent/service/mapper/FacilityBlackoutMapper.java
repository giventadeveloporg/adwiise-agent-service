package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityBlackout;
import com.adwiiseagent.service.dto.FacilityBlackoutDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FacilityBlackoutMapper extends EntityMapper<FacilityBlackoutDTO, FacilityBlackout> {}
