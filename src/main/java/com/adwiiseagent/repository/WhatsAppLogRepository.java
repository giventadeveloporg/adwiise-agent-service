package com.adwiiseagent.repository;

import com.adwiiseagent.domain.WhatsAppLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the WhatsAppLog entity.
 */
@SuppressWarnings("unused")
@Repository
public interface WhatsAppLogRepository extends JpaRepository<WhatsAppLog, Long>, JpaSpecificationExecutor<WhatsAppLog> {
    Optional<WhatsAppLog> findFirstByMessageSidOrderByIdDesc(String messageSid);

    @Query("select l.status, count(l) from WhatsAppLog l where l.tenantId = :tenantId and l.campaignId = :campaignId group by l.status")
    List<Object[]> countByStatusForCampaign(@Param("tenantId") String tenantId, @Param("campaignId") Long campaignId);
}
