package com.ezycollect.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class WebhookDeliveryLogResponse {
    Long id;
    Long webhookId;
    Long paymentId;
    String status;
    Integer attemptCount;
    String lastError;
    Instant createdAt;
    Instant updatedAt;
    Instant nextRetryAt;
}
