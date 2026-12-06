package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityManualPaymentMethod;
import com.adwiiseagent.service.dto.FacilityManualPaymentMethodDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FacilityManualPaymentMethodMapper extends EntityMapper<FacilityManualPaymentMethodDTO, FacilityManualPaymentMethod> {
    @Override
    @Mapping(target = "source", constant = "FACILITY")
    FacilityManualPaymentMethodDTO toDto(FacilityManualPaymentMethod entity);
}
