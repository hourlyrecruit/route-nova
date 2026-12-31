# Developer 2 - AI Context Package

Modules: Search Service, Operator Service.
Database: search_db, operator_db.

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

- [Coding Agent Prompt – Developer 2 (Operator, Search)](#coding-agent-prompt--developer-2-operator-search)
- [Module 02 – Search Service (Dev 2)](#module-02--search-service-dev-2)
- [Module 03 – Operator Service (Dev 2)](#module-03--operator-service-dev-2)
- [Route Nova – Database Ownership](#route-nova--database-ownership)
- [Route Nova – API Standards](#route-nova--api-standards)
- [Route Nova – Error Handling](#route-nova--error-handling)
- [Route Nova – Event Catalog](#route-nova--event-catalog)
- [Route Nova – Event Payloads](#route-nova--event-payloads)
- [Route Nova – Security Architecture](#route-nova--security-architecture)
- [Route Nova – Architecture Decision Records](#route-nova--architecture-decision-records)
- [Route Nova – Open Decision Register](#route-nova--open-decision-register)

## Coding Agent Prompt – Developer 2 (Operator, Search)

Read common docs first. Then the module sections below.

Assigned: Module 02 Search, Module 03 Operator.

Database ownership: search_db, operator_db.

Boundaries: implement search-service, operator-service. Do not implement others.

Implementation sequence:
1. operator-service migrations + entities.
2. Operator CRUD + approval.
3. Event publishing via outbox.
4. search-service migrations + projections.
5. Kafka consumers for projections.
6. Search APIs.
7. Tests + Docker.

Security: JWT via gateway headers, RBAC operator/admin.

Completion: operator can manage buses/routes/trips; search works; analytics endpoints return data.

## Module 02 – Search Service (Dev 2)

### 1. Overview
Read-optimized search over buses/trips. Consumes Operator events to maintain projections. Does not own authoritative bus/route data.

### 2. Business objectives
Fast source/destination/date search with filters, fare comparison, popular routes, search history.

### 3. Scope
Search APIs, filters, projections, search history, popular routes. Out of scope: authoritative bus/route management.

### 4. Functional requirements
FR-02-*.

### 5. Business rules
- Only APPROVED trips appear in search.
- Search results sorted by departure time default.
- Projections eventually consistent (seconds).

### 6. Workflows
#### Search
1. GET /search?source&destination&date&filters.
2. Query trip_projections with filters.
3. Return paginated results with fare and seat count from projection. Live availability is fetched from Seat Service on the trip detail page.

### 7. Database design (search_db)

#### route_projections
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| route_public_id | UUID unique not null |
| operator_public_id | UUID not null |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| distance_km | NUMERIC(10,2) |
| duration_min | INT |
| active | BOOLEAN not null default true |
| updated_at | TIMESTAMPTZ not null default now() |

#### trip_projections
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID unique not null |
| bus_public_id | UUID not null |
| route_public_id | UUID not null |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| travel_date | DATE not null |
| departure_time | TIMESTAMPTZ not null |
| arrival_time | TIMESTAMPTZ not null |
| bus_type | VARCHAR(30) |
| ac | BOOLEAN |
| sleeper | BOOLEAN |
| total_seats | INT not null |
| available_seats | INT not null |
| base_fare | NUMERIC(12,2) not null |
| facilities | JSONB |
| status | VARCHAR(20) not null |
| updated_at | TIMESTAMPTZ not null default now() |

Indexes: (source,destination,travel_date), (source,destination), status, travel_date.

#### search_history
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_public_id | UUID null |
| source | VARCHAR(100) |
| destination | VARCHAR(100) |
| travel_date | DATE |
| created_at | TIMESTAMPTZ not null default now() |

#### popular_routes
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| search_count | BIGINT not null default 0 |
| booking_count | BIGINT not null default 0 |
| updated_at | TIMESTAMPTZ not null default now() |
Unique (source,destination).

### 8. REST APIs
- GET /api/v1/search/trips
  Query: source, destination, travelDate, returnDate?, ac?, sleeper?, minPrice?, maxPrice?, departureFrom?, departureTo?, page, size, sort.
  Response: paginated trip projections.
- GET /api/v1/search/trips/{tripId}
- GET /api/v1/search/popular-routes
- GET /api/v1/search/history (auth)
- DELETE /api/v1/search/history/{id}

### 9. Kafka
Consumes: BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.
Producer: none (maybe SearchPerformed analytics).

### 10. Event handling
- Idempotent by eventId.
- Upsert projections.
- TripCancelled -> mark status CANCELLED, remove from default search.
- Duplicate/out-of-order: use occurredAt/updatedAt to ignore older.

### 11. Projection rebuild
- Admin endpoint to rebuild from Operator (via replay events or bulk fetch). Operator Service provides bulk export API for rebuild.

### 12. Cross-service deps
- Operator Service (bulk export for rebuild, trip info).
- Seat Service (live availability on detail page).

### 13. Tests
- Consumer tests with Kafka testcontainers.
- Search query tests.
- Idempotency/out-of-order tests.

### 14. Acceptance criteria
- Search returns approved trips with filters.
- Projections updated within seconds of Operator event.

### 15. Coding-agent instructions
Implement search-service only. Consume events. Do not write authoritative bus data.

## Module 03 – Operator Service (Dev 2)

### 1. Overview
Owns authoritative buses, routes, stops, trips, fares, schedules, approvals.

### 2. Business objectives
Operator registration/verification, bus & trip management, admin approval before searchable.

### 3. Scope
Operator, bus, route, trip, fare, boarding/dropping points, approval, dashboard APIs. Out of scope: search projections (Search Service).

### 4. Functional requirements
FR-03-*.

### 5. Business rules
- Operator must be APPROVED before creating trips.
- Bus must be APPROVED before trips.
- Trip must be APPROVED before appearing in search.
- Physical seats copied to trip_seats when trip published (Seat Service creates inventory via event or sync).

### 6. Database design (operator_db)

#### operators
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| user_public_id | UUID not null |
| company_name | VARCHAR(200) not null |
| gst_number | VARCHAR(50) |
| verification_status | VARCHAR(20) not null default PENDING |
| approved_by | UUID null |
| approved_at | TIMESTAMPTZ null |
| created_at, updated_at |

#### buses
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| operator_id | BIGINT FK operators(id) |
| registration_number | VARCHAR(50) not null |
| bus_name | VARCHAR(100) |
| bus_type | VARCHAR(30) not null |
| total_seats | INT not null |
| ac | BOOLEAN not null |
| sleeper | BOOLEAN not null |
| status | VARCHAR(20) not null default PENDING_APPROVAL |
| created_at, updated_at |

#### bus_images
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| image_url | VARCHAR(500) not null |
| sort_order | INT not null default 0 |

#### bus_facilities
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| facility | VARCHAR(50) not null |
Unique (bus_id, facility).

#### physical_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| seat_number | VARCHAR(10) not null |
| row_no | INT not null |
| col_no | INT not null |
| deck | VARCHAR(10) not null default LOWER |
| seat_type | VARCHAR(20) not null |
| ladies_only | BOOLEAN not null default false |
| price_multiplier | NUMERIC(5,2) not null default 1.00 |
Unique (bus_id, seat_number).

#### routes
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| operator_id | BIGINT FK operators(id) |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| distance_km | NUMERIC(10,2) |
| duration_min | INT |
| status | VARCHAR(20) not null default DRAFT |
| created_at, updated_at |

#### route_stops
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| route_id | BIGINT FK routes(id) |
| stop_name | VARCHAR(100) not null |
| stop_order | INT not null |
| arrival_offset_min | INT |
| departure_offset_min | INT |
| point_type | VARCHAR(10) not null default BOTH |
Unique (route_id, stop_order).

#### boarding/dropping points
Stored as route_stops with point_type (BOARDING, DROPPING, BOTH). No separate tables.

#### trips
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| bus_id | BIGINT FK buses(id) |
| route_id | BIGINT FK routes(id) |
| operator_id | BIGINT FK operators(id) |
| travel_date | DATE not null |
| departure_time | TIMESTAMPTZ not null |
| arrival_time | TIMESTAMPTZ not null |
| base_fare | NUMERIC(12,2) not null |
| status | VARCHAR(20) not null default DRAFT |
| created_at, updated_at |

#### fares (trip-level overrides)
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_id | BIGINT FK trips(id) |
| seat_type | VARCHAR(20) not null |
| fare | NUMERIC(12,2) not null |
Unique (trip_id, seat_type).

### 7. REST APIs
Operators:
- POST /api/v1/operators/register
- GET /api/v1/operators/me
- POST /api/v1/operators/buses
- GET /api/v1/operators/buses
- POST /api/v1/operators/buses/{id}/images
- POST /api/v1/operators/routes
- GET /api/v1/operators/routes
- POST /api/v1/operators/routes/{id}/stops
- POST /api/v1/operators/trips
- GET /api/v1/operators/trips
- PATCH /api/v1/operators/trips/{id}
- GET /api/v1/operators/dashboard

Admin:
- PATCH /api/v1/admin/operators/{id}/approve
- PATCH /api/v1/admin/buses/{id}/approve
- PATCH /api/v1/admin/trips/{id}/approve
- GET /api/v1/admin/operators

Public:
- GET /api/v1/buses/{id}
- GET /api/v1/routes/{id}
- GET /api/v1/trips/{id}

Search rebuild support:
- GET /api/v1/operators/export/trips?updatedAfter= (for Search Service projection rebuild)

### 8. Kafka
Produces: OperatorRegistered, OperatorApproved, BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.
Consumes none.

### 9. Cross-service deps
- User Service (auth).
- Seat Service: when trip published, Seat Service fetches bus physical seats via GET /api/v1/trips/{id}/seats (or the TripPublished event payload) and creates trip_seats. Event triggers the fetch.

### 10. Tests
- CRUD tests.
- Approval workflow tests.
- Event publishing tests.

### 11. Acceptance criteria
- Operator can create bus/route/trip; admin approves; trip appears in search via event.

### 12. Coding-agent instructions
Implement operator-service. Publish events via outbox. Do not create search projections.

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
