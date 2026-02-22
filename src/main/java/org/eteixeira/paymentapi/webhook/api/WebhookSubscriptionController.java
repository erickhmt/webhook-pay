package org.eteixeira.paymentapi.webhook.api;

import jakarta.validation.Valid;
import org.eteixeira.paymentapi.webhook.api.dto.CreateWebhookSubscriptionRequest;
import org.eteixeira.paymentapi.webhook.api.dto.WebhookSubscriptionResponse;
import org.eteixeira.paymentapi.webhook.domain.WebhookSubscription;
import org.eteixeira.paymentapi.webhook.infrastructure.WebhookSubscriptionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/webhooks/subscriptions")
public class WebhookSubscriptionController {

    private final WebhookSubscriptionRepository repository;

    public WebhookSubscriptionController(WebhookSubscriptionRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public WebhookSubscriptionResponse create(@Valid @RequestBody CreateWebhookSubscriptionRequest req) {
        var subscription = new WebhookSubscription();
        subscription.setUrl(req.url());
        subscription.setEventType(WebhookSubscription.EventType.PAYMENT_CREATED);
        subscription.setActive(true);

        var saved = repository.save(subscription);
        return toResponse(saved);
    }

    @PutMapping("/{id}/deactivate")
    public WebhookSubscriptionResponse deactivate(@PathVariable UUID id) {
        var subscription = repository.findById(id).orElseThrow();
        subscription.setActive(false);
        var saved = repository.save(subscription);
        return toResponse(saved);
    }

    // This could be its own mapper, but lets keep here since this will not be reused so soon
    private static WebhookSubscriptionResponse toResponse(WebhookSubscription webhookSubscription) {
        return new WebhookSubscriptionResponse(
            webhookSubscription.getId(),
            webhookSubscription.getUrl(),
            webhookSubscription.getEventType().name(),
            webhookSubscription.isActive(),
            webhookSubscription.getCreatedAt(),
            webhookSubscription.getUpdatedAt()
        );
    }
}
