package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantOrganizationRepository;
import com.adwiiseagent.repository.TenantSettingsRepository;
import com.adwiiseagent.service.RetailSiteTypes;
import com.adwiiseagent.service.RetailerTypeLookup;
import com.adwiiseagent.service.TenantOrganizationQueryService;
import com.adwiiseagent.service.TenantOrganizationService;
import com.adwiiseagent.service.criteria.TenantOrganizationCriteria;
import com.adwiiseagent.service.dto.OrganizationParentAssignmentDTO;
import com.adwiiseagent.service.dto.OrganizationWebsitesDTO;
import com.adwiiseagent.service.dto.TenantOrganizationDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.adwiiseagent.domain.TenantOrganization}.
 */
@RestController
@RequestMapping("/api/tenant-organizations")
public class TenantOrganizationResource {

    private final Logger log = LoggerFactory.getLogger(TenantOrganizationResource.class);

    private static final String ENTITY_NAME = "tenantOrganization";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TenantOrganizationService tenantOrganizationService;

    private final TenantOrganizationRepository tenantOrganizationRepository;

    private final TenantSettingsRepository tenantSettingsRepository;

    private final TenantOrganizationQueryService tenantOrganizationQueryService;

    private final RetailerTypeLookup retailerTypeLookup;

    public TenantOrganizationResource(
        TenantOrganizationService tenantOrganizationService,
        TenantOrganizationRepository tenantOrganizationRepository,
        TenantSettingsRepository tenantSettingsRepository,
        TenantOrganizationQueryService tenantOrganizationQueryService,
        RetailerTypeLookup retailerTypeLookup
    ) {
        this.tenantOrganizationService = tenantOrganizationService;
        this.tenantOrganizationRepository = tenantOrganizationRepository;
        this.tenantSettingsRepository = tenantSettingsRepository;
        this.tenantOrganizationQueryService = tenantOrganizationQueryService;
        this.retailerTypeLookup = retailerTypeLookup;
    }

