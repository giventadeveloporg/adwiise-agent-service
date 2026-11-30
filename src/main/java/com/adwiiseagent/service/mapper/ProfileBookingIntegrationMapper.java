package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.ProfileBookingIntegration;
import com.adwiiseagent.service.dto.ProfileBookingIntegrationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/** Read only: the DTO has no token or signing key fields, so they are never copied out. */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProfileBookingIntegrationMapper {
    ProfileBookingIntegrationDTO toDto(ProfileBookingIntegration entity);
}
