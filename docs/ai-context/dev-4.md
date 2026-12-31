# Developer 4 - AI Context Package

Modules: Booking Service, Payment Service.
Database: booking_db, payment_db.

## How to use this file
1. Read `CODING_AGENT_PROMPT` first.
2. Read the module doc you are implementing now.
3. Read the shared docs only when you need them.
4. Upload this one file to your AI tool.
5. Ask for one component at a time: migration, entity, repository, service, controller, tests.
6. After each step run `mvn -q compile` and `mvn -q test`.
7. Review the diff before the next step.

## Rules
- Java 25 only.
- Do not change shared contracts without approval.
- Do not access other services' databases.
- Use events, not direct database access, for cross-service data.

## Project structure

```
route-nova/
  pom.xml                  Maven parent POM (Java 25)
  common-lib/              shared code: DTOs, errors, security, event envelope
    src/main/java/com/routenova/common/
  services/
    api-gateway/           Spring Cloud Gateway
    user-service/          Module 01
    search-service/        Module 02
    operator-service/      Module 03
    seat-service/          Module 04
    booking-service/       Module 05
    payment-service/       Module 06
    tracking-service/      Module 07
    notification-service/  Module 08
    analytics-module/      Module 09 (owns analytics_db)
    ai-module/             Module 10 (AI storage approved in ai_db, OD-15)
  database/
    postgres/data/         local PostgreSQL data (not committed)
  docker/
    docker-compose.yml         infrastructure
    docker-compose.apps.yml    backend applications
    docker-compose.prod.yml    production override
    init.sh                    creates the ten databases
    DOCKER_COMMANDS_GUIDE.md
  docs/
    ai-context/dev-1.md ... dev-5.md
  .env.example
  README.md
```

Rules for code placement:
- Service code: `services/<service>/src/main/java/com/routenova/<package>/`.
- Root packages: `gateway`, `userservice`, `search`, `operator`, `seat`, `booking`, `payment`, `tracking`, `notification`, `analytics`, `ai`.
- Typical packages inside a root package: `config`, `domain`, `dto`, `repository`, `service`, `web`, `security`, `filter`. `user-service` is the current example; `api-gateway` has `config`, `filter`, `security`.
- Flyway migrations: `services/<service>/src/main/resources/db/migration/V<n>__<description>.sql`. Only `user-service` has a migration now (`V1__init.sql`).
- Service config: `services/<service>/src/main/resources/application.yml`.
- Service container file: `services/<service>/Dockerfile`.
- Shared code changes in `common-lib` need review.
- Frontend code is not in this repo.

## Contents

