package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.TenantAssociateOrBusinessPartnerDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service Interface for managing {@link com.adwiiseagent.domain.TenantAssociateOrBusinessPartner}.
 */
public interface TenantAssociateOrBusinessPartnerService {
    TenantAssociateOrBusinessPartnerDTO save(TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO);

    TenantAssociateOrBusinessPartnerDTO update(TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO);

    Optional<TenantAssociateOrBusinessPartnerDTO> partialUpdate(TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO);

    Optional<TenantAssociateOrBusinessPartnerDTO> findOne(Long id);

    void delete(Long id);

    List<TenantAssociateOrBusinessPartnerDTO> findByIsActive(Boolean isActive);

    List<TenantAssociateOrBusinessPartnerDTO> findByAssociateOrBusinessPartnerType(String associateOrBusinessPartnerType);

    List<TenantAssociateOrBusinessPartnerDTO> findAllOrderByPriorityRanking();

    List<TenantAssociateOrBusinessPartnerDTO> findByIsActiveOrderByPriorityRanking(Boolean isActive);

    TenantAssociateOrBusinessPartnerDTO uploadLogo(Long associateId, String tenantId, MultipartFile file);

    TenantAssociateOrBusinessPartnerDTO uploadBanner(Long associateId, String tenantId, MultipartFile file);

    TenantAssociateOrBusinessPartnerDTO uploadHero(Long associateId, String tenantId, MultipartFile file);
}
