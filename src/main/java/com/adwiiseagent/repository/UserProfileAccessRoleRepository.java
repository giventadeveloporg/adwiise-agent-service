package com.adwiiseagent.repository;

import com.adwiiseagent.domain.UserProfileAccessRole;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileAccessRoleRepository
    extends JpaRepository<UserProfileAccessRole, Long>, JpaSpecificationExecutor<UserProfileAccessRole> {
    List<UserProfileAccessRole> findByUserProfileId(Long userProfileId);

    List<UserProfileAccessRole> findByUserProfileIdIn(Collection<Long> userProfileIds);

    @Modifying(flushAutomatically = true, clearAutomatically = false)
    @Query("delete from UserProfileAccessRole r where r.userProfileId = :userProfileId")
    void deleteByUserProfileId(@Param("userProfileId") Long userProfileId);

    @Modifying(flushAutomatically = true, clearAutomatically = false)
    @Query("delete from UserProfileAccessRole r where r.userProfileId = :userProfileId and r.roleCode = :roleCode")
    void deleteByUserProfileIdAndRoleCode(@Param("userProfileId") Long userProfileId, @Param("roleCode") String roleCode);
}
