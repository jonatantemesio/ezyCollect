package com.ezycollect.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class PaymentResponse {
    Long paymentId;
    String firstName;
    String lastName;
    String zipCode;
    String maskedCardNumber;
    Instant createdAt;
}
