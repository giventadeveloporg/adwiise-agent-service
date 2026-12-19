package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.TenantVcardDTO;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service Interface for managing {@link com.adwiiseagent.domain.TenantVcard}.
 */
public interface TenantVcardService {
    record RenderedVcard(String filename, String content, String displayName, boolean enableQrCode) {}

    record VcardMeta(String filename, String displayName, boolean enableQrCode) {}

    TenantVcardDTO save(TenantVcardDTO dto);

    TenantVcardDTO update(TenantVcardDTO dto);

    Optional<TenantVcardDTO> partialUpdate(TenantVcardDTO dto);

    Optional<TenantVcardDTO> findOne(Long id);

    void delete(Long id);

    Optional<TenantVcardDTO> findActivePrimary(String tenantId);

    Optional<VcardMeta> findActivePrimaryMeta(String tenantId);

    Optional<RenderedVcard> renderPrimary(String tenantId);

    Optional<RenderedVcard> renderBySlug(String tenantId, String slug);

    Optional<RenderedVcard> renderById(Long id);

    TenantVcardDTO uploadCustomVcf(Long id, String tenantId, MultipartFile file);

    byte[] generateQrPng(String targetUrl, int size);
}
