# Developer 5 - AI Context Package

Modules: Tracking Service, Notification Service, AI Recommendations.
Database: tracking_db, notification_db, ai_db (AI storage approved in ai_db, OD-15).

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

- [Coding Agent Prompt – Developer 5 (Tracking, Notifications, AI)](#coding-agent-prompt--developer-5-tracking-notifications-ai)
- [Module 07 – Tracking Service (Dev 5)](#module-07--tracking-service-dev-5)
- [Module 08 – Notification Service (Dev 5)](#module-08--notification-service-dev-5)
- [Module 10 – AI Recommendations (Dev 5)](#module-10--ai-recommendations-dev-5)
- [Route Nova – Database Ownership](#route-nova--database-ownership)
- [Route Nova – API Standards](#route-nova--api-standards)
- [Route Nova – Error Handling](#route-nova--error-handling)
- [Route Nova – Event Catalog](#route-nova--event-catalog)
- [Route Nova – Event Payloads](#route-nova--event-payloads)
- [Route Nova – Security Architecture](#route-nova--security-architecture)
- [Route Nova – Architecture Decision Records](#route-nova--architecture-decision-records)
- [Route Nova – Open Decision Register](#route-nova--open-decision-register)

## Coding Agent Prompt – Developer 5 (Tracking, Notifications, AI)

Read common docs + the module sections below.

Assigned: Module 07 Tracking, Module 08 Notification, Module 10 AI. Databases: tracking_db, notification_db, ai_db (AI storage approved in ai_db, OD-15).

Implement GPS tracking, WebSocket broadcast, ETA, delay; notification consumers and channel adapters; AI recommendations starting rule-based.

Security: only assigned driver/staff updates GPS.

Completion: live tracking works; notifications sent; recommendations return results or fallback.

## Module 07 – Tracking Service (Dev 5)

### 1. Overview
GPS tracking, trip start/completion, current location, history, route visualisation, ETA, delay detection, WebSocket broadcast.

### 2. Business objectives
Live bus tracking for passengers; ETA; delay notifications.

### 3. Scope
Driver GPS updates, trip start/completion, current location, GPS history, route data, ETA, delay detection, live updates.

### 4. Functional requirements
FR-07-*.

### 5. Business rules
- Only assigned driver/staff can update GPS for a trip.
- Trip must be started before location broadcast.
- Delay detection: if actual departure > scheduled by 15 min.

### 6. Database design (tracking_db)

#### trips_tracking
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID unique not null |
| bus_public_id | UUID not null |
| status | VARCHAR(20) not null default SCHEDULED |
| started_at | TIMESTAMPTZ null |
| completed_at | TIMESTAMPTZ null |
| created_at, updated_at |

#### gps_points
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID not null |
| lat | NUMERIC(10,7) not null |
| lng | NUMERIC(10,7) not null |
| speed_kmh | NUMERIC(6,2) |
| heading | NUMERIC(5,2) |
| recorded_at | TIMESTAMPTZ not null |
| received_at | TIMESTAMPTZ not null default now() |

Index (trip_public_id, recorded_at).

#### trip_status_events
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID not null |
| event_type | VARCHAR(30) not null |
| payload | JSONB |
| occurred_at | TIMESTAMPTZ not null default now() |

### 7. REST APIs
- POST /api/v1/tracking/trips/{tripId}/start
- POST /api/v1/tracking/trips/{tripId}/complete
- POST /api/v1/tracking/trips/{tripId}/location
  Request: { "lat": number, "lng": number, "speedKmh": number, "heading": number, "recordedAt": "..." }
- GET /api/v1/tracking/trips/{tripId}/location
- GET /api/v1/tracking/trips/{tripId}/history?from&to
- GET /api/v1/tracking/trips/{tripId}/eta

### 8. ETA calculation
Simple implementation: remaining distance divided by current average speed. Google Maps Distance Matrix is optional and may be added later. Advanced routing is a later stage.

### 9. Kafka
Produces: TripStarted, TripCompleted, BusLocationUpdated, DelayDetected.
Consumes: TripPublished (create tracking trip), TripCancelled.

### 10. WebSocket
Publish location updates to /topic/tracking/{tripId}.

### 11. Cross-service deps
- Operator Service (route data).
- Notification Service (via events).

### 12. Tests
- GPS update auth.
- Trip start/completion.
- Delay detection.
- WebSocket broadcast.

### 13. Acceptance criteria
- Passenger can view live location and ETA.

### 14. Coding-agent instructions
Implement tracking-service. Secure GPS updates. Broadcast via WebSocket.

## Module 08 – Notification Service (Dev 5)

### 1. Overview
Multi-channel notifications: booking confirmation, payment success/failure, cancellation, refund, departure reminder, delay, boarding reminder, promotional offers. Channels: email, SMS, FCM, WhatsApp.

### 2. Business objectives
Reliable, retryable notification delivery with history and status.

### 3. Scope
Notification triggers, channel integrations, templates, history, delivery status, retry, DLQ.

### 4. Functional requirements
FR-08-*.

### 5. Business rules
- Idempotent by eventId/notification key.
- Retry failed deliveries up to 3 times then DLQ.
- User preferences respected (opt-in promotional).

### 6. Database design (notification_db)

#### notifications
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| user_public_id | UUID not null |
| type | VARCHAR(50) not null |
| title | VARCHAR(200) |
| body | TEXT not null |
| channel | VARCHAR(20) not null (EMAIL/SMS/PUSH/WHATSAPP) |
| status | VARCHAR(20) not null default PENDING |
| idempotency_key | VARCHAR(100) unique |
| created_at, updated_at |

#### notification_recipients
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| notification_id | BIGINT FK notifications(id) |
| address | VARCHAR(255) not null |
| channel | VARCHAR(20) not null |

#### delivery_attempts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| notification_id | BIGINT FK notifications(id) |
| channel | VARCHAR(20) not null |
| status | VARCHAR(20) not null |
| provider_message_id | VARCHAR(100) |
| error_message | VARCHAR(500) |
| attempted_at | TIMESTAMPTZ not null default now() |

#### notification_templates
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| code | VARCHAR(50) unique not null |
| channel | VARCHAR(20) not null |
| subject | VARCHAR(200) |
| body | TEXT not null |
| version | INT not null default 1 |

### 7. REST APIs
- GET /api/v1/notifications (user)
- GET /api/v1/notifications/{id}
- PATCH /api/v1/notifications/{id}/read
- POST /api/v1/admin/notifications/send (promotional)
- GET /api/v1/admin/notifications/templates

### 8. Kafka consumers
Consumes these events. Topic names follow `route-nova.<domain>.<event>.v1`.

| Event | Producer | Notification trigger |
|---|---|---|
| BookingCreated | booking-service | booking created |
| BookingConfirmed | booking-service | booking confirmation and ticket |
| BookingCancelled | booking-service | cancellation notice |
| PaymentSucceeded | payment-service | payment success |
| PaymentFailed | payment-service | payment failure |
| RefundCompleted | payment-service | refund completed |
| TripStarted | tracking-service | trip started |
| DelayDetected | tracking-service | bus delay notice |
| TripCompleted | tracking-service | trip completed |

Consumer rules:
- Dedup by eventId with an inbox table.
- Idempotent by eventId or notification key.
- Retry 3 times with backoff, then DLQ topic `route-nova.<domain>.<event>.dlq.v1`.
- Respect user preferences (promotional notifications need opt-in).
- Consumer group names, channel provider selection, the departure/boarding reminder trigger, and the user contact lookup source are not defined in current docs. Agree them before you build those parts.

Produces: none (maybe NotificationSent analytics; not in the Event Catalog).

#### Cross-service deps
- Booking, Payment, Tracking: events only (table above). No synchronous calls.
- User Service: auth only (JWT validation). No user contact lookup API is defined in current docs.

### 9. Channel integration
- Email: SMTP/SendGrid.
- SMS: gateway.
- Push: FCM.
- WhatsApp: provider API.

### 10. Retry
Spring Retry / scheduled job. DLQ for exhausted.

### 11. Tests
- Consumer idempotency.
- Template rendering.
- Retry/DLQ.

### 12. Acceptance criteria
- Booking confirmation notification sent via at least one channel.

### 13. Coding-agent instructions
Implement notification-service. Consume events. Channel adapters pluggable.

## Module 10 – AI Recommendations (Dev 5)

### 1. Overview
AI-powered travel recommendations: bus recommendations, busy date prediction, alternative departures, demand estimation, unusual booking patterns, fare recommendations, additional service recommendations.

### 2. Business objectives
Improve passenger experience and operator revenue through data-driven suggestions.

### 3. Scope
Recommendation APIs, demand analytics, simple models first. Advanced ML later.

### 4. Functional requirements
FR-10-*.

### 5. Source data
- Historical bookings, searches, trips, occupancy, fares.
- Collected via Kafka events into analytics tables.

### 6. Data ownership
Dev 5 owns AI module. AI storage database is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). AI tables live in `ai_db` under the `ai` schema. Do not use `tracking_db` for AI tables. AI consumes Kafka events and analytics data; it does not access other services' databases.

#### Database design (placeholder – not approved)
OD-15 is approved: AI storage uses a dedicated `ai_db` owned by ai-module (Dev 5). OD-11 is approved with value TBD: no retention period is defined. Do not invent one. This placeholder is a starting point for migrations.

AI tables live in `ai_db` under the `ai` schema. Create `ai_db` in `docker/init.sh` and in Flyway. Do not use `tracking_db` for AI tables.

Provisional tables (names and columns are a proposal, not a contract):
- `ai.consumed_events`: id BIGINT PK identity, event_id UUID unique not null, event_type VARCHAR(50) not null, occurred_at TIMESTAMPTZ not null, payload JSONB not null, received_at TIMESTAMPTZ not null default now(). Purpose: idempotent inbox for consumed Kafka events.
- `ai.user_preferences`: id BIGINT PK identity, user_public_id UUID unique not null, preferences JSONB not null, consent_given BOOLEAN not null default false, updated_at TIMESTAMPTZ not null default now().
- `ai.recommendation_results`: id BIGINT PK identity, public_id UUID unique not null default gen_random_uuid(), user_public_id UUID null, recommendation_type VARCHAR(50) not null, payload JSONB not null, created_at TIMESTAMPTZ not null default now(), expires_at TIMESTAMPTZ null.

Rules for the placeholder:
- Do not add retention periods or delete jobs; OD-11 is approved with value TBD.
- Do not add PII columns. Aggregate data only, per the privacy rule.
- If the team later changes the database, move these tables. Keep the same table names unless the team decides otherwise.

### 7. Prediction approach
Initial: rule-based and statistical (moving averages, top routes, busy date by historical occupancy). Advanced ML (regression/forecasting) as later stage. No accuracy claims.

### 8. Fallback behaviour
If insufficient data, return popular routes / no recommendation. Never fail booking flow.

### 9. Privacy
Aggregate only; no PII in model inputs beyond user preferences (with consent).

### 10. REST APIs
- GET /api/v1/recommendations/buses?userId&source&destination&date
- GET /api/v1/recommendations/busy-dates?routeId
- GET /api/v1/recommendations/alternative-departures?tripId
- GET /api/v1/admin/recommendations/demand?routeId
- GET /api/v1/admin/recommendations/fare?routeId
- GET /api/v1/admin/recommendations/additional-services

### 11. Implementation stages
Stage 1: rule-based recommendations from aggregated data.
Stage 2: statistical demand estimation.
Stage 3: ML models (future).

### 12. Tests
- Recommendation logic unit tests.
- Empty data fallback tests.

### 13. Acceptance criteria
- Returns recommendations or graceful fallback.

### 14. Coding-agent instructions
Implement AI module within Dev 5 scope. Start simple. Do not block booking.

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
