# 03 - API Contracts

## Contents

- [Route Nova – API Standards](#route-nova--api-standards)
- [Route Nova – API Gateway Routes](#route-nova--api-gateway-routes)
- [Route Nova – Error Handling](#route-nova--error-handling)
- [Route Nova – OpenAPI Strategy](#route-nova--openapi-strategy)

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

## Route Nova – API Gateway Routes

Spring Cloud Gateway routes.

| Path prefix | Service | Auth |
|---|---|---|
| /api/v1/auth/** | user-service | public (some) |
| /api/v1/users/** | user-service | JWT |
| /.well-known/jwks.json | user-service | public |
| /api/v1/search/** | search-service | optional JWT |
| /api/v1/operators/** | operator-service | JWT (operator/admin) |
| /api/v1/buses/** | operator-service | mixed |
| /api/v1/routes/** | operator-service | mixed |
| /api/v1/trips/** | operator-service | mixed |
| /api/v1/seats/** | seat-service | JWT |
| /api/v1/bookings/** | booking-service | JWT |
| /api/v1/payments/** | payment-service | JWT (webhook public, signature verified) |
| /api/v1/coupons/** | payment-service | mixed |
| /api/v1/tracking/** | tracking-service | JWT |
| /api/v1/notifications/** | notification-service | JWT |
| /api/v1/recommendations/** | tracking-service (AI module) | mixed |
| /api/v1/admin/** | operator-service / analytics / payment | JWT (admin) |
| /api/v1/staff/** | booking-service / operator-service | JWT (staff) |

WebSocket endpoints: /ws/seats/**, /ws/tracking/**, /ws/notifications/**.

Rate limiting: per user/IP. CORS allow-list configured.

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

## Route Nova – OpenAPI Strategy

- Springdoc OpenAPI 3 per service.
- Swagger UI at /swagger-ui.html (dev only, disabled in prod).
- OpenAPI JSON at /v3/api-docs.
- Gateway aggregates docs (optional springdoc aggregator).
- Contract-first for shared DTOs: define in common module, generate.
- CI validates no breaking changes (optional springdoc diff).

### Documentation requirements
Every endpoint documented with summary, params, request/response schemas, status codes, security.
