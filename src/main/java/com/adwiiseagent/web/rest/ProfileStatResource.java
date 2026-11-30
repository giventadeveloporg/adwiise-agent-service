package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.ProfileStatRepository;
import com.adwiiseagent.service.ProfileStatQueryService;
import com.adwiiseagent.service.ProfileStatService;
import com.adwiiseagent.service.criteria.ProfileStatCriteria;
import com.adwiiseagent.service.dto.ProfileStatDTO;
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
@RequestMapping("/api/profile-stats")
public class ProfileStatResource {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileStatResource.class);
    private static final String ENTITY_NAME = "profileStat";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProfileStatService profileStatService;
    private final ProfileStatRepository profileStatRepository;
    private final ProfileStatQueryService profileStatQueryService;

    public ProfileStatResource(
        ProfileStatService profileStatService,
        ProfileStatRepository profileStatRepository,
        ProfileStatQueryService profileStatQueryService
    ) {
        this.profileStatService = profileStatService;
        this.profileStatRepository = profileStatRepository;
        this.profileStatQueryService = profileStatQueryService;
    }

    @PostMapping("")
    public ResponseEntity<ProfileStatDTO> createProfileStat(@Valid @RequestBody ProfileStatDTO profileStatDTO) throws URISyntaxException {
        LOG.debug("REST request to save ProfileStat : {}", profileStatDTO);
        if (profileStatDTO.getId() != null) {
            throw new BadRequestAlertException("A new profileStat cannot already have an ID", ENTITY_NAME, "idexists");
        }
        if (profileStatDTO.getTenantId() == null || profileStatDTO.getTenantId().isBlank()) {
            throw new BadRequestAlertException("tenantId is required when creating profileStat", ENTITY_NAME, "tenantidrequired");
        }
        ProfileStatDTO result = profileStatService.save(profileStatDTO);
        return ResponseEntity
            .created(new URI("/api/profile-stats/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfileStatDTO> updateProfileStat(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProfileStatDTO profileStatDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ProfileStat : {}, {}", id, profileStatDTO);
        if (profileStatDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, profileStatDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!profileStatRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        ProfileStatDTO result = profileStatService.update(profileStatDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, profileStatDTO.getId().toString()))
            .body(result);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProfileStatDTO> partialUpdateProfileStat(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProfileStatDTO profileStatDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ProfileStat partially : {}, {}", id, profileStatDTO);
        if (profileStatDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, profileStatDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!profileStatRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProfileStatDTO> result = profileStatService.partialUpdate(profileStatDTO);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, profileStatDTO.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<ProfileStatDTO>> getAllProfileStats(
        ProfileStatCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get ProfileStats by criteria: {}", criteria);
        Page<ProfileStatDTO> page = profileStatQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countProfileStats(ProfileStatCriteria criteria) {
        LOG.debug("REST request to count ProfileStats by criteria: {}", criteria);
        return ResponseEntity.ok().body(profileStatQueryService.countByCriteria(criteria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileStatDTO> getProfileStat(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ProfileStat : {}", id);
        Optional<ProfileStatDTO> profileStatDTO = profileStatService.findOne(id);
        return ResponseUtil.wrapOrNotFound(profileStatDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfileStat(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ProfileStat : {}", id);
        profileStatService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
