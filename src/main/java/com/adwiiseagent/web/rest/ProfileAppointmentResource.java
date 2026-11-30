package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfileAppointmentRepository;
import com.adwiiseagent.service.ProfileAppointmentQueryService;
import com.adwiiseagent.service.ProfileAppointmentService;
import com.adwiiseagent.service.criteria.ProfileAppointmentCriteria;
import com.adwiiseagent.service.dto.ProfileAppointmentDTO;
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

@RestController
@RequestMapping("/api/profile-appointments")
public class ProfileAppointmentResource {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileAppointmentResource.class);
    private static final String ENTITY_NAME = "profileAppointment";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProfileAppointmentService profileAppointmentService;
    private final ProfileAppointmentRepository profileAppointmentRepository;
    private final ProfileAppointmentQueryService profileAppointmentQueryService;

    public ProfileAppointmentResource(
        ProfileAppointmentService profileAppointmentService,
        ProfileAppointmentRepository profileAppointmentRepository,
        ProfileAppointmentQueryService profileAppointmentQueryService
    ) {
        this.profileAppointmentService = profileAppointmentService;
        this.profileAppointmentRepository = profileAppointmentRepository;
        this.profileAppointmentQueryService = profileAppointmentQueryService;
    }

    @PostMapping("")
    public ResponseEntity<ProfileAppointmentDTO> createProfileAppointment(@Valid @RequestBody ProfileAppointmentDTO profileAppointmentDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ProfileAppointment : {}", profileAppointmentDTO);
        if (profileAppointmentDTO.getId() != null) {
            throw new BadRequestAlertException("A new profileAppointment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        if (profileAppointmentDTO.getTenantId() == null || profileAppointmentDTO.getTenantId().isBlank()) {
            throw new BadRequestAlertException("tenantId is required when creating profileAppointment", ENTITY_NAME, "tenantidrequired");
        }
        ProfileAppointmentDTO result = profileAppointmentService.save(profileAppointmentDTO);
        return ResponseEntity
            .created(new URI("/api/profile-appointments/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfileAppointmentDTO> updateProfileAppointment(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProfileAppointmentDTO profileAppointmentDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ProfileAppointment : {}, {}", id, profileAppointmentDTO);
        if (profileAppointmentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, profileAppointmentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!profileAppointmentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        ProfileAppointmentDTO result = profileAppointmentService.update(profileAppointmentDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, profileAppointmentDTO.getId().toString()))
            .body(result);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProfileAppointmentDTO> partialUpdateProfileAppointment(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProfileAppointmentDTO profileAppointmentDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ProfileAppointment partially : {}, {}", id, profileAppointmentDTO);
        if (profileAppointmentDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, profileAppointmentDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!profileAppointmentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProfileAppointmentDTO> result = profileAppointmentService.partialUpdate(profileAppointmentDTO);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, profileAppointmentDTO.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<ProfileAppointmentDTO>> getAllProfileAppointments(
        ProfileAppointmentCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get ProfileAppointments by criteria: {}", criteria);
        Page<ProfileAppointmentDTO> page = profileAppointmentQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countProfileAppointments(ProfileAppointmentCriteria criteria) {
        LOG.debug("REST request to count ProfileAppointments by criteria: {}", criteria);
        return ResponseEntity.ok().body(profileAppointmentQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileAppointmentDTO> getProfileAppointment(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ProfileAppointment : {}", id);
        Optional<ProfileAppointmentDTO> profileAppointmentDTO = profileAppointmentService.findOne(id);
        return ResponseUtil.wrapOrNotFound(profileAppointmentDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfileAppointment(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ProfileAppointment : {}", id);
        profileAppointmentService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
