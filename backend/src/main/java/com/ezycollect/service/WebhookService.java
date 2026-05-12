package com.ezycollect.service;

import com.ezycollect.dto.WebhookDeliveryLogResponse;
import com.ezycollect.dto.WebhookRequest;
import com.ezycollect.dto.WebhookResponse;
import com.ezycollect.entity.Webhook;
import com.ezycollect.entity.WebhookDeliveryLog;
import com.ezycollect.exception.NotFoundException;
import com.ezycollect.repository.WebhookDeliveryLogRepository;
import com.ezycollect.repository.WebhookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookRepository webhookRepository;
    private final WebhookDeliveryLogRepository webhookDeliveryLogRepository;

    @Transactional
    public WebhookResponse registerWebhook(WebhookRequest request) {
        Webhook webhook = Webhook.builder()
                .url(request.getUrl())
                .active(true)
                .build();

        return toResponse(webhookRepository.save(webhook));
    }

    @Transactional(readOnly = true)
    public List<WebhookResponse> listWebhooks() {
        return webhookRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public WebhookResponse setActiveStatus(Long webhookId, boolean active) {
        Webhook webhook = webhookRepository.findById(webhookId)
                .orElseThrow(() -> new NotFoundException("Webhook not found: " + webhookId));

        webhook.setActive(active);
        return toResponse(webhookRepository.save(webhook));
    }

    @Transactional(readOnly = true)
    public List<WebhookDeliveryLogResponse> listDeliveryLogs(Long webhookId) {
        if (!webhookRepository.existsById(webhookId)) {
            throw new NotFoundException("Webhook not found: " + webhookId);
        }

        return webhookDeliveryLogRepository.findByWebhookIdOrderByCreatedAtDesc(webhookId).stream()
                .map(this::toLogResponse)
                .toList();
    }

    private WebhookResponse toResponse(Webhook webhook) {
        return WebhookResponse.builder()
                .id(webhook.getId())
                .url(webhook.getUrl())
                .active(webhook.getActive())
                .createdAt(webhook.getCreatedAt())
                .lastTriggeredAt(webhook.getLastTriggeredAt())
                .build();
    }

    private WebhookDeliveryLogResponse toLogResponse(WebhookDeliveryLog log) {
        return WebhookDeliveryLogResponse.builder()
                .id(log.getId())
                .webhookId(log.getWebhook().getId())
                .paymentId(log.getPayment().getId())
                .status(log.getStatus())
                .attemptCount(log.getAttemptCount())
                .lastError(log.getLastError())
                .createdAt(log.getCreatedAt())
                .updatedAt(log.getUpdatedAt())
                .nextRetryAt(log.getNextRetryAt())
                .build();
    }
}
