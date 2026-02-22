package org.eteixeira.paymentapi.webhook.infrastructure;

import org.eteixeira.paymentapi.webhook.domain.WebhookSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WebhookSubscriptionRepository extends JpaRepository<WebhookSubscription, UUID> {
    List<WebhookSubscription> findAllByActiveTrueAndEventType(WebhookSubscription.EventType eventType);
}