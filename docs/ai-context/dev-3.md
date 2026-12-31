# Developer 3 - AI Context Package

Modules: Seat Service, Admin Analytics.
Database: seat_db, analytics_db.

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

- [Coding Agent Prompt – Developer 3 (Seat, Admin Analytics)](#coding-agent-prompt--developer-3-seat-admin-analytics)
- [Module 04 – Seat Service (Dev 3)](#module-04--seat-service-dev-3)
- [Module 09 – Admin Analytics (Dev 3)](#module-09--admin-analytics-dev-3)
- [Route Nova – Database Ownership](#route-nova--database-ownership)
- [Route Nova – API Standards](#route-nova--api-standards)
- [Route Nova – Error Handling](#route-nova--error-handling)
- [Route Nova – Event Catalog](#route-nova--event-catalog)
- [Route Nova – Event Payloads](#route-nova--event-payloads)
- [Route Nova – Security Architecture](#route-nova--security-architecture)
- [Route Nova – Architecture Decision Records](#route-nova--architecture-decision-records)
- [Route Nova – Open Decision Register](#route-nova--open-decision-register)

## Coding Agent Prompt – Developer 3 (Seat, Admin Analytics)

Read common docs + the module sections below.

Assigned: Module 04 Seat Service, Module 09 Admin Analytics.
Database ownership: seat_db, analytics_db.

Implement trip seat inventory, Redis distributed locks, expiry job, confirmation/release, WebSocket, Kafka.

Follow concurrency spec exactly: lock key format, atomic SET NX PX, multi-seat rollback, expiry, no renewal, DB sync, failure recovery.

Tests: concurrency, expiry, idempotency, Redis failure.

Completion: seat locking works under load; no duplicates.

## Module 04 – Seat Service (Dev 3)

### 1. Overview
Manages trip-specific seat inventory, locking, availability, confirmation, release, WebSocket updates.

### 2. Business objectives
Prevent duplicate booking. Temporary reservations with expiry. Real-time seat map.

### 3. Scope
Dynamic layout, trip seat inventory, availability, Redis locks, expiration, reservation history, confirmation, release, ladies preference, WebSocket.

### 4. Functional requirements
FR-04-*.

### 5. Business rules
- Physical bus seats copied to trip_seats when trip published.
- A seat can be AVAILABLE, LOCKED (reserved), BOOKED, BLOCKED.
- Lock duration: 10 min (approved, OD-01).
- Only one active reservation per seat per trip at a time.
- Ladies-only seats can only be booked by female passengers (enforced at booking; Seat Service stores flag).
- Price multiplier applied at booking.

### 6. Concurrency specification (detailed)

#### Lock key format
`seat:lock:{tripId}:{seatNumber}` e.g. `seat:lock:TRIP-123:A5`.

#### Lock ownership
Value = reservationId (UUID) + userId. Only owner can release/renew.

#### Acquisition (atomic)
Use Redis SET NX PX:
```
SET seat:lock:{tripId}:{seatId} {reservationId}:{userId} NX PX 600000
```
If returns OK, lock acquired. Then DB update within transaction.

#### Multi-seat reservation
- Acquire locks for all seats one by one with rollback on failure.
- Order seat numbers ascending to reduce deadlock.
- If any lock fails, release acquired locks and return SEAT_UNAVAILABLE.
- DB transaction updates all trip_seats to LOCKED with reservationId and expiresAt.

#### Lock expiry
- Redis TTL 10 min. DB reservation expiresAt = now + 10 min.
- Scheduled job every minute expires reservations where expiresAt < now and status RESERVED -> release (set AVAILABLE, publish SeatsReleased).
- If Redis TTL expires first, DB reconciliation job also releases based on expiresAt.

#### Renewal policy
- No renewal. New lock requires re-selection. (Proposed; approval needed.)

#### Release policy
- On payment failure/cancellation/expiry: set trip_seat status AVAILABLE, reservation status RELEASED/EXPIRED, delete Redis key, publish SeatsReleased.
- Idempotent release.

#### Database synchronization
- trip_seats.status and seat_reservations.status kept in sync within transaction.
- Redis is acceleration; DB is source of truth for final state. On Redis loss, DB reconciliation restores.

#### Failure recovery
- Redis unavailable: return 503; no booking. Do not bypass lock.
- DB transaction failure after Redis lock: release Redis lock, return error.
- Duplicate requests: idempotency key; if reservation exists and active, return same.

#### WebSocket publication
- On status change publish to /topic/seats/{tripId}.

### 7. Database design (seat_db)

#### trip_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| trip_public_id | UUID not null |
| seat_number | VARCHAR(10) not null |
| row_no | INT not null |
| col_no | INT not null |
| deck | VARCHAR(10) not null |
| seat_type | VARCHAR(20) not null |
| ladies_only | BOOLEAN not null default false |
| price_multiplier | NUMERIC(5,2) not null default 1.00 |
| status | VARCHAR(20) not null default AVAILABLE |
| reservation_id | UUID null |
| locked_until | TIMESTAMPTZ null |
| version | BIGINT not null default 0 |
| created_at, updated_at |
Unique (trip_public_id, seat_number).

#### seat_reservations
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| trip_public_id | UUID not null |
| user_public_id | UUID not null |
| seat_numbers | JSONB not null |
| status | VARCHAR(20) not null (RESERVED/CONFIRMED/RELEASED/EXPIRED) |
| expires_at | TIMESTAMPTZ not null |
| confirmed_at | TIMESTAMPTZ null |
| booking_public_id | UUID null |
| idempotency_key | VARCHAR(100) unique |
| created_at, updated_at |

#### reservation_history
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| reservation_public_id | UUID not null |
| trip_public_id | UUID not null |
| seat_number | VARCHAR(10) not null |
| action | VARCHAR(20) not null |
| actor_public_id | UUID |
| created_at | TIMESTAMPTZ not null default now() |

#### seat_locks
Not used. Redis is the lock authority; DB keeps reservation state. Audit of lock events goes to reservation_history.

### 8. REST APIs
- GET /api/v1/seats/trips/{tripId}/layout
  Response: seat map with status.
- POST /api/v1/seats/reserve
  Request: { "tripId": "uuid", "seatNumbers": ["A5"], "idempotencyKey": "str" }
  Response: { "reservationId": "uuid", "expiresAt": "...", "lockedSeats": [...] }
- POST /api/v1/seats/{reservationId}/confirm
  Request: { "bookingId": "uuid" }
- POST /api/v1/seats/{reservationId}/release
- GET /api/v1/seats/reservations/{id}

### 9. WebSocket
See WEBSOCKET_CONTRACTS. Publish on status change.

### 10. Kafka
Produces: SeatsLocked, SeatsReleased, SeatsConfirmed, SeatsExpired.
Consumes: TripPublished (Seat Service fetches bus physical seats and creates trip_seats).

### 11. Cross-service deps
- Operator Service: when a trip is published, Seat Service fetches the bus physical seats via GET /api/v1/trips/{id}/seats (or the TripPublished event payload) and creates trip_seats. Event triggers the fetch.

### 12. Tests
- Concurrency test: two parallel reserve requests for same seat -> one succeeds.
- Expiry test: reservation expires, seat available.
- Release idempotency.
- Redis failure returns 503.

### 13. Acceptance criteria
- No duplicate seat booking under concurrent requests.
- Lock expires and frees seat.
- WebSocket updates delivered.

### 14. Coding-agent instructions
Implement seat-service. Do not implement booking/payment. Follow concurrency spec exactly.

## Module 09 – Admin Analytics (Dev 3)

### 1. Overview
Backend analytics for admin dashboard. Consumes events from all services. Provides reports.

### 2. Business objectives
Counts, revenue, occupancy, performance, fraud detection, high-demand routes, schedule recommendations.

### 3. Scope
Analytics APIs and data aggregation. Implemented as a separate `analytics` module in the monorepo with its own database `analytics_db` (owned by Dev 3). It consumes Kafka events and maintains read/reporting models. It does not access other services' databases.

### 4. Functional requirements
FR-09-*.

### 5. Data sources
- Booking events, Payment events, Tracking events, Operator data, User counts.

### 6. Analytics storage
Tables in analytics_db. No foreign keys to other service databases. UUID columns hold public UUIDs and are plain columns.

#### daily_booking_stats
| Column | Type | Null | Default | Desc |
|---|---|---|---|---|
| id | BIGINT PK identity | no | identity | internal |
| stat_date | DATE | no |  | aggregate day (UTC) |
| source | VARCHAR(100) | no |  | route source |
| destination | VARCHAR(100) | no |  | route destination |
| bookings | BIGINT | no | 0 | booking count |
| revenue | NUMERIC(12,2) | no | 0 | total revenue |
| cancellations | BIGINT | no | 0 | cancellation count |
| updated_at | TIMESTAMPTZ | no | now() | last projection update |

Unique (stat_date, source, destination).

#### operator_performance
| Column | Type | Null | Default | Desc |
|---|---|---|---|---|
| id | BIGINT PK identity | no | identity | internal |
| operator_id | UUID | no |  | operator ref |
| period | VARCHAR(20) | no |  | reporting period key |
| bookings | BIGINT | no | 0 | booking count |
| revenue | NUMERIC(12,2) | no | 0 | total revenue |
| avg_occupancy | NUMERIC(5,2) | yes |  | average seat occupancy |
| cancellations | BIGINT | no | 0 | cancellation count |
| updated_at | TIMESTAMPTZ | no | now() | last projection update |

Unique (operator_id, period). The period format is not defined in current docs. Agree it before you build the rollup job.

#### route_demand
| Column | Type | Null | Default | Desc |
|---|---|---|---|---|
| id | BIGINT PK identity | no | identity | internal |
| source | VARCHAR(100) | no |  | route source |
| destination | VARCHAR(100) | no |  | route destination |
| period | VARCHAR(20) | no |  | reporting period key |
| search_count | BIGINT | no | 0 | search count |
| booking_count | BIGINT | no | 0 | booking count |
| updated_at | TIMESTAMPTZ | no | now() | last projection update |

Unique (source, destination, period).

#### suspicious_booking_patterns
| Column | Type | Null | Default | Desc |
|---|---|---|---|---|
| id | BIGINT PK identity | no | identity | internal |
| user_id | UUID | no |  | user ref |
| pattern | VARCHAR(100) | no |  | pattern code |
| detected_at | TIMESTAMPTZ | no | now() | detection time |

The pattern codes and detection rules are not defined in current docs. Agree them before you build detection.

#### travel_feedback_stats
| Column | Type | Null | Default | Desc |
|---|---|---|---|---|
| id | BIGINT PK identity | no | identity | internal |
| operator_id | UUID | no |  | operator ref |
| route_id | UUID | yes |  | route ref |
| period | VARCHAR(20) | no |  | reporting period key |
| avg_rating | NUMERIC(3,2) | no | 0 | average travel rating |
| feedback_count | BIGINT | no | 0 | feedback count |
| updated_at | TIMESTAMPTZ | no | now() | last projection update |

Unique (operator_id, route_id, period). Feedback source: `travel_feedback` in booking_db. The Event Catalog has no feedback event yet. Agree the source before you build this projection.

#### Kafka consumers
Consumes the Booking, Payment, Tracking, and Operator event groups from the Event Catalog:
- Booking: BookingCreated, BookingConfirmed, BookingCancelled, BookingExpired.
- Payment: PaymentOrderCreated, PaymentSucceeded, PaymentFailed, RefundInitiated, RefundCompleted, RefundFailed.
- Tracking: TripStarted, TripCompleted, BusLocationUpdated, DelayDetected.
- Operator: OperatorRegistered, OperatorApproved, OperatorRejected, BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.

Consumer rules: idempotent by eventId with an inbox table; topic names `route-nova.<domain>.<event>.v1`; retry 3 times with backoff, then send to DLQ. Consumer group names are not defined in current docs.

### 7. REST APIs
- GET /api/v1/admin/analytics/overview
- GET /api/v1/admin/analytics/bookings?from&to&groupBy
- GET /api/v1/admin/analytics/revenue?from&to&groupBy
- GET /api/v1/admin/analytics/occupancy?routeId
- GET /api/v1/admin/analytics/operators/{id}/performance
- GET /api/v1/admin/analytics/high-demand-routes
- GET /api/v1/admin/analytics/suspicious-bookings
- GET /api/v1/admin/analytics/complaints (complaints data source to be defined)
- GET /api/v1/admin/analytics/feedback/summary?operatorId&routeId
- GET /api/v1/admin/analytics/feedback/trends?from&to

### 8. Implementation approach
Start with SQL aggregations over replicated projection tables populated by Kafka consumers. Advanced ML later.

### 9. Tests
- Aggregation tests.
- Event consumer tests.

### 10. Acceptance criteria
- Dashboard endpoints return correct aggregates from sample data.

### 11. Coding-agent instructions
Implement analytics within Dev 3 scope. Consume events idempotently.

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
