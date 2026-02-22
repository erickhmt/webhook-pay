# Payment API (POC)

Simple payment API built with **Spring Boot 4**, **Java 21**, **PostgreSQL**, application-level card encryption, and **asynchronous webhooks** triggered after payment creation.

This project is intentionally minimal.

---

## Tech Stack

- Java 21
- Spring Boot 4.0.3
- Spring WebMVC
- Spring Data JPA
- PostgreSQL
- Gradle
- Docker + Docker Compose
- OpenAPI (Swagger UI)

---

## High-level Design

- Card data is encrypted at the application level before persistence.
- Only encrypted card data is stored in the database.
- Decryption is explicit and controlled in services (not implemented atm).
- Webhooks are:
    - Dynamically registered via API
    - Stored in the database
    - Triggered after transaction commit
    - Delivered asynchronously
    - Retried with exponential backoff
    - Idempotent via `eventId`
- Payment creation is never blocked by webhook delivery.

---

## Running the Project

### Prerequisites

- Docker
- Docker Compose

### Start everything

```bash
docker compose up --build
```

This will start:
- PostgreSQL on port 5432
- API on port 8080

## Configuration

### Database

Configured via Docker Compose:

Database: payment_db
User: postgres
Password: root

### Card Encryption Key

The card encryption key is provided via environment variable:

CARD_ENC_KEY_B64

For this POC, it is defined in docker-compose.yml.
In a real system, this must come from a secret manager.

---

## API Documentation (OpenAPI)

Swagger UI:

[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

OpenAPI JSON:

[http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## API Endpoints

### Create Payment

POST /api/payments

Creates a payment and triggers webhook delivery after commit.

Request body:

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "zipCode": "12345",
  "cardNumber": "4111111111111111"
}
```

Response:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "firstName": "John",
  "lastName": "Doe",
  "zipCode": "12345",
  "createdAt": "2026-02-21T12:34:56Z"
}
```

Notes:

* Card number is encrypted before persistence
* Card data is never returned in responses

---

### Get Payment

GET /api/payments/{id}

Returns non-sensitive payment data.

---

## Webhooks

### Register Webhook Subscription

POST /api/webhooks/subscriptions

Registers a webhook that will be called after each payment creation.

Request:

```json
{
  "url": "https://example.com/webhooks/payment-created"
}
```

Response:

```json
{
  "id": "9a6b7b7d-1d5a-4f58-9c90-7c1f0e5b4e55",
  "url": "https://example.com/webhooks/payment-created",
  "eventType": "PAYMENT_CREATED",
  "active": true,
  "createdAt": "2026-02-21T12:00:00Z",
  "updatedAt": "2026-02-21T12:00:00Z"
}
```

---

### Deactivate Webhook Subscription

PUT /api/webhooks/subscriptions/{id}/deactivate

Disables delivery for the subscription.

---

## Webhook Delivery Contract

### When it Fires

After a payment is successfully committed to the database
Asynchronously
One delivery per subscription
Retries with exponential backoff on failure

### Headers

X-Event-Id: <uuid>
X-Event-Type: PAYMENT_CREATED

### Payload

```json
{
  "eventId": "8d1e1b4c-3b34-4f8c-b6f5-91c1b1f57c2e",
  "eventType": "PAYMENT_CREATED",
  "occurredAt": "2026-02-21T12:34:56Z",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "firstName": "John",
    "lastName": "Doe",
    "zipCode": "12345",
    "createdAt": "2026-02-21T12:34:56Z"
  }
}
```

Notes:

* No card data is ever included
* eventId is stable across retries
* Consumers can safely de-duplicate by eventId

---

## Failure Handling & Retries

Failed deliveries are retried with exponential backoff
Max attempts configurable
After max attempts, delivery is marked as DEAD
Duplicate deliveries are expected and acceptable

---

## Project Scope (Intentional Limitations)

No authentication or authorization
No webhook signature verification
No webhook filtering by event type
No advanced validations on payment fields (Not the main goal here)
No card number validation or last-4 storage

This is a POC

---

## Development Notes

All timestamps are stored as Instant
UUIDs are used consistently
Application-level encryption is explicit and intentional
No framework magic around sensitive fields
