# Route Nova – Non-Functional Requirements

## NFR-01 Performance
- Search response under 2 seconds for typical queries.
- Seat lock acquisition under 200 ms.
- Payment webhook processing under 5 seconds.

## NFR-02 Availability
- 99.9% target for booking and payment paths (aspirational; not measured initially).

## NFR-03 Concurrency
- No duplicate seat booking under concurrent requests.
- Idempotent payment processing.

## NFR-04 Security
- JWT RSA signing, refresh rotation, RBAC, resource-level authorization, webhook signature verification, secret management, CORS, rate limiting, WebSocket auth.

## NFR-05 Scalability
- Horizontally scalable stateless services.
- Redis and Kafka support scale-out.

## NFR-06 Observability
- Structured JSON logs, correlation IDs, tracing, metrics, health checks.

## NFR-07 Data integrity
- Separate DB per service, no cross-service DB access, no cross-service FKs.

## NFR-08 Auditability
- Audit columns on mutable entities.

## NFR-09 Maintainability
- Flyway migrations, OpenAPI docs, contract tests.

## NFR-10 Privacy
- PII handling, minimal data in events, data retention policy (to be defined).
