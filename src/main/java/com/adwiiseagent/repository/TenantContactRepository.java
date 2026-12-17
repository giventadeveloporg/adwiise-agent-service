package com.adwiiseagent.repository;

import com.adwiiseagent.domain.TenantContact;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TenantContact entity.
 */
@Repository
public interface TenantContactRepository extends JpaRepository<TenantContact, Long>, JpaSpecificationExecutor<TenantContact> {}
