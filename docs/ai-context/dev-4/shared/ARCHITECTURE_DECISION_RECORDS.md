# Route Nova – Architecture Decision Records

## ADR-001: Java 25
Recording mentions Java 25 or 21. Choose Java 25 per project decision.

## ADR-002: PostgreSQL only
Recording mentions Postgres/MySQL. Choose PostgreSQL for all services.

## ADR-003: Monorepo
Single repository for all services and frontends.

## ADR-004: Separate DB per service
No shared DB. One Postgres container initially with separate DBs/credentials.

## ADR-005: Spring Cloud Gateway, no Eureka/K8s initially
Simpler local dev. Service discovery via Docker DNS.

## ADR-006: Redis for distributed locks
Seat locking requires atomic distributed locks.

## ADR-007: Kafka for async
Event-driven workflows, outbox pattern.

## ADR-008: Search projections via Kafka
Operator owns authoritative data; Search maintains denormalized projections.

## ADR-009: Flyway migrations
Versioned schema migrations per service.

## ADR-010: JWT RSA + JWKS
Private key only in User Service.

## ADR-011: Razorpay as reference gateway
Compatible gateway abstraction.

## ADR-012: AI deferred
AI module starts after operational data available; simple models first.

## ADR-013: analytics_db separate
Admin Analytics gets its own database analytics_db, fed by Kafka events. No direct access to other services' databases.

## ADR-014: Service-to-service auth
Use OAuth 2.0 Client Credentials or short-lived service JWT with scoped permissions. No shared secret header.
