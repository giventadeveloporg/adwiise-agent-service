package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.FacilityManualPaymentRequestRepository;
import com.adwiiseagent.security.TenantContext;
import com.adwiiseagent.service.FacilityManualPaymentRequestQueryService;
import com.adwiiseagent.service.FacilityManualPaymentRequestService;
import com.adwiiseagent.service.criteria.FacilityManualPaymentRequestCriteria;
import com.adwiiseagent.service.dto.FacilityManualPaymentRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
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

@RestController
@RequestMapping("/api/facility-manual-payments")
public class FacilityManualPaymentRequestResource {

    private final Logger log = LoggerFactory.getLogger(FacilityManualPaymentRequestResource.class);

    private static final String ENTITY_NAME = "facilityManualPaymentRequest";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final FacilityManualPaymentRequestService service;
    private final FacilityManualPaymentRequestRepository repository;
    private final FacilityManualPaymentRequestQueryService queryService;

    public FacilityManualPaymentRequestResource(
        FacilityManualPaymentRequestService service,
        FacilityManualPaymentRequestRepository repository,
        FacilityManualPaymentRequestQueryService queryService
    ) {
        this.service = service;
        this.repository = repository;
        this.queryService = queryService;
    }

    @PostMapping("")
    public ResponseEntity<FacilityManualPaymentRequestDTO> create(@Valid @RequestBody FacilityManualPaymentRequestDTO dto)
        throws URISyntaxException {
        log.debug("REST request to save FacilityManualPaymentRequest : {}", dto);
        if (dto.getId() != null) {
            throw new BadRequestAlertException("A new facility manual payment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        String tenantId = requireTenantId();
        dto.setTenantId(tenantId);
        FacilityManualPaymentRequestDTO result = service.save(dto);
        return ResponseEntity
            .created(new URI("/api/facility-manual-payments/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FacilityManualPaymentRequestDTO> partialUpdate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FacilityManualPaymentRequestDTO dto
    ) {
        log.debug("REST request to partial update FacilityManualPaymentRequest : {}, {}", id, dto);
        if (dto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!repository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        if (dto.getStatus() != null) {
            FacilityManualPaymentRequestDTO updated = service.updateStatus(
                id,
                requireTenantId(),
                dto.getStatus(),
                dto.getReceivedBy(),
                dto.getVoidReason()
            );
            return ResponseEntity.ok().body(updated);
        }
        Optional<FacilityManualPaymentRequestDTO> result = service.partialUpdate(dto);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<java.util.List<FacilityManualPaymentRequestDTO>> getAll(
        FacilityManualPaymentRequestCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get FacilityManualPaymentRequests by criteria: {}", criteria);
        String tenantId = TenantContext.getCurrentTenant();
        if (criteria == null) {
            criteria = new FacilityManualPaymentRequestCriteria();
        }
        if (tenantId != null && !tenantId.isEmpty() && criteria.getTenantId() == null) {
            criteria.setTenantId(new tech.jhipster.service.filter.StringFilter());
            criteria.getTenantId().setEquals(tenantId);
        }
        Page<FacilityManualPaymentRequestDTO> page = queryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count(FacilityManualPaymentRequestCriteria criteria) {
        String tenantId = TenantContext.getCurrentTenant();
        if (criteria == null) {
            criteria = new FacilityManualPaymentRequestCriteria();
        }
        if (tenantId != null && !tenantId.isEmpty() && criteria.getTenantId() == null) {
            criteria.setTenantId(new tech.jhipster.service.filter.StringFilter());
            criteria.getTenantId().setEquals(tenantId);
        }
        return ResponseEntity.ok().body(queryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacilityManualPaymentRequestDTO> get(@PathVariable Long id) {
        String tenantId = requireTenantId();
        Optional<FacilityManualPaymentRequestDTO> dto = service.findOne(id);
        dto.ifPresent(dtoValue -> {
            if (dtoValue.getTenantId() != null && !dtoValue.getTenantId().equals(tenantId)) {
                throw new BadRequestAlertException(
                    "Facility manual payment does not belong to the specified tenant",
                    ENTITY_NAME,
                    "tenantMismatch"
                );
            }
        });
        return ResponseUtil.wrapOrNotFound(dto);
    }

    @PostMapping("/{id}/mark-received")
    public ResponseEntity<FacilityManualPaymentRequestDTO> markReceived(
        @PathVariable Long id,
        @RequestBody(required = false) Map<String, String> body
    ) {
        String receivedBy = body != null ? body.get("receivedBy") : null;
        return ResponseEntity.ok(service.markReceived(id, requireTenantId(), receivedBy));
    }

    @PostMapping("/{id}/send-confirmation-email")
    public ResponseEntity<Map<String, Object>> sendConfirmationEmail(@PathVariable Long id) {
        String tenantId = requireTenantId();
        FacilityManualPaymentRequestDTO dto = service
            .findOne(id)
            .orElseThrow(() -> new BadRequestAlertException("Facility manual payment not found", ENTITY_NAME, "idnotfound"));
        if (dto.getTenantId() != null && !dto.getTenantId().equals(tenantId)) {
            throw new BadRequestAlertException(
                "Facility manual payment does not belong to the specified tenant",
                ENTITY_NAME,
                "tenantMismatch"
            );
        }
        service.triggerConfirmationEmail(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Confirmation email triggered"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private String requireTenantId() {
        String tenantId = TenantContext.getCurrentTenant();
        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantIdRequired");
        }
        return tenantId;
    }
}
