package org.eteixeira.paymentapi.webhook.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

    @Operation(
        summary = "Register a webhook subscription",
        description = "Registers a webhook that will be called after each payment creation",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                examples = @ExampleObject(
                    value = """
                        {
                          "url": "https://example.com/webhooks/payment-created"
                        }
                    """
                )
            )
        ),
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Subscription created",
                content = @Content(
                    schema = @Schema(implementation = WebhookSubscriptionResponse.class),
                    examples = @ExampleObject(
                        value = """
                            {
                              "id": "9a6b7b7d-1d5a-4f58-9c90-7c1f0e5b4e55",
                              "url": "https://example.com/webhooks/payment-created",
                              "eventType": "PAYMENT_CREATED",
                              "active": true,
                              "createdAt": "2026-02-21T12:00:00Z",
                              "updatedAt": "2026-02-21T12:00:00Z"
                            }
                        """
                    )
                )
            )
        }
    )
    @PostMapping
    public WebhookSubscriptionResponse create(@Valid @RequestBody CreateWebhookSubscriptionRequest req) {
        var subscription = new WebhookSubscription();
        subscription.setUrl(req.url());
        subscription.setEventType(WebhookSubscription.EventType.PAYMENT_CREATED);
        subscription.setActive(true);

        var saved = repository.save(subscription);
        return toResponse(saved);
    }

    @Operation(
        summary = "Deactivate a webhook subscription",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Subscription deactivated"
            )
        }
    )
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
