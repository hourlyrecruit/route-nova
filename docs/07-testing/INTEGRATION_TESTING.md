# Route Nova – Integration Testing

## Scope
- Booking/payment saga end-to-end.
- Seat locking concurrency.
- Search projection sync.
- Notification triggers.

## Environment
- Docker Compose full stack.
- Testcontainers for CI.

## Scenarios
- Happy path booking.
- Payment success -> booking confirmed -> ticket -> notification.
- Payment failure -> seat released.
- Seat expiry -> booking expired.

## Contract tests
- Provider/consumer event schema validation.
- API contract tests via OpenAPI.
