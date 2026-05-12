package com.ezycollect.service;

import com.ezycollect.dto.PaymentResponse;
import com.ezycollect.entity.Payment;
import com.ezycollect.entity.Webhook;
import com.ezycollect.entity.WebhookDeliveryLog;
import com.ezycollect.repository.WebhookDeliveryLogRepository;
import com.ezycollect.repository.WebhookRepository;
import com.ezycollect.webhook.WebhookDeliveryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebhookDeliveryServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private TaskScheduler taskScheduler;

    @Mock
    private WebhookDeliveryLogRepository deliveryLogRepository;

    @Mock
    private WebhookRepository webhookRepository;

    @InjectMocks
    private WebhookDeliveryService webhookDeliveryService;

    @Test
    void deliver_onFailure_schedulesRetryWithBackoff() {
        ReflectionTestUtils.setField(webhookDeliveryService, "maxRetries", 5);
        ReflectionTestUtils.setField(webhookDeliveryService, "initialBackoffMillis", 1000L);

        when(deliveryLogRepository.save(any(WebhookDeliveryLog.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(restTemplate.postForEntity(anyString(), any(), eq(Void.class))).thenThrow(new RuntimeException("Connection refused"));

        Webhook webhook = Webhook.builder().id(1L).url("https://example.com/hook").active(true).build();
        Payment payment = Payment.builder().id(9L).build();
        PaymentResponse payload = PaymentResponse.builder().paymentId(9L).build();

        webhookDeliveryService.deliver(webhook, payment, payload, 1);

        verify(taskScheduler, times(1)).schedule(any(Runnable.class), any(Instant.class));

        ArgumentCaptor<WebhookDeliveryLog> captor = ArgumentCaptor.forClass(WebhookDeliveryLog.class);
        verify(deliveryLogRepository, atLeastOnce()).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("FAILED");
    }
}