- [Coding Agent Prompt – Developer 4 (Booking and Payment)](#coding-agent-prompt--developer-4-booking-and-payment)
- [Module 05 – Booking Service (Dev 4)](#module-05--booking-service-dev-4)
- [Module 06 – Payment Service (Dev 4)](#module-06--payment-service-dev-4)
- [Route Nova – Booking and Payment Saga](#route-nova--booking-and-payment-saga)
- [Route Nova – Database Ownership](#route-nova--database-ownership)
- [Route Nova – API Standards](#route-nova--api-standards)
- [Route Nova – Error Handling](#route-nova--error-handling)
- [Route Nova – Event Catalog](#route-nova--event-catalog)
- [Route Nova – Event Payloads](#route-nova--event-payloads)
- [Route Nova – Security Architecture](#route-nova--security-architecture)
- [Route Nova – Architecture Decision Records](#route-nova--architecture-decision-records)
- [Route Nova – Open Decision Register](#route-nova--open-decision-register)

## Coding Agent Prompt – Developer 4 (Booking and Payment)

Read common docs + the module sections below.

Assigned: Module 05 Booking, Module 06 Payment. Databases: booking_db, payment_db.

Implement booking lifecycle, tickets, QR/PDF, cancellation, payment gateway, webhook verification, refunds, coupons, saga.

Follow saga doc. Idempotent payments/webhooks. Server-side verification only.

Tests: booking flow, payment success/failure, duplicate webhook, QR validation, duplicate scan.

Completion: end-to-end booking after payment; ticket download; refund.

## Module 05 – Booking Service (Dev 4)

**Owner:** Developer 4 (Booking Service). Travel feedback and rating data is owned by Booking Service.

### 1. Overview
Booking lifecycle, passengers, seats references, ticket generation (QR/PDF/WhatsApp), history, cancellation.

### 2. Business objectives
Create pending booking after seat reservation; confirm after payment; generate tickets; handle cancellation.

### 3. Scope
Booking creation, ID generation, passenger info, lifecycle, status, seat refs, boarding/dropping, QR/PDF, history, cancellation, validation support, confirmation. Optional accidental travel insurance. Travel rating and feedback after journey completion.

### 4. Functional requirements
FR-05-*.

### 5. Business rules
- Booking created only with valid active seat reservation.
- Status: PENDING_PAYMENT, CONFIRMED, CANCELLED, EXPIRED, FAILED.
- Cancellation may incur charges per operator policy.
- Ticket generated after confirmation.
- Accidental travel insurance is optional and selected during booking. If selected, insurance amount is added to total amount and recorded on the booking. Insurance is advisory; provider integration is a later stage.
- Travel feedback and rating can be submitted only by the passenger who owns a CONFIRMED booking, and only after the trip is completed. One feedback record per booking.

### 6. Database design (booking_db)

#### bookings
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| pnr | VARCHAR(20) unique not null |
| user_public_id | UUID not null |
| trip_public_id | UUID not null |
| reservation_public_id | UUID not null |
| boarding_point | VARCHAR(100) not null |
| dropping_point | VARCHAR(100) not null |
| total_amount | NUMERIC(12,2) not null |
| insurance_opted | BOOLEAN not null default false |
| insurance_amount | NUMERIC(12,2) not null default 0 |
| status | VARCHAR(20) not null default PENDING_PAYMENT |
| idempotency_key | VARCHAR(100) unique |
| expires_at | TIMESTAMPTZ not null |
| confirmed_at | TIMESTAMPTZ null |
| cancelled_at | TIMESTAMPTZ null |
| created_at, updated_at |

#### booking_passengers
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| full_name | VARCHAR(200) not null |
| age | INT not null |
| gender | VARCHAR(10) not null |
| seat_number | VARCHAR(10) not null |
| passenger_type | VARCHAR(20) default ADULT |

#### booking_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| seat_number | VARCHAR(10) not null |
| price | NUMERIC(12,2) not null |

#### travel_feedback
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_id | BIGINT FK bookings(id) unique |
| user_public_id | UUID not null |
| trip_public_id | UUID not null |
| rating | INT not null (1-5) |
| comment | VARCHAR(1000) |
| created_at | TIMESTAMPTZ not null default now() |

#### tickets
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_id | BIGINT FK bookings(id) unique |
| qr_code_data | TEXT not null |
| pdf_url | VARCHAR(500) |
| whatsapp_sent_at | TIMESTAMPTZ null |
| created_at |

#### cancellations
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| reason | VARCHAR(500) |
| charge_amount | NUMERIC(12,2) not null default 0 |
| refund_amount | NUMERIC(12,2) not null |
| status | VARCHAR(20) not null |
| requested_at | TIMESTAMPTZ not null default now() |
| processed_at | TIMESTAMPTZ null |

### 7. REST APIs
- POST /api/v1/bookings
  Request: { "tripId": "uuid", "reservationId": "uuid", "passengers": [{"name","age","gender","seatNumber"}], "boardingPoint","droppingPoint", "insuranceOpted": boolean, "idempotencyKey": "str" }
  Response 201: booking with status PENDING_PAYMENT.
- POST /api/v1/bookings/{id}/feedback
  Request: { "rating": 1-5, "comment": "str?" }
  Response 201: feedback record.
- GET /api/v1/trips/{tripId}/feedback
  Response: list of ratings and comments.
- GET /api/v1/trips/{tripId}/rating-summary
  Response: { "averageRating": number, "count": number }
- GET /api/v1/admin/feedback
  Response: paginated feedback records (admin only).
- GET /api/v1/admin/feedback/summary?operatorId&routeId
  Response: { "averageRating": number, "count": number } (admin only).
- GET /api/v1/bookings/{id}
- GET /api/v1/bookings (user history)
- POST /api/v1/bookings/{id}/cancel
  Request: { "reason": "str" }
- GET /api/v1/bookings/{id}/ticket
- GET /api/v1/bookings/pnr/{pnr}
- POST /api/v1/staff/tickets/validate
  Request: { "qrPayload": "str" }
  Response: { "valid": true, "bookingId", "passengerName", "seat", "trip", "boardingStatus" }
- POST /api/v1/staff/tickets/{bookingId}/board

### 8. Ticket validation API
- Auth: BUS_STAFF with assignment to trip.
- Checks: signature/QR validity, trip assignment, duplicate scan prevention (boarding status).
- Returns error codes: TICKET_INVALID, TICKET_NOT_FOUND, STAFF_NOT_ASSIGNED, ALREADY_BOARDED, TRIP_MISMATCH.

### 9. QR duplicate scan prevention
- tickets table boarding_status (NOT_BOARDED/BOARDED) + boarded_at + boarded_by_staff_id.
- Update with optimistic lock; second scan returns ALREADY_BOARDED.

### 10. Kafka
Produces: BookingCreated, BookingConfirmed, BookingCancelled, BookingExpired, TravelFeedbackSubmitted.
Consumes: PaymentSucceeded, PaymentFailed, SeatsConfirmed.

### 11. Cross-service deps
- Seat Service (reserve/confirm/release).
- Payment Service (via events).
- Operator Service (trip info, fares).
- User Service (auth).
- Notification (events).

### 12. Tests
- Booking creation with reservation.
- Payment success confirms booking.
- Cancellation flow.
- QR validation + duplicate scan.
- Idempotency.
- Insurance amount included in total.
- Feedback submission and one-per-booking rule.

### 13. Acceptance criteria
- End-to-end booking after payment.
- Ticket downloadable.
- Staff can validate once; duplicate blocked.

### 14. Coding-agent instructions
Implement booking-service. Integrate with Seat and Payment via contracts. Do not implement payment gateway.

## Module 06 – Payment Service (Dev 4)

### 1. Overview
Razorpay integration, payment orders/attempts/transactions, webhook verification, refunds, coupons, discounts.

### 2. Business objectives
Secure payment, idempotent processing, automated refunds, coupon/discount management.

### 3. Scope
UPI/cards/netbanking, order creation, attempts, server-side verification, signed webhooks, failure handling, idempotency, refunds, cancellation charges, coupons, discounts, refund history.

### 4. Functional requirements
FR-06-*.

### 5. Business rules
- Never confirm booking based on frontend success. Verify via webhook/server.
- Idempotent by idempotency key and gateway payment id.
- Refund amount = paid amount - cancellation charge.

### 6. Database design (payment_db)

#### payment_orders
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_public_id | UUID not null |
| user_public_id | UUID not null |
| amount | NUMERIC(12,2) not null |
| currency | VARCHAR(3) not null default INR |
| status | VARCHAR(20) not null default CREATED |
| gateway_order_id | VARCHAR(100) |
| idempotency_key | VARCHAR(100) unique |
| expires_at | TIMESTAMPTZ |
| created_at, updated_at |

#### payment_attempts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| order_id | BIGINT FK payment_orders(id) |
| method | VARCHAR(20) |
| status | VARCHAR(20) not null |
| gateway_payment_id | VARCHAR(100) |
| error_code | VARCHAR(50) |
| error_message | VARCHAR(500) |
| attempted_at | TIMESTAMPTZ not null default now() |

#### payment_transactions
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| order_id | BIGINT FK payment_orders(id) |
| gateway_payment_id | VARCHAR(100) unique |
| amount | NUMERIC(12,2) not null |
| status | VARCHAR(20) not null |
| signature_verified | BOOLEAN not null default false |
| webhook_event_id | VARCHAR(100) |
| created_at |

#### webhook_events
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| event_id | VARCHAR(100) unique not null |
| event_type | VARCHAR(50) not null |
| payload | JSONB not null |
| processed | BOOLEAN not null default false |
| received_at | TIMESTAMPTZ not null default now() |

#### refunds
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| payment_transaction_id | BIGINT FK payment_transactions(id) |
| booking_public_id | UUID not null |
| amount | NUMERIC(12,2) not null |
| reason | VARCHAR(500) |
| status | VARCHAR(20) not null default INITIATED |
| gateway_refund_id | VARCHAR(100) |
| created_at, updated_at |

#### coupons
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| code | VARCHAR(50) unique not null |
| discount_type | VARCHAR(20) not null (PERCENT/FLAT) |
| discount_value | NUMERIC(12,2) not null |
| max_discount | NUMERIC(12,2) |
| min_order_amount | NUMERIC(12,2) |
| valid_from | TIMESTAMPTZ not null |
| valid_until | TIMESTAMPTZ not null |
| usage_limit | INT |
| used_count | INT not null default 0 |
| active | BOOLEAN not null default true |

#### coupon_usages
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| coupon_id | BIGINT FK coupons(id) |
| user_public_id | UUID not null |
| booking_public_id | UUID not null |
| used_at | TIMESTAMPTZ not null default now() |

### 7. REST APIs
- POST /api/v1/payments/orders
  Request: { "bookingId": "uuid", "amount": 1200.00, "couponCode": "str?" }
  Response: { "orderId": "uuid", "gatewayOrderId": "str", "amount", "currency" }
- POST /api/v1/payments/verify
  Request: { "orderId": "uuid", "gatewayPaymentId": "str", "signature": "str" }
  Response: { "status": "SUCCEEDED" }
- POST /api/v1/payments/webhook (Razorpay) (public, signature verified)
- POST /api/v1/payments/{id}/refund
  Request: { "amount": number, "reason": "str" }
- GET /api/v1/payments/{id}
- GET /api/v1/payments/bookings/{bookingId}
- POST /api/v1/coupons/validate
- CRUD /api/v1/admin/coupons

### 8. Webhook verification
- Verify X-Razorpay-Signature using HMAC SHA256 with webhook secret.
- Dedup by event id in webhook_events.
- On payment.captured: mark transaction SUCCEEDED, publish PaymentSucceeded.
- On payment.failed: publish PaymentFailed.

### 9. Kafka
Produces: PaymentOrderCreated, PaymentSucceeded, PaymentFailed, RefundInitiated, RefundCompleted, RefundFailed.
Consumes: BookingCancelled (to trigger refund). BookingCreated is not consumed; booking link comes from the payment order request.

### 10. Cross-service deps
- Booking Service via events.
- User Service auth.

### 11. Tests
- Webhook signature verification.
- Duplicate webhook idempotency.
- Refund flow.
- Coupon validation.

### 12. Acceptance criteria
- Payment success via webhook confirms booking.
- Duplicate webhook ignored.
- Refund processed.

### 13. Coding-agent instructions
Implement payment-service. Verify payments server-side only.

## Route Nova – Booking and Payment Saga

### 1. Orchestration
Booking Service is the Saga orchestrator. It coordinates Seat Service and Payment Service through REST calls and Kafka events. No other service orchestrates this flow.

### 2. Happy path
1. Passenger selects seats.
2. Seat Service validates availability.
3. Seat Service acquires Redis locks (key: seat:lock:{tripId}:{seatId}).
4. Seat Service persists reservations (status RESERVED, expiresAt).
5. Booking Service creates pending booking (status PENDING_PAYMENT).
6. Payment Service creates gateway payment order.
7. Passenger completes payment.
8. Gateway sends signed webhook.
9. Payment Service verifies payment.
10. Payment Service publishes PaymentSucceeded (outbox).
11. Booking Service consumes the event (idempotent).
12. Booking Service requests seat confirmation (idempotent API).
13. Seat Service confirms reservation (status CONFIRMED).
14. Booking Service confirms booking (status CONFIRMED).
15. Booking Service generates ticket.
16. Notification Service sends booking confirmation.

### 3. Idempotent seat APIs
- POST /api/v1/seats/{reservationId}/confirm with header Idempotency-Key.
  - If already CONFIRMED, return 200 with current state. No duplicate side effects.
- POST /api/v1/seats/{reservationId}/release with header Idempotency-Key.
  - If already RELEASED/EXPIRED, return 200. No duplicate side effects.
- Booking Service stores reservationId and uses the same idempotency key on retries.

### 4. Race conditions
- Reservation expiry vs confirmation: if expiresAt < now when confirm arrives, Seat Service returns 409 SEAT_RESERVATION_EXPIRED and releases the seat. Booking Service then triggers refund.
- Duplicate confirm requests: idempotent; second returns current state.
- Payment success after expiry: refund workflow (see section 7).
- Concurrent booking creation: idempotency key on booking prevents duplicates.

### 5. Failure scenarios
- Payment succeeds but seat reservation expired: Payment Service triggers refund (compensating). Booking marked FAILED_PAYMENT_EXPIRED. Notify passenger.
- Payment succeeds but Booking Service is unavailable: Payment event stays in Kafka; Booking consumes when back. Idempotent. Reconciliation job checks.
- Seat Service is unavailable: Booking retries with backoff; if timeout, refund.
- Redis is unavailable: Seat Service returns 503; no lock; booking cannot proceed.
- Kafka is unavailable: Outbox holds events; publish when restored.
- Duplicate webhooks: idempotency key on PaymentTransaction; ignore duplicate.
- Duplicate payment attempts: idempotency key on order.
- Duplicate booking requests: idempotency key on booking.
- Event delivery failure: retry + DLQ.
- Consumer processing failure: retry + DLQ + alert.
- Ticket generation failure: booking stays CONFIRMED, ticket generation retried async; passenger notified when ready.
- Seat reservation succeeds but booking creation fails: Seat reservation stays RESERVED until expiry; reconciliation job releases orphaned reservations after expiry. No invalid booking created.

### 6. Long-pending payments
- Payment order has expiresAt. If not paid within the window, order moves to EXPIRED and reservation is released.
- Reconciliation job flags payments stuck in PENDING beyond threshold.

### 7. Refund workflow
- Refund states: INITIATED, PROCESSING, COMPLETED, FAILED.
- Idempotent by refund idempotency key and gateway refund id.
- Partial refunds supported (amount <= paid amount).
- Refund webhooks update refund status.
- Reconciliation job compares refunds vs cancellation requests daily.

### 8. State machines

#### Booking status
- PENDING_PAYMENT -> CONFIRMED (trigger: PaymentSucceeded + seat confirmed)
- PENDING_PAYMENT -> FAILED_PAYMENT (trigger: PaymentFailed)
- PENDING_PAYMENT -> EXPIRED (trigger: reservation expired)
- CONFIRMED -> CANCELLED (trigger: cancellation request processed)
- No other transitions allowed.

#### Payment status
- CREATED -> PENDING (trigger: payment attempt)
- PENDING -> SUCCEEDED (trigger: verified webhook)
- PENDING -> FAILED (trigger: failed webhook or timeout)
- SUCCEEDED -> REFUND_INITIATED (trigger: cancellation)
- REFUND_INITIATED -> REFUNDED (trigger: refund completed)
- REFUND_INITIATED -> REFUND_FAILED (trigger: refund failed)
- No transition from FAILED to SUCCEEDED.

#### Seat reservation status
- AVAILABLE -> RESERVED (trigger: lock acquired)
- RESERVED -> CONFIRMED (trigger: idempotent confirm)
- RESERVED -> AVAILABLE (trigger: expiry or release)
- CONFIRMED -> (terminal; cancellation releases via new reservation flow)
- No RESERVED -> CONFIRMED after expiry.

#### Ticket status
- PENDING -> GENERATED (trigger: ticket created)
- GENERATED -> BOARDED (trigger: staff scan)
- BOARDED -> (terminal)
- Duplicate scan returns ALREADY_BOARDED.

### 9. PostgreSQL protection
- Unique constraints and status checks enforce final seat allocation.
- Optimistic locking (version column) on trip_seats prevents lost updates.
- Transactions wrap multi-seat updates.

### 10. Idempotency
- Booking: idempotencyKey per request.
- Payment order: idempotencyKey.
- Webhook: event id dedup via WebhookEvent table.
- Consumer: inbox pattern with eventId.
- Seat confirm/release: idempotency key.

### 11. Outbox and inbox
- Outbox table in each publishing service.
- Inbox table in each consuming service for dedup.

### 12. Reconciliation
- Daily job compares payments vs bookings; flags mismatches.
- Refund retry job.
- Orphaned reservation cleanup after expiry.

### 13. Principle
A successful payment must never silently produce an invalid seat allocation. If seat cannot be confirmed after payment, explicit refund or approved recovery workflow.

## Route Nova – Database Ownership

| Database | Owner (Dev) | Service / Module |
|---|---|---|
| user_db | Dev 1 | User Service |
| search_db | Dev 2 | Search Service |
| operator_db | Dev 2 | Operator Service |
| analytics_db | Dev 3 | Admin Analytics |
| seat_db | Dev 3 | Seat Service |
| booking_db | Dev 4 | Booking Service |
| payment_db | Dev 4 | Payment Service |
| tracking_db | Dev 5 | Tracking Service |
| ai_db | Dev 5 | AI Recommendations (approved OD-15) |
| notification_db | Dev 5 | Notification Service |

Rules:
- Only owning service reads/writes its DB.
- No cross-service DB access.
- Cross-service references use public UUIDs stored as plain columns (no FK constraint).
- Admin Analytics owns analytics_db and consumes Kafka events to build read/reporting models. It does not query other services' databases.
- Admin Analytics is implemented by Developer 3.
- AI storage database is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). AI tables live in `ai_db` under the `ai` schema.

### Shared PostgreSQL account (local development)
- One shared account, `POSTGRES_USER` (default `routenova`), owns all ten databases.
- The password comes from `POSTGRES_PASSWORD`. No service has its own database user.
- Database isolation stays in force: each service connects only to its own database, even when the account is shared.
- AI storage uses `ai_db` (approved OD-15).

### Future migration to dedicated service users
1. Create one role per service with its own password (in `docker/init.sh` or a migration script).
2. Transfer ownership of each database to its service role: `ALTER DATABASE <db> OWNER TO <service_role>;`
3. Transfer owned objects inside each database: `REASSIGN OWNED BY routenova TO <service_role>;`
4. Replace the shared `POSTGRES_USER`/`POSTGRES_PASSWORD` values in `application.yml` with service-specific environment variables.
5. Keep the shared account as an administrator only, or remove it from the application services.

## Route Nova – API Standards

### 1. Base path
All APIs under /api/v1.

### 2. Content type
application/json; charset=utf-8.

### 3. Authentication
Authorization: Bearer <accessToken>.

### 4. Pagination
Query params: page (0-based), size (default 20, max 100), sort (field,asc|desc).
Response envelope:
```json
{ "content": [], "page": 0, "size": 20, "totalElements": 0, "totalPages": 0 }
```

### 5. Filtering
Query params named by field. Date range: from, to (ISO-8601 UTC).

### 6. Success response
Direct resource or envelope. For single resource, return object. For lists, pagination envelope.

### 7. Error response
```json
{ "timestamp": "2026-...", "status": 400, "error": "Bad Request", "code": "VALIDATION_ERROR", "message": "field X is required", "path": "/api/v1/...", "correlationId": "..." }
```

### 8. Idempotency
Mutating endpoints accept Idempotency-Key header where applicable.

### 9. Versioning
URL versioning /api/v1. Breaking changes bump to v2 with deprecation period.

### 10. Naming
Resources plural nouns. kebab-case paths. camelCase JSON fields.

## Route Nova – Error Handling

### 1. HTTP status codes
- 200 OK, 201 Created, 202 Accepted, 204 No Content.
- 400 Bad Request (validation).
- 401 Unauthorized.
- 403 Forbidden.
- 404 Not Found.
- 409 Conflict (duplicate, state conflict).
- 422 Unprocessable Entity (business rule).
- 429 Too Many Requests.
- 500 Internal Server Error.
- 503 Service Unavailable.

### 2. Error codes
AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_EXPIRED, AUTH_FORBIDDEN, VALIDATION_ERROR, RESOURCE_NOT_FOUND, DUPLICATE_RESOURCE, SEAT_UNAVAILABLE, SEAT_LOCKED, PAYMENT_FAILED, PAYMENT_SIGNATURE_INVALID, BOOKING_NOT_FOUND, BOOKING_STATE_INVALID, OPERATOR_NOT_APPROVED, TRIP_NOT_FOUND, TICKET_INVALID, TICKET_NOT_FOUND, STAFF_NOT_ASSIGNED, ALREADY_BOARDED, TRIP_MISMATCH, OTP_EXPIRED, OTP_INVALID, RATE_LIMITED, INTERNAL_ERROR, SERVICE_UNAVAILABLE.

### 3. Handling
- Global exception handler (@RestControllerAdvice) per service.
- Log with correlation ID.
- Never leak stack traces to client.
- Retryable errors return 503/429 with Retry-After.

## Route Nova – Event Catalog

### User
- UserRegistered (publisher User)
- UserVerified (User)
- UserSuspended (User)

### Operator
- OperatorRegistered (Operator)
- OperatorApproved (Operator)
- OperatorRejected (Operator)
- BusCreated (Operator)
- BusUpdated (Operator)
- RoutePublished (Operator)
- RouteUpdated (Operator)
- TripPublished (Operator)
- TripUpdated (Operator)
- TripCancelled (Operator)
- FareUpdated (Operator)

### Search (consumer only)
- Consumes all Operator events above to update projections.

### Seat
- SeatsLocked (Seat)
- SeatsReleased (Seat)
- SeatsConfirmed (Seat)
- SeatsExpired (Seat)

### Booking
- BookingCreated (Booking)
- BookingConfirmed (Booking)
- BookingCancelled (Booking)
- BookingExpired (Booking)

### Payment
- PaymentOrderCreated (Payment)
- PaymentSucceeded (Payment)
- PaymentFailed (Payment)
- RefundInitiated (Payment)
- RefundCompleted (Payment)
- RefundFailed (Payment)

### Tracking
- TripStarted (Tracking)
- TripCompleted (Tracking)
- BusLocationUpdated (Tracking)
- DelayDetected (Tracking)

### Notification (consumer)
- Consumes Booking, Payment, Tracking events.

### Analytics (consumer, Dev 3)
- Consumes Booking, Payment, Tracking, Operator events.

### AI (consumer, Dev 5)
- Consumes Booking, Search events (batch).

## Route Nova – Event Payloads

Common envelope:
```json
{
  "eventId": "uuid",
  "eventType": "BookingCreated",
  "schemaVersion": 1,
  "occurredAt": "2026-...",
  "correlationId": "uuid",
  "producer": "booking-service",
  "payload": { }
}
```

### BusCreated
```json
{ "busId": "uuid", "operatorId": "uuid", "registrationNumber": "string", "seatCount": 40, "busType": "AC_SLEEPER", "facilities": ["wifi","charging"] }
```

### RoutePublished
```json
{ "routeId": "uuid", "operatorId": "uuid", "source": "Pune", "destination": "Bengaluru", "distanceKm": 840, "durationMin": 900 }
```

### TripPublished
```json
{ "tripId": "uuid", "busId": "uuid", "routeId": "uuid", "travelDate": "2026-...", "departureTime": "2026-...T20:00:00Z", "arrivalTime": "2026-...T...Z", "fare": 1200.00, "boardingPoints": [], "droppingPoints": [] }
```

### SeatsLocked
```json
{ "tripId": "uuid", "seatNumbers": ["A5","A6"], "userId": "uuid", "reservationId": "uuid", "expiresAt": "2026-...T...Z" }
```

### BookingCreated
```json
{ "bookingId": "uuid", "pnr": "RN12345", "userId": "uuid", "tripId": "uuid", "seatNumbers": ["A5"], "totalAmount": 1200.00, "boardingPoint": "string", "droppingPoint": "string" }
```

### PaymentSucceeded
```json
{ "paymentId": "uuid", "orderId": "uuid", "bookingId": "uuid", "amount": 1200.00, "currency": "INR", "gatewayPaymentId": "string", "paidAt": "2026-...T...Z" }
```

### PaymentFailed
```json
{ "orderId": "uuid", "bookingId": "uuid", "reason": "string", "failedAt": "2026-...T...Z" }
```

### RefundCompleted
```json
{ "refundId": "uuid", "paymentId": "uuid", "bookingId": "uuid", "amount": 1200.00, "status": "COMPLETED" }
```

### TripStarted
```json
{ "tripId": "uuid", "busId": "uuid", "startedAt": "2026-...T...Z" }
```

### BusLocationUpdated
```json
{ "tripId": "uuid", "busId": "uuid", "lat": 18.5, "lng": 73.8, "speedKmh": 60, "recordedAt": "2026-...T...Z" }
```

### DelayDetected
```json
{ "tripId": "uuid", "delayMinutes": 30, "reason": "traffic", "detectedAt": "2026-...T...Z" }
```

## Route Nova – Security Architecture

### 1. Authentication
- JWT access tokens (short-lived, 15 minutes). Decided (OD-13).
- Refresh tokens (long-lived, proposed 7 days) with rotation and revocation.
- RSA signing (RS256). Private key only in User Service. JWKS endpoint for verification.
- Google OAuth 2.0.
- OTP mobile verification.

### 2. Authorization roles
- SUPER_ADMIN: full platform control, including admin management and system config.
- ADMIN: manage users, operators, payments, complaints, reports.
- OPERATOR_ADMIN: manage own company buses, routes, trips, staff, bookings view.
- BUS_STAFF: validate tickets and update boarding for assigned trips only.
- PASSENGER: search, book, pay, cancel, track, rate.

### 3. Permissions and resource-level authorization
- Operator resources (bus, route, trip) editable only by owning operator or admin.
- Staff actions allowed only for trips assigned to that staff member.
- Passenger booking data visible only to booking owner, operator of the trip, or admin.
- Analytics endpoints restricted to ADMIN and SUPER_ADMIN.

### 4. Passwords
- BCrypt hashing.

### 5. Gateway
- Validates JWT via JWKS.
- Rate limiting.
- CORS allow-list.

### 6. Service-to-service authentication
- Do not use one shared secret header.
- Use service-specific identities with scoped permissions.
- Preferred approach: OAuth 2.0 Client Credentials or short-lived service JWT issued by User Service (or a dedicated auth component).
- Each service has its own client id/secret and allowed scopes (e.g., seat-service can call operator-service read APIs).
- Rotate credentials regularly. Store secrets in a secret manager. Never commit secrets.

### 7. Secrets
- Never committed. .env.example only. Local dev uses .env (gitignored).

### 8. Webhook security
- Razorpay signature verification using webhook secret.

### 9. WebSocket auth
- JWT passed in connection handshake (query or header). Validated before subscription.

### 10. Token lifetimes (proposed, for approval)
- Access token: 15 min.
- Refresh token: 7 days.
- OTP validity: 5 min.
- Seat lock: 10 min.
- Service token: short-lived (proposed 5 min) with rotation.

### 11. Production vs local

#### JWT key distribution
- User Service is the only owner of the RSA private key.
- Local development: keypair is auto-generated on startup when JWT_PRIVATE_KEY and JWT_PUBLIC_KEY are empty. Keys can also be provided as base64-encoded PEM via .env.
- Production: provide base64-encoded PEM keys from a secret manager (vault/KMS). Load them through environment variables. Never commit real keys.
- Public key is published through the JWKS endpoint (/api/v1/.well-known/jwks.json) for gateway and service verification.
- Rotate keys by issuing a new key id; keep the old public key available until tokens signed with it expire.

#### Token logging
- OTP and password reset tokens are secrets.
- They are logged only when APP_DEV_LOG_SECRETS=true (local development).
- Default is false. Never enable in production.
- Use the application logger, not System.out, when logging is enabled.

## Route Nova – Architecture Decision Records

### ADR-001: Java 25
Recording mentions Java 25 or 21. Choose Java 25 per project decision.

### ADR-002: PostgreSQL only
Recording mentions Postgres/MySQL. Choose PostgreSQL for all services.

### ADR-003: Monorepo
Single repository for all services and frontends.

### ADR-004: Separate DB per service
No shared DB. One Postgres container initially with separate DBs/credentials.

### ADR-005: Spring Cloud Gateway, no Eureka/K8s initially
Simpler local dev. Service discovery via Docker DNS.

### ADR-006: Redis for distributed locks
Seat locking requires atomic distributed locks.

### ADR-007: Kafka for async
Event-driven workflows, outbox pattern.

### ADR-008: Search projections via Kafka
Operator owns authoritative data; Search maintains denormalized projections.

### ADR-009: Flyway migrations
Versioned schema migrations per service.

### ADR-010: JWT RSA + JWKS
Private key only in User Service.

### ADR-011: Razorpay as reference gateway
Compatible gateway abstraction.

### ADR-012: AI deferred
AI module starts after operational data available; simple models first.

### ADR-013: analytics_db separate
Admin Analytics gets its own database analytics_db, fed by Kafka events. No direct access to other services' databases.

### ADR-014: Service-to-service auth
Use OAuth 2.0 Client Credentials or short-lived service JWT with scoped permissions. No shared secret header.

## Route Nova – Open Decision Register

| ID | Decision | Proposed | Status |
|---|---|---|---|
| OD-01 | Seat lock duration | 10 min | Approved |
| OD-02 | Cancellation charge policy | Operator-configured % | Approved |
| OD-03 | Free cancellation window | 24h before departure | Approved |
| OD-04 | Round-trip booking model | Two linked bookings | Approved |
| OD-05 | Offline QR validation | Not required initially | Approved |
| OD-06 | WhatsApp provider | TBD | Approved (select before implementation) |
| OD-07 | Email/SMS providers | TBD | Approved (select before implementation) |
| OD-08 | Per-seat pricing | Price multiplier | Approved |
| OD-09 | Ladies seat enforcement | Operator flag + booking check | Approved |
| OD-10 | Admin roles | Super admin + operator admin | Approved |
| OD-11 | AI data retention | TBD | Approved (value TBD) |
| OD-12 | Service-to-service auth | OAuth 2.0 Client Credentials or short-lived service JWT | Decided |
| OD-13 | Access/refresh token lifetimes | 15 min / 7 days | Decided (implemented in User Service) |
| OD-14 | Analytics DB placement | Separate analytics_db owned by Dev 3 | Decided |
| OD-15 | AI storage database | Dedicated ai_db owned by ai-module (Dev 5) | Approved |
