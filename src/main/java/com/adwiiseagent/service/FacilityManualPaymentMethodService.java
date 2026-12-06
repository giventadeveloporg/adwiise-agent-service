package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilityManualPaymentMethod;
import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.domain.PaymentProviderConfig;
import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.FacilityManualPaymentMethodRepository;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.repository.PaymentProviderConfigRepository;
import com.adwiiseagent.service.dto.FacilityManualPaymentMethodDTO;
import com.adwiiseagent.service.mapper.FacilityManualPaymentMethodMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manual payment methods a facility space accepts (mirror of EventManualPaymentMethodService).
 */
@Service
@Transactional
public class FacilityManualPaymentMethodService {

    public static final String SOURCE_FACILITY = "FACILITY";
    public static final String SOURCE_TENANT = "TENANT";

    private static final String ENTITY_NAME = "facilityManualPaymentMethod";

    private final Logger log = LoggerFactory.getLogger(FacilityManualPaymentMethodService.class);

    private final FacilityManualPaymentMethodRepository repository;
    private final FacilityManualPaymentMethodMapper mapper;
    private final FacilitySpaceRepository facilitySpaceRepository;
    private final PaymentProviderConfigRepository paymentProviderConfigRepository;
    private final ObjectMapper objectMapper;

    public FacilityManualPaymentMethodService(
        FacilityManualPaymentMethodRepository repository,
        FacilityManualPaymentMethodMapper mapper,
        FacilitySpaceRepository facilitySpaceRepository,
        PaymentProviderConfigRepository paymentProviderConfigRepository,
        ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.facilitySpaceRepository = facilitySpaceRepository;
        this.paymentProviderConfigRepository = paymentProviderConfigRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<FacilityManualPaymentMethodDTO> findForSpace(String tenantId, Long spaceId) {
        requireSpaceOfTenant(tenantId, spaceId);
        return mapper.toDto(repository.findByTenantIdAndFacilitySpaceIdOrderByDisplayOrderAscIdAsc(tenantId, spaceId));
    }

    @Transactional(readOnly = true)
    public List<FacilityManualPaymentMethodDTO> findAvailableForCheckout(String tenantId, Long spaceId) {
        requireSpaceOfTenant(tenantId, spaceId);
        List<FacilityManualPaymentMethod> rows = repository.findByTenantIdAndFacilitySpaceIdOrderByDisplayOrderAscIdAsc(tenantId, spaceId);
        if (!rows.isEmpty()) {
            return rows.stream().filter(r -> Boolean.TRUE.equals(r.getIsEnabled())).map(mapper::toDto).toList();
        }
        return tenantFallback(tenantId, spaceId);
    }

    @Transactional(readOnly = true)
    public Optional<FacilityManualPaymentMethodDTO> resolveForRequest(String tenantId, Long spaceId, ManualPaymentMethodType type) {
        List<FacilityManualPaymentMethodDTO> available = findAvailableForCheckout(tenantId, spaceId);
        if (available.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(
            available
                .stream()
                .filter(m -> m.getPaymentMethodType() == type)
                .findFirst()
                .orElseThrow(() ->
                    new BadRequestAlertException(
                        "This payment method is not accepted for this facility space",
                        "facilityManualPaymentRequest",
                        "paymentMethodNotAllowed"
                    )
                )
        );
    }

    public List<FacilityManualPaymentMethodDTO> replaceForSpace(
        String tenantId,
        Long spaceId,
        List<FacilityManualPaymentMethodDTO> methods
    ) {
        requireSpaceOfTenant(tenantId, spaceId);
        List<FacilityManualPaymentMethodDTO> input = methods == null ? List.of() : methods;

        Set<ManualPaymentMethodType> seen = new HashSet<>();
        for (FacilityManualPaymentMethodDTO m : input) {
            if (m.getPaymentMethodType() == null) {
                throw new BadRequestAlertException("paymentMethodType is required", ENTITY_NAME, "paymentMethodTypeRequired");
            }
            if (!seen.add(m.getPaymentMethodType())) {
                throw new BadRequestAlertException("Duplicate payment method " + m.getPaymentMethodType(), ENTITY_NAME, "duplicateMethod");
            }
        }

        Map<ManualPaymentMethodType, FacilityManualPaymentMethod> existing = new EnumMap<>(ManualPaymentMethodType.class);
        for (FacilityManualPaymentMethod row : repository.findByTenantIdAndFacilitySpaceIdOrderByDisplayOrderAscIdAsc(tenantId, spaceId)) {
            existing.put(row.getPaymentMethodType(), row);
        }

        ZonedDateTime now = ZonedDateTime.now();
        List<FacilityManualPaymentMethod> toSave = new ArrayList<>();
        int order = 0;
        for (FacilityManualPaymentMethodDTO m : input) {
            FacilityManualPaymentMethod row = existing.remove(m.getPaymentMethodType());
            if (row == null) {
                row = new FacilityManualPaymentMethod();
                row.setTenantId(tenantId);
                row.setFacilitySpaceId(spaceId);
                row.setPaymentMethodType(m.getPaymentMethodType());
                row.setCreatedAt(now);
            }
            row.setIsEnabled(m.getIsEnabled() == null || m.getIsEnabled());
            row.setDisplayOrder(order);
            row.setPayeeName(clean(m.getPayeeName(), 255));
            row.setPaymentHandle(clean(m.getPaymentHandle(), 255));
            row.setInstructions(clean(m.getInstructions(), 1000));
            row.setUpdatedAt(now);
            toSave.add(row);
            order++;
        }
        repository.deleteAll(existing.values());
        repository.flush();
        repository.saveAll(toSave);
        log.info("Saved {} facility manual payment methods for space {} (tenant {})", toSave.size(), spaceId, tenantId);
        return mapper.toDto(repository.findByTenantIdAndFacilitySpaceIdOrderByDisplayOrderAscIdAsc(tenantId, spaceId));
    }

    private List<FacilityManualPaymentMethodDTO> tenantFallback(String tenantId, Long spaceId) {
        List<FacilityManualPaymentMethodDTO> result = new ArrayList<>();
        int order = 0;
        for (PaymentProviderConfig cfg : paymentProviderConfigRepository.findByTenantIdAndIsActiveTrueOrderByFallbackOrderAsc(tenantId)) {
            ManualPaymentMethodType type = toManualType(cfg.getProviderName());
            if (type == null) {
                continue;
            }
            FacilityManualPaymentMethodDTO dto = new FacilityManualPaymentMethodDTO();
            dto.setTenantId(tenantId);
            dto.setFacilitySpaceId(spaceId);
            dto.setPaymentMethodType(type);
            dto.setIsEnabled(true);
            dto.setDisplayOrder(order++);
            dto.setSource(SOURCE_TENANT);
            applyTenantConfigJson(dto, cfg.getConfigurationJson());
            result.add(dto);
        }
        return result;
    }

    private void applyTenantConfigJson(FacilityManualPaymentMethodDTO dto, String json) {
        if (json == null || json.isBlank()) {
            return;
        }
        try {
            JsonNode node = objectMapper.readTree(json);
            if (node != null && node.isObject()) {
                dto.setPayeeName(firstText(node, "payeeName", "payableTo", "accountName"));
                dto.setPaymentHandle(firstText(node, "paymentHandle", "handle", "email", "phone"));
                dto.setInstructions(firstText(node, "instructions", "paymentInstructions"));
            }
        } catch (Exception e) {
            log.debug("Tenant manual payment configuration_json is not JSON; ignoring: {}", e.getMessage());
        }
    }

    private static String firstText(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode v = node.get(key);
            if (v != null && v.isTextual() && !v.asText().isBlank()) {
                return v.asText().trim();
            }
        }
        return null;
    }

    private static ManualPaymentMethodType toManualType(String providerName) {
        if (providerName == null) {
            return null;
        }
        try {
            return ManualPaymentMethodType.valueOf(providerName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String clean(String value, int max) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }

    private void requireSpaceOfTenant(String tenantId, Long spaceId) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantIdRequired");
        }
        FacilitySpace space = facilitySpaceRepository
            .findById(spaceId)
            .orElseThrow(() -> new EntityNotFoundException("Facility space not found: " + spaceId));
        if (space.getTenantId() != null && !space.getTenantId().equals(tenantId)) {
            throw new BadRequestAlertException("Space does not belong to this tenant", ENTITY_NAME, "tenantMismatch");
        }
    }
}
