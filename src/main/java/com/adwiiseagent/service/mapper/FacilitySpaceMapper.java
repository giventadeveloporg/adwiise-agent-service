package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface FacilitySpaceMapper extends EntityMapper<FacilitySpaceDTO, FacilitySpace> {
    @Override
    @Mapping(target = "amenityCodes", ignore = true)
    FacilitySpaceDTO toDto(FacilitySpace entity);

    @Override
    @BeanMapping(ignoreUnmappedSourceProperties = "amenityCodes")
    FacilitySpace toEntity(FacilitySpaceDTO dto);

    @Override
    @BeanMapping(
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        ignoreUnmappedSourceProperties = "amenityCodes"
    )
    void partialUpdate(@MappingTarget FacilitySpace entity, FacilitySpaceDTO dto);
}
