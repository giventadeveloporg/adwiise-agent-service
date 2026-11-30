package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.ProfileAppointment;
import com.adwiiseagent.service.dto.ProfileAppointmentDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileAppointmentMapper extends EntityMapper<ProfileAppointmentDTO, ProfileAppointment> {}
