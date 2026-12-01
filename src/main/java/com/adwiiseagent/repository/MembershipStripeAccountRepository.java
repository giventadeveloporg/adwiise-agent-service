package com.adwiiseagent.repository;

import com.adwiiseagent.domain.MembershipStripeAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MembershipStripeAccountRepository extends JpaRepository<MembershipStripeAccount, Long> {
    Optional<MembershipStripeAccount> findByTenantId(String tenantId);
}
