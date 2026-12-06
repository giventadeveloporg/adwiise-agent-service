package com.adwiiseagent.service;

import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.domain.FacilityManualPaymentRequest;
import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.domain.enumeration.FacilityManualPaymentStatus;
import com.adwiiseagent.domain.enumeration.PaymentFlowMode;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.FacilityBookingRepository;
import com.adwiiseagent.repository.FacilityManualPaymentRequestRepository;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.dto.FacilityManualPaymentConfirmationEmailJobRequest;
import com.adwiiseagent.service.dto.FacilityManualPaymentMethodDTO;
import com.adwiiseagent.service.dto.FacilityManualPaymentRequestDTO;
import com.adwiiseagent.service.mapper.FacilityManualPaymentRequestMapper;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FacilityManualPaymentRequestService {

    private static final String ENTITY_NAME = "facilityManualPaymentRequest";

    private final Logger log = LoggerFactory.getLogger(FacilityManualPaymentRequestService.class);

    private final FacilityManualPaymentRequestRepository repository;
    private final FacilityManualPaymentRequestMapper mapper;
    private final FacilitySpaceRepository spaceRepository;
    private final FacilityBookingRepository bookingRepository;
    private final FacilityManualPaymentMethodService methodService;
    private final FacilityManualPaymentBatchJobService batchJobService;

    public FacilityManualPaymentRequestService(
        FacilityManualPaymentRequestRepository repository,
        FacilityManualPaymentRequestMapper mapper,
        FacilitySpaceRepository spaceRepository,
        FacilityBookingRepository bookingRepository,
        FacilityManualPaymentMethodService methodService,
        FacilityManualPaymentBatchJobService batchJobService
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.spaceRepository = spaceRepository;
        this.bookingRepository = bookingRepository;
        this.methodService = methodService;
        this.batchJobService = batchJobService;
    }

    public FacilityManualPaymentRequestDTO save(FacilityManualPaymentRequestDTO dto) {
        log.debug("Request to save FacilityManualPaymentRequest : {}", dto);
        if (dto.getTenantId() == null || dto.getTenantId().isBlank()) {
            throw new BadRequestAlertException("Tenant ID is required", ENTITY_NAME, "tenantIdRequired");
        }
        if (dto.getFacilitySpaceId() == null) {
            throw new BadRequestAlertException("facilitySpaceId is required", ENTITY_NAME, "spaceRequired");
        }
        if (dto.getPaymentMethodType() == null) {
            throw new BadRequestAlertException("paymentMethodType is required", ENTITY_NAME, "paymentMethodTypeRequired");
        }
        if (dto.getAmountDue() == null) {
            throw new BadRequestAlertException("amountDue is required", ENTITY_NAME, "amountRequired");
        }

        FacilitySpace space = spaceRepository
            .findById(dto.getFacilitySpaceId())
            .orElseThrow(() -> new BadRequestAlertException("Facility space not found", ENTITY_NAME, "spacenotfound"));
        if (space.getTenantId() != null && !space.getTenantId().equals(dto.getTenantId())) {
            throw new BadRequestAlertException("Space does not belong to this tenant", ENTITY_NAME, "tenantMismatch");
        }
        assertSpaceAllowsManual(space);

        Optional<FacilityManualPaymentMethodDTO> method = methodService.resolveForRequest(
            dto.getTenantId(),
            dto.getFacilitySpaceId(),
            dto.getPaymentMethodType()
        );
        method.ifPresent(m -> {
            if (dto.getPaymentHandle() == null || dto.getPaymentHandle().isBlank()) {
                dto.setPaymentHandle(m.getPaymentHandle());
            }
            if (dto.getPaymentInstructions() == null || dto.getPaymentInstructions().isBlank()) {
                StringBuilder sb = new StringBuilder();
                if (m.getPayeeName() != null && !m.getPayeeName().isBlank()) {
                    sb.append("Pay to: ").append(m.getPayeeName());
                }
                if (m.getInstructions() != null && !m.getInstructions().isBlank()) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(m.getInstructions());
                }
                if (sb.length() > 0) {
                    dto.setPaymentInstructions(sb.toString());
                }
            }
        });

        FacilityBooking booking = null;
        if (dto.getFacilityBookingId() != null) {
            booking =
                bookingRepository
                    .findById(dto.getFacilityBookingId())
                    .orElseThrow(() -> new BadRequestAlertException("Facility booking not found", ENTITY_NAME, "bookingnotfound"));
            if (booking.getTenantId() != null && !booking.getTenantId().equals(dto.getTenantId())) {
                throw new BadRequestAlertException("Booking does not belong to this tenant", ENTITY_NAME, "tenantMismatch");
            }
            enrichFromBooking(dto, booking);
        }

        ZonedDateTime now = ZonedDateTime.now();
        if (dto.getStatus() == null) {
            dto.setStatus(FacilityManualPaymentStatus.REQUESTED);
        }
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        FacilityManualPaymentRequest entity = mapper.toEntity(dto);
        if (entity.getId() != null) {
            entity.setId(null);
        }
        entity = repository.save(entity);
        FacilityManualPaymentRequestDTO saved = mapper.toDto(entity);

        if (saved.getStatus() == FacilityManualPaymentStatus.REQUESTED) {
            triggerConfirmationEmail(saved.getId());
        }

        return saved;
    }

    public Optional<FacilityManualPaymentRequestDTO> partialUpdate(FacilityManualPaymentRequestDTO dto) {
        return repository
            .findById(dto.getId())
            .map(existing -> {
                mapper.partialUpdate(existing, dto);
                existing.setUpdatedAt(ZonedDateTime.now());
                return existing;
            })
            .map(repository::save)
            .map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<FacilityManualPaymentRequestDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public FacilityManualPaymentRequestDTO updateStatus(
        Long id,
        String tenantId,
        FacilityManualPaymentStatus status,
        String receivedBy,
        String voidReason
    ) {
        FacilityManualPaymentRequest entity = repository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Facility manual payment not found", ENTITY_NAME, "idnotfound"));
        if (tenantId != null && entity.getTenantId() != null && !entity.getTenantId().equals(tenantId)) {
            throw new BadRequestAlertException("Tenant mismatch", ENTITY_NAME, "tenantMismatch");
        }

        ZonedDateTime now = ZonedDateTime.now();
        entity.setStatus(status);
        entity.setUpdatedAt(now);
        if (status == FacilityManualPaymentStatus.RECEIVED) {
            entity.setReceivedAt(now);
            if (receivedBy != null && !receivedBy.isBlank()) {
                entity.setReceivedBy(receivedBy);
            }
            confirmLinkedBooking(entity);
        } else if (status == FacilityManualPaymentStatus.VOIDED || status == FacilityManualPaymentStatus.CANCELLED) {
            if (voidReason != null) {
                entity.setVoidReason(voidReason);
            }
        }
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    public FacilityManualPaymentRequestDTO markReceived(Long id, String tenantId, String receivedBy) {
        return updateStatus(id, tenantId, FacilityManualPaymentStatus.RECEIVED, receivedBy, null);
    }

    /**
     * Best-effort confirmation email (create path + explicit resend API).
     */
    public void triggerConfirmationEmail(Long paymentRequestId) {
        try {
            FacilityManualPaymentRequest payment = repository
                .findById(paymentRequestId)
                .orElseThrow(() -> new BadRequestAlertException("Facility manual payment not found", ENTITY_NAME, "idnotfound"));

            String recipientEmail = payment.getRequesterEmail();
            FacilityBooking booking = null;
            if (payment.getFacilityBookingId() != null) {
                booking = bookingRepository.findById(payment.getFacilityBookingId()).orElse(null);
                if ((recipientEmail == null || recipientEmail.isBlank()) && booking != null) {
                    recipientEmail = booking.getRequesterEmail();
                }
            }
            if (recipientEmail == null || recipientEmail.isBlank()) {
                log.warn("Skipping facility MP confirmation email {}: no recipient email", paymentRequestId);
                return;
            }

            FacilitySpace space = payment.getFacilitySpaceId() != null
                ? spaceRepository.findById(payment.getFacilitySpaceId()).orElse(null)
                : null;

            FacilityManualPaymentConfirmationEmailJobRequest request = new FacilityManualPaymentConfirmationEmailJobRequest();
            request.setTenantId(payment.getTenantId());
            request.setPaymentRequestId(payment.getId());
            request.setFacilitySpaceId(payment.getFacilitySpaceId());
            request.setFacilityBookingId(payment.getFacilityBookingId());
            request.setRecipientEmail(recipientEmail);
            request.setRecipientName(resolveRecipientName(payment, booking));
            request.setPaymentMethod(payment.getPaymentMethodType() != null ? payment.getPaymentMethodType().toString() : null);
            request.setAmount(payment.getAmountDue() != null ? payment.getAmountDue() : BigDecimal.ZERO);
            request.setPaymentHandle(payment.getPaymentHandle());
            request.setPaymentInstructions(payment.getPaymentInstructions());
            request.setSpaceName(space != null ? space.getName() : null);
            request.setSpaceAddressText(
                space != null && space.getAddressText() != null && !space.getAddressText().isBlank() ? space.getAddressText().trim() : null
            );
            request.setTransactionReference("FAC-MP-" + payment.getId());
            if (booking != null) {
                if (booking.getCurrency() != null) {
                    request.setCurrency(booking.getCurrency());
                }
                if (booking.getStartAt() != null) {
                    request.setBookingStartAt(booking.getStartAt().toString());
                }
                if (booking.getEndAt() != null) {
                    request.setBookingEndAt(booking.getEndAt().toString());
                }
            }

            batchJobService.triggerConfirmationEmailJob(request);
            log.info("Facility MP confirmation email triggered for payment {}", paymentRequestId);
        } catch (Exception e) {
            log.error("Failed to trigger facility MP confirmation email for {}: {}", paymentRequestId, e.getMessage(), e);
        }
    }

    private void enrichFromBooking(FacilityManualPaymentRequestDTO dto, FacilityBooking booking) {
        if (
            (dto.getAmountDue() == null || dto.getAmountDue().compareTo(BigDecimal.ZERO) <= 0) &&
            booking.getDepositAmount() != null &&
            booking.getDepositAmount().compareTo(BigDecimal.ZERO) > 0
        ) {
            dto.setAmountDue(booking.getDepositAmount());
        }
        if ((dto.getRequesterEmail() == null || dto.getRequesterEmail().isBlank()) && booking.getRequesterEmail() != null) {
            dto.setRequesterEmail(booking.getRequesterEmail());
        }
        if ((dto.getRequesterPhone() == null || dto.getRequesterPhone().isBlank()) && booking.getRequesterPhone() != null) {
            dto.setRequesterPhone(booking.getRequesterPhone());
        }
        if (booking.getRequesterName() != null && !booking.getRequesterName().isBlank()) {
            if (dto.getRequesterFirstName() == null || dto.getRequesterFirstName().isBlank()) {
                String[] parts = booking.getRequesterName().trim().split("\\s+", 2);
                dto.setRequesterFirstName(parts[0]);
                if (parts.length > 1 && (dto.getRequesterLastName() == null || dto.getRequesterLastName().isBlank())) {
                    dto.setRequesterLastName(parts[1]);
                }
            }
        }
    }

    private static String resolveRecipientName(FacilityManualPaymentRequest payment, FacilityBooking booking) {
        String fromPayment =
            ((payment.getRequesterFirstName() != null ? payment.getRequesterFirstName() : "") +
                " " +
                (payment.getRequesterLastName() != null ? payment.getRequesterLastName() : "")).trim();
        if (!fromPayment.isEmpty()) {
            return fromPayment;
        }
        if (booking != null && booking.getRequesterName() != null && !booking.getRequesterName().isBlank()) {
            return booking.getRequesterName().trim();
        }
        String email = payment.getRequesterEmail();
        if (email == null && booking != null) {
            email = booking.getRequesterEmail();
        }
        if (email != null && email.contains("@")) {
            return email.substring(0, email.indexOf('@'));
        }
        return "Guest";
    }

    private void confirmLinkedBooking(FacilityManualPaymentRequest entity) {
        if (entity.getFacilityBookingId() == null) {
            return;
        }
        bookingRepository
            .findById(entity.getFacilityBookingId())
            .ifPresent(booking -> {
                String st = booking.getStatus();
                if ("DEPOSIT_PENDING".equals(st) || "REQUESTED".equals(st) || "APPROVED".equals(st)) {
                    booking.setStatus("CONFIRMED");
                    booking.setUpdatedAt(ZonedDateTime.now());
                    bookingRepository.save(booking);
                    log.info("Confirmed facility booking {} after manual payment {} RECEIVED", booking.getId(), entity.getId());
                }
            });
    }

    private void assertSpaceAllowsManual(FacilitySpace space) {
        PaymentFlowMode mode = space.getPaymentFlowMode() != null ? space.getPaymentFlowMode() : PaymentFlowMode.OFF;
        boolean manualEnabled = Boolean.TRUE.equals(space.getManualPaymentEnabled());
        boolean allows =
            mode == PaymentFlowMode.MANUAL_ONLY || (mode == PaymentFlowMode.HYBRID && manualEnabled) || (mode == PaymentFlowMode.HYBRID);
        if (!allows) {
            throw new BadRequestAlertException(
                "This facility space does not accept manual payments (mode=" + mode + ")",
                ENTITY_NAME,
                "manualNotAllowed"
            );
        }
    }
}
