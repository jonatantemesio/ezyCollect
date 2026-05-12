package com.ezycollect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class WebhookRequest {

    @NotBlank(message = "url is required")
    @Pattern(regexp = "^(http|https)://.+$", message = "url must be a valid http or https URL")
    private String url;
}
