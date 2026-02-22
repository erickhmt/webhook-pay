package org.eteixeira.paymentapi.webhook.api.dto;

import java.time.Instant;
import java.util.UUID;

public record WebhookSubscriptionResponse(
    UUID id,
    String url,
    String eventType,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) { }
