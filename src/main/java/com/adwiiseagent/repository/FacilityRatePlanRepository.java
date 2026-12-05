package com.adwiiseagent.repository;

import com.adwiiseagent.domain.FacilityRatePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityRatePlanRepository extends JpaRepository<FacilityRatePlan, Long>, JpaSpecificationExecutor<FacilityRatePlan> {}
