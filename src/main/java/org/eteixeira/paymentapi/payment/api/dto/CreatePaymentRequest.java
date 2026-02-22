package org.eteixeira.paymentapi.payment.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePaymentRequest(
    @NotBlank @Size(max = 100) String firstName,
    @NotBlank @Size(max = 100) String lastName,
    @NotBlank @Size(max = 20) String zipCode,
    @NotBlank @Size(min = 12, max = 19) String cardNumber
) { }
