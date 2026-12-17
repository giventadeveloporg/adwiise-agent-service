package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.TenantContact;
import com.adwiiseagent.service.dto.TenantContactDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TenantContact} and its DTO {@link TenantContactDTO}.
 */
@Mapper(componentModel = "spring")
public interface TenantContactMapper extends EntityMapper<TenantContactDTO, TenantContact> {
    TenantContactDTO toDto(TenantContact s);
}
