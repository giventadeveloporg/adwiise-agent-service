package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.TenantOrganizationDTO;
import com.adwiiseagent.service.dto.TenantSettingsDTO;
import java.util.Set;

/**
 * site_type RETAIL is the shop archetype (on tenant_settings). The pack code stays on
 * tenant_organization.retailer_type_code.
 */
public final class RetailSiteTypes {

    public static final String RETAIL = "RETAIL";
    public static final String DEFAULT = "EVENT_ORG";
    public static final Set<String> PACKS = Set.of("GAS_STATION", "LIQUOR_STORE", "DUNKIN_DONUTS", "SEVEN_ELEVEN", "RESTAURANT", "CLINIC");

    private RetailSiteTypes() {}

    /**
     * Normalize retailer pack / size-band fields on the organization (site_type lives on settings).
     */
    public static void normalize(TenantOrganizationDTO dto) {
        if (dto == null) {
            return;
        }
        if (dto.getRetailerTypeCode() != null) {
            String code = dto.getRetailerTypeCode().trim();
            if ("GAS_STATION_ENT".equals(code)) {
                code = "GAS_STATION";
            }
            dto.setRetailerTypeCode(code.isEmpty() ? null : code);
        }
        if (dto.getRetailerSizeBandCode() != null) {
            String band = dto.getRetailerSizeBandCode().trim();
            dto.setRetailerSizeBandCode(band.isEmpty() ? null : band);
        }
    }

    /**
     * Normalize product archetype on tenant settings. Pack codes become RETAIL.
     */
    public static void normalize(TenantSettingsDTO dto) {
        if (dto == null) {
            return;
        }
        dto.setSiteType(normalizeSiteTypeCode(dto.getSiteType()));
    }

    public static String normalizeSiteTypeCode(String siteType) {
        if (siteType == null || siteType.isBlank()) {
            return DEFAULT;
        }
        String site = siteType.trim();
        if ("GAS_STATION_ENT".equals(site)) {
            site = "GAS_STATION";
        }
        if (PACKS.contains(site)) {
            return RETAIL;
        }
        return site;
    }

    /**
     * If the request used a pack code as site_type, return that pack for retailer_type_code.
     */
    public static String packCodeFromSiteType(String siteType) {
        if (siteType == null || siteType.isBlank()) {
            return null;
        }
        String site = siteType.trim();
        if ("GAS_STATION_ENT".equals(site)) {
            site = "GAS_STATION";
        }
        return PACKS.contains(site) ? site : null;
    }
}
