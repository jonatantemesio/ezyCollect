package com.ezycollect.service;

import com.ezycollect.dto.PaymentRequest;
import com.ezycollect.dto.PaymentResponse;
import com.ezycollect.entity.Payment;
import com.ezycollect.exception.NotFoundException;
import com.ezycollect.repository.PaymentRepository;
import com.ezycollect.security.AesEncryptionService;
import com.ezycollect.webhook.PaymentCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AesEncryptionService aesEncryptionService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        String encryptedCardNumber = aesEncryptionService.encrypt(request.getCardNumber());
        String maskedCardNumber = maskCardNumber(request.getCardNumber());

        Payment payment = Payment.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .zipCode(request.getZipCode())
                .encryptedCardNumber(encryptedCardNumber)
                .maskedCardNumber(maskedCardNumber)
                .build();

        Payment saved = paymentRepository.save(payment);
        eventPublisher.publishEvent(new PaymentCreatedEvent(saved.getId()));

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found: " + paymentId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .firstName(payment.getFirstName())
                .lastName(payment.getLastName())
                .zipCode(payment.getZipCode())
                .maskedCardNumber(payment.getMaskedCardNumber())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    private String maskCardNumber(String cardNumber) {
        String last4 = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + last4;
    }
}
