package org.eteixeira.paymentapi.payment.dto;

import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
    UUID id,
    String firstName,
    String lastName,
    String zipCode,
    Instant createdAt
) { }
