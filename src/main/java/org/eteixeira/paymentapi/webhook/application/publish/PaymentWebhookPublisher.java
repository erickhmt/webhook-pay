package org.eteixeira.paymentapi.webhook.application.publish;

import org.eteixeira.paymentapi.payment.application.events.PaymentCreatedEvent;
import org.eteixeira.paymentapi.webhook.infrastructure.WebhookDeliveryRepository;
import org.eteixeira.paymentapi.webhook.domain.WebhookDelivery;
import org.eteixeira.paymentapi.webhook.domain.WebhookSubscription;
import org.eteixeira.paymentapi.webhook.infrastructure.WebhookSubscriptionRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;

@Component
public class PaymentWebhookPublisher {

    private final WebhookSubscriptionRepository subscriptionRepo;
    private final WebhookDeliveryRepository deliveryRepo;
    private final ObjectMapper objectMapper;

    public PaymentWebhookPublisher(
        WebhookSubscriptionRepository subscriptionRepo,
        WebhookDeliveryRepository deliveryRepo,
        ObjectMapper objectMapper
    ) {
        this.subscriptionRepo = subscriptionRepo;
        this.deliveryRepo = deliveryRepo;
        this.objectMapper = objectMapper;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaymentCreated(PaymentCreatedEvent event) {
        var subscriptions = subscriptionRepo.findAllByActiveTrueAndEventType(WebhookSubscription.EventType.PAYMENT_CREATED);

        if (subscriptions.isEmpty()) return;

        var envelope = Map.of(
        "eventId", event.eventId(),
        "eventType", "PAYMENT_CREATED",
        "occurredAt", event.occurredAt(),
        "data", event.payment()
        );

        final String payload;
        try {
            payload = objectMapper.writeValueAsString(envelope);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize webhook payload", e);
        }

        Instant now = Instant.now();

        for (var sub : subscriptions) {
            var delivery = new WebhookDelivery();
            delivery.setSubscriptionId(sub.getId());
            delivery.setEventId(event.eventId());
            delivery.setEventType("PAYMENT_CREATED");
            delivery.setOccurredAt(event.occurredAt());
            delivery.setPayloadJson(payload);
            delivery.setStatus(WebhookDelivery.Status.PENDING);
            delivery.setAttemptCount(0);
            delivery.setNextAttemptAt(now);

            // if duplicate constraint triggers, it means we already created it, ignore
            try {
                deliveryRepo.save(delivery);
            } catch (Exception error) {
                System.out.println(error.getMessage());
            }
        }

    }

}
