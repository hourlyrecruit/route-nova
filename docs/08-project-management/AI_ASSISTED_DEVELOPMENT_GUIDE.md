# Route Nova – AI-Assisted Development Guide

## 1. Purpose

This guide explains how the five developers use the Route Nova documentation to generate code with AI coding tools. Examples of tools: Cursor, Claude Code, GitHub Copilot, OpenAI Codex.

The documentation is the source of truth. The AI tool is an assistant. The developer is responsible for correctness, security, and architecture compliance.

## 2. Current phase

- Phase: Documentation and architecture planning.
- Frontend applications are out of scope for this repository. Developers focus on backend only.
- Backend implementation has not started for business services.
- The monorepo skeleton and Developer 1 foundation may be created only after open decisions are approved.
- Java 25 is mandatory for all backend development.

## 3. How to read the documentation

Read in this order before writing any code:

1. `docs/README.md` — documentation index.
2. `docs/00-project-overview/MASTER_PROJECT_DOCUMENTATION.md` — full project overview.
3. `docs/00-project-overview/PROJECT_OVERVIEW.md`
4. `docs/00-project-overview/PROJECT_SCOPE.md`
5. `docs/00-project-overview/BUSINESS_REQUIREMENTS.md`
6. `docs/00-project-overview/FUNCTIONAL_REQUIREMENTS.md`
7. `docs/00-project-overview/NON_FUNCTIONAL_REQUIREMENTS.md`
8. `docs/00-project-overview/GLOSSARY.md`
9. `docs/01-architecture/SYSTEM_ARCHITECTURE.md`
10. `docs/01-architecture/MICROSERVICES_DESIGN.md`
11. `docs/01-architecture/SERVICE_DEPENDENCY_MATRIX.md`
12. `docs/01-architecture/SERVICE_CONTRACT_MATRIX.md`
13. `docs/01-architecture/COMMUNICATION_ARCHITECTURE.md`
14. `docs/01-architecture/SECURITY_ARCHITECTURE.md`
15. `docs/01-architecture/BOOKING_PAYMENT_SAGA.md`
16. `docs/01-architecture/ARCHITECTURE_DECISION_RECORDS.md`
17. `docs/02-database/DATABASE_OWNERSHIP.md`
18. `docs/02-database/DATABASE_ARCHITECTURE.md`
19. `docs/02-database/DATABASE_RELATIONSHIPS.md`
20. `docs/02-database/ER_DIAGRAMS.md`
21. `docs/03-api-contracts/API_STANDARDS.md`
22. `docs/03-api-contracts/API_GATEWAY_ROUTES.md`
23. `docs/03-api-contracts/ERROR_HANDLING.md`
24. `docs/04-event-contracts/KAFKA_ARCHITECTURE.md`
25. `docs/04-event-contracts/EVENT_CATALOG.md`
26. `docs/04-event-contracts/EVENT_PAYLOADS.md`
27. `docs/04-event-contracts/WEBSOCKET_CONTRACTS.md`
28. `docs/06-infrastructure/MONOREPO_STRUCTURE.md`
29. `docs/06-infrastructure/DOCKER_COMPOSE.md`
30. `docs/06-infrastructure/ENVIRONMENT_CONFIGURATION.md`
31. `docs/06-infrastructure/LOCAL_DEVELOPMENT_SETUP.md`
32. `docs/07-testing/*`
33. `docs/08-project-management/*`
34. Your assigned module docs and coding-agent prompt.

## 4. Developer assignment

| Developer | Modules | Databases |
|---|---|---|
| Developer 1 | User Service, API Gateway, auth infrastructure | user_db |
| Developer 2 | Search Service, Operator Service | search_db, operator_db |
| Developer 3 | Seat Service, Admin Analytics | seat_db, analytics_db |
| Developer 4 | Booking Service, Payment Service | booking_db, payment_db |
| Developer 5 | Tracking Service, Notification Service, AI Recommendations | tracking_db, notification_db |

Rules:
- You own only your databases.
- You do not read or write another service's database.
- You do not change shared contracts without approval.

## 5. Documents by responsibility

### Developer 1
- `docs/05-developer-modules/DEVELOPER_1/MODULE_01_USER_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_1/API_GATEWAY.md`
- `docs/05-developer-modules/DEVELOPER_1/CODING_AGENT_PROMPT.md`
- Security, JWT, RBAC, JWKS, gateway routes, error handling.

### Developer 2
- `docs/05-developer-modules/DEVELOPER_2/MODULE_02_SEARCH_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_2/MODULE_03_OPERATOR_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_2/CODING_AGENT_PROMPT.md`
- Search projections, operator approvals, analytics aggregates.

### Developer 3
- `docs/05-developer-modules/DEVELOPER_3/MODULE_04_SEAT_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_3/MODULE_09_ADMIN_ANALYTICS.md`
- `docs/05-developer-modules/DEVELOPER_3/CODING_AGENT_PROMPT.md`
- Seat layout, Redis locks, expiry, concurrency.

