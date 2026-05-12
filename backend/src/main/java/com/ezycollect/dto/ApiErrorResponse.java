package com.ezycollect.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

@Value
@Builder
public class ApiErrorResponse {
    String code;
    String message;
    List<String> details;
    Instant timestamp;
}
