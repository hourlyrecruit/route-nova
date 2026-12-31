# Developer 1 - AI Context Package

Modules: User Service, API Gateway, auth infrastructure.
Database: user_db.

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

- [Coding Agent Prompt – Developer 1 (Identity, Security, Gateway)](#coding-agent-prompt--developer-1-identity-security-gateway)
- [Module 01 – User Service (Dev 1)](#module-01--user-service-dev-1)
- [API Gateway (Dev 1)](#api-gateway-dev-1)
- [Route Nova – Database Ownership](#route-nova--database-ownership)
- [Route Nova – API Standards](#route-nova--api-standards)
- [Route Nova – Error Handling](#route-nova--error-handling)
- [Route Nova – Event Catalog](#route-nova--event-catalog)
- [Route Nova – Event Payloads](#route-nova--event-payloads)
- [Route Nova – Security Architecture](#route-nova--security-architecture)
- [Route Nova – Architecture Decision Records](#route-nova--architecture-decision-records)
- [Route Nova – Open Decision Register](#route-nova--open-decision-register)

## Coding Agent Prompt – Developer 1 (Identity, Security, Gateway)

You are implementing Dev 1 scope for Route Nova.

### Read first
- `docs/00-project-overview.md`
- `docs/01-architecture.md` (System Architecture, Security Architecture, Communication Architecture)
- `docs/02-database.md` (Database Architecture, Database Ownership)
- `docs/03-api-contracts.md` (API Standards, Error Handling, OpenAPI Strategy)
- `docs/04-event-contracts.md` (Kafka Architecture)
- Your module sections in this file

### Assigned modules
- Module 01 User Service
- API Gateway
- Auth infrastructure

### Database ownership
user_db only.

### Boundaries
- Implement user-service and api-gateway modules.
- Do not implement other services.
- Do not change shared contracts without review.

### Stack
Java 25, Spring Boot 3.x, Maven, Spring Security, JWT (RSA), OAuth2, JPA, Flyway, Redis (rate limit), Kafka (outbox), PostgreSQL.

### Implementation sequence
1. Monorepo skeleton + common module (DTOs, exceptions, security).
2. user-service DB migrations.
3. Entities, repos.
4. Auth services (register, OTP, login, refresh, OAuth, reset).
5. JWT issuer + JWKS.
6. Controllers.
7. api-gateway routing + filters.
8. Tests.
9. Docker compose entries.

### Security requirements
RSA keys from env, bcrypt, OTP hash, refresh rotation, RBAC, rate limiting.

### Testing
JUnit 5, Mockito, Testcontainers, Postman collection.

### Completion criteria
Auth flows work end-to-end; gateway routes; JWKS available; tests pass.

## Module 01 – User Service (Dev 1)

### 1. Overview
Owns identity, authentication, authorization, profiles, tokens.

### 2. Business objectives
Secure registration/login for all four roles. JWT/OAuth/OTP. RBAC.

### 3. Scope
Registration, OTP, login/logout, password reset, Google OAuth, JWT access/refresh, RBAC, profiles, JWKS, account status.

### 4. Out of scope
Business data of other services.

### 5. Roles & permissions
- SUPER_ADMIN: full platform control.
- ADMIN: manage users, operators, payments, complaints, reports.
- OPERATOR_ADMIN: manage own company buses, routes, trips, staff.
- BUS_STAFF: validate tickets and update boarding for assigned trips.
- PASSENGER: search, book, pay, cancel, track, rate.

RBAC enforced at gateway and service level. Resource-level checks required.

### 6. Functional requirements
See FUNCTIONAL_REQUIREMENTS.md FR-01-*.

### 7. Business rules
- Email and mobile unique.
- OTP expires in 5 min (proposed).
- Refresh token rotation on each refresh; old token revoked.
- Account statuses: PENDING, ACTIVE, SUSPENDED, DELETED.

### 8. Workflows
#### Registration
1. POST /auth/register with name,email,mobile,password,role.
2. Send OTP to mobile.
3. POST /auth/verify-otp.
4. Account ACTIVE.

#### Login
1. POST /auth/login.
2. Validate credentials.
3. Issue access + refresh tokens.

#### Google OAuth
1. Frontend gets Google id_token.
2. POST /auth/oauth/google.
3. Verify with Google, create/link user, issue tokens.

#### Password reset
1. POST /auth/forgot-password (email/mobile).
2. Send reset token.
3. POST /auth/reset-password.

### 9. Database design (user_db)

#### users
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

#### otp_verifications
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) |
| otp_hash | VARCHAR(255) not null |
| purpose | VARCHAR(30) not null |
| expires_at | TIMESTAMPTZ not null |
| consumed_at | TIMESTAMPTZ null |
| created_at | TIMESTAMPTZ not null default now() |

#### refresh_tokens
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

#### passenger_profiles
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| full_name | VARCHAR(200) |
| gender | VARCHAR(10) |
| date_of_birth | DATE |
| saved_passengers | JSONB |
| created_at, updated_at |

#### operator_accounts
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

#### staff_accounts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| operator_public_id | UUID not null |
| assigned_bus_public_id | UUID null |
| status | VARCHAR(20) not null |

#### jwks_keys
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| key_id | VARCHAR(100) unique not null |
| public_key_pem | TEXT not null |
| algorithm | VARCHAR(20) not null default RS256 |
| active | BOOLEAN not null default true |
| created_at | TIMESTAMPTZ not null default now() |

Private key stored in secret manager / env, not in DB.

### 10. REST APIs

#### Auth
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

#### Users
- GET /api/v1/users/me
- PATCH /api/v1/users/me
- GET /api/v1/users/{id} (admin)
- PATCH /api/v1/users/{id}/status (admin)

#### JWKS
- GET /api/v1/.well-known/jwks.json (public)

### 11. Validation
- Email valid format. Mobile 10 digits. Password min 8 with complexity. Role allowed.

### 12. Error codes
AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_EXPIRED, AUTH_FORBIDDEN, VALIDATION_ERROR, DUPLICATE_RESOURCE, RESOURCE_NOT_FOUND.

### 13. Kafka
Produces: UserRegistered, UserVerified, UserSuspended. Consumes none.

### 14. Cross-service deps
None outbound. Others depend on JWKS.

### 15. Security
RSA keys, bcrypt, OTP hash, refresh rotation, RBAC, rate limit auth endpoints. Service-to-service uses client credentials or short-lived service JWT.

### 16. Transactions
- Registration: user + otp in one transaction.
- Refresh: revoke old + issue new in one transaction.

### 17. Idempotency
- Register idempotent by email/mobile? Return existing if pending.

### 18. Failure handling
- Google OAuth failure -> 401.
- Expired OTP -> 422 OTP_EXPIRED.

### 19. Tests
- Unit: password hashing, token generation.
- Integration: register/login flow with Testcontainers.
- Security: invalid token, expired token, role access.

### 20. Acceptance criteria
- User can register, verify OTP, login, get JWT.
- Refresh rotation works.
- JWKS serves public key.

### 21. Dev sequence
1. DB migrations.
2. Entities/repos.
3. Auth services.
4. JWT/JWKS.
5. Controllers.
6. Tests.

### 22. Coding-agent instructions
Read common docs + this module. Implement only user-service and gateway auth. Do not touch other services. Follow API standards and error format.

## API Gateway (Dev 1)

### Responsibilities
- Routing to services.
- JWT validation via JWKS.
- Rate limiting.
- CORS.
- Request logging with correlation ID.
- WebSocket proxy.

### Routes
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

### Filters
Implemented:
- Correlation ID filter (`CorrelationIdFilter`, global, highest precedence): read `X-Correlation-Id` from the request; if missing or blank, generate a UUID. Send the value to the downstream service and add it to the response.
- Default route filter: add request header `X-Gateway: route-nova`.

Planned from the design docs, not yet in the gateway code:
- Auth filter: validate JWT, extract claims, add `X-User-Id` and `X-User-Role` headers for downstream services.
- Rate limit filter: Redis token bucket per IP and per user. Return 429 RATE_LIMITED with Retry-After.

### Security
Implemented in `GatewaySecurityConfig`:
- JWT resource server. JWKS URI from `USER_SERVICE_JWKS_URI`. Default: `http://user-service:8081/api/v1/.well-known/jwks.json`.
- Public paths: `/api/v1/auth/**`, `/api/v1/.well-known/**`, `/actuator/health`, `/actuator/info`, `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**`.
- All other paths need a valid JWT.
- CSRF is disabled.

### Implementation
Spring Cloud Gateway. Reactive. YAML route config with env var host and port values. CORS origins come from `CORS_ALLOWED_ORIGINS` (default `http://localhost:3000`). Each service must still check its own authorization rules.

### Tests
- Route resolution tests.
- Auth filter tests.
- Rate limit tests.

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
