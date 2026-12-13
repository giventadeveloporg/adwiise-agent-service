package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.TenantClientTestimonial;
import com.adwiiseagent.service.dto.TenantClientTestimonialDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TenantClientTestimonial} and its DTO {@link TenantClientTestimonialDTO}.
 */
@Mapper(componentModel = "spring")
public interface TenantClientTestimonialMapper extends EntityMapper<TenantClientTestimonialDTO, TenantClientTestimonial> {
    TenantClientTestimonialDTO toDto(TenantClientTestimonial s);
}
