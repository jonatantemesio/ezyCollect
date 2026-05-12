package com.ezycollect.webhook;

import com.ezycollect.dto.PaymentResponse;
import com.ezycollect.entity.Payment;
import com.ezycollect.entity.Webhook;
import com.ezycollect.entity.WebhookEvent;
import com.ezycollect.exception.NotFoundException;
import com.ezycollect.repository.PaymentRepository;
import com.ezycollect.repository.WebhookEventRepository;
import com.ezycollect.repository.WebhookRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookDispatcher {

    private final PaymentRepository paymentRepository;
    private final WebhookRepository webhookRepository;
    private final WebhookDeliveryService webhookDeliveryService;
    private final WebhookEventRepository webhookEventRepository;
    private final ObjectMapper objectMapper;

    @Async("webhookExecutor")
    public void dispatchPaymentCreated(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found: " + paymentId));

        PaymentResponse payload = PaymentResponse.builder()
                .paymentId(payment.getId())
                .firstName(payment.getFirstName())
                .lastName(payment.getLastName())
                .zipCode(payment.getZipCode())
                .maskedCardNumber(payment.getMaskedCardNumber())
                .createdAt(payment.getCreatedAt())
                .build();

        saveEvent(payment, payload);

        List<Webhook> webhooks = webhookRepository.findByActiveTrue();
        for (Webhook webhook : webhooks) {
            webhookDeliveryService.deliver(webhook, payment, payload, 1);
        }
        log.info("Dispatched payment {} to {} active webhooks", paymentId, webhooks.size());
    }

    private void saveEvent(Payment payment, PaymentResponse payload) {
        try {
            webhookEventRepository.save(WebhookEvent.builder()
                    .payment(payment)
                    .eventType("PAYMENT_CREATED")
                    .payload(objectMapper.writeValueAsString(payload))
                    .build());
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize webhook payload for payment {}", payment.getId(), e);
        }
    }
}
