package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.FacilityBookingRepository;
import com.adwiiseagent.service.FacilityBookingQueryService;
import com.adwiiseagent.service.FacilityBookingService;
import com.adwiiseagent.service.criteria.FacilityBookingCriteria;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import com.adwiiseagent.service.dto.FacilityDepositIntentDTO;
import com.adwiiseagent.service.facility.FacilityRentalWorkflowService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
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
@RequestMapping("/api/facility-bookings")
public class FacilityBookingResource {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityBookingResource.class);
    private static final String ENTITY_NAME = "facilityBooking";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final FacilityBookingService service;
    private final FacilityBookingRepository repository;
    private final FacilityBookingQueryService queryService;
    private final FacilityRentalWorkflowService workflowService;

    public FacilityBookingResource(
        FacilityBookingService service,
        FacilityBookingRepository repository,
        FacilityBookingQueryService queryService,
        FacilityRentalWorkflowService workflowService
    ) {
        this.service = service;
        this.repository = repository;
        this.queryService = queryService;
        this.workflowService = workflowService;
    }

    @PostMapping("")
    public ResponseEntity<FacilityBookingDTO> create(@Valid @RequestBody FacilityBookingDTO dto) throws URISyntaxException {
        LOG.debug("REST request to create FacilityBooking request : {}", dto);
        if (dto.getId() != null) {
            throw new BadRequestAlertException("A new facilityBooking cannot already have an ID", ENTITY_NAME, "idexists");
        }
        FacilityBookingDTO result = workflowService.createRequest(dto);
        return ResponseEntity
            .created(new URI("/api/facility-bookings/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FacilityBookingDTO> update(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody FacilityBookingDTO dto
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
    public ResponseEntity<FacilityBookingDTO> partialUpdate(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FacilityBookingDTO dto
    ) {
        if (dto.getId() == null) throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        if (!Objects.equals(id, dto.getId())) throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        if (!repository.existsById(id)) throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        Optional<FacilityBookingDTO> result = service.partialUpdate(dto);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<FacilityBookingDTO>> getAll(
        FacilityBookingCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        Page<FacilityBookingDTO> page = queryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count(FacilityBookingCriteria criteria) {
        return ResponseEntity.ok().body(queryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacilityBookingDTO> get(@PathVariable("id") Long id) {
        return ResponseUtil.wrapOrNotFound(service.findOne(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<FacilityBookingDTO> approve(
        @PathVariable("id") Long id,
        @RequestBody(required = false) Map<String, String> body
    ) {
        String notes = body != null ? body.get("adminNotes") : null;
        return ResponseEntity.ok(workflowService.approve(id, notes));
    }

    @PostMapping("/{id}/deny")
    public ResponseEntity<FacilityBookingDTO> deny(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, String> body) {
        String notes = body != null ? body.get("adminNotes") : null;
        return ResponseEntity.ok(workflowService.deny(id, notes));
    }

    @PostMapping("/{id}/create-deposit-intent")
    public ResponseEntity<FacilityDepositIntentDTO> createDepositIntent(@PathVariable("id") Long id) {
        return ResponseEntity.ok(workflowService.createDepositIntent(id));
    }

    @PostMapping("/confirm-deposit")
    public ResponseEntity<FacilityBookingDTO> confirmDeposit(@RequestBody Map<String, String> body) {
        String paymentIntentId = body != null ? body.get("paymentIntentId") : null;
        String chargeId = body != null ? body.get("chargeId") : null;
        if (paymentIntentId == null || paymentIntentId.isBlank()) {
            throw new BadRequestAlertException("paymentIntentId is required", ENTITY_NAME, "pirequired");
        }
        return ResponseUtil.wrapOrNotFound(workflowService.confirmDepositFromPaymentIntent(paymentIntentId, chargeId));
    }
}
