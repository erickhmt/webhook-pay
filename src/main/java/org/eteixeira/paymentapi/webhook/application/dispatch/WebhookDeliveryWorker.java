package org.eteixeira.paymentapi.webhook.application.dispatch;

import org.eteixeira.paymentapi.webhook.domain.WebhookDelivery;
import org.eteixeira.paymentapi.webhook.infrastructure.WebhookDeliveryRepository;
import org.eteixeira.paymentapi.webhook.infrastructure.WebhookSubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.Instant;

@Component
public class WebhookDeliveryWorker {

    private final WebhookDeliveryRepository deliveryRepo;
    private final WebhookSubscriptionRepository subsRepo;
    private final RestClient restClient;

    private final int batchSize;
    private final int maxAttempts;

    public WebhookDeliveryWorker(
        WebhookDeliveryRepository deliveryRepo,
        WebhookSubscriptionRepository subsRepo,
        @Value("${webhook.worker.batchSize:50}") int batchSize,
        @Value("${webhook.worker.maxAttempts:10}") int maxAttempts
    ) {
        this.deliveryRepo = deliveryRepo;
        this.subsRepo = subsRepo;
        this.restClient = RestClient.builder().build();
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    @Scheduled(fixedDelayString = "${webhook.worker.fixedDelayMs:1000}")
    @Transactional
    public void runOnce() {
        var now = Instant.now();
        var pendingDeliveries = deliveryRepo.findByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
            WebhookDelivery.Status.PENDING,
            now,
            PageRequest.of(0, batchSize)
        );

        for (var delivery : pendingDeliveries) {
            deliverOne(delivery);
        }
    }

    private void deliverOne(WebhookDelivery delivery) {
        var sub = subsRepo.findById(delivery.getSubscriptionId()).orElse(null);
        if (sub == null || !sub.isActive()) {
            // subscription gone or disabled, mark dead to stop work
            delivery.setStatus(WebhookDelivery.Status.DEAD);
            delivery.setLastError("Subscription missing or inactive");
            deliveryRepo.save(delivery);
            return;
        }

        delivery.setLastAttemptAt(Instant.now());
        delivery.setAttemptCount(delivery.getAttemptCount() + 1);

        try {
            System.out.println("Sending post request to " + sub.getUrl());
            restClient.post()
                .uri(sub.getUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Event-Id", delivery.getEventId().toString())
                .header("X-Event-Type", delivery.getEventType())
                .body(delivery.getPayloadJson())
                .retrieve()
                .toBodilessEntity();

            delivery.setStatus(WebhookDelivery.Status.SUCCESS);
            delivery.setDeliveredAt(Instant.now());
            delivery.setLastError(null);
            deliveryRepo.save(delivery);
        } catch (Exception ex) {
            String msg = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            delivery.setLastError(msg);

            if (delivery.getAttemptCount() >= maxAttempts) {
                delivery.setStatus(WebhookDelivery.Status.DEAD);
                deliveryRepo.save(delivery);
                return;
            }

            delivery.setNextAttemptAt(Instant.now().plus(computeBackoff(delivery.getAttemptCount())));
            deliveryRepo.save(delivery);
        }
    }

    private static Duration computeBackoff(int attempt) {
        // exponential with cap: 1s,2s,4s,... up to 60s
        long seconds = 1L << Math.min(attempt - 1, 6);
        return Duration.ofSeconds(Math.min(seconds, 60));
    }

}
