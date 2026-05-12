package com.ezycollect.service;

import com.ezycollect.dto.PaymentRequest;
import com.ezycollect.entity.Payment;
import com.ezycollect.repository.PaymentRepository;
import com.ezycollect.security.AesEncryptionService;
import com.ezycollect.webhook.PaymentCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private AesEncryptionService aesEncryptionService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest request;

    @BeforeEach
    void setup() {
        request = new PaymentRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setZipCode("10001");
        request.setCardNumber("4111111111111111");
    }

    @Test
    void createPayment_encryptsCardAndMasksResponse() {
        when(aesEncryptionService.encrypt("4111111111111111")).thenReturn("encrypted-value");
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(10L);
            p.setCreatedAt(Instant.parse("2026-05-11T10:00:00Z"));
            return p;
        });

        var response = paymentService.createPayment(request);

        ArgumentCaptor<Payment> captor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(captor.capture());

        ArgumentCaptor<PaymentCreatedEvent> eventCaptor = ArgumentCaptor.forClass(PaymentCreatedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().paymentId()).isEqualTo(10L);

        Payment saved = captor.getValue();
        assertThat(saved.getEncryptedCardNumber()).isEqualTo("encrypted-value");
        assertThat(saved.getMaskedCardNumber()).isEqualTo("**** **** **** 1111");

        assertThat(response.getPaymentId()).isEqualTo(10L);
        assertThat(response.getMaskedCardNumber()).isEqualTo("**** **** **** 1111");
    }
}
