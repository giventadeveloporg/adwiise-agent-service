package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.TenantOrganization;
import com.adwiiseagent.domain.TenantSettings;
import com.adwiiseagent.service.dto.TenantOrganizationDTO;
import com.adwiiseagent.service.dto.TenantSettingsDTO;
import com.adwiiseagent.service.validation.TenantSettingsHeroFieldsValidator;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TenantSettings} and its DTO {@link TenantSettingsDTO}.
 */
@Mapper(componentModel = "spring")
public interface TenantSettingsMapper extends EntityMapper<TenantSettingsDTO, TenantSettings> {
    @Mapping(target = "tenantOrganization", source = "tenantOrganization", qualifiedByName = "tenantOrganizationId")
    @Mapping(target = "defaultHeroImageUrls", ignore = true)
    @Mapping(target = "twilioAuthToken", ignore = true)
    @Mapping(target = "twilioAuthTokenSet", ignore = true)
    TenantSettingsDTO toDto(TenantSettings s);

    // The Twilio token is never copied as is: TenantSettingsServiceImpl encrypts it (applyTwilioAuthToken).
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "twilioAuthToken", ignore = true)
    @Mapping(target = "twilioAuthTokenEncrypted", ignore = true)
    @Mapping(target = "whatsappCredentialsVerifiedAt", ignore = true)
    TenantSettings toEntity(TenantSettingsDTO dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "twilioAuthToken", ignore = true)
    @Mapping(target = "twilioAuthTokenEncrypted", ignore = true)
    @Mapping(target = "whatsappCredentialsVerifiedAt", ignore = true)
    void partialUpdate(@MappingTarget TenantSettings entity, TenantSettingsDTO dto);

    @AfterMapping
    default void markTwilioAuthTokenSet(TenantSettings source, @MappingTarget TenantSettingsDTO dto) {
        boolean set =
            (source.getTwilioAuthTokenEncrypted() != null && !source.getTwilioAuthTokenEncrypted().isBlank()) ||
            (source.getTwilioAuthToken() != null && !source.getTwilioAuthToken().isBlank());
        dto.setTwilioAuthTokenSet(set);
    }

    @AfterMapping
    default void enrichDefaultHeroImageUrls(@MappingTarget TenantSettingsDTO dto) {
        dto.setDefaultHeroImageUrls(TenantSettingsHeroFieldsValidator.parseUrlList(dto.getDefaultHeroImageUrlsJson()));
    }

    @Named("tenantOrganizationId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TenantOrganizationDTO toDtoTenantOrganizationId(TenantOrganization tenantOrganization);
}
