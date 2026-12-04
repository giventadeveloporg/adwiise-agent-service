package com.adwiiseagent.service;

import com.adwiiseagent.domain.EventDetails;
import com.adwiiseagent.domain.EventManualPaymentMethod;
import com.adwiiseagent.domain.PaymentProviderConfig;
import com.adwiiseagent.domain.enumeration.ManualPaymentMethodType;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.EventDetailsRepository;
import com.adwiiseagent.repository.EventManualPaymentMethodRepository;
import com.adwiiseagent.repository.PaymentProviderConfigRepository;
import com.adwiiseagent.service.dto.EventManualPaymentMethodDTO;
import com.adwiiseagent.service.mapper.EventManualPaymentMethodMapper;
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
 * Manual payment methods an event accepts and their pay-to details.
 *
 * Checkout reads use the event's enabled rows. An event with no rows falls back to the tenant's
 * active manual methods in payment_provider_config (pay-to details read from configuration_json keys
 * payeeName, paymentHandle and instructions when it is JSON). An empty result means nothing is
 * configured, and the checkout shows every manual method as before.
 */
@Service
@Transactional
public class EventManualPaymentMethodService {

    public static final String SOURCE_EVENT = "EVENT";
    public static final String SOURCE_TENANT = "TENANT";

    private static final String ENTITY_NAME = "eventManualPaymentMethod";

    private final Logger log = LoggerFactory.getLogger(EventManualPaymentMethodService.class);

    private final EventManualPaymentMethodRepository repository;
    private final EventManualPaymentMethodMapper mapper;
    private final EventDetailsRepository eventDetailsRepository;
    private final PaymentProviderConfigRepository paymentProviderConfigRepository;
    private final ObjectMapper objectMapper;

    public EventManualPaymentMethodService(
        EventManualPaymentMethodRepository repository,
        EventManualPaymentMethodMapper mapper,
        EventDetailsRepository eventDetailsRepository,
        PaymentProviderConfigRepository paymentProviderConfigRepository,
        ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.eventDetailsRepository = eventDetailsRepository;
        this.paymentProviderConfigRepository = paymentProviderConfigRepository;
        this.objectMapper = objectMapper;
    }

    /** Every row for the event (enabled or not), for the admin editor. */
    @Transactional(readOnly = true)
    public List<EventManualPaymentMethodDTO> findForEvent(String tenantId, Long eventId) {
        requireEventOfTenant(tenantId, eventId);
        return mapper.toDto(repository.findByTenantIdAndEventIdOrderByDisplayOrderAscIdAsc(tenantId, eventId));
    }

    /** Methods the buyer may choose at checkout, with pay-to details. */
    @Transactional(readOnly = true)
    public List<EventManualPaymentMethodDTO> findAvailableForCheckout(String tenantId, Long eventId) {
        requireEventOfTenant(tenantId, eventId);
        List<EventManualPaymentMethod> rows = repository.findByTenantIdAndEventIdOrderByDisplayOrderAscIdAsc(tenantId, eventId);
        if (!rows.isEmpty()) {
            return rows.stream().filter(r -> Boolean.TRUE.equals(r.getIsEnabled())).map(mapper::toDto).toList();
        }
        return tenantFallback(tenantId, eventId);
    }

