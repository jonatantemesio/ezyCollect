package com.ezycollect.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class WebhookResponse {
    Long id;
    String url;
    Boolean active;
    Instant createdAt;
    Instant lastTriggeredAt;
}
