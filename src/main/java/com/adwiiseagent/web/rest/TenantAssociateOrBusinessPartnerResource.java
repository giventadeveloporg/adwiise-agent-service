package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantAssociateOrBusinessPartnerRepository;
import com.adwiiseagent.service.TenantAssociateOrBusinessPartnerQueryService;
import com.adwiiseagent.service.TenantAssociateOrBusinessPartnerService;
import com.adwiiseagent.service.criteria.TenantAssociateOrBusinessPartnerCriteria;
import com.adwiiseagent.service.dto.TenantAssociateOrBusinessPartnerDTO;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.adwiiseagent.domain.TenantAssociateOrBusinessPartner}.
 */
@RestController
@RequestMapping("/api/tenant-associate-or-business-partners")
public class TenantAssociateOrBusinessPartnerResource {

    private final Logger log = LoggerFactory.getLogger(TenantAssociateOrBusinessPartnerResource.class);

    private static final String ENTITY_NAME = "tenantAssociateOrBusinessPartner";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TenantAssociateOrBusinessPartnerService tenantAssociateOrBusinessPartnerService;

    private final TenantAssociateOrBusinessPartnerRepository tenantAssociateOrBusinessPartnerRepository;

    private final TenantAssociateOrBusinessPartnerQueryService tenantAssociateOrBusinessPartnerQueryService;

    public TenantAssociateOrBusinessPartnerResource(
        TenantAssociateOrBusinessPartnerService tenantAssociateOrBusinessPartnerService,
        TenantAssociateOrBusinessPartnerRepository tenantAssociateOrBusinessPartnerRepository,
        TenantAssociateOrBusinessPartnerQueryService tenantAssociateOrBusinessPartnerQueryService
    ) {
        this.tenantAssociateOrBusinessPartnerService = tenantAssociateOrBusinessPartnerService;
        this.tenantAssociateOrBusinessPartnerRepository = tenantAssociateOrBusinessPartnerRepository;
        this.tenantAssociateOrBusinessPartnerQueryService = tenantAssociateOrBusinessPartnerQueryService;
    }

