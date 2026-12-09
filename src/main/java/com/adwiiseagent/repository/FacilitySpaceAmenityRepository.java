package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilitySpaceAmenity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilitySpaceAmenityRepository extends JpaRepository<FacilitySpaceAmenity, Long> {
    List<FacilitySpaceAmenity> findByFacilitySpaceId(Long facilitySpaceId);

    void deleteByFacilitySpaceId(Long facilitySpaceId);

    @Query(
        """
        SELECT c.code FROM FacilitySpaceAmenity a
        JOIN FacilityAmenityCatalog c ON c.id = a.amenityCatalogId
        WHERE a.facilitySpaceId = :spaceId
        ORDER BY c.sortOrder
        """
    )
    List<String> findAmenityCodesBySpaceId(@Param("spaceId") Long spaceId);

    @Query(
        """
        SELECT a.facilitySpaceId, c.code FROM FacilitySpaceAmenity a
        JOIN FacilityAmenityCatalog c ON c.id = a.amenityCatalogId
        WHERE a.facilitySpaceId IN :spaceIds
        ORDER BY a.facilitySpaceId, c.sortOrder
        """
    )
    List<Object[]> findAmenityCodesBySpaceIds(@Param("spaceIds") List<Long> spaceIds);
}
