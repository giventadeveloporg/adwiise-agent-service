package com.adwiiseagent.web.rest;

import com.adwiiseagent.domain.FacilityAmenityCatalog;
import com.adwiiseagent.repository.FacilityAmenityCatalogRepository;
import com.adwiiseagent.service.dto.FacilityAmenityCatalogDTO;
import com.adwiiseagent.service.mapper.FacilityAmenityCatalogMapper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/facility-amenity-catalogs")
public class FacilityAmenityCatalogResource {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityAmenityCatalogResource.class);

    private final FacilityAmenityCatalogRepository repository;
    private final FacilityAmenityCatalogMapper mapper;

    public FacilityAmenityCatalogResource(FacilityAmenityCatalogRepository repository, FacilityAmenityCatalogMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * List active catalog rows: global entries plus tenant-specific overrides when {@code tenantId} is set.
     */
    @GetMapping("")
    public ResponseEntity<List<FacilityAmenityCatalogDTO>> listActive(@RequestParam(value = "tenantId", required = false) String tenantId) {
        LOG.debug("REST request to get active FacilityAmenityCatalog entries, tenantId={}", tenantId);

        Map<String, FacilityAmenityCatalog> byCode = new LinkedHashMap<>();
        for (FacilityAmenityCatalog row : repository.findByTenantIdIsNullAndIsActiveTrueOrderBySortOrderAsc()) {
            byCode.put(row.getCode(), row);
        }

        String normalizedTenantId = tenantId == null ? null : tenantId.trim();
        if (normalizedTenantId != null && !normalizedTenantId.isEmpty()) {
            for (FacilityAmenityCatalog row : repository.findByTenantIdAndIsActiveTrueOrderBySortOrderAsc(normalizedTenantId)) {
                byCode.put(row.getCode(), row);
            }
        }

        List<FacilityAmenityCatalog> merged = new ArrayList<>(byCode.values());
        merged.sort(
            Comparator
                .comparing(FacilityAmenityCatalog::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(FacilityAmenityCatalog::getCode, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
        );

        return ResponseEntity.ok(mapper.toDto(merged));
    }
}
