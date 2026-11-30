package com.adwiiseagent.repository;

import com.adwiiseagent.domain.ProfileStat;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileStatRepository extends JpaRepository<ProfileStat, Long>, JpaSpecificationExecutor<ProfileStat> {}
