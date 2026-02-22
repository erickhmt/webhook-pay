package org.eteixeira.paymentapi.payment.application;

import org.eteixeira.paymentapi.payment.api.dto.CreatePaymentRequest;
import org.eteixeira.paymentapi.payment.api.dto.PaymentResponse;
import org.eteixeira.paymentapi.payment.domain.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toEntity(CreatePaymentRequest req, String encryptedCard) {
        Payment p = new Payment();
        p.setFirstName(req.firstName());
        p.setLastName(req.lastName());
        p.setZipCode(req.zipCode());
        p.setCardNumberEncrypted(encryptedCard);
        return p;
    }

    public PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getFirstName(),
                p.getLastName(),
                p.getZipCode(),
                p.getCreatedAt()
        );
    }

}
