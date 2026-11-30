package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.ProfileAppointmentDTO;
import java.util.Optional;

public interface ProfileAppointmentService {
    /** Creates an appointment typed in the admin (source ADMIN_MANUAL). Calendly rows come from CalendlyBookingService. */
    ProfileAppointmentDTO save(ProfileAppointmentDTO profileAppointmentDTO);
    ProfileAppointmentDTO update(ProfileAppointmentDTO profileAppointmentDTO);
    Optional<ProfileAppointmentDTO> partialUpdate(ProfileAppointmentDTO profileAppointmentDTO);
    Optional<ProfileAppointmentDTO> findOne(Long id);
    void delete(Long id);
}
