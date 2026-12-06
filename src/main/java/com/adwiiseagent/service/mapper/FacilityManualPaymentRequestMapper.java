package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.FacilityManualPaymentRequest;
import com.adwiiseagent.service.dto.FacilityManualPaymentRequestDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FacilityManualPaymentRequestMapper extends EntityMapper<FacilityManualPaymentRequestDTO, FacilityManualPaymentRequest> {}