    /**
     * The checkout method for a new payment request, or empty when the event and tenant configure
     * none (every method is then allowed). Throws when the event limits its methods and this one is
     * not among them.
     */
    @Transactional(readOnly = true)
    public Optional<EventManualPaymentMethodDTO> resolveForRequest(String tenantId, Long eventId, ManualPaymentMethodType type) {
        List<EventManualPaymentMethodDTO> available = findAvailableForCheckout(tenantId, eventId);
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
                        "This payment method is not accepted for this event",
                        "manualPaymentRequest",
                        "paymentMethodNotAllowed"
                    )
                )
        );
    }

    /**
     * Replaces the event's methods with the given list, in checkout order: rows are updated by method
     * type, new types are added, and types missing from the list are removed. An empty list clears the event's own setting.
     */
    public List<EventManualPaymentMethodDTO> replaceForEvent(String tenantId, Long eventId, List<EventManualPaymentMethodDTO> methods) {
        requireEventOfTenant(tenantId, eventId);
        List<EventManualPaymentMethodDTO> input = methods == null ? List.of() : methods;

        Set<ManualPaymentMethodType> seen = new HashSet<>();
        for (EventManualPaymentMethodDTO m : input) {
            if (m.getPaymentMethodType() == null) {
                throw new BadRequestAlertException("paymentMethodType is required", ENTITY_NAME, "paymentMethodTypeRequired");
            }
            if (!seen.add(m.getPaymentMethodType())) {
                throw new BadRequestAlertException("Duplicate payment method " + m.getPaymentMethodType(), ENTITY_NAME, "duplicateMethod");
            }
        }

        Map<ManualPaymentMethodType, EventManualPaymentMethod> existing = new EnumMap<>(ManualPaymentMethodType.class);
        for (EventManualPaymentMethod row : repository.findByTenantIdAndEventIdOrderByDisplayOrderAscIdAsc(tenantId, eventId)) {
            existing.put(row.getPaymentMethodType(), row);
        }

        ZonedDateTime now = ZonedDateTime.now();
        List<EventManualPaymentMethod> toSave = new ArrayList<>();
        int order = 0;
        for (EventManualPaymentMethodDTO m : input) {
            EventManualPaymentMethod row = existing.remove(m.getPaymentMethodType());
            if (row == null) {
                row = new EventManualPaymentMethod();
                row.setTenantId(tenantId);
                row.setEventId(eventId);
                row.setPaymentMethodType(m.getPaymentMethodType());
                row.setCreatedAt(now);
            }
            row.setIsEnabled(m.getIsEnabled() == null || m.getIsEnabled());
            row.setDisplayOrder(order); // list order is the checkout order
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
        log.info("Saved {} manual payment methods for event {} (tenant {})", toSave.size(), eventId, tenantId);
        return mapper.toDto(repository.findByTenantIdAndEventIdOrderByDisplayOrderAscIdAsc(tenantId, eventId));
    }

    private List<EventManualPaymentMethodDTO> tenantFallback(String tenantId, Long eventId) {
        List<EventManualPaymentMethodDTO> result = new ArrayList<>();
        int order = 0;
        for (PaymentProviderConfig cfg : paymentProviderConfigRepository.findByTenantIdAndIsActiveTrueOrderByFallbackOrderAsc(tenantId)) {
            ManualPaymentMethodType type = toManualType(cfg.getProviderName());
            if (type == null) {
                continue;
            }
            EventManualPaymentMethodDTO dto = new EventManualPaymentMethodDTO();
            dto.setTenantId(tenantId);
            dto.setEventId(eventId);
            dto.setPaymentMethodType(type);
            dto.setIsEnabled(true);
            dto.setDisplayOrder(order++);
            dto.setSource(SOURCE_TENANT);
            applyTenantConfigJson(dto, cfg.getConfigurationJson());
            result.add(dto);
        }
        return result;
    }

    private void applyTenantConfigJson(EventManualPaymentMethodDTO dto, String json) {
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

    private void requireEventOfTenant(String tenantId, Long eventId) {
        if (tenantId == null || tenantId.isBlank()) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantIdRequired");
        }
        EventDetails event = eventDetailsRepository
            .findById(eventId)
            .orElseThrow(() -> new EntityNotFoundException("Event not found: " + eventId));
        if (event.getTenantId() != null && !event.getTenantId().equals(tenantId)) {
            throw new BadRequestAlertException("Event does not belong to this tenant", ENTITY_NAME, "tenantMismatch");
        }
    }
}
