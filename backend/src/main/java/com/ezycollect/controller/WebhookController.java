package com.ezycollect.controller;

import com.ezycollect.dto.WebhookDeliveryLogResponse;
import com.ezycollect.dto.WebhookRequest;
import com.ezycollect.dto.WebhookResponse;
import com.ezycollect.service.WebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhooks", description = "Webhook management endpoints")
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping
    @Operation(summary = "Register webhook endpoint")
    public ResponseEntity<WebhookResponse> registerWebhook(@Valid @RequestBody WebhookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(webhookService.registerWebhook(request));
    }

    @GetMapping
    @Operation(summary = "List all webhooks")
    public ResponseEntity<List<WebhookResponse>> listWebhooks() {
        return ResponseEntity.ok(webhookService.listWebhooks());
    }

    @PutMapping("/{webhookId}/toggle")
    @Operation(summary = "Enable or disable webhook")
    public ResponseEntity<WebhookResponse> updateStatus(
            @PathVariable Long webhookId,
            @RequestBody Map<String, Boolean> request
    ) {
        boolean active = request.getOrDefault("active", true);
        return ResponseEntity.ok(webhookService.setActiveStatus(webhookId, active));
    }

    @GetMapping("/{webhookId}/deliveries")
    @Operation(summary = "Get webhook delivery logs")
    public ResponseEntity<List<WebhookDeliveryLogResponse>> listDeliveryLogs(@PathVariable Long webhookId) {
        return ResponseEntity.ok(webhookService.listDeliveryLogs(webhookId));
    }
}