    /**
     * {@code POST  /tenant-organizations} : Create a new tenantOrganization.
     *
     * @param tenantOrganizationDTO the tenantOrganizationDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new tenantOrganizationDTO, or with status {@code 400 (Bad Request)} if the tenantOrganization has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TenantOrganizationDTO> createTenantOrganization(@Valid @RequestBody TenantOrganizationDTO tenantOrganizationDTO)
        throws URISyntaxException {
        log.debug("REST request to save TenantOrganization : {}", tenantOrganizationDTO);
        if (tenantOrganizationDTO.getId() != null) {
            throw new BadRequestAlertException("A new tenantOrganization cannot already have an ID", ENTITY_NAME, "idexists");
        }
        validateRetailerFields(tenantOrganizationDTO);
        TenantOrganizationDTO result = tenantOrganizationService.save(tenantOrganizationDTO);
        return ResponseEntity
            .created(new URI("/api/tenant-organizations/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /tenant-organizations/:id} : Updates an existing tenantOrganization.
     *
     * @param id the id of the tenantOrganizationDTO to save.
     * @param tenantOrganizationDTO the tenantOrganizationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tenantOrganizationDTO,
     * or with status {@code 400 (Bad Request)} if the tenantOrganizationDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the tenantOrganizationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TenantOrganizationDTO> updateTenantOrganization(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TenantOrganizationDTO tenantOrganizationDTO
    ) throws URISyntaxException {
        log.debug("REST request to update TenantOrganization : {}, {}", id, tenantOrganizationDTO);
        if (tenantOrganizationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantOrganizationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tenantOrganizationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        validateRetailerFields(tenantOrganizationDTO);

        TenantOrganizationDTO result = tenantOrganizationService.update(tenantOrganizationDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantOrganizationDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /tenant-organizations/:id} : Partial updates given fields of an existing tenantOrganization, field will ignore if it is null
     *
     * @param id the id of the tenantOrganizationDTO to save.
     * @param tenantOrganizationDTO the tenantOrganizationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tenantOrganizationDTO,
     * or with status {@code 400 (Bad Request)} if the tenantOrganizationDTO is not valid,
     * or with status {@code 404 (Not Found)} if the tenantOrganizationDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the tenantOrganizationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TenantOrganizationDTO> partialUpdateTenantOrganization(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TenantOrganizationDTO tenantOrganizationDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update TenantOrganization partially : {}, {}", id, tenantOrganizationDTO);
        if (tenantOrganizationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantOrganizationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tenantOrganizationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        validateRetailerFields(tenantOrganizationDTO);

        Optional<TenantOrganizationDTO> result = tenantOrganizationService.partialUpdate(tenantOrganizationDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantOrganizationDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /tenant-organizations} : get all the tenantOrganizations.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of tenantOrganizations in body.
     */
    @GetMapping("")
    public ResponseEntity<List<TenantOrganizationDTO>> getAllTenantOrganizations(
        TenantOrganizationCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get TenantOrganizations by criteria: {}", criteria);

        Page<TenantOrganizationDTO> page = tenantOrganizationQueryService.findByCriteria(criteria, pageable);
        tenantOrganizationService.attachWebsiteTenantIds(page.getContent());
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /tenant-organizations/search} : admin workspace search.
     * Matches {@code q} (contains, case-insensitive) against organization name, domain, contact email,
     * city and any website Tenant ID, in one query. Best matches first; {@code X-Total-Count} is exact.
     *
     * @param q text to match; blank lists every organization.
     * @param isActive optional active filter.
     * @param suspended optional filter: website or dashboard suspended.
     * @param hasTenantId optional filter: organization owns at least one website Tenant ID.
     * @param siteType optional {@code tenant_settings.site_type} filter.
     */
    @GetMapping("/search")
    public ResponseEntity<List<TenantOrganizationDTO>> searchTenantOrganizations(
        @RequestParam(name = "q", required = false) String q,
        @RequestParam(name = "isActive", required = false) Boolean isActive,
        @RequestParam(name = "suspended", required = false) Boolean suspended,
        @RequestParam(name = "hasTenantId", required = false) Boolean hasTenantId,
        @RequestParam(name = "siteType", required = false) String siteType,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to search TenantOrganizations: q={}", q);
        Page<TenantOrganizationDTO> page = tenantOrganizationService.searchWorkspace(
            q,
            isActive,
            suspended,
            hasTenantId,
            siteType,
            pageable
        );
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /tenant-organizations/count} : count all the tenantOrganizations.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countTenantOrganizations(TenantOrganizationCriteria criteria) {
        log.debug("REST request to count TenantOrganizations by criteria: {}", criteria);
        return ResponseEntity.ok().body(tenantOrganizationQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /tenant-organizations/tenant-ids} : all tenant IDs (strings only).
     * Lightweight projection so clients can compute the next tenant sequence number
     * without enumerating full organization rows page by page.
     */
    @GetMapping("/tenant-ids")
    public ResponseEntity<List<String>> getAllTenantIds() {
        log.debug("REST request to get all TenantOrganization tenant IDs");
        return ResponseEntity.ok().body(tenantSettingsRepository.findAllTenantIds());
    }

    /**
     * {@code GET  /tenant-organizations/:id} : get the "id" tenantOrganization.
     *
     * @param id the id of the tenantOrganizationDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the tenantOrganizationDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}/websites")
    public ResponseEntity<OrganizationWebsitesDTO> getOrganizationWebsites(@PathVariable Long id) {
        log.debug("REST request to get websites for TenantOrganization : {}", id);
        if (!tenantOrganizationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tenantOrganizationService.findWebsites(id));
    }

    @PutMapping("/{id}/parent")
    public ResponseEntity<TenantOrganizationDTO> assignOrganizationParent(
        @PathVariable Long id,
        @RequestBody OrganizationParentAssignmentDTO assignment
    ) {
        log.debug("REST request to assign parent {} for TenantOrganization : {}", assignment.getParentOrganizationId(), id);
        TenantOrganizationDTO result = tenantOrganizationService.assignParent(id, assignment.getParentOrganizationId());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantOrganizationDTO> getTenantOrganization(@PathVariable Long id) {
        log.debug("REST request to get TenantOrganization : {}", id);
        Optional<TenantOrganizationDTO> tenantOrganizationDTO = tenantOrganizationService.findOne(id);
        return ResponseUtil.wrapOrNotFound(tenantOrganizationDTO);
    }

    /** Retailer pack lives on the organization; product site_type is on tenant_settings. */
    private void validateRetailerFields(TenantOrganizationDTO tenantOrganizationDTO) {
        RetailSiteTypes.normalize(tenantOrganizationDTO);
        if (tenantOrganizationDTO.getRetailerTypeCode() != null && !tenantOrganizationDTO.getRetailerTypeCode().isBlank()) {
            retailerTypeLookup.requirePackForSite(tenantOrganizationDTO.getRetailerTypeCode(), null, RetailSiteTypes.RETAIL);
        }
    }

    /**
     * {@code DELETE  /tenant-organizations/:id} : delete the "id" tenantOrganization.
     *
     * @param id the id of the tenantOrganizationDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenantOrganization(@PathVariable Long id) {
        log.debug("REST request to delete TenantOrganization : {}", id);
        tenantOrganizationService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
