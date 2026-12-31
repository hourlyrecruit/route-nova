# 07 - Testing

## Contents

- [Route Nova – Testing Strategy](#route-nova--testing-strategy)
- [Route Nova – Service Test Cases](#route-nova--service-test-cases)
- [Route Nova – Integration Testing](#route-nova--integration-testing)
- [Route Nova – Performance Testing](#route-nova--performance-testing)
- [Route Nova – Security Testing](#route-nova--security-testing)

## Route Nova – Testing Strategy

### Levels
- Unit tests (JUnit 5 + Mockito).
- Repository tests (@DataJpaTest).
- Integration tests (Testcontainers: Postgres, Redis, Kafka).
- API tests (MockMvc / WebTestClient).
- Security tests.
- Kafka consumer tests.
- Concurrency tests.
- Contract tests (provider/consumer).

### Coverage targets
- 80% line coverage for business logic (aspirational).

### Test data
- Testcontainers with Flyway migrations.
- Seed data via test fixtures.

### CI
- Maven test per module.
- Fail on test failure.

### Tools
JUnit 5, Mockito, Testcontainers, Postman, Jest, React Testing Library.

## Route Nova – Service Test Cases

### User Service
- Register success/duplicate.
- OTP verify success/expired/invalid.
- Login success/failure.
- Refresh rotation.
- OAuth link.
- RBAC access.

### Search Service
- Search with filters.
- Projection update on events.
- Idempotent consumer.

### Operator Service
- Operator register/approve.
- Bus/route/trip CRUD.
- Trip publish event.

### Seat Service
- Layout.
- Reserve success/concurrent conflict.
- Expiry release.
- Confirm/release idempotency.

### Booking Service
- Create booking.
- Confirm on payment event.
- Cancel + refund trigger.
- QR validation + duplicate scan.

### Payment Service
- Order creation.
- Webhook verification + idempotency.
- Refund.
- Coupon validation.

### Tracking Service
- GPS update auth.
- Trip start/complete.
- Delay detection.

### Notification Service
- Event consumption idempotency.
- Channel delivery + retry.

### Analytics
- Aggregation correctness.

### AI
- Recommendation + fallback.

## Route Nova – Integration Testing

### Scope
- Booking/payment saga end-to-end.
- Seat locking concurrency.
- Search projection sync.
- Notification triggers.

### Environment
- Docker Compose full stack.
- Testcontainers for CI.

### Scenarios
- Happy path booking.
- Payment success -> booking confirmed -> ticket -> notification.
- Payment failure -> seat released.
- Seat expiry -> booking expired.

### Contract tests
- Provider/consumer event schema validation.
- API contract tests via OpenAPI.

## Route Nova – Performance Testing

### Targets
- Search < 2s.
- Seat lock < 200ms.
- Webhook processing < 5s.

### Tools
- k6 / JMeter for load.
- Concurrency test for seat locking (100 parallel requests same seat).

### Scenarios
- Search load.
- Concurrent seat selection.
- Payment webhook burst.

### Metrics
- p95 latency, error rate, throughput.

## Route Nova – Security Testing

### Tests
- JWT validation (expired, invalid signature, tampered).
- RBAC enforcement per endpoint.
- Resource-level authorization (operator owns bus).
- Webhook signature verification.
- Rate limiting.
- CORS.
- SQL injection / XSS (input validation).
- Secret leakage scan.

### Tools
- OWASP ZAP (optional).
- Postman security tests.
