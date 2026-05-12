package com.ezycollect.service;

import com.ezycollect.dto.WebhookRequest;
import com.ezycollect.entity.Webhook;
import com.ezycollect.repository.WebhookDeliveryLogRepository;
import com.ezycollect.repository.WebhookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebhookServiceTest {

    @Mock
    private WebhookRepository webhookRepository;

    @Mock
    private WebhookDeliveryLogRepository webhookDeliveryLogRepository;

    @InjectMocks
    private WebhookService webhookService;

    @Test
    void registerWebhook_createsActiveWebhook() {
        WebhookRequest request = new WebhookRequest();
        request.setUrl("https://example.com/webhook");

        when(webhookRepository.save(any(Webhook.class))).thenAnswer(invocation -> {
            Webhook webhook = invocation.getArgument(0);
            webhook.setId(1L);
            webhook.setCreatedAt(Instant.parse("2026-05-11T10:00:00Z"));
            return webhook;
        });

        var response = webhookService.registerWebhook(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUrl()).isEqualTo("https://example.com/webhook");
        assertThat(response.getActive()).isTrue();
    }

    @Test
    void listWebhooks_returnsAllWebhooks() {
        when(webhookRepository.findAll()).thenReturn(List.of(
                Webhook.builder().id(1L).url("https://a.local").active(true).createdAt(Instant.now()).build(),
                Webhook.builder().id(2L).url("https://b.local").active(false).createdAt(Instant.now()).build()
        ));

        var response = webhookService.listWebhooks();
        assertThat(response).hasSize(2);
    }
}
