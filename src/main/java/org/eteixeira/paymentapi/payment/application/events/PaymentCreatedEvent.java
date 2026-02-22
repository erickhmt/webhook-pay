package org.eteixeira.paymentapi.payment.application.events;

import org.eteixeira.paymentapi.payment.api.dto.PaymentResponse;

import java.time.Instant;
import java.util.UUID;

public record PaymentCreatedEvent(
    UUID eventId,
    Instant occurredAt,
    PaymentResponse payment
) { }
