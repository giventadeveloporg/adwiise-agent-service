package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.TenantAssociateOrBusinessPartner;
import com.adwiiseagent.service.dto.TenantAssociateOrBusinessPartnerDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TenantAssociateOrBusinessPartner} and its DTO {@link TenantAssociateOrBusinessPartnerDTO}.
 */
@Mapper(componentModel = "spring")
public interface TenantAssociateOrBusinessPartnerMapper
    extends EntityMapper<TenantAssociateOrBusinessPartnerDTO, TenantAssociateOrBusinessPartner> {
    TenantAssociateOrBusinessPartnerDTO toDto(TenantAssociateOrBusinessPartner s);
}
