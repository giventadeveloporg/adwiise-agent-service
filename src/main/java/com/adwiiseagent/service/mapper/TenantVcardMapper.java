package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.TenantVcard;
import com.adwiiseagent.service.dto.TenantVcardDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TenantVcard} and its DTO {@link TenantVcardDTO}.
 */
@Mapper(componentModel = "spring")
public interface TenantVcardMapper extends EntityMapper<TenantVcardDTO, TenantVcard> {
    TenantVcardDTO toDto(TenantVcard s);
}
