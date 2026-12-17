package com.adwiiseagent.repository;

import com.adwiiseagent.domain.TenantOrganization;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TenantOrganization entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TenantOrganizationRepository
    extends JpaRepository<TenantOrganization, Long>, JpaSpecificationExecutor<TenantOrganization> {
    @Query("select s.tenantOrganization from TenantSettings s where s.tenantId = :tenantId")
    Optional<TenantOrganization> findByWebsiteTenantId(@Param("tenantId") String tenantId);

    java.util.List<TenantOrganization> findByParentOrganizationId(Long parentOrganizationId);

    long countByParentOrganizationId(Long parentOrganizationId);

    boolean existsByDomainIgnoreCase(String domain);

    @Query(
        "select (count(organization) > 0) from TenantOrganization organization where organization.domain is not null and lower(trim(organization.domain)) = lower(trim(:domain)) and organization.id <> :excludeId"
    )
    boolean existsByDomainIgnoreCaseAndIdNot(@Param("domain") String domain, @Param("excludeId") Long excludeId);

    @Query(
        "select (count(organization) > 0) from TenantOrganization organization where lower(trim(organization.organizationName)) = lower(trim(:organizationName)) and organization.id <> :excludeId"
    )
    boolean existsByOrganizationNameIgnoreCaseAndIdNot(
        @Param("organizationName") String organizationName,
        @Param("excludeId") Long excludeId
    );

    /**
     * Workspace search WHERE clause. {@code :pattern} is a lower-case LIKE pattern with % and _ escaped.
     * Matches organization name, domain, contact email, city, or any website Tenant ID of the organization.
     * Empty-string filters are not applied.
     */
    String WORKSPACE_SEARCH_WHERE =
        " where (:pattern = '%%' " +
        "   or lower(o.organization_name) like :pattern " +
        "   or lower(o.domain) like :pattern " +
        "   or lower(o.website_url) like :pattern " +
        "   or lower(o.contact_email) like :pattern " +
        "   or lower(o.city) like :pattern " +
        "   or exists (select 1 from tenant_settings ts where ts.tenant_organization_id = o.id and lower(ts.tenant_id) like :pattern) " +
        "   or exists (select 1 from tenant_settings ts join satellite_domain sd on sd.tenant_id = ts.tenant_id " +
        "              where ts.tenant_organization_id = o.id " +
        "                and (lower(sd.hostname) like :pattern or lower(sd.domain) like :pattern or lower(sd.display_name) like :pattern))) " +
        " and (:isActive = '' or coalesce(o.is_active, true) = (:isActive = 'true')) " +
        " and (:suspended = '' or (o.website_suspended or o.dashboard_suspended) = (:suspended = 'true')) " +
        " and (:hasTenantId = '' or exists (select 1 from tenant_settings th where th.tenant_organization_id = o.id) = (:hasTenantId = 'true')) " +
        " and (:siteType = '' or exists (select 1 from tenant_settings tt where tt.tenant_organization_id = o.id and tt.site_type = :siteType)) ";

    /**
     * One page of organization ids for the admin workspace search, best match first:
     * exact Tenant ID or satellite hostname, exact name or org domain, prefix matches, then the rest by name.
     */
    @Query(
        value = "select o.id from tenant_organization o" +
        WORKSPACE_SEARCH_WHERE +
        " order by case " +
        "   when exists (select 1 from tenant_settings te where te.tenant_organization_id = o.id and lower(te.tenant_id) = :exact) then 0 " +
        "   when exists (select 1 from tenant_settings ts join satellite_domain sd on sd.tenant_id = ts.tenant_id " +
        "                where ts.tenant_organization_id = o.id and lower(sd.hostname) = :exact) then 0 " +
        "   when lower(o.organization_name) = :exact then 1 " +
        "   when lower(o.domain) = :exact then 1 " +
        "   when exists (select 1 from tenant_settings tp where tp.tenant_organization_id = o.id and lower(tp.tenant_id) like :prefix) then 2 " +
        "   when exists (select 1 from tenant_settings ts join satellite_domain sd on sd.tenant_id = ts.tenant_id " +
        "                where ts.tenant_organization_id = o.id and lower(sd.hostname) like :prefix) then 2 " +
        "   when lower(o.organization_name) like :prefix then 2 " +
        "   when lower(o.domain) like :prefix then 2 " +
        "   else 3 end, lower(o.organization_name), o.id " +
        " limit :limit offset :offset",
        nativeQuery = true
    )
    java.util.List<Long> searchWorkspaceOrganizationIds(
        @Param("pattern") String pattern,
        @Param("exact") String exact,
        @Param("prefix") String prefix,
        @Param("isActive") String isActive,
        @Param("suspended") String suspended,
        @Param("hasTenantId") String hasTenantId,
        @Param("siteType") String siteType,
        @Param("limit") int limit,
        @Param("offset") long offset
    );

    @Query(value = "select count(*) from tenant_organization o" + WORKSPACE_SEARCH_WHERE, nativeQuery = true)
    long countWorkspaceOrganizations(
        @Param("pattern") String pattern,
        @Param("isActive") String isActive,
        @Param("suspended") String suspended,
        @Param("hasTenantId") String hasTenantId,
        @Param("siteType") String siteType
    );

    boolean existsBySubscriptionPlan(String subscriptionPlan);

    boolean existsByRetailerTypeCode(String retailerTypeCode);
}
