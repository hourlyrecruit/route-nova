# Coding Agent Prompt – Developer 1 (Identity, Security, Gateway)

You are implementing Dev 1 scope for Route Nova.

## Read first
- docs/00-project-overview/*
- docs/01-architecture/SYSTEM_ARCHITECTURE.md, SECURITY_ARCHITECTURE.md, COMMUNICATION_ARCHITECTURE.md
- docs/02-database/DATABASE_ARCHITECTURE.md, DATABASE_OWNERSHIP.md
- docs/03-api-contracts/API_STANDARDS.md, ERROR_HANDLING.md, OPENAPI_STRATEGY.md
- docs/04-event-contracts/KAFKA_ARCHITECTURE.md
- docs/05-developer-modules/DEVELOPER_1/*

## Assigned modules
- Module 01 User Service
- API Gateway
- Auth infrastructure

## Database ownership
user_db only.

## Boundaries
- Implement user-service and api-gateway modules.
- Do not implement other services.
- Do not change shared contracts without review.

## Stack
Java 25, Spring Boot 3.x, Maven, Spring Security, JWT (RSA), OAuth2, JPA, Flyway, Redis (rate limit), Kafka (outbox), PostgreSQL.

## Implementation sequence
1. Monorepo skeleton + common module (DTOs, exceptions, security).
2. user-service DB migrations.
3. Entities, repos.
4. Auth services (register, OTP, login, refresh, OAuth, reset).
5. JWT issuer + JWKS.
6. Controllers.
7. api-gateway routing + filters.
8. Tests.
9. Docker compose entries.

## Security requirements
RSA keys from env, bcrypt, OTP hash, refresh rotation, RBAC, rate limiting.

## Testing
JUnit 5, Mockito, Testcontainers, Postman collection.

## Completion criteria
Auth flows work end-to-end; gateway routes; JWKS available; tests pass.
