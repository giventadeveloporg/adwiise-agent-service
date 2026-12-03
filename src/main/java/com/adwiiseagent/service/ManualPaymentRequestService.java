package com.adwiiseagent.service;

import com.adwiiseagent.domain.enumeration.ManualPaymentStatus;
import com.adwiiseagent.service.dto.ManualPaymentRequestDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service Interface for managing {@link com.adwiiseagent.domain.ManualPaymentRequest}.
 */
public interface ManualPaymentRequestService {
    ManualPaymentRequestDTO save(ManualPaymentRequestDTO manualPaymentRequestDTO);

    Optional<ManualPaymentRequestDTO> partialUpdate(ManualPaymentRequestDTO manualPaymentRequestDTO);

    Page<ManualPaymentRequestDTO> findAll(Pageable pageable);

    Optional<ManualPaymentRequestDTO> findOne(Long id);

    void delete(Long id);

    ManualPaymentRequestDTO uploadProofOfPayment(Long id, String tenantId, MultipartFile file);

    ManualPaymentRequestDTO updateStatus(Long id, String tenantId, ManualPaymentStatus newStatus, String receivedBy, String voidReason);

    /**
     * Find manual payment request with nested ticket transaction, items, and event details.
     */
    Optional<ManualPaymentRequestDTO> findOneWithDetails(Long id);

    /**
     * Trigger confirmation email batch job for manual payment request.
     */
    void triggerConfirmationEmail(Long paymentRequestId);

    /**
     * Generate the QR code when it is missing and queue the ticket email.
     * Used when the ticket is already completed or the payment is already received.
     *
     * @param emailHostUrlPrefix live app origin embedded in the QR code; falls back to configured prefix when blank
     */
    void triggerTicketEmail(Long paymentRequestId, String emailHostUrlPrefix);
}
