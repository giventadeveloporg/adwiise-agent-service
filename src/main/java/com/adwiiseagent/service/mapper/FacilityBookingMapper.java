package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface FacilityBookingMapper extends EntityMapper<FacilityBookingDTO, FacilityBooking> {
    /** Transient DTO-only field — not persisted on FacilityBooking. */
    @Override
    @Mapping(target = "manualPaymentMethodType", ignore = true)
    FacilityBookingDTO toDto(FacilityBooking entity);

    @Override
    @BeanMapping(ignoreUnmappedSourceProperties = "manualPaymentMethodType")
    FacilityBooking toEntity(FacilityBookingDTO dto);

    @Override
    @Named("partialUpdate")
    @BeanMapping(
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        ignoreUnmappedSourceProperties = "manualPaymentMethodType"
    )
    void partialUpdate(@MappingTarget FacilityBooking entity, FacilityBookingDTO dto);
}
