package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilityBlackout;
import java.time.ZonedDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityBlackoutRepository extends JpaRepository<FacilityBlackout, Long>, JpaSpecificationExecutor<FacilityBlackout> {
    @Query(
        """
        SELECT b FROM FacilityBlackout b
        WHERE b.tenantId = :tenantId
          AND (b.facilitySpaceId IS NULL OR b.facilitySpaceId = :spaceId)
          AND b.startAt < :endAt
          AND b.endAt > :startAt
        """
    )
    List<FacilityBlackout> findOverlapping(
        @Param("tenantId") String tenantId,
        @Param("spaceId") Long spaceId,
        @Param("startAt") ZonedDateTime startAt,
        @Param("endAt") ZonedDateTime endAt
    );

    @Query(
        """
        SELECT b FROM FacilityBlackout b
        WHERE b.tenantId = :tenantId
          AND (b.facilitySpaceId IS NULL OR b.facilitySpaceId = :spaceId)
          AND b.startAt < :to
          AND b.endAt > :from
        ORDER BY b.startAt ASC
        """
    )
    List<FacilityBlackout> findInRange(
        @Param("tenantId") String tenantId,
        @Param("spaceId") Long spaceId,
        @Param("from") ZonedDateTime from,
        @Param("to") ZonedDateTime to
    );
}