    @PostMapping("")
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> createTenantAssociateOrBusinessPartner(
        @Valid @RequestBody TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO
    ) throws URISyntaxException {
        log.debug("REST request to save TenantAssociateOrBusinessPartner : {}", tenantAssociateOrBusinessPartnerDTO);
        if (tenantAssociateOrBusinessPartnerDTO.getId() != null) {
            throw new BadRequestAlertException("A new tenantAssociateOrBusinessPartner cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tenantAssociateOrBusinessPartnerDTO = tenantAssociateOrBusinessPartnerService.save(tenantAssociateOrBusinessPartnerDTO);
        return ResponseEntity
            .created(new URI("/api/tenant-associate-or-business-partners/" + tenantAssociateOrBusinessPartnerDTO.getId()))
            .headers(
                HeaderUtil.createEntityCreationAlert(
                    applicationName,
                    true,
                    ENTITY_NAME,
                    tenantAssociateOrBusinessPartnerDTO.getId().toString()
                )
            )
            .body(tenantAssociateOrBusinessPartnerDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> updateTenantAssociateOrBusinessPartner(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO
    ) throws URISyntaxException {
        log.debug("REST request to update TenantAssociateOrBusinessPartner : {}, {}", id, tenantAssociateOrBusinessPartnerDTO);
        if (tenantAssociateOrBusinessPartnerDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantAssociateOrBusinessPartnerDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tenantAssociateOrBusinessPartnerRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        tenantAssociateOrBusinessPartnerDTO = tenantAssociateOrBusinessPartnerService.update(tenantAssociateOrBusinessPartnerDTO);
        return ResponseEntity
            .ok()
            .headers(
                HeaderUtil.createEntityUpdateAlert(
                    applicationName,
                    true,
                    ENTITY_NAME,
                    tenantAssociateOrBusinessPartnerDTO.getId().toString()
                )
            )
            .body(tenantAssociateOrBusinessPartnerDTO);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> partialUpdateTenantAssociateOrBusinessPartner(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TenantAssociateOrBusinessPartnerDTO tenantAssociateOrBusinessPartnerDTO
    ) throws URISyntaxException {
        log.debug(
            "REST request to partial update TenantAssociateOrBusinessPartner partially : {}, {}",
            id,
            tenantAssociateOrBusinessPartnerDTO
        );
        if (tenantAssociateOrBusinessPartnerDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantAssociateOrBusinessPartnerDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tenantAssociateOrBusinessPartnerRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TenantAssociateOrBusinessPartnerDTO> result = tenantAssociateOrBusinessPartnerService.partialUpdate(
            tenantAssociateOrBusinessPartnerDTO
        );

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantAssociateOrBusinessPartnerDTO.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<TenantAssociateOrBusinessPartnerDTO>> getAllTenantAssociateOrBusinessPartners(
        TenantAssociateOrBusinessPartnerCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get TenantAssociateOrBusinessPartners by criteria: {}", criteria);

        final Page<TenantAssociateOrBusinessPartnerDTO> page = tenantAssociateOrBusinessPartnerQueryService.findByCriteria(
            criteria,
            pageable
        );
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countTenantAssociateOrBusinessPartners(TenantAssociateOrBusinessPartnerCriteria criteria) {
        log.debug("REST request to count TenantAssociateOrBusinessPartners by criteria: {}", criteria);
        return ResponseEntity.ok().body(tenantAssociateOrBusinessPartnerQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> getTenantAssociateOrBusinessPartner(@PathVariable("id") Long id) {
        log.debug("REST request to get TenantAssociateOrBusinessPartner : {}", id);
        Optional<TenantAssociateOrBusinessPartnerDTO> tenantAssociateOrBusinessPartnerDTO = tenantAssociateOrBusinessPartnerService.findOne(
            id
        );
        return ResponseUtil.wrapOrNotFound(tenantAssociateOrBusinessPartnerDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenantAssociateOrBusinessPartner(@PathVariable("id") Long id) {
        log.debug("REST request to delete TenantAssociateOrBusinessPartner : {}", id);
        tenantAssociateOrBusinessPartnerService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<TenantAssociateOrBusinessPartnerDTO>> getActiveTenantAssociateOrBusinessPartners(
        @RequestParam("isActive") Boolean isActive
    ) {
        log.debug("REST request to get active TenantAssociateOrBusinessPartners : {}", isActive);
        List<TenantAssociateOrBusinessPartnerDTO> associates = tenantAssociateOrBusinessPartnerService.findByIsActive(isActive);
        return ResponseEntity.ok().body(associates);
    }

    @GetMapping("/associate-or-business-partner-type/{associateOrBusinessPartnerType}")
    public ResponseEntity<List<TenantAssociateOrBusinessPartnerDTO>> getTenantAssociateOrBusinessPartnersByType(
        @PathVariable("associateOrBusinessPartnerType") String associateOrBusinessPartnerType
    ) {
        log.debug("REST request to get TenantAssociateOrBusinessPartners by associate type : {}", associateOrBusinessPartnerType);
        List<TenantAssociateOrBusinessPartnerDTO> associates = tenantAssociateOrBusinessPartnerService.findByAssociateOrBusinessPartnerType(
            associateOrBusinessPartnerType
        );
        return ResponseEntity.ok().body(associates);
    }

    @GetMapping("/priority")
    public ResponseEntity<List<TenantAssociateOrBusinessPartnerDTO>> getTenantAssociateOrBusinessPartnersOrderByPriority() {
        log.debug("REST request to get TenantAssociateOrBusinessPartners ordered by priority");
        List<TenantAssociateOrBusinessPartnerDTO> associates = tenantAssociateOrBusinessPartnerService.findAllOrderByPriorityRanking();
        return ResponseEntity.ok().body(associates);
    }

    @PostMapping(value = "/upload/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> uploadTenantAssociateOrBusinessPartnerLogo(
        @RequestParam("file") MultipartFile file,
        @RequestParam("id") Long id,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        log.debug("REST request to upload logo for TenantAssociateOrBusinessPartner id={}", id);
        TenantAssociateOrBusinessPartnerDTO result = tenantAssociateOrBusinessPartnerService.uploadLogo(id, tenantId, file);
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/upload/banner", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> uploadTenantAssociateOrBusinessPartnerBanner(
        @RequestParam("file") MultipartFile file,
        @RequestParam("id") Long id,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        log.debug("REST request to upload banner for TenantAssociateOrBusinessPartner id={}", id);
        TenantAssociateOrBusinessPartnerDTO result = tenantAssociateOrBusinessPartnerService.uploadBanner(id, tenantId, file);
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "/upload/hero", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantAssociateOrBusinessPartnerDTO> uploadTenantAssociateOrBusinessPartnerHero(
        @RequestParam("file") MultipartFile file,
        @RequestParam("id") Long id,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        log.debug("REST request to upload hero for TenantAssociateOrBusinessPartner id={}", id);
        TenantAssociateOrBusinessPartnerDTO result = tenantAssociateOrBusinessPartnerService.uploadHero(id, tenantId, file);
        return ResponseEntity.ok(result);
    }
}
