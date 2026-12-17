package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.TenantContactDTO;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.adwiiseagent.domain.TenantContact}.
 */
public interface TenantContactService {
    TenantContactDTO save(TenantContactDTO tenantContactDTO);

    TenantContactDTO update(TenantContactDTO tenantContactDTO);

    Optional<TenantContactDTO> partialUpdate(TenantContactDTO tenantContactDTO);

    Optional<TenantContactDTO> findOne(Long id);

    void delete(Long id);
}
