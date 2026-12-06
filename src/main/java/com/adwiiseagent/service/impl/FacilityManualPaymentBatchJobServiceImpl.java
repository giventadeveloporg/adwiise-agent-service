package com.adwiiseagent.service.impl;

import com.adwiiseagent.properties.BatchJobProperties;
import com.adwiiseagent.service.FacilityManualPaymentBatchJobService;
import com.adwiiseagent.service.dto.FacilityManualPaymentConfirmationEmailJobRequest;
import com.adwiiseagent.service.dto.ManualPaymentConfirmationEmailJobResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class FacilityManualPaymentBatchJobServiceImpl implements FacilityManualPaymentBatchJobService {

    private static final Logger log = LoggerFactory.getLogger(FacilityManualPaymentBatchJobServiceImpl.class);

    private static final String ENDPOINT = "/api/batch-jobs/facility-manual-payment-confirmation-email";

    private final WebClient webClient;
    private final BatchJobProperties batchJobProperties;
    private final ObjectMapper objectMapper;

    public FacilityManualPaymentBatchJobServiceImpl(
        BatchJobProperties batchJobProperties,
        ObjectMapper objectMapper,
        @Qualifier("batchJobsWebClient") WebClient batchJobsWebClient
    ) {
        this.batchJobProperties = batchJobProperties;
        this.objectMapper = objectMapper;
        this.webClient = batchJobsWebClient;
        log.info("FacilityManualPaymentBatchJobService initialized with URL: {}", batchJobProperties.getUrl());
    }

    @Override
    public ManualPaymentConfirmationEmailJobResponse triggerConfirmationEmailJob(FacilityManualPaymentConfirmationEmailJobRequest request) {
        if (!batchJobProperties.getEnabled()) {
            log.warn("Batch job service is disabled. Skipping facility MP confirmation email.");
            return error("Batch job service is disabled");
        }

        if (
            request == null || request.getTenantId() == null || request.getPaymentRequestId() == null || request.getRecipientEmail() == null
        ) {
            log.error("Invalid FacilityManualPaymentConfirmationEmailJobRequest: {}", request);
            return error("TenantId, paymentRequestId, and recipientEmail are required");
        }

        try {
            if (log.isDebugEnabled()) {
                try {
                    log.debug(
                        "Triggering facility MP confirmation email: {}",
                        objectMapper != null ? objectMapper.writeValueAsString(request) : request.toString()
                    );
                } catch (Exception e) {
                    log.debug("Failed to serialize facility MP email request: {}", e.getMessage());
                }
            } else {
                log.info(
                    "Triggering facility MP confirmation email - tenantId: {}, paymentRequestId: {}, recipientEmail: {}, method: {}",
                    request.getTenantId(),
                    request.getPaymentRequestId(),
                    request.getRecipientEmail(),
                    request.getPaymentMethod()
                );
            }

            ManualPaymentConfirmationEmailJobResponse response = webClient
                .post()
                .uri(ENDPOINT)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ManualPaymentConfirmationEmailJobResponse.class)
                .timeout(Duration.ofMillis(batchJobProperties.getTimeout()))
                .block();

            if (response != null && Boolean.TRUE.equals(response.getSuccess())) {
                log.info("Facility MP confirmation email job accepted. JobExecutionId: {}", response.getJobExecutionId());
            } else {
                log.warn(
                    "Facility MP confirmation email job response indicates failure: {}",
                    response != null ? response.getMessage() : "null response"
                );
            }

            return response != null ? response : error("Received null response from batch job service");
        } catch (WebClientResponseException e) {
            log.error("HTTP error triggering facility MP confirmation email: {} - {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            return error("HTTP " + e.getStatusCode() + ": " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error triggering facility MP confirmation email", e);
            return error("Failed to trigger confirmation email: " + e.getMessage());
        }
    }

    private ManualPaymentConfirmationEmailJobResponse error(String message) {
        ManualPaymentConfirmationEmailJobResponse response = new ManualPaymentConfirmationEmailJobResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }
}
