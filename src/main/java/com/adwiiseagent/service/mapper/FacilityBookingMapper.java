package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FacilityBookingMapper extends EntityMapper<FacilityBookingDTO, FacilityBooking> {}
