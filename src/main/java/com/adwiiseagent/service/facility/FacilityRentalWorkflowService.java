package com.adwiiseagent.service.facility;

import com.adwiiseagent.domain.FacilityBlackout;
import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.domain.FacilityRatePlan;
import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.domain.enumeration.PaymentFlowMode;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.FacilityBlackoutRepository;
import com.adwiiseagent.repository.FacilityBookingRepository;
import com.adwiiseagent.repository.FacilityRatePlanRepository;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.dto.FacilityAvailabilityIntervalDTO;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import com.adwiiseagent.service.dto.FacilityDepositIntentDTO;
import com.adwiiseagent.service.mapper.FacilityBookingMapper;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Request → approve/deny → deposit → confirm for facility rentals.
 */
@Service
@Transactional
public class FacilityRentalWorkflowService {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityRentalWorkflowService.class);
    private static final String ENTITY = "facilityBooking";

    private final FacilityBookingRepository bookingRepository;
    private final FacilityBlackoutRepository blackoutRepository;
    private final FacilitySpaceRepository spaceRepository;
    private final FacilityRatePlanRepository ratePlanRepository;
    private final FacilityBookingMapper bookingMapper;
    private final FacilityBookingNotificationSender notificationSender;

    @Value("${stripe.secret-key:${STRIPE_SECRET_KEY:}}")
    private String stripeSecretKey;

    @Value("${stripe.publishable-key:${STRIPE_PUBLISHABLE_KEY:}}")
    private String stripePublishableKey;

    public FacilityRentalWorkflowService(
        FacilityBookingRepository bookingRepository,
        FacilityBlackoutRepository blackoutRepository,
        FacilitySpaceRepository spaceRepository,
        FacilityRatePlanRepository ratePlanRepository,
        FacilityBookingMapper bookingMapper,
        FacilityBookingNotificationSender notificationSender
    ) {
        this.bookingRepository = bookingRepository;
        this.blackoutRepository = blackoutRepository;
        this.spaceRepository = spaceRepository;
        this.ratePlanRepository = ratePlanRepository;
        this.bookingMapper = bookingMapper;
        this.notificationSender = notificationSender;
    }

    @Transactional(readOnly = true)
    public List<FacilityAvailabilityIntervalDTO> availability(Long spaceId, ZonedDateTime from, ZonedDateTime to) {
        FacilitySpace space = spaceRepository
            .findById(spaceId)
            .orElseThrow(() -> new BadRequestAlertException("Space not found", "facilitySpace", "idnotfound"));
        List<FacilityAvailabilityIntervalDTO> intervals = new ArrayList<>();
        for (FacilityBooking b : bookingRepository.findInRange(space.getTenantId(), spaceId, from, to)) {
            FacilityAvailabilityIntervalDTO dto = new FacilityAvailabilityIntervalDTO();
            dto.setType("BOOKING");
            dto.setRefId(b.getId());
            dto.setStartAt(b.getStartAt());
            dto.setEndAt(b.getEndAt());
            dto.setLabel(b.getRequesterName());
            dto.setStatus(b.getStatus());
            intervals.add(dto);
        }
        for (FacilityBlackout bl : blackoutRepository.findInRange(space.getTenantId(), spaceId, from, to)) {
            FacilityAvailabilityIntervalDTO dto = new FacilityAvailabilityIntervalDTO();
            dto.setType("BLACKOUT");
            dto.setRefId(bl.getId());
            dto.setStartAt(bl.getStartAt());
            dto.setEndAt(bl.getEndAt());
            dto.setLabel(bl.getReason());
            dto.setStatus("BLOCKED");
            intervals.add(dto);
        }
        return intervals;
    }

    public FacilityBookingDTO createRequest(FacilityBookingDTO dto) {
        if (dto.getFacilitySpaceId() == null) {
            throw new BadRequestAlertException("facilitySpaceId is required", ENTITY, "spacerequired");
        }
        if (dto.getStartAt() == null || dto.getEndAt() == null || !dto.getEndAt().isAfter(dto.getStartAt())) {
            throw new BadRequestAlertException("Invalid start/end", ENTITY, "invalidrange");
        }
        FacilitySpace space = spaceRepository
            .findById(dto.getFacilitySpaceId())
            .orElseThrow(() -> new BadRequestAlertException("Space not found", "facilitySpace", "idnotfound"));
        if (dto.getTenantId() == null || dto.getTenantId().isBlank()) {
            dto.setTenantId(space.getTenantId());
        }
        assertAvailable(dto.getTenantId(), dto.getFacilitySpaceId(), dto.getStartAt(), dto.getEndAt(), null);

        if (dto.getRatePlanId() != null) {
            FacilityRatePlan plan = ratePlanRepository
                .findById(dto.getRatePlanId())
                .orElseThrow(() -> new BadRequestAlertException("Rate plan not found", "facilityRatePlan", "idnotfound"));
            if (dto.getQuotedAmount() == null || dto.getQuotedAmount().compareTo(BigDecimal.ZERO) == 0) {
                dto.setQuotedAmount(plan.getAmount());
            }
            if (dto.getDepositAmount() == null || dto.getDepositAmount().compareTo(BigDecimal.ZERO) == 0) {
                dto.setDepositAmount(plan.getDepositAmount() != null ? plan.getDepositAmount() : BigDecimal.ZERO);
            }
            if (dto.getCurrency() == null || dto.getCurrency().isBlank()) {
                dto.setCurrency(plan.getCurrency());
            }
        }
        if (dto.getQuotedAmount() == null) dto.setQuotedAmount(BigDecimal.ZERO);
        if (dto.getDepositAmount() == null) dto.setDepositAmount(BigDecimal.ZERO);
        if (dto.getCurrency() == null || dto.getCurrency().isBlank()) dto.setCurrency("USD");
        dto.setStatus("REQUESTED");
        dto.setId(null);

        String manualMethod = dto.getManualPaymentMethodType();
        FacilityBooking entity = bookingMapper.toEntity(dto);
        entity.setId(null);
        entity.setCreatedAt(ZonedDateTime.now());
        entity.setUpdatedAt(ZonedDateTime.now());
        entity = bookingRepository.save(entity);
        FacilityBookingDTO saved = bookingMapper.toDto(entity);
        // Re-apply transient method so REQUESTED staff email includes Zelle/Venmo choice
        if (manualMethod != null && !manualMethod.isBlank()) {
            saved.setManualPaymentMethodType(manualMethod.trim());
        }
        notificationSender.send(saved, "REQUESTED");
        return saved;
    }

    public FacilityBookingDTO approve(Long id, String adminNotes) {
        FacilityBooking booking = bookingRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Booking not found", ENTITY, "idnotfound"));
        if (!"REQUESTED".equals(booking.getStatus()) && !"APPROVED".equals(booking.getStatus())) {
            throw new BadRequestAlertException("Booking cannot be approved from status " + booking.getStatus(), ENTITY, "badstatus");
        }
        assertAvailable(booking.getTenantId(), booking.getFacilitySpaceId(), booking.getStartAt(), booking.getEndAt(), booking.getId());
        if (adminNotes != null) {
            booking.setAdminNotes(adminNotes);
        }
        BigDecimal deposit = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO;
        if (deposit.compareTo(BigDecimal.ZERO) > 0) {
            // MANUAL_ONLY / HYBRID (manual) and STRIPE paths all wait in DEPOSIT_PENDING;
            // Stripe intent is created separately via create-deposit-intent.
            booking.setStatus("DEPOSIT_PENDING");
            booking.setDepositDueAt(ZonedDateTime.now().plusDays(3));
        } else {
            booking.setStatus("CONFIRMED");
        }
        booking.setUpdatedAt(ZonedDateTime.now());
        FacilityBookingDTO saved = bookingMapper.toDto(bookingRepository.save(booking));
        notificationSender.send(saved, booking.getStatus());
        return saved;
    }

    public FacilityBookingDTO deny(Long id, String adminNotes) {
        FacilityBooking booking = bookingRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Booking not found", ENTITY, "idnotfound"));
        booking.setStatus("DENIED");
        if (adminNotes != null) {
            booking.setAdminNotes(adminNotes);
        }
        booking.setUpdatedAt(ZonedDateTime.now());
        FacilityBookingDTO saved = bookingMapper.toDto(bookingRepository.save(booking));
        notificationSender.send(saved, "DENIED");
        return saved;
    }

    public FacilityDepositIntentDTO createDepositIntent(Long id) {
        FacilityBooking booking = bookingRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Booking not found", ENTITY, "idnotfound"));
        if (!"DEPOSIT_PENDING".equals(booking.getStatus()) && !"APPROVED".equals(booking.getStatus())) {
            throw new BadRequestAlertException("Deposit not required for status " + booking.getStatus(), ENTITY, "badstatus");
        }
        FacilitySpace space = spaceRepository
            .findById(booking.getFacilitySpaceId())
            .orElseThrow(() -> new BadRequestAlertException("Facility space not found", ENTITY, "spacenotfound"));
        PaymentFlowMode mode = space.getPaymentFlowMode() != null ? space.getPaymentFlowMode() : PaymentFlowMode.OFF;
        if (mode == PaymentFlowMode.OFF || mode == PaymentFlowMode.MANUAL_ONLY) {
            throw new BadRequestAlertException(
                "Stripe deposit is not available for this space (paymentFlowMode=" + mode + "). Use facility manual payments instead.",
                ENTITY,
                "stripeNotAllowed"
            );
        }
        BigDecimal deposit = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO;
        if (deposit.compareTo(BigDecimal.ZERO) <= 0) {
            booking.setStatus("CONFIRMED");
            bookingRepository.save(booking);
            FacilityDepositIntentDTO dto = new FacilityDepositIntentDTO();
            dto.setBookingId(id);
            dto.setAmount(BigDecimal.ZERO);
            dto.setCurrency(booking.getCurrency());
            dto.setStatus("CONFIRMED");
            return dto;
        }
        if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
            throw new BadRequestAlertException("Stripe secret key not configured", ENTITY, "stripeconfig");
        }
        try {
            Stripe.apiKey = stripeSecretKey;
            long amountCents = deposit.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
            Map<String, String> metadata = new HashMap<>();
            metadata.put("facilityBookingId", String.valueOf(booking.getId()));
            metadata.put("tenantId", booking.getTenantId());
            metadata.put("paymentUseCase", "FACILITY_DEPOSIT");
            PaymentIntentCreateParams params = PaymentIntentCreateParams
                .builder()
                .setAmount(amountCents)
                .setCurrency(booking.getCurrency().toLowerCase())
                .setDescription("Facility rental deposit #" + booking.getId())
                .putAllMetadata(metadata)
                .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build())
                .build();
            PaymentIntent intent = PaymentIntent.create(params);
            booking.setStripePaymentIntentId(intent.getId());
            booking.setStatus("DEPOSIT_PENDING");
            booking.setUpdatedAt(ZonedDateTime.now());
            bookingRepository.save(booking);

            FacilityDepositIntentDTO dto = new FacilityDepositIntentDTO();
            dto.setBookingId(id);
            dto.setPaymentIntentId(intent.getId());
            dto.setClientSecret(intent.getClientSecret());
            dto.setPublishableKey(stripePublishableKey);
            dto.setAmount(deposit);
            dto.setCurrency(booking.getCurrency());
            dto.setStatus(booking.getStatus());
            return dto;
        } catch (Exception e) {
            LOG.error("Failed to create deposit PaymentIntent for booking {}", id, e);
            throw new BadRequestAlertException("Stripe error: " + e.getMessage(), ENTITY, "stripeerror");
        }
    }

    public Optional<FacilityBookingDTO> confirmDepositFromPaymentIntent(String paymentIntentId, String chargeId) {
        return bookingRepository
            .findByStripePaymentIntentId(paymentIntentId)
            .map(booking -> {
                booking.setStatus("CONFIRMED");
                if (chargeId != null && !chargeId.isBlank()) {
                    booking.setStripeChargeId(chargeId);
                }
                booking.setUpdatedAt(ZonedDateTime.now());
                FacilityBookingDTO saved = bookingMapper.toDto(bookingRepository.save(booking));
                notificationSender.send(saved, "CONFIRMED");
                return saved;
            });
    }

    private void assertAvailable(String tenantId, Long spaceId, ZonedDateTime startAt, ZonedDateTime endAt, Long excludeId) {
        List<FacilityBooking> overlaps = bookingRepository.findOverlapping(tenantId, spaceId, startAt, endAt, excludeId);
        if (!overlaps.isEmpty()) {
            throw new BadRequestAlertException("Space is already booked for that time", ENTITY, "overlap");
        }
        List<FacilityBlackout> blackouts = blackoutRepository.findOverlapping(tenantId, spaceId, startAt, endAt);
        if (!blackouts.isEmpty()) {
            throw new BadRequestAlertException("Space is blocked for that time", ENTITY, "blackout");
        }
    }
}
