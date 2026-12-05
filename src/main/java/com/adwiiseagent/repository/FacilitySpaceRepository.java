package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilitySpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilitySpaceRepository extends JpaRepository<FacilitySpace, Long>, JpaSpecificationExecutor<FacilitySpace> {}
