package org.eteixeira.paymentapi.payment.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.eteixeira.paymentapi.payment.application.PaymentService;
import org.eteixeira.paymentapi.payment.api.dto.CreatePaymentRequest;
import org.eteixeira.paymentapi.payment.api.dto.PaymentResponse;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @Operation(
        summary = "Create a payment",
        description = "Creates a payment and triggers webhook delivery after commit",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                schema = @Schema(implementation = CreatePaymentRequest.class),
                examples = @ExampleObject(
                    name = "CreatePayment",
                    value = """
                        {
                          "firstName": "John",
                          "lastName": "Doe",
                          "zipCode": "12345",
                          "cardNumber": "4111111111111111"
                        }
                    """
                )
            )
        ),
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Payment created",
                content = @Content(
                    schema = @Schema(implementation = PaymentResponse.class),
                    examples = @ExampleObject(
                        value = """
                            {
                              "id": "550e8400-e29b-41d4-a716-446655440000",
                              "firstName": "John",
                              "lastName": "Doe",
                              "zipCode": "12345",
                              "createdAt": "2026-02-21T12:34:56Z"
                            }
                        """
                    )
                )
            )
        }
    )
    @PostMapping
    public PaymentResponse create (@Valid @RequestBody CreatePaymentRequest req) {
        return service.create(req);
    }

    @Operation(
        summary = "Get payment by id",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Payment found",
                content = @Content(
                    schema = @Schema(implementation = PaymentResponse.class)
                )
            ),
            @ApiResponse(responseCode = "404", description = "Payment not found")
        }
    )
    @GetMapping("/{id}")
    public PaymentResponse get (@PathVariable UUID id) {
        return service.get(id);
    }

}
