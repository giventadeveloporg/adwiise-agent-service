package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityAmenityCatalog;
import com.adwiiseagent.service.dto.FacilityAmenityCatalogDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FacilityAmenityCatalogMapper extends EntityMapper<FacilityAmenityCatalogDTO, FacilityAmenityCatalog> {}
