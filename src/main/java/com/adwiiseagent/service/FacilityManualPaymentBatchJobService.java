package com.adwiiseagent.service;

import com.adwiiseagent.service.dto.FacilityManualPaymentConfirmationEmailJobRequest;
import com.adwiiseagent.service.dto.ManualPaymentConfirmationEmailJobResponse;

/**
 * Triggers facility manual-payment confirmation emails via the batch-jobs service.
 */
public interface FacilityManualPaymentBatchJobService {
    ManualPaymentConfirmationEmailJobResponse triggerConfirmationEmailJob(FacilityManualPaymentConfirmationEmailJobRequest request);
}
