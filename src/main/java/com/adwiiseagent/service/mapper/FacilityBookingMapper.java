package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FacilityBookingMapper extends EntityMapper<FacilityBookingDTO, FacilityBooking> {
    /** Transient DTO-only field — not persisted on FacilityBooking. */
    @Override
    @Mapping(target = "manualPaymentMethodType", ignore = true)
    FacilityBookingDTO toDto(FacilityBooking entity);
}
