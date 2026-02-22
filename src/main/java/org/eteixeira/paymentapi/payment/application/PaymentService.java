package org.eteixeira.paymentapi.payment.application;

import jakarta.transaction.Transactional;
import org.eteixeira.paymentapi.common.crypto.CryptoCardService;
import org.eteixeira.paymentapi.common.exception.NotFoundException;
import org.eteixeira.paymentapi.payment.infrastructure.PaymentRepository;
import org.eteixeira.paymentapi.payment.domain.Payment;
import org.eteixeira.paymentapi.payment.api.dto.CreatePaymentRequest;
import org.eteixeira.paymentapi.payment.api.dto.PaymentResponse;
import org.eteixeira.paymentapi.payment.application.events.PaymentCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final CryptoCardService cryptoCardService;
    private final PaymentMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentService(
        PaymentRepository repository,
        CryptoCardService cryptoCardService,
        PaymentMapper mapper,
        ApplicationEventPublisher eventPublisher
    ) {
        this.repository = repository;
        this.cryptoCardService = cryptoCardService;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest req) {
        String encryptedCardNumber = cryptoCardService.encrypt(req.cardNumber());
        Payment saved = repository.save(mapper.toEntity(req, encryptedCardNumber));
        var response = mapper.toResponse(saved);

        eventPublisher.publishEvent(new PaymentCreatedEvent(
            UUID.randomUUID(),
            Instant.now(),
            response
        ));

        return response;
    }

    public PaymentResponse get(UUID id) {
        Payment payment = repository.findById(id).orElseThrow(() -> new NotFoundException("Payment not found"));
        System.out.println(payment.getCardNumberEncrypted());
        return mapper.toResponse(payment);
    }

}
