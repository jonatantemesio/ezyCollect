package com.ezycollect.webhook;

import com.ezycollect.dto.PaymentResponse;
import com.ezycollect.entity.Payment;
import com.ezycollect.entity.Webhook;
import com.ezycollect.entity.WebhookDeliveryLog;
import com.ezycollect.repository.WebhookDeliveryLogRepository;
import com.ezycollect.repository.WebhookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookDeliveryService {

    private final RestTemplate restTemplate;
    private final TaskScheduler taskScheduler;
    private final WebhookDeliveryLogRepository deliveryLogRepository;
    private final WebhookRepository webhookRepository;

    @Value("${app.webhook.max-retries:5}")
    private int maxRetries;

    @Value("${app.webhook.initial-backoff-millis:1000}")
    private long initialBackoffMillis;

    public void deliver(Webhook webhook, Payment payment, PaymentResponse payload, int attempt) {
        WebhookDeliveryLog logEntry = deliveryLogRepository.save(WebhookDeliveryLog.builder()
                .webhook(webhook)
                .payment(payment)
                .status("PENDING")
                .attemptCount(attempt)
                .build());

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<PaymentResponse> requestEntity = new HttpEntity<>(payload, headers);

            ResponseEntity<Void> response = restTemplate.postForEntity(webhook.getUrl(), requestEntity, Void.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                logEntry.setStatus("SUCCESS");
                logEntry.setLastError(null);
                webhook.setLastTriggeredAt(Instant.now());
                webhookRepository.save(webhook);
            } else {
                throw new RestClientException("Unexpected status code: " + response.getStatusCode());
            }
        } catch (Exception ex) {
            log.warn("Webhook delivery failed for webhook {} attempt {}", webhook.getId(), attempt, ex);
            logEntry.setStatus("FAILED");
            logEntry.setLastError(ex.getMessage());

            if (attempt < maxRetries) {
                long delayMillis = (long) (initialBackoffMillis * Math.pow(2, attempt - 1));
                Instant nextRetryAt = Instant.now().plusMillis(delayMillis);
                logEntry.setNextRetryAt(nextRetryAt);
                taskScheduler.schedule(
                        () -> deliver(webhook, payment, payload, attempt + 1),
                        nextRetryAt
                );
            }
        }

        deliveryLogRepository.save(logEntry);
    }
}
