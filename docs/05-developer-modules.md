# 05 - Developer Modules

## Contents

- [Developer 1 - User Service, API Gateway](#developer-1---user-service-api-gateway)
  - [Module 01 – User Service (Dev 1)](#module-01--user-service-dev-1)
  - [API Gateway (Dev 1)](#api-gateway-dev-1)
  - [Developer 1 - Coding Agent Prompt](#developer-1---coding-agent-prompt)
- [Developer 2 - Search Service, Operator Service](#developer-2---search-service-operator-service)
  - [Module 02 – Search Service (Dev 2)](#module-02--search-service-dev-2)
  - [Module 03 – Operator Service (Dev 2)](#module-03--operator-service-dev-2)
  - [Developer 2 - Coding Agent Prompt](#developer-2---coding-agent-prompt)
- [Developer 3 - Seat Service, Admin Analytics](#developer-3---seat-service-admin-analytics)
  - [Module 04 – Seat Service (Dev 3)](#module-04--seat-service-dev-3)
  - [Module 09 – Admin Analytics (Dev 3)](#module-09--admin-analytics-dev-3)
  - [Developer 3 - Coding Agent Prompt](#developer-3---coding-agent-prompt)
- [Developer 4 - Booking Service, Payment Service](#developer-4---booking-service-payment-service)
  - [Module 05 – Booking Service (Dev 4)](#module-05--booking-service-dev-4)
  - [Module 06 – Payment Service (Dev 4)](#module-06--payment-service-dev-4)
  - [Developer 4 - Coding Agent Prompt](#developer-4---coding-agent-prompt)
- [Developer 5 - Tracking Service, Notification Service, AI Recommendations](#developer-5---tracking-service-notification-service-ai-recommendations)
  - [Module 07 – Tracking Service (Dev 5)](#module-07--tracking-service-dev-5)
  - [Module 08 – Notification Service (Dev 5)](#module-08--notification-service-dev-5)
  - [Module 10 – AI Recommendations (Dev 5)](#module-10--ai-recommendations-dev-5)
  - [Developer 5 - Coding Agent Prompt](#developer-5---coding-agent-prompt)

## Developer 1 - User Service, API Gateway

### Module 01 – User Service (Dev 1)

#### 1. Overview
Owns identity, authentication, authorization, profiles, tokens.

#### 2. Business objectives
Secure registration/login for all four roles. JWT/OAuth/OTP. RBAC.

#### 3. Scope
Registration, OTP, login/logout, password reset, Google OAuth, JWT access/refresh, RBAC, profiles, JWKS, account status.

#### 4. Out of scope
Business data of other services.

#### 5. Roles & permissions
- SUPER_ADMIN: full platform control.
- ADMIN: manage users, operators, payments, complaints, reports.
- OPERATOR_ADMIN: manage own company buses, routes, trips, staff.
- BUS_STAFF: validate tickets and update boarding for assigned trips.
- PASSENGER: search, book, pay, cancel, track, rate.

RBAC enforced at gateway and service level. Resource-level checks required.

#### 6. Functional requirements
See FUNCTIONAL_REQUIREMENTS.md FR-01-*.

#### 7. Business rules
- Email and mobile unique.
- OTP expires in 5 min (proposed).
- Refresh token rotation on each refresh; old token revoked.
- Account statuses: PENDING, ACTIVE, SUSPENDED, DELETED.

#### 8. Workflows
##### Registration
1. POST /auth/register with name,email,mobile,password,role.
2. Send OTP to mobile.
3. POST /auth/verify-otp.
4. Account ACTIVE.

##### Login
1. POST /auth/login.
2. Validate credentials.
3. Issue access + refresh tokens.

##### Google OAuth
1. Frontend gets Google id_token.
2. POST /auth/oauth/google.
3. Verify with Google, create/link user, issue tokens.

##### Password reset
1. POST /auth/forgot-password (email/mobile).
2. Send reset token.
3. POST /auth/reset-password.

#### 9. Database design (user_db)

##### users
| Column | Type | PK | FK | Null | Default | Unique | Check | Desc |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | PK |  | no | identity |  |  | internal |
| public_id | UUID |  |  | no | gen_random_uuid() | yes |  | external |
| email | VARCHAR(255) |  |  | no |  | yes |  | login |
| mobile | VARCHAR(20) |  |  | yes |  | yes |  | OTP target |
| password_hash | VARCHAR(255) |  |  | yes |  |  |  | bcrypt |
| role | VARCHAR(20) |  |  | no |  |  | IN (...) | role |
| status | VARCHAR(20) |  |  | no | PENDING |  |  | status |
| google_subject | VARCHAR(255) |  |  | yes |  | yes |  | oauth |
| created_at | TIMESTAMPTZ |  |  | no | now() |  |  | audit |
| updated_at | TIMESTAMPTZ |  |  | no | now() |  |  | audit |
| deleted_at | TIMESTAMPTZ |  |  | yes |  |  |  | soft delete |

Indexes: email, mobile, status, role.

##### otp_verifications
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) |
| otp_hash | VARCHAR(255) not null |
| purpose | VARCHAR(30) not null |
| expires_at | TIMESTAMPTZ not null |
| consumed_at | TIMESTAMPTZ null |
| created_at | TIMESTAMPTZ not null default now() |

##### refresh_tokens
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) |
| token_hash | VARCHAR(255) unique not null |
| family_id | UUID not null |
| expires_at | TIMESTAMPTZ not null |
| revoked_at | TIMESTAMPTZ null |
| replaced_by | BIGINT null FK refresh_tokens(id) |
| created_at | TIMESTAMPTZ not null default now() |

##### passenger_profiles
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| full_name | VARCHAR(200) |
| gender | VARCHAR(10) |
| date_of_birth | DATE |
| saved_passengers | JSONB |
| created_at, updated_at |

##### operator_accounts
Role-specific profile table for operator users.
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| company_name | VARCHAR(200) not null |
| gst_number | VARCHAR(50) |
| verification_status | VARCHAR(20) not null default PENDING |
| approved_by | BIGINT null |
| approved_at | TIMESTAMPTZ null |

##### staff_accounts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| operator_public_id | UUID not null |
| assigned_bus_public_id | UUID null |
| status | VARCHAR(20) not null |

##### jwks_keys
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| key_id | VARCHAR(100) unique not null |
| public_key_pem | TEXT not null |
| algorithm | VARCHAR(20) not null default RS256 |
| active | BOOLEAN not null default true |
| created_at | TIMESTAMPTZ not null default now() |

Private key stored in secret manager / env, not in DB.

#### 10. REST APIs

##### Auth
- POST /api/v1/auth/register
  Request: { "name": "str", "email": "str", "mobile": "str", "password": "str", "role": "PASSENGER|OPERATOR" }
  Response 201: { "userId": "uuid", "status": "PENDING" }
- POST /api/v1/auth/verify-otp
  Request: { "userId": "uuid", "otp": "str", "purpose": "REGISTRATION" }
  Response 200: { "accessToken": "str", "refreshToken": "str" }
- POST /api/v1/auth/login
  Request: { "emailOrMobile": "str", "password": "str" }
  Response 200: { "accessToken": "str", "refreshToken": "str", "user": { "id","role","name" } }
- POST /api/v1/auth/refresh
  Request: { "refreshToken": "str" }
  Response 200: { "accessToken": "str", "refreshToken": "str" }
- POST /api/v1/auth/logout
  Request: { "refreshToken": "str" }
  Response 204
- POST /api/v1/auth/forgot-password
  Request: { "emailOrMobile": "str" }
  Response 202
- POST /api/v1/auth/reset-password
  Request: { "token": "str", "newPassword": "str" }
  Response 204
- POST /api/v1/auth/oauth/google
  Request: { "idToken": "str" }
  Response 200: tokens + user

##### Users
- GET /api/v1/users/me
- PATCH /api/v1/users/me
- GET /api/v1/users/{id} (admin)
- PATCH /api/v1/users/{id}/status (admin)

##### JWKS
- GET /api/v1/.well-known/jwks.json (public)

#### 11. Validation
- Email valid format. Mobile 10 digits. Password min 8 with complexity. Role allowed.

#### 12. Error codes
AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_EXPIRED, AUTH_FORBIDDEN, VALIDATION_ERROR, DUPLICATE_RESOURCE, RESOURCE_NOT_FOUND.

#### 13. Kafka
Produces: UserRegistered, UserVerified, UserSuspended. Consumes none.

#### 14. Cross-service deps
None outbound. Others depend on JWKS.

#### 15. Security
RSA keys, bcrypt, OTP hash, refresh rotation, RBAC, rate limit auth endpoints. Service-to-service uses client credentials or short-lived service JWT.

#### 16. Transactions
- Registration: user + otp in one transaction.
- Refresh: revoke old + issue new in one transaction.

#### 17. Idempotency
- Register idempotent by email/mobile? Return existing if pending.

#### 18. Failure handling
- Google OAuth failure -> 401.
- Expired OTP -> 422 OTP_EXPIRED.

#### 19. Tests
- Unit: password hashing, token generation.
- Integration: register/login flow with Testcontainers.
- Security: invalid token, expired token, role access.

#### 20. Acceptance criteria
- User can register, verify OTP, login, get JWT.
- Refresh rotation works.
- JWKS serves public key.

#### 21. Dev sequence
1. DB migrations.
2. Entities/repos.
3. Auth services.
4. JWT/JWKS.
5. Controllers.
6. Tests.

#### 22. Coding-agent instructions
Read common docs + this module. Implement only user-service and gateway auth. Do not touch other services. Follow API standards and error format.

### API Gateway (Dev 1)

#### Responsibilities
- Routing to services.
- JWT validation via JWKS.
- Rate limiting.
- CORS.
- Request logging with correlation ID.
- WebSocket proxy.

#### Routes
Current routes in `services/api-gateway/src/main/resources/application.yml`:

| Route id | Path predicate | Target service (default port) |
|---|---|---|
| user-service-auth | /api/v1/auth/**, /api/v1/.well-known/** | user-service (8081) |
| user-service-users | /api/v1/users/** | user-service (8081) |
| search-service | /api/v1/search/** | search-service (8082) |
| operator-service | /api/v1/operators/**, /api/v1/buses/**, /api/v1/routes/**, /api/v1/trips/** | operator-service (8083) |
| seat-service | /api/v1/seats/** | seat-service (8084) |
| booking-service | /api/v1/bookings/**, /api/v1/staff/** | booking-service (8085) |
| payment-service | /api/v1/payments/**, /api/v1/coupons/** | payment-service (8086) |
| tracking-service | /api/v1/tracking/**, /api/v1/recommendations/** | tracking-service (8087) |
| notification-service | /api/v1/notifications/** | notification-service (8088) |
| admin-analytics | /api/v1/admin/analytics/** | analytics-module (8090) |
| ws-seats | /ws/seats/** | seat-service (8084) |
| ws-tracking | /ws/tracking/** | tracking-service (8087) |
| ws-notifications | /ws/notifications/** | notification-service (8088) |

- Target host and port come from env vars, for example `USER_SERVICE_HOST` and `USER_SERVICE_PORT`. Defaults are the Docker service names and the ports above.
- The contract route table in `docs/03-api-contracts.md` lists `/api/v1/admin/**` and `/api/v1/staff/**` (booking/operator). The current YAML routes only `/api/v1/admin/analytics/**` to analytics-module and `/api/v1/staff/**` to booking-service. Add new routes only after contract review.
- Gateway port: 8080. Actuator endpoints exposed: health, info, metrics, prometheus.

#### Filters
Implemented:
- Correlation ID filter (`CorrelationIdFilter`, global, highest precedence): read `X-Correlation-Id` from the request; if missing or blank, generate a UUID. Send the value to the downstream service and add it to the response.
- Default route filter: add request header `X-Gateway: route-nova`.

Planned from the design docs, not yet in the gateway code:
- Auth filter: validate JWT, extract claims, add `X-User-Id` and `X-User-Role` headers for downstream services.
- Rate limit filter: Redis token bucket per IP and per user. Return 429 RATE_LIMITED with Retry-After.

#### Security
Implemented in `GatewaySecurityConfig`:
- JWT resource server. JWKS URI from `USER_SERVICE_JWKS_URI`. Default: `http://user-service:8081/api/v1/.well-known/jwks.json`.
- Public paths: `/api/v1/auth/**`, `/api/v1/.well-known/**`, `/actuator/health`, `/actuator/info`, `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**`.
- All other paths need a valid JWT.
- CSRF is disabled.

#### Implementation
Spring Cloud Gateway. Reactive. YAML route config with env var host and port values. CORS origins come from `CORS_ALLOWED_ORIGINS` (default `http://localhost:3000`). Each service must still check its own authorization rules.

#### Tests
- Route resolution tests.
- Auth filter tests.
- Rate limit tests.

### Developer 1 - Coding Agent Prompt

You are implementing Dev 1 scope for Route Nova.

#### Read first
- `docs/00-project-overview.md`
- `docs/01-architecture.md` (System Architecture, Security Architecture, Communication Architecture)
- `docs/02-database.md` (Database Architecture, Database Ownership)
- `docs/03-api-contracts.md` (API Standards, Error Handling, OpenAPI Strategy)
- `docs/04-event-contracts.md` (Kafka Architecture)
- Developer 1 sections of this file

#### Assigned modules
- Module 01 User Service
- API Gateway
- Auth infrastructure

#### Database ownership
user_db only.

#### Boundaries
- Implement user-service and api-gateway modules.
- Do not implement other services.
- Do not change shared contracts without review.

#### Stack
Java 25, Spring Boot 3.x, Maven, Spring Security, JWT (RSA), OAuth2, JPA, Flyway, Redis (rate limit), Kafka (outbox), PostgreSQL.

#### Implementation sequence
1. Monorepo skeleton + common module (DTOs, exceptions, security).
2. user-service DB migrations.
3. Entities, repos.
4. Auth services (register, OTP, login, refresh, OAuth, reset).
5. JWT issuer + JWKS.
6. Controllers.
7. api-gateway routing + filters.
8. Tests.
9. Docker compose entries.

#### Security requirements
RSA keys from env, bcrypt, OTP hash, refresh rotation, RBAC, rate limiting.

#### Testing
JUnit 5, Mockito, Testcontainers, Postman collection.

#### Completion criteria
Auth flows work end-to-end; gateway routes; JWKS available; tests pass.

## Developer 2 - Search Service, Operator Service

### Module 02 – Search Service (Dev 2)

#### 1. Overview
Read-optimized search over buses/trips. Consumes Operator events to maintain projections. Does not own authoritative bus/route data.

#### 2. Business objectives
Fast source/destination/date search with filters, fare comparison, popular routes, search history.

#### 3. Scope
Search APIs, filters, projections, search history, popular routes. Out of scope: authoritative bus/route management.

#### 4. Functional requirements
FR-02-*.

#### 5. Business rules
- Only APPROVED trips appear in search.
- Search results sorted by departure time default.
- Projections eventually consistent (seconds).

#### 6. Workflows
##### Search
1. GET /search?source&destination&date&filters.
2. Query trip_projections with filters.
3. Return paginated results with fare and seat count from projection. Live availability is fetched from Seat Service on the trip detail page.

#### 7. Database design (search_db)

##### route_projections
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

##### trip_projections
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

##### search_history
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_public_id | UUID null |
| source | VARCHAR(100) |
| destination | VARCHAR(100) |
| travel_date | DATE |
| created_at | TIMESTAMPTZ not null default now() |

##### popular_routes
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| search_count | BIGINT not null default 0 |
| booking_count | BIGINT not null default 0 |
| updated_at | TIMESTAMPTZ not null default now() |
Unique (source,destination).

#### 8. REST APIs
- GET /api/v1/search/trips
  Query: source, destination, travelDate, returnDate?, ac?, sleeper?, minPrice?, maxPrice?, departureFrom?, departureTo?, page, size, sort.
  Response: paginated trip projections.
- GET /api/v1/search/trips/{tripId}
- GET /api/v1/search/popular-routes
- GET /api/v1/search/history (auth)
- DELETE /api/v1/search/history/{id}

#### 9. Kafka
Consumes: BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.
Producer: none (maybe SearchPerformed analytics).

#### 10. Event handling
- Idempotent by eventId.
- Upsert projections.
- TripCancelled -> mark status CANCELLED, remove from default search.
- Duplicate/out-of-order: use occurredAt/updatedAt to ignore older.

#### 11. Projection rebuild
- Admin endpoint to rebuild from Operator (via replay events or bulk fetch). Operator Service provides bulk export API for rebuild.

#### 12. Cross-service deps
- Operator Service (bulk export for rebuild, trip info).
- Seat Service (live availability on detail page).

#### 13. Tests
- Consumer tests with Kafka testcontainers.
- Search query tests.
- Idempotency/out-of-order tests.

#### 14. Acceptance criteria
- Search returns approved trips with filters.
- Projections updated within seconds of Operator event.

#### 15. Coding-agent instructions
Implement search-service only. Consume events. Do not write authoritative bus data.

### Module 03 – Operator Service (Dev 2)

#### 1. Overview
Owns authoritative buses, routes, stops, trips, fares, schedules, approvals.

#### 2. Business objectives
Operator registration/verification, bus & trip management, admin approval before searchable.

#### 3. Scope
Operator, bus, route, trip, fare, boarding/dropping points, approval, dashboard APIs. Out of scope: search projections (Search Service).

#### 4. Functional requirements
FR-03-*.

#### 5. Business rules
- Operator must be APPROVED before creating trips.
- Bus must be APPROVED before trips.
- Trip must be APPROVED before appearing in search.
- Physical seats copied to trip_seats when trip published (Seat Service creates inventory via event or sync).

#### 6. Database design (operator_db)

##### operators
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

##### buses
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

##### bus_images
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| image_url | VARCHAR(500) not null |
| sort_order | INT not null default 0 |

##### bus_facilities
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| facility | VARCHAR(50) not null |
Unique (bus_id, facility).

##### physical_seats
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

##### routes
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

##### route_stops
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

##### boarding/dropping points
Stored as route_stops with point_type (BOARDING, DROPPING, BOTH). No separate tables.

##### trips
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

##### fares (trip-level overrides)
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_id | BIGINT FK trips(id) |
| seat_type | VARCHAR(20) not null |
| fare | NUMERIC(12,2) not null |
Unique (trip_id, seat_type).

#### 7. REST APIs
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

#### 8. Kafka
Produces: OperatorRegistered, OperatorApproved, BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.
Consumes none.

#### 9. Cross-service deps
- User Service (auth).
- Seat Service: when trip published, Seat Service fetches bus physical seats via GET /api/v1/trips/{id}/seats (or the TripPublished event payload) and creates trip_seats. Event triggers the fetch.

#### 10. Tests
- CRUD tests.
- Approval workflow tests.
- Event publishing tests.

#### 11. Acceptance criteria
- Operator can create bus/route/trip; admin approves; trip appears in search via event.

#### 12. Coding-agent instructions
Implement operator-service. Publish events via outbox. Do not create search projections.

### Developer 2 - Coding Agent Prompt

Read common docs first. Then the Developer 2 sections below.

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

## Developer 3 - Seat Service, Admin Analytics

### Module 04 – Seat Service (Dev 3)

#### 1. Overview
Manages trip-specific seat inventory, locking, availability, confirmation, release, WebSocket updates.

#### 2. Business objectives
Prevent duplicate booking. Temporary reservations with expiry. Real-time seat map.

#### 3. Scope
Dynamic layout, trip seat inventory, availability, Redis locks, expiration, reservation history, confirmation, release, ladies preference, WebSocket.

#### 4. Functional requirements
FR-04-*.

#### 5. Business rules
- Physical bus seats copied to trip_seats when trip published.
- A seat can be AVAILABLE, LOCKED (reserved), BOOKED, BLOCKED.
- Lock duration: 10 min (approved, OD-01).
- Only one active reservation per seat per trip at a time.
- Ladies-only seats can only be booked by female passengers (enforced at booking; Seat Service stores flag).
- Price multiplier applied at booking.

#### 6. Concurrency specification (detailed)

##### Lock key format
`seat:lock:{tripId}:{seatNumber}` e.g. `seat:lock:TRIP-123:A5`.

##### Lock ownership
Value = reservationId (UUID) + userId. Only owner can release/renew.

##### Acquisition (atomic)
Use Redis SET NX PX:
```
SET seat:lock:{tripId}:{seatId} {reservationId}:{userId} NX PX 600000
```
If returns OK, lock acquired. Then DB update within transaction.

##### Multi-seat reservation
- Acquire locks for all seats one by one with rollback on failure.
- Order seat numbers ascending to reduce deadlock.
- If any lock fails, release acquired locks and return SEAT_UNAVAILABLE.
- DB transaction updates all trip_seats to LOCKED with reservationId and expiresAt.

##### Lock expiry
- Redis TTL 10 min. DB reservation expiresAt = now + 10 min.
- Scheduled job every minute expires reservations where expiresAt < now and status RESERVED -> release (set AVAILABLE, publish SeatsReleased).
- If Redis TTL expires first, DB reconciliation job also releases based on expiresAt.

##### Renewal policy
- No renewal. New lock requires re-selection. (Proposed; approval needed.)

##### Release policy
- On payment failure/cancellation/expiry: set trip_seat status AVAILABLE, reservation status RELEASED/EXPIRED, delete Redis key, publish SeatsReleased.
- Idempotent release.

##### Database synchronization
- trip_seats.status and seat_reservations.status kept in sync within transaction.
- Redis is acceleration; DB is source of truth for final state. On Redis loss, DB reconciliation restores.

##### Failure recovery
- Redis unavailable: return 503; no booking. Do not bypass lock.
- DB transaction failure after Redis lock: release Redis lock, return error.
- Duplicate requests: idempotency key; if reservation exists and active, return same.

##### WebSocket publication
- On status change publish to /topic/seats/{tripId}.

#### 7. Database design (seat_db)

##### trip_seats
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

##### seat_reservations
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

##### reservation_history
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| reservation_public_id | UUID not null |
| trip_public_id | UUID not null |
| seat_number | VARCHAR(10) not null |
| action | VARCHAR(20) not null |
| actor_public_id | UUID |
| created_at | TIMESTAMPTZ not null default now() |

##### seat_locks
Not used. Redis is the lock authority; DB keeps reservation state. Audit of lock events goes to reservation_history.

#### 8. REST APIs
- GET /api/v1/seats/trips/{tripId}/layout
  Response: seat map with status.
- POST /api/v1/seats/reserve
  Request: { "tripId": "uuid", "seatNumbers": ["A5"], "idempotencyKey": "str" }
  Response: { "reservationId": "uuid", "expiresAt": "...", "lockedSeats": [...] }
- POST /api/v1/seats/{reservationId}/confirm
  Request: { "bookingId": "uuid" }
- POST /api/v1/seats/{reservationId}/release
- GET /api/v1/seats/reservations/{id}

#### 9. WebSocket
See WEBSOCKET_CONTRACTS. Publish on status change.

#### 10. Kafka
Produces: SeatsLocked, SeatsReleased, SeatsConfirmed, SeatsExpired.
Consumes: TripPublished (Seat Service fetches bus physical seats and creates trip_seats).

#### 11. Cross-service deps
- Operator Service: when a trip is published, Seat Service fetches the bus physical seats via GET /api/v1/trips/{id}/seats (or the TripPublished event payload) and creates trip_seats. Event triggers the fetch.

#### 12. Tests
- Concurrency test: two parallel reserve requests for same seat -> one succeeds.
- Expiry test: reservation expires, seat available.
- Release idempotency.
- Redis failure returns 503.

#### 13. Acceptance criteria
- No duplicate seat booking under concurrent requests.
- Lock expires and frees seat.
- WebSocket updates delivered.

#### 14. Coding-agent instructions
Implement seat-service. Do not implement booking/payment. Follow concurrency spec exactly.

### Module 09 – Admin Analytics (Dev 3)

#### 1. Overview
Backend analytics for admin dashboard. Consumes events from all services. Provides reports.

#### 2. Business objectives
Counts, revenue, occupancy, performance, fraud detection, high-demand routes, schedule recommendations.

#### 3. Scope
Analytics APIs and data aggregation. Implemented as a separate `analytics` module in the monorepo with its own database `analytics_db` (owned by Dev 3). It consumes Kafka events and maintains read/reporting models. It does not access other services' databases.

#### 4. Functional requirements
FR-09-*.

#### 5. Data sources
- Booking events, Payment events, Tracking events, Operator data, User counts.

#### 6. Analytics storage
Tables in analytics_db. No foreign keys to other service databases. UUID columns hold public UUIDs and are plain columns.

##### daily_booking_stats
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

##### operator_performance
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

##### route_demand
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

##### suspicious_booking_patterns
| Column | Type | Null | Default | Desc |
|---|---|---|---|---|
| id | BIGINT PK identity | no | identity | internal |
| user_id | UUID | no |  | user ref |
| pattern | VARCHAR(100) | no |  | pattern code |
| detected_at | TIMESTAMPTZ | no | now() | detection time |

The pattern codes and detection rules are not defined in current docs. Agree them before you build detection.

##### travel_feedback_stats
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

##### Kafka consumers
Consumes the Booking, Payment, Tracking, and Operator event groups from the Event Catalog:
- Booking: BookingCreated, BookingConfirmed, BookingCancelled, BookingExpired.
- Payment: PaymentOrderCreated, PaymentSucceeded, PaymentFailed, RefundInitiated, RefundCompleted, RefundFailed.
- Tracking: TripStarted, TripCompleted, BusLocationUpdated, DelayDetected.
- Operator: OperatorRegistered, OperatorApproved, OperatorRejected, BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.

Consumer rules: idempotent by eventId with an inbox table; topic names `route-nova.<domain>.<event>.v1`; retry 3 times with backoff, then send to DLQ. Consumer group names are not defined in current docs.

#### 7. REST APIs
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

#### 8. Implementation approach
Start with SQL aggregations over replicated projection tables populated by Kafka consumers. Advanced ML later.

#### 9. Tests
- Aggregation tests.
- Event consumer tests.

#### 10. Acceptance criteria
- Dashboard endpoints return correct aggregates from sample data.

#### 11. Coding-agent instructions
Implement analytics within Dev 3 scope. Consume events idempotently.

### Developer 3 - Coding Agent Prompt

Read common docs + the Developer 3 sections below.

Assigned: Module 04 Seat Service, Module 09 Admin Analytics.
Database ownership: seat_db, analytics_db.

Implement trip seat inventory, Redis distributed locks, expiry job, confirmation/release, WebSocket, Kafka.

Follow concurrency spec exactly: lock key format, atomic SET NX PX, multi-seat rollback, expiry, no renewal, DB sync, failure recovery.

Tests: concurrency, expiry, idempotency, Redis failure.

Completion: seat locking works under load; no duplicates.

## Developer 4 - Booking Service, Payment Service

### Module 05 – Booking Service (Dev 4)

**Owner:** Developer 4 (Booking Service). Travel feedback and rating data is owned by Booking Service.

#### 1. Overview
Booking lifecycle, passengers, seats references, ticket generation (QR/PDF/WhatsApp), history, cancellation.

#### 2. Business objectives
Create pending booking after seat reservation; confirm after payment; generate tickets; handle cancellation.

#### 3. Scope
Booking creation, ID generation, passenger info, lifecycle, status, seat refs, boarding/dropping, QR/PDF, history, cancellation, validation support, confirmation. Optional accidental travel insurance. Travel rating and feedback after journey completion.

#### 4. Functional requirements
FR-05-*.

#### 5. Business rules
- Booking created only with valid active seat reservation.
- Status: PENDING_PAYMENT, CONFIRMED, CANCELLED, EXPIRED, FAILED.
- Cancellation may incur charges per operator policy.
- Ticket generated after confirmation.
- Accidental travel insurance is optional and selected during booking. If selected, insurance amount is added to total amount and recorded on the booking. Insurance is advisory; provider integration is a later stage.
- Travel feedback and rating can be submitted only by the passenger who owns a CONFIRMED booking, and only after the trip is completed. One feedback record per booking.

#### 6. Database design (booking_db)

##### bookings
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

##### booking_passengers
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| full_name | VARCHAR(200) not null |
| age | INT not null |
| gender | VARCHAR(10) not null |
| seat_number | VARCHAR(10) not null |
| passenger_type | VARCHAR(20) default ADULT |

##### booking_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| seat_number | VARCHAR(10) not null |
| price | NUMERIC(12,2) not null |

##### travel_feedback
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

##### tickets
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_id | BIGINT FK bookings(id) unique |
| qr_code_data | TEXT not null |
| pdf_url | VARCHAR(500) |
| whatsapp_sent_at | TIMESTAMPTZ null |
| created_at |

##### cancellations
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

#### 7. REST APIs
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

#### 8. Ticket validation API
- Auth: BUS_STAFF with assignment to trip.
- Checks: signature/QR validity, trip assignment, duplicate scan prevention (boarding status).
- Returns error codes: TICKET_INVALID, TICKET_NOT_FOUND, STAFF_NOT_ASSIGNED, ALREADY_BOARDED, TRIP_MISMATCH.

#### 9. QR duplicate scan prevention
- tickets table boarding_status (NOT_BOARDED/BOARDED) + boarded_at + boarded_by_staff_id.
- Update with optimistic lock; second scan returns ALREADY_BOARDED.

#### 10. Kafka
Produces: BookingCreated, BookingConfirmed, BookingCancelled, BookingExpired, TravelFeedbackSubmitted.
Consumes: PaymentSucceeded, PaymentFailed, SeatsConfirmed.

#### 11. Cross-service deps
- Seat Service (reserve/confirm/release).
- Payment Service (via events).
- Operator Service (trip info, fares).
- User Service (auth).
- Notification (events).

#### 12. Tests
- Booking creation with reservation.
- Payment success confirms booking.
- Cancellation flow.
- QR validation + duplicate scan.
- Idempotency.
- Insurance amount included in total.
- Feedback submission and one-per-booking rule.

#### 13. Acceptance criteria
- End-to-end booking after payment.
- Ticket downloadable.
- Staff can validate once; duplicate blocked.

#### 14. Coding-agent instructions
Implement booking-service. Integrate with Seat and Payment via contracts. Do not implement payment gateway.

### Module 06 – Payment Service (Dev 4)

#### 1. Overview
Razorpay integration, payment orders/attempts/transactions, webhook verification, refunds, coupons, discounts.

#### 2. Business objectives
Secure payment, idempotent processing, automated refunds, coupon/discount management.

#### 3. Scope
UPI/cards/netbanking, order creation, attempts, server-side verification, signed webhooks, failure handling, idempotency, refunds, cancellation charges, coupons, discounts, refund history.

#### 4. Functional requirements
FR-06-*.

#### 5. Business rules
- Never confirm booking based on frontend success. Verify via webhook/server.
- Idempotent by idempotency key and gateway payment id.
- Refund amount = paid amount - cancellation charge.

#### 6. Database design (payment_db)

##### payment_orders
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

##### payment_attempts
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

##### payment_transactions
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

##### webhook_events
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| event_id | VARCHAR(100) unique not null |
| event_type | VARCHAR(50) not null |
| payload | JSONB not null |
| processed | BOOLEAN not null default false |
| received_at | TIMESTAMPTZ not null default now() |

##### refunds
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

##### coupons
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

##### coupon_usages
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| coupon_id | BIGINT FK coupons(id) |
| user_public_id | UUID not null |
| booking_public_id | UUID not null |
| used_at | TIMESTAMPTZ not null default now() |

#### 7. REST APIs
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

#### 8. Webhook verification
- Verify X-Razorpay-Signature using HMAC SHA256 with webhook secret.
- Dedup by event id in webhook_events.
- On payment.captured: mark transaction SUCCEEDED, publish PaymentSucceeded.
- On payment.failed: publish PaymentFailed.

#### 9. Kafka
Produces: PaymentOrderCreated, PaymentSucceeded, PaymentFailed, RefundInitiated, RefundCompleted, RefundFailed.
Consumes: BookingCancelled (to trigger refund). BookingCreated is not consumed; booking link comes from the payment order request.

#### 10. Cross-service deps
- Booking Service via events.
- User Service auth.

#### 11. Tests
- Webhook signature verification.
- Duplicate webhook idempotency.
- Refund flow.
- Coupon validation.

#### 12. Acceptance criteria
- Payment success via webhook confirms booking.
- Duplicate webhook ignored.
- Refund processed.

#### 13. Coding-agent instructions
Implement payment-service. Verify payments server-side only.

### Developer 4 - Coding Agent Prompt

Read common docs + the Developer 4 sections below.

Assigned: Module 05 Booking, Module 06 Payment. Databases: booking_db, payment_db.

Implement booking lifecycle, tickets, QR/PDF, cancellation, payment gateway, webhook verification, refunds, coupons, saga.

Follow saga doc. Idempotent payments/webhooks. Server-side verification only.

Tests: booking flow, payment success/failure, duplicate webhook, QR validation, duplicate scan.

Completion: end-to-end booking after payment; ticket download; refund.

## Developer 5 - Tracking Service, Notification Service, AI Recommendations

### Module 07 – Tracking Service (Dev 5)

#### 1. Overview
GPS tracking, trip start/completion, current location, history, route visualisation, ETA, delay detection, WebSocket broadcast.

#### 2. Business objectives
Live bus tracking for passengers; ETA; delay notifications.

#### 3. Scope
Driver GPS updates, trip start/completion, current location, GPS history, route data, ETA, delay detection, live updates.

#### 4. Functional requirements
FR-07-*.

#### 5. Business rules
- Only assigned driver/staff can update GPS for a trip.
- Trip must be started before location broadcast.
- Delay detection: if actual departure > scheduled by 15 min.

#### 6. Database design (tracking_db)

##### trips_tracking
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID unique not null |
| bus_public_id | UUID not null |
| status | VARCHAR(20) not null default SCHEDULED |
| started_at | TIMESTAMPTZ null |
| completed_at | TIMESTAMPTZ null |
| created_at, updated_at |

##### gps_points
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

##### trip_status_events
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID not null |
| event_type | VARCHAR(30) not null |
| payload | JSONB |
| occurred_at | TIMESTAMPTZ not null default now() |

#### 7. REST APIs
- POST /api/v1/tracking/trips/{tripId}/start
- POST /api/v1/tracking/trips/{tripId}/complete
- POST /api/v1/tracking/trips/{tripId}/location
  Request: { "lat": number, "lng": number, "speedKmh": number, "heading": number, "recordedAt": "..." }
- GET /api/v1/tracking/trips/{tripId}/location
- GET /api/v1/tracking/trips/{tripId}/history?from&to
- GET /api/v1/tracking/trips/{tripId}/eta

#### 8. ETA calculation
Simple implementation: remaining distance divided by current average speed. Google Maps Distance Matrix is optional and may be added later. Advanced routing is a later stage.

#### 9. Kafka
Produces: TripStarted, TripCompleted, BusLocationUpdated, DelayDetected.
Consumes: TripPublished (create tracking trip), TripCancelled.

#### 10. WebSocket
Publish location updates to /topic/tracking/{tripId}.

#### 11. Cross-service deps
- Operator Service (route data).
- Notification Service (via events).

#### 12. Tests
- GPS update auth.
- Trip start/completion.
- Delay detection.
- WebSocket broadcast.

#### 13. Acceptance criteria
- Passenger can view live location and ETA.

#### 14. Coding-agent instructions
Implement tracking-service. Secure GPS updates. Broadcast via WebSocket.

### Module 08 – Notification Service (Dev 5)

#### 1. Overview
Multi-channel notifications: booking confirmation, payment success/failure, cancellation, refund, departure reminder, delay, boarding reminder, promotional offers. Channels: email, SMS, FCM, WhatsApp.

#### 2. Business objectives
Reliable, retryable notification delivery with history and status.

#### 3. Scope
Notification triggers, channel integrations, templates, history, delivery status, retry, DLQ.

#### 4. Functional requirements
FR-08-*.

#### 5. Business rules
- Idempotent by eventId/notification key.
- Retry failed deliveries up to 3 times then DLQ.
- User preferences respected (opt-in promotional).

#### 6. Database design (notification_db)

##### notifications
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

##### notification_recipients
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| notification_id | BIGINT FK notifications(id) |
| address | VARCHAR(255) not null |
| channel | VARCHAR(20) not null |

##### delivery_attempts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| notification_id | BIGINT FK notifications(id) |
| channel | VARCHAR(20) not null |
| status | VARCHAR(20) not null |
| provider_message_id | VARCHAR(100) |
| error_message | VARCHAR(500) |
| attempted_at | TIMESTAMPTZ not null default now() |

##### notification_templates
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| code | VARCHAR(50) unique not null |
| channel | VARCHAR(20) not null |
| subject | VARCHAR(200) |
| body | TEXT not null |
| version | INT not null default 1 |

#### 7. REST APIs
- GET /api/v1/notifications (user)
- GET /api/v1/notifications/{id}
- PATCH /api/v1/notifications/{id}/read
- POST /api/v1/admin/notifications/send (promotional)
- GET /api/v1/admin/notifications/templates

#### 8. Kafka consumers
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

##### Cross-service deps
- Booking, Payment, Tracking: events only (table above). No synchronous calls.
- User Service: auth only (JWT validation). No user contact lookup API is defined in current docs.

#### 9. Channel integration
- Email: SMTP/SendGrid.
- SMS: gateway.
- Push: FCM.
- WhatsApp: provider API.

#### 10. Retry
Spring Retry / scheduled job. DLQ for exhausted.

#### 11. Tests
- Consumer idempotency.
- Template rendering.
- Retry/DLQ.

#### 12. Acceptance criteria
- Booking confirmation notification sent via at least one channel.

#### 13. Coding-agent instructions
Implement notification-service. Consume events. Channel adapters pluggable.

### Module 10 – AI Recommendations (Dev 5)

#### 1. Overview
AI-powered travel recommendations: bus recommendations, busy date prediction, alternative departures, demand estimation, unusual booking patterns, fare recommendations, additional service recommendations.

#### 2. Business objectives
Improve passenger experience and operator revenue through data-driven suggestions.

#### 3. Scope
Recommendation APIs, demand analytics, simple models first. Advanced ML later.

#### 4. Functional requirements
FR-10-*.

#### 5. Source data
- Historical bookings, searches, trips, occupancy, fares.
- Collected via Kafka events into analytics tables.

#### 6. Data ownership
Dev 5 owns AI module. AI storage database is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). AI tables live in `ai_db` under the `ai` schema. Do not use `tracking_db` for AI tables. AI consumes Kafka events and analytics data; it does not access other services' databases.

##### Database design (placeholder – not approved)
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

#### 7. Prediction approach
Initial: rule-based and statistical (moving averages, top routes, busy date by historical occupancy). Advanced ML (regression/forecasting) as later stage. No accuracy claims.

#### 8. Fallback behaviour
If insufficient data, return popular routes / no recommendation. Never fail booking flow.

#### 9. Privacy
Aggregate only; no PII in model inputs beyond user preferences (with consent).

#### 10. REST APIs
- GET /api/v1/recommendations/buses?userId&source&destination&date
- GET /api/v1/recommendations/busy-dates?routeId
- GET /api/v1/recommendations/alternative-departures?tripId
- GET /api/v1/admin/recommendations/demand?routeId
- GET /api/v1/admin/recommendations/fare?routeId
- GET /api/v1/admin/recommendations/additional-services

#### 11. Implementation stages
Stage 1: rule-based recommendations from aggregated data.
Stage 2: statistical demand estimation.
Stage 3: ML models (future).

#### 12. Tests
- Recommendation logic unit tests.
- Empty data fallback tests.

#### 13. Acceptance criteria
- Returns recommendations or graceful fallback.

#### 14. Coding-agent instructions
Implement AI module within Dev 5 scope. Start simple. Do not block booking.

### Developer 5 - Coding Agent Prompt

Read common docs + the Developer 5 sections below.

Assigned: Module 07 Tracking, Module 08 Notification, Module 10 AI. Databases: tracking_db, notification_db, ai_db (AI storage approved in ai_db, OD-15).

Implement GPS tracking, WebSocket broadcast, ETA, delay; notification consumers and channel adapters; AI recommendations starting rule-based.

Security: only assigned driver/staff updates GPS.

Completion: live tracking works; notifications sent; recommendations return results or fallback.
