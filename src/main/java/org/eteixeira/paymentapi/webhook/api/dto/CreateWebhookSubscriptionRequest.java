package org.eteixeira.paymentapi.webhook.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateWebhookSubscriptionRequest (
    @NotBlank String url
) { }
