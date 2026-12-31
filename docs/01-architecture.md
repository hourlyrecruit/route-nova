# 01 - Architecture

## Contents

- [Route Nova – System Architecture](#route-nova--system-architecture)
- [Route Nova – Microservices Design](#route-nova--microservices-design)
- [Route Nova – Service Dependency Matrix](#route-nova--service-dependency-matrix)
- [Route Nova – Service Contract Matrix](#route-nova--service-contract-matrix)
- [Route Nova – Communication Architecture](#route-nova--communication-architecture)
- [Route Nova – Security Architecture](#route-nova--security-architecture)
- [Route Nova – Booking and Payment Saga](#route-nova--booking-and-payment-saga)
- [Route Nova – Architecture Decision Records](#route-nova--architecture-decision-records)

## Route Nova – System Architecture

### 1. Style
Microservices. Monorepo. Backend-first.

### 2. Components
- Web app (React + TS + Redux Toolkit).
- Mobile app (React Native + TS + Redux Toolkit).
- API Gateway (Spring Cloud Gateway).
- 8 core business microservices.
- Module 09 Admin Analytics (Dev 3) with its own database analytics_db.
- Module 10 AI Recommendations (Dev 5); AI storage database approved as a dedicated ai_db (OD-15).
- PostgreSQL (one container, separate DBs and credentials).
- Redis (locks, cache, sessions).
- Kafka (async events).
- WebSocket (real-time).
- Object storage (tickets, images).
- External: Razorpay, FCM, email, SMS, WhatsApp, Google Maps.

### 3. Communication
- REST for sync.
- Kafka for async.
- WebSocket for real-time.

### 4. Data ownership
Each service owns its DB. No cross-service DB access. No cross-service FKs.

### 5. Deployment
Docker Compose initially. Internal DNS names. Health checks. Persistent volumes.

### 6. Security
Gateway + service level. JWT RSA. JWKS. OAuth 2.0. RBAC.

### 7. Observability
Structured logs, correlation IDs, tracing, metrics.

### 8. Diagram (Mermaid)

```mermaid
flowchart LR
  Web[Web App] --> GW[API Gateway]
  Mobile[Mobile App] --> GW
  GW --> US[User Service]
  GW --> SS[Search Service]
  GW --> OS[Operator Service]
  GW --> SeS[Seat Service]
  GW --> BS[Booking Service]
  GW --> PS[Payment Service]
  GW --> TS[Tracking Service]
  GW --> NS[Notification Service]
  GW --> AN[Admin Analytics]
  OS -->|events| Kafka
  SS -->|events| Kafka
  SeS -->|events| Kafka
  BS -->|events| Kafka
  PS -->|events| Kafka
  TS -->|events| Kafka
  NS -->|events| Kafka
  AN -->|events| Kafka
  SeS --> Redis
  US --> UDB[(user_db)]
  SS --> SDB[(search_db)]
  OS --> ODB[(operator_db)]
  AN --> ADB[(analytics_db)]
  SeS --> SeDB[(seat_db)]
  BS --> BDB[(booking_db)]
  PS --> PDB[(payment_db)]
  TS --> TDB[(tracking_db)]
  NS --> NDB[(notification_db)]
  NS --> WS[WebSocket]
  SeS --> WS
  TS --> WS
  PS --> RP[Razorpay]
  NS --> FCM[FCM]
  NS --> Email[Email]
  NS --> SMS[SMS]
  NS --> WA[WhatsApp]
  TS --> GM[Google Maps]
  BS --> OBJ[Object Storage]
  OS --> OBJ
```

## Route Nova – Microservices Design

### 1. Services

#### User Service (user_db) – Dev 1
Identity, auth, JWT, OAuth, OTP, RBAC, JWKS, refresh rotation.

#### Search Service (search_db) – Dev 2
Read-optimized search projections. Consumes Operator events. No authoritative bus/route records.

#### Operator Service (operator_db) – Dev 2
Authoritative buses, routes, stops, trips, fares, schedules, approvals.

#### Seat Service (seat_db) – Dev 3
Seat layout, inventory, locking, availability, WebSocket updates.

#### Booking Service (booking_db) – Dev 4
Booking lifecycle, passengers, tickets, QR/PDF, cancellation.

#### Payment Service (payment_db) – Dev 4
Razorpay, payment orders/attempts/transactions, webhooks, refunds, coupons.

#### Tracking Service (tracking_db) – Dev 5
GPS, trip status, location broadcast, ETA, delay.

#### Notification Service (notification_db) – Dev 5
Multi-channel notifications, history, retry, DLQ.

### 2. Additional modules
- Module 09 Admin Analytics backend – Dev 3.
- Module 10 AI Recommendations – Dev 5.

### 3. Service boundaries
Each service owns business logic and DB. Cross-service communication only via REST/Kafka/WebSocket. No DB sharing.

### 4. State machines
Booking and payment saga state machines in BOOKING_PAYMENT_SAGA.md. Seat reservation states in Module 04 doc.

## Route Nova – Service Dependency Matrix

Legend: S = synchronous REST, A = async Kafka, W = WebSocket, - = none.

| Service | User | Search | Operator | Seat | Booking | Payment | Tracking | Notification |
|---|---|---|---|---|---|---|---|---|
| User | - | - | - | - | - | - | - | - |
| Search | S (auth) | - | A (consume) | - | - | - | - | - |
| Operator | S (auth) | A (publish) | - | - | - | - | - | A (publish) |
| Seat | S (auth) | - | S (trip info) | - | S (confirm) | - | - | A (publish) |
| Booking | S (auth) | - | S (trip info) | S (reserve/confirm) | - | S/A (payment) | - | A (publish) |
| Payment | S (auth) | - | - | - | A (consume/publish) | - | - | A (publish) |
| Tracking | S (auth) | - | S (route) | - | - | - | - | A (publish) |
| Notification | S (auth) | - | - | - | A (consume) | A (consume) | A (consume) | - |

### Notes
- Seat Service calls Operator Service synchronously for trip existence and fare. Cached where possible.
- Booking Service calls Seat and Operator synchronously.
- Payment Service integrates with Booking via Kafka events, not sync, for saga.
- No circular synchronous dependencies. Operator->Search is async only.

## Route Nova – Service Contract Matrix

### 1. REST contracts
All REST under /api/v1. See `docs/03-api-contracts.md`.

### 2. Kafka contracts
All events in `docs/04-event-contracts.md` (Event Catalog).

### 3. WebSocket contracts
See `docs/04-event-contracts.md` (WebSocket Contracts).

### 4. Ownership of contracts
- Dev 1: auth/gateway contracts.
- Dev 2: operator/search contracts.
- Dev 3: seat/analytics contracts.
- Dev 3: seat reservation contracts.
- Dev 4: booking/payment integration contracts.
- Dev 5: tracking/notification/AI contracts.

### 5. Change process
Any shared contract change requires documentation update and review. See DEVELOPER_COLLABORATION_GUIDELINES.md.

## Route Nova – Communication Architecture

### 1. Synchronous (REST)
Used for immediate request-response: auth, search, booking creation, payment order, seat lock, trip queries.

### 2. Asynchronous (Kafka)
Used for events: booking created, payment succeeded/failed, seat confirmed/released, trip published/updated, notification triggers, analytics ingestion.

### 3. Real-time (WebSocket)
Used for seat availability updates, live bus tracking, notification push to connected clients.

### 4. Patterns
- Transactional outbox for critical event publishing.
- Idempotent consumers.
- Retry with backoff and DLQ.
- Saga for booking/payment.

### 5. Gateway
Spring Cloud Gateway handles routing, auth, rate limiting, CORS. Internal services not exposed directly.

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
