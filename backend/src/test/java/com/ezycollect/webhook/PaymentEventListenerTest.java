package com.ezycollect.webhook;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentEventListenerTest {

    @Mock
    private WebhookDispatcher webhookDispatcher;

    @InjectMocks
    private PaymentEventListener paymentEventListener;

    @Test
    void onPaymentCreated_delegatesToWebhookDispatcher() {
        PaymentCreatedEvent event = new PaymentCreatedEvent(42L);

        paymentEventListener.onPaymentCreated(event);

        verify(webhookDispatcher).dispatchPaymentCreated(42L);
    }
}