### Developer 4
- `docs/05-developer-modules/DEVELOPER_4/MODULE_05_BOOKING_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_4/MODULE_06_PAYMENT_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_4/CODING_AGENT_PROMPT.md`
- Booking lifecycle, saga, tickets, payments, refunds.

### Developer 5
- `docs/05-developer-modules/DEVELOPER_5/MODULE_07_TRACKING_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_5/MODULE_08_NOTIFICATION_SERVICE.md`
- `docs/05-developer-modules/DEVELOPER_5/MODULE_10_AI_RECOMMENDATIONS.md`
- `docs/05-developer-modules/DEVELOPER_5/CODING_AGENT_PROMPT.md`
- Tracking, notifications, AI fallback.

## 6. How to use documentation as AI context

1. Open the AI tool in the repository root.
2. Give the AI tool the list of files to read. Do not paste the whole repository.
3. Start with your coding-agent prompt file.
4. Add only the module docs you are implementing.
5. Add shared contracts when needed: API standards, error handling, event catalog, gateway routes.
6. State constraints clearly.
7. Ask for one component at a time.

Recommended context set for a task:
- Your coding-agent prompt.
- Your module doc.
- Relevant database and API docs.
- Relevant event docs.
- `ARCHITECTURE_DECISION_RECORDS.md`.
- `OPEN_DECISION_REGISTER.md`.

## 7. Prompt template

Use this template:

```
You are implementing [service/module] for Route Nova.

Read these files first:
- [list files]

Constraints:
- Java 25.
- Spring Boot 3.x.
- Maven.
- Do not change shared contracts.
- Do not access other services' databases.
- Follow API_STANDARDS.md and ERROR_HANDLING.md.
- Follow database ownership in DATABASE_OWNERSHIP.md.

Task:
[one clear task]

Expected output:
- [files or changes]

Validation:
- Compile with Maven.
- Run unit tests.
```

See `docs/08-project-management/AI_PROMPT_TEMPLATES.md` for more templates.

## 8. Incremental generation workflow

Generate code in small steps. Validate after each step.

1. Create or update Flyway migration.
2. Create JPA entities.
3. Create repositories.
4. Create service classes.
5. Create controllers.
6. Create security and config.
7. Create tests.
8. Update Docker and environment files if needed.

After each step:
- Run `mvn -q compile`.
- Run `mvn -q test`.
- Review the diff.

Do not generate a full service in one prompt. Smaller prompts give better results.

## 9. Maintaining consistency

- Use the database schema from your module doc.
- Use the API paths and request/response shapes from your module doc.
- Use the Kafka event names and payloads from `EVENT_CATALOG.md` and `EVENT_PAYLOADS.md`.
- Use the error codes from `ERROR_HANDLING.md`.
- Use the common response envelope from `API_STANDARDS.md`.
- Use `common-lib` for shared DTOs and event envelopes.
- Keep service boundaries strict.

## 10. Independent work and integration

- Work on your own branch.
- Do not edit another developer's module.
- Agree on contracts before integration.
- Use mocks or stubs for dependent services.
- Follow `INTEGRATION_PLAN.md` and `DEVELOPER_COLLABORATION_GUIDELINES.md`.
- Raise contract changes through review.

## 11. Testing and review

- Write unit tests for business logic.
- Write integration tests with Testcontainers.
- Test concurrency for seat locking.
- Test payment webhook verification.
- Test security and role access.
- Use `SERVICE_TEST_CASES.md` and `SECURITY_TESTING.md`.

Before merging:
- Code compiles.
- Tests pass.
- No shared contract changed without approval.
- No cross-service database access.

## 12. Handling missing or conflicting information

1. Check `OPEN_DECISION_REGISTER.md`.
2. Check `ARCHITECTURE_CONSISTENCY_AUDIT.md`.
3. Check `MASTER_PROJECT_DOCUMENTATION.md`.
4. If still unclear, ask the team lead. Do not guess.
5. Do not silently change business requirements.
6. Mark unresolved items as TODO with a reference to the open decision ID.

## 13. Java 25 requirement

- Java 25 is mandatory.
- Set `java.version` to 25 in Maven.
- Use Spring Boot 3.x compatible with Java 25.
- Do not downgrade to Java 21.

## 14. Quick start checklist

1. Clone repository.
2. Read `docs/README.md`.
3. Read your coding-agent prompt.
4. Read your module docs.
5. Set up local environment from `LOCAL_DEVELOPMENT_SETUP.md`.
6. Start Docker Compose.
7. Run migrations.
8. Generate code incrementally.
9. Test and review.

## 15. Related documents

- `docs/08-project-management/AI_PROMPT_TEMPLATES.md`
- `docs/08-project-management/AI_CODE_REVIEW_CHECKLIST.md`
- `docs/08-project-management/DEVELOPER_COLLABORATION_GUIDELINES.md`
- `docs/08-project-management/INTEGRATION_PLAN.md`
- `docs/09-final-review/ARCHITECTURE_CONSISTENCY_AUDIT.md`