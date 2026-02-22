package org.eteixeira.paymentapi.payment.api;

import jakarta.validation.Valid;
import org.eteixeira.paymentapi.payment.application.PaymentService;
import org.eteixeira.paymentapi.payment.api.dto.CreatePaymentRequest;
import org.eteixeira.paymentapi.payment.api.dto.PaymentResponse;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public PaymentResponse create (@Valid @RequestBody CreatePaymentRequest req) {
        return service.create(req);
    }

    @GetMapping("/{id}")
    public PaymentResponse get (@PathVariable UUID id) {
        return service.get(id);
    }

}
