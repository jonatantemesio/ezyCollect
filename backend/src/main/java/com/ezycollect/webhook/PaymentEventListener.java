package com.ezycollect.webhook;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final WebhookDispatcher webhookDispatcher;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaymentCreated(PaymentCreatedEvent event) {
        log.debug("Received PaymentCreatedEvent for paymentId={}, scheduling webhook dispatch", event.paymentId());
        webhookDispatcher.dispatchPaymentCreated(event.paymentId());
    }
}
