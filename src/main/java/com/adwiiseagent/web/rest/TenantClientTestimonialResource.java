package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantClientTestimonialRepository;
import com.adwiiseagent.service.TenantClientTestimonialQueryService;
import com.adwiiseagent.service.TenantClientTestimonialService;
import com.adwiiseagent.service.criteria.TenantClientTestimonialCriteria;
import com.adwiiseagent.service.dto.TenantClientTestimonialDTO;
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
 * REST controller for managing {@link com.adwiiseagent.domain.TenantClientTestimonial}.
 */
@RestController
@RequestMapping("/api/tenant-client-testimonials")
public class TenantClientTestimonialResource {

    private final Logger log = LoggerFactory.getLogger(TenantClientTestimonialResource.class);

    private static final String ENTITY_NAME = "tenantClientTestimonial";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TenantClientTestimonialService tenantClientTestimonialService;
    private final TenantClientTestimonialRepository tenantClientTestimonialRepository;
    private final TenantClientTestimonialQueryService tenantClientTestimonialQueryService;

    public TenantClientTestimonialResource(
        TenantClientTestimonialService tenantClientTestimonialService,
        TenantClientTestimonialRepository tenantClientTestimonialRepository,
        TenantClientTestimonialQueryService tenantClientTestimonialQueryService
    ) {
        this.tenantClientTestimonialService = tenantClientTestimonialService;
        this.tenantClientTestimonialRepository = tenantClientTestimonialRepository;
        this.tenantClientTestimonialQueryService = tenantClientTestimonialQueryService;
    }

    @PostMapping("")
    public ResponseEntity<TenantClientTestimonialDTO> createTenantClientTestimonial(
        @Valid @RequestBody TenantClientTestimonialDTO tenantClientTestimonialDTO
    ) throws URISyntaxException {
        log.debug("REST request to save TenantClientTestimonial : {}", tenantClientTestimonialDTO);
        if (tenantClientTestimonialDTO.getId() != null) {
            throw new BadRequestAlertException("A new tenantClientTestimonial cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tenantClientTestimonialDTO = tenantClientTestimonialService.save(tenantClientTestimonialDTO);
        return ResponseEntity
            .created(new URI("/api/tenant-client-testimonials/" + tenantClientTestimonialDTO.getId()))
            .headers(
                HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tenantClientTestimonialDTO.getId().toString())
            )
            .body(tenantClientTestimonialDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantClientTestimonialDTO> updateTenantClientTestimonial(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TenantClientTestimonialDTO tenantClientTestimonialDTO
    ) throws URISyntaxException {
        log.debug("REST request to update TenantClientTestimonial : {}, {}", id, tenantClientTestimonialDTO);
        if (tenantClientTestimonialDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantClientTestimonialDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!tenantClientTestimonialRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        tenantClientTestimonialDTO = tenantClientTestimonialService.update(tenantClientTestimonialDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantClientTestimonialDTO.getId().toString()))
            .body(tenantClientTestimonialDTO);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TenantClientTestimonialDTO> partialUpdateTenantClientTestimonial(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TenantClientTestimonialDTO tenantClientTestimonialDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update TenantClientTestimonial : {}, {}", id, tenantClientTestimonialDTO);
        if (tenantClientTestimonialDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantClientTestimonialDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!tenantClientTestimonialRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        Optional<TenantClientTestimonialDTO> result = tenantClientTestimonialService.partialUpdate(tenantClientTestimonialDTO);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantClientTestimonialDTO.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<TenantClientTestimonialDTO>> getAllTenantClientTestimonials(
        TenantClientTestimonialCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get TenantClientTestimonials by criteria: {}", criteria);
        final Page<TenantClientTestimonialDTO> page = tenantClientTestimonialQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countTenantClientTestimonials(TenantClientTestimonialCriteria criteria) {
        return ResponseEntity.ok().body(tenantClientTestimonialQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantClientTestimonialDTO> getTenantClientTestimonial(@PathVariable("id") Long id) {
        Optional<TenantClientTestimonialDTO> dto = tenantClientTestimonialService.findOne(id);
        return ResponseUtil.wrapOrNotFound(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenantClientTestimonial(@PathVariable("id") Long id) {
        tenantClientTestimonialService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<TenantClientTestimonialDTO>> getActiveTenantClientTestimonials(@RequestParam("isActive") Boolean isActive) {
        return ResponseEntity.ok().body(tenantClientTestimonialService.findByIsActive(isActive));
    }

    @GetMapping("/priority")
    public ResponseEntity<List<TenantClientTestimonialDTO>> getTenantClientTestimonialsOrderByPriority() {
        return ResponseEntity.ok().body(tenantClientTestimonialService.findAllOrderByPriorityRanking());
    }

    @PostMapping(value = "/upload/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantClientTestimonialDTO> uploadTenantClientTestimonialPhoto(
        @RequestParam("file") MultipartFile file,
        @RequestParam("id") Long id,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        return ResponseEntity.ok(tenantClientTestimonialService.uploadPhoto(id, tenantId, file));
    }

    @PostMapping(value = "/upload/banner", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantClientTestimonialDTO> uploadTenantClientTestimonialBanner(
        @RequestParam("file") MultipartFile file,
        @RequestParam("id") Long id,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        return ResponseEntity.ok(tenantClientTestimonialService.uploadBanner(id, tenantId, file));
    }
}
