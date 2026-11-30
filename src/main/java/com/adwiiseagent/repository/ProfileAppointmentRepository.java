package com.adwiiseagent.repository;

import com.adwiiseagent.domain.ProfileAppointment;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileAppointmentRepository
    extends JpaRepository<ProfileAppointment, Long>, JpaSpecificationExecutor<ProfileAppointment> {
    Optional<ProfileAppointment> findBySourceAndExternalInviteeUri(String source, String externalInviteeUri);

    /** Scheduled appointments whose end time has passed become COMPLETED. */
    @Modifying
    @Query("update ProfileAppointment a set a.status = 'COMPLETED', a.updatedAt = :now where a.status = 'SCHEDULED' and a.endAt < :now")
    int markPastAsCompleted(@Param("now") ZonedDateTime now);
}
