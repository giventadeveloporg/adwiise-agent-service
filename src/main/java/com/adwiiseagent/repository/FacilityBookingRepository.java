package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilityBooking;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityBookingRepository extends JpaRepository<FacilityBooking, Long>, JpaSpecificationExecutor<FacilityBooking> {
    @Query(
        """
        SELECT b FROM FacilityBooking b
        WHERE b.tenantId = :tenantId
          AND b.facilitySpaceId = :spaceId
          AND b.status IN ('REQUESTED', 'APPROVED', 'DEPOSIT_PENDING', 'CONFIRMED')
          AND b.startAt < :endAt
          AND b.endAt > :startAt
          AND (:excludeId IS NULL OR b.id <> :excludeId)
        """
    )
    List<FacilityBooking> findOverlapping(
        @Param("tenantId") String tenantId,
        @Param("spaceId") Long spaceId,
        @Param("startAt") ZonedDateTime startAt,
        @Param("endAt") ZonedDateTime endAt,
        @Param("excludeId") Long excludeId
    );

    @Query(
        """
        SELECT b FROM FacilityBooking b
        WHERE b.tenantId = :tenantId
          AND b.facilitySpaceId = :spaceId
          AND b.status IN ('REQUESTED', 'APPROVED', 'DEPOSIT_PENDING', 'CONFIRMED')
          AND b.startAt < :to
          AND b.endAt > :from
        ORDER BY b.startAt ASC
        """
    )
    List<FacilityBooking> findInRange(
        @Param("tenantId") String tenantId,
        @Param("spaceId") Long spaceId,
        @Param("from") ZonedDateTime from,
        @Param("to") ZonedDateTime to
    );

    Optional<FacilityBooking> findByStripePaymentIntentId(String stripePaymentIntentId);

    List<FacilityBooking> findByTenantIdAndStatusAndStartAtBetween(String tenantId, String status, ZonedDateTime from, ZonedDateTime to);
}
