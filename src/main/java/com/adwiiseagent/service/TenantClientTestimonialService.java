package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.TenantClientTestimonialDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service Interface for managing {@link com.adwiiseagent.domain.TenantClientTestimonial}.
 */
public interface TenantClientTestimonialService {
    TenantClientTestimonialDTO save(TenantClientTestimonialDTO tenantClientTestimonialDTO);

    TenantClientTestimonialDTO update(TenantClientTestimonialDTO tenantClientTestimonialDTO);

    Optional<TenantClientTestimonialDTO> partialUpdate(TenantClientTestimonialDTO tenantClientTestimonialDTO);

    Optional<TenantClientTestimonialDTO> findOne(Long id);

    void delete(Long id);

    List<TenantClientTestimonialDTO> findByIsActive(Boolean isActive);

    List<TenantClientTestimonialDTO> findAllOrderByPriorityRanking();

    List<TenantClientTestimonialDTO> findByIsActiveOrderByPriorityRanking(Boolean isActive);

    List<TenantClientTestimonialDTO> findByIsActiveAndIsFeaturedOrderByPriorityRanking(Boolean isActive, Boolean isFeatured);

    TenantClientTestimonialDTO uploadPhoto(Long testimonialId, String tenantId, MultipartFile file);

    TenantClientTestimonialDTO uploadBanner(Long testimonialId, String tenantId, MultipartFile file);
}
