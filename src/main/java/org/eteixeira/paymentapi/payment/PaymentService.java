package org.eteixeira.paymentapi.payment;

import jakarta.transaction.Transactional;
import org.eteixeira.paymentapi.crypto.CryptoCardService;
import org.eteixeira.paymentapi.exception.NotFoundException;
import org.eteixeira.paymentapi.payment.dto.CreatePaymentRequest;
import org.eteixeira.paymentapi.payment.dto.PaymentMapper;
import org.eteixeira.paymentapi.payment.dto.PaymentResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final CryptoCardService cryptoCardService;
    private final PaymentMapper mapper;

    public PaymentService(PaymentRepository repository, CryptoCardService cryptoCardService, PaymentMapper mapper) {
        this.repository = repository;
        this.cryptoCardService = cryptoCardService;
        this.mapper = mapper;
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest req) {
        String encryptedCardNumber = cryptoCardService.encrypt(req.cardNumber());
        Payment saved = repository.save(mapper.toEntity(req, encryptedCardNumber));
        return mapper.toResponse(saved);
    }

    public PaymentResponse get(UUID id) {
        Payment payment = repository.findById(id).orElseThrow(() -> new NotFoundException("Payment not found"));
        System.out.println(payment.getCardNumberEncrypted());
        return mapper.toResponse(payment);
    }

}
