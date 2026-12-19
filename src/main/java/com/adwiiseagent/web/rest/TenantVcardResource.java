package com.adwiiseagent.web.rest;

import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.TenantVcardRepository;
import com.adwiiseagent.security.TenantContext;
import com.adwiiseagent.service.TenantVcardQueryService;
import com.adwiiseagent.service.TenantVcardService;
import com.adwiiseagent.service.criteria.TenantVcardCriteria;
import com.adwiiseagent.service.dto.TenantVcardDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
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
 * REST controller for managing {@link com.adwiiseagent.domain.TenantVcard}.
 */
@RestController
@RequestMapping("/api/tenant-vcards")
public class TenantVcardResource {

    private static final String ENTITY_NAME = "tenantVcard";
    private static final MediaType MEDIA_TYPE_VCARD = new MediaType("text", "vcard", StandardCharsets.UTF_8);

    private final Logger log = LoggerFactory.getLogger(TenantVcardResource.class);

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TenantVcardService tenantVcardService;
    private final TenantVcardRepository tenantVcardRepository;
    private final TenantVcardQueryService tenantVcardQueryService;

    public TenantVcardResource(
        TenantVcardService tenantVcardService,
        TenantVcardRepository tenantVcardRepository,
        TenantVcardQueryService tenantVcardQueryService
    ) {
        this.tenantVcardService = tenantVcardService;
        this.tenantVcardRepository = tenantVcardRepository;
        this.tenantVcardQueryService = tenantVcardQueryService;
    }

    @PostMapping("")
    public ResponseEntity<TenantVcardDTO> createTenantVcard(@Valid @RequestBody TenantVcardDTO dto) throws URISyntaxException {
        log.debug("REST request to save TenantVcard : {}", dto);
        if (dto.getId() != null) {
            throw new BadRequestAlertException("A new tenantVcard cannot already have an ID", ENTITY_NAME, "idexists");
        }
        dto = tenantVcardService.save(dto);
        return ResponseEntity
            .created(new URI("/api/tenant-vcards/" + dto.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, dto.getId().toString()))
            .body(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantVcardDTO> updateTenantVcard(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TenantVcardDTO dto
    ) {
        log.debug("REST request to update TenantVcard : {}, {}", id, dto);
        if (dto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!tenantVcardRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        dto = tenantVcardService.update(dto);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString()))
            .body(dto);
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TenantVcardDTO> partialUpdateTenantVcard(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TenantVcardDTO dto
    ) {
        log.debug("REST request to partial update TenantVcard : {}, {}", id, dto);
        if (dto.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dto.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!tenantVcardRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        Optional<TenantVcardDTO> result = tenantVcardService.partialUpdate(dto);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dto.getId().toString())
        );
    }

    @GetMapping("")
    public ResponseEntity<List<TenantVcardDTO>> getAllTenantVcards(
        TenantVcardCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        final Page<TenantVcardDTO> page = tenantVcardQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countTenantVcards(TenantVcardCriteria criteria) {
        return ResponseEntity.ok().body(tenantVcardQueryService.countByCriteria(criteria));
    }

    @GetMapping("/primary")
    public ResponseEntity<Map<String, Object>> getPrimaryMeta(@RequestParam(value = "tenantId", required = false) String tenantId) {
        String tid = resolveTenantId(tenantId);
        Optional<TenantVcardService.VcardMeta> metaOpt = tenantVcardService.findActivePrimaryMeta(tid);
        if (metaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TenantVcardService.VcardMeta card = metaOpt.orElseThrow();
        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noCache())
            .body(
                Map.of("enabled", true, "displayName", card.displayName(), "filename", card.filename(), "enableQrCode", card.enableQrCode())
            );
    }

    @GetMapping("/primary/download")
    public ResponseEntity<byte[]> downloadPrimary(@RequestParam(value = "tenantId", required = false) String tenantId) {
        String tid = resolveTenantId(tenantId);
        return tenantVcardService.renderPrimary(tid).map(this::buildVcardResponse).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/by-slug/{slug}/download")
    public ResponseEntity<byte[]> downloadBySlug(
        @PathVariable("slug") String slug,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        String tid = resolveTenantId(tenantId);
        return tenantVcardService.renderBySlug(tid, slug).map(this::buildVcardResponse).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadById(@PathVariable("id") Long id) {
        return tenantVcardService.renderById(id).map(this::buildVcardResponse).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generateQr(
        @RequestParam("url") String targetUrl,
        @RequestParam(value = "size", defaultValue = "320") int size
    ) {
        if (targetUrl == null || (!targetUrl.startsWith("http://") && !targetUrl.startsWith("https://"))) {
            throw new BadRequestAlertException("A valid http(s) URL is required", ENTITY_NAME, "invalidurl");
        }
        byte[] png = tenantVcardService.generateQrPng(targetUrl, size);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).cacheControl(CacheControl.noCache()).body(png);
    }

    @PostMapping(value = "/{id}/upload-vcf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantVcardDTO> uploadCustomVcf(
        @PathVariable("id") Long id,
        @RequestParam("file") MultipartFile file,
        @RequestParam(value = "tenantId", required = false) String tenantId
    ) {
        String tid = resolveTenantIdOptional(tenantId);
        TenantVcardDTO updated = tenantVcardService.uploadCustomVcf(id, tid, file);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, updated.getId().toString()))
            .body(updated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantVcardDTO> getTenantVcard(@PathVariable("id") Long id) {
        return ResponseUtil.wrapOrNotFound(tenantVcardService.findOne(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenantVcard(@PathVariable("id") Long id) {
        tenantVcardService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private ResponseEntity<byte[]> buildVcardResponse(TenantVcardService.RenderedVcard card) {
        byte[] bytes = card.content().getBytes(StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MEDIA_TYPE_VCARD);
        headers.setContentDisposition(ContentDisposition.attachment().filename(card.filename(), StandardCharsets.UTF_8).build());
        headers.setContentLength(bytes.length);
        headers.set("X-Content-Type-Options", "nosniff");
        return ResponseEntity.ok().headers(headers).cacheControl(CacheControl.noCache()).body(bytes);
    }

    private String resolveTenantId(String explicit) {
        String tid = resolveTenantIdOptional(explicit);
        if (tid == null) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantidrequired");
        }
        return tid;
    }

    private String resolveTenantIdOptional(String explicit) {
        if (explicit != null && !explicit.trim().isEmpty()) {
            return explicit.trim();
        }
        String ctx = TenantContext.getCurrentTenant();
        return ctx != null && !ctx.trim().isEmpty() ? ctx.trim() : null;
    }
}
