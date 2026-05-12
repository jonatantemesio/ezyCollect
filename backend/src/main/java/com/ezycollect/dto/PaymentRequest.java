package com.ezycollect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PaymentRequest {

    @NotBlank(message = "firstName is required")
    @Size(max = 100, message = "firstName must be at most 100 characters")
    private String firstName;

    @NotBlank(message = "lastName is required")
    @Size(max = 100, message = "lastName must be at most 100 characters")
    private String lastName;

    @NotBlank(message = "zipCode is required")
    @Pattern(regexp = "^[A-Za-z0-9 -]{3,12}$", message = "zipCode is invalid")
    private String zipCode;

    @NotBlank(message = "cardNumber is required")
    @Pattern(regexp = "^\\d{13,19}$", message = "cardNumber must contain 13 to 19 digits")
    private String cardNumber;
}
