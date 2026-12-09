package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.FacilitySpaceQueryService;
import com.adwiiseagent.service.FacilitySpaceService;
import com.adwiiseagent.service.criteria.FacilitySpaceCriteria;
import com.adwiiseagent.service.dto.FacilityAvailabilityIntervalDTO;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import com.adwiiseagent.service.facility.FacilityRentalWorkflowService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.ZonedDateTime;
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

@RestController
@RequestMapping("/api/facility-spaces")
public class FacilitySpaceResource {

    private static final Logger LOG = LoggerFactory.getLogger(FacilitySpaceResource.class);
    private static final String ENTITY_NAME = "facilitySpace";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final FacilitySpaceService service;
    private final FacilitySpaceRepository repository;
    private final FacilitySpaceQueryService queryService;
    private final FacilityRentalWorkflowService workflowService;

    public FacilitySpaceResource(
        FacilitySpaceService service,
        FacilitySpaceRepository repository,
        FacilitySpaceQueryService queryService,
        FacilityRentalWorkflowService workflowService
    ) {
        this.service = service;
        this.repository = repository;
        this.queryService = queryService;
        this.workflowService = workflowService;
    }

    @PostMapping("")
    public ResponseEntity<FacilitySpaceDTO> create(@Valid @RequestBody FacilitySpaceDTO dto) throws URISyntaxException {
        LOG.debug("REST request to save FacilitySpace : {}", dto);
        if (dto.getId() != null) {
            throw new BadRequestAlertException("A new facilitySpace cannot already have an ID", ENTITY_NAME, "idexists");
        }
        if (dto.getTenantId() == null || dto.getTenantId().isBlank()) {
            throw new BadRequestAlertException("tenantId is required", ENTITY_NAME, "tenantidrequired");
        }
        dto = service.save(dto);
        return ResponseEntity
            .created(new URI("/api/facility-spaces/" + dto.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, dto.getId().toString()))
            .body(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FacilitySpaceDTO> update(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody FacilitySpaceDTO dto
    ) {
        if (dto.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, dto.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!repository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        dto = service.update(dto);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString()))
            .body(dto);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FacilitySpaceDTO> partialUpdate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FacilitySpaceDTO dto
    ) {
        if (dto.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, dto.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!repository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        Optional<FacilitySpaceDTO> result = service.partialUpdate(dto);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<FacilitySpaceDTO>> getAll(
        FacilitySpaceCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        Page<FacilitySpaceDTO> page = queryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count(FacilitySpaceCriteria criteria) {
        return ResponseEntity.ok().body(queryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacilitySpaceDTO> get(@PathVariable("id") Long id) {
        return ResponseUtil.wrapOrNotFound(service.findOne(id));
    }

    @PostMapping(value = "/{id}/upload/email-header-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FacilitySpaceDTO> uploadEmailHeaderImage(@PathVariable("id") Long id, @RequestParam("file") MultipartFile file) {
        LOG.debug("REST request to upload email header image for FacilitySpace : {}", id);
        try {
            FacilitySpaceDTO result = service.uploadEmailHeaderImage(id, file);
            return ResponseEntity
                .ok()
                .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                .body(result);
        } catch (EntityNotFoundException e) {
            LOG.error("Facility space not found for email header upload: {}", e.getMessage());
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, "idnotfound");
        } catch (IllegalArgumentException e) {
            LOG.error("Invalid facility space email header upload: {}", e.getMessage());
            throw new BadRequestAlertException(
                e.getMessage() != null ? e.getMessage() : "Invalid email header image upload",
                ENTITY_NAME,
                "invalidRequest"
            );
        } catch (Exception e) {
            LOG.error("Failed to upload facility space email header image", e);
            throw new BadRequestAlertException("Failed to upload email header image: " + e.getMessage(), ENTITY_NAME, "uploadFailed");
        }
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<List<FacilityAvailabilityIntervalDTO>> availability(
        @PathVariable("id") Long id,
        @RequestParam("from") ZonedDateTime from,
        @RequestParam("to") ZonedDateTime to
    ) {
        return ResponseEntity.ok(workflowService.availability(id, from, to));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
