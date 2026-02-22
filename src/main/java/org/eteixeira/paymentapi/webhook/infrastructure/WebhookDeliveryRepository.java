package org.eteixeira.paymentapi.webhook.infrastructure;

import org.eteixeira.paymentapi.webhook.domain.WebhookDelivery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, UUID> {
    List<WebhookDelivery> findByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
        WebhookDelivery.Status status,
        Instant now,
        Pageable pageable
    );
}
