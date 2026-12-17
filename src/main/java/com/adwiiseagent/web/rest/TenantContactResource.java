package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantContactRepository;
import com.adwiiseagent.service.TenantContactQueryService;
import com.adwiiseagent.service.TenantContactService;
import com.adwiiseagent.service.criteria.TenantContactCriteria;
import com.adwiiseagent.service.dto.TenantContactDTO;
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
 * REST controller for managing {@link com.adwiiseagent.domain.TenantContact}.
 */
@RestController
@RequestMapping("/api/tenant-contacts")
public class TenantContactResource {

    private final Logger log = LoggerFactory.getLogger(TenantContactResource.class);

    private static final String ENTITY_NAME = "tenantContact";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TenantContactService tenantContactService;
    private final TenantContactRepository tenantContactRepository;
    private final TenantContactQueryService tenantContactQueryService;

    public TenantContactResource(
        TenantContactService tenantContactService,
        TenantContactRepository tenantContactRepository,
        TenantContactQueryService tenantContactQueryService
    ) {
        this.tenantContactService = tenantContactService;
        this.tenantContactRepository = tenantContactRepository;
        this.tenantContactQueryService = tenantContactQueryService;
    }

    @PostMapping("")
    public ResponseEntity<TenantContactDTO> createTenantContact(@Valid @RequestBody TenantContactDTO tenantContactDTO)
        throws URISyntaxException {
        log.debug("REST request to save TenantContact : {}", tenantContactDTO);
        if (tenantContactDTO.getId() != null) {
            throw new BadRequestAlertException("A new tenantContact cannot already have an ID", ENTITY_NAME, "idexists");
        }
        tenantContactDTO = tenantContactService.save(tenantContactDTO);
        return ResponseEntity
            .created(new URI("/api/tenant-contacts/" + tenantContactDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tenantContactDTO.getId().toString()))
            .body(tenantContactDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantContactDTO> updateTenantContact(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TenantContactDTO tenantContactDTO
    ) {
        log.debug("REST request to update TenantContact : {}, {}", id, tenantContactDTO);
        if (tenantContactDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantContactDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!tenantContactRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        tenantContactDTO = tenantContactService.update(tenantContactDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantContactDTO.getId().toString()))
            .body(tenantContactDTO);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TenantContactDTO> partialUpdateTenantContact(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TenantContactDTO tenantContactDTO
    ) {
        log.debug("REST request to partial update TenantContact : {}, {}", id, tenantContactDTO);
        if (tenantContactDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tenantContactDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!tenantContactRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        Optional<TenantContactDTO> result = tenantContactService.partialUpdate(tenantContactDTO);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tenantContactDTO.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<TenantContactDTO>> getAllTenantContacts(
        TenantContactCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get TenantContacts by criteria: {}", criteria);
        final Page<TenantContactDTO> page = tenantContactQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countTenantContacts(TenantContactCriteria criteria) {
        return ResponseEntity.ok().body(tenantContactQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantContactDTO> getTenantContact(@PathVariable("id") Long id) {
        Optional<TenantContactDTO> dto = tenantContactService.findOne(id);
        return ResponseUtil.wrapOrNotFound(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenantContact(@PathVariable("id") Long id) {
        tenantContactService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
