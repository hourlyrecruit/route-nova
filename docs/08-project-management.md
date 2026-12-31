# 08 - Project Management

## Contents

- [Route Nova – AI-Assisted Development Guide](#route-nova--ai-assisted-development-guide)
- [Route Nova – AI Prompt Templates](#route-nova--ai-prompt-templates)
- [Route Nova – AI Code Review Checklist](#route-nova--ai-code-review-checklist)
- [Route Nova – Development Roadmap](#route-nova--development-roadmap)
- [Route Nova – Five Developer Allocation](#route-nova--five-developer-allocation)
- [Route Nova – Developer Collaboration Guidelines](#route-nova--developer-collaboration-guidelines)
- [Route Nova – Integration Plan](#route-nova--integration-plan)
- [Route Nova – Milestone Tracker](#route-nova--milestone-tracker)
- [Route Nova – Definition of Done](#route-nova--definition-of-done)
- [Route Nova – Open Decision Register](#route-nova--open-decision-register)

## Route Nova – AI-Assisted Development Guide

### 1. Purpose

This guide explains how the five developers use the Route Nova documentation to generate code with AI coding tools. Examples of tools: Cursor, Claude Code, GitHub Copilot, OpenAI Codex.

The documentation is the source of truth. The AI tool is an assistant. The developer is responsible for correctness, security, and architecture compliance.

### 2. Current phase

- Phase: Documentation and architecture planning.
- Frontend applications are out of scope for this repository. Developers focus on backend only.
- Backend implementation has not started for business services.
- Open decisions are approved. The monorepo skeleton and Developer 1 foundation can now be created.
- Java 25 is mandatory for all backend development.

### 3. How to read the documentation

Read in this order before writing any code:

1. `docs/README.md` — documentation index.
2. `docs/00-project-overview.md` — project overview, scope, requirements, glossary.
3. `docs/01-architecture.md` — system architecture, services, security, saga, decisions.
4. `docs/02-database.md` — databases, ownership, relationships, ER diagrams.
5. `docs/03-api-contracts.md` — API standards, gateway routes, errors.
6. `docs/04-event-contracts.md` — Kafka, events, payloads, WebSocket.
7. `docs/06-infrastructure.md` — monorepo, Docker, environment, local setup.
8. `docs/07-testing.md` — test strategy and test cases.
9. `docs/08-project-management.md` — this file: roadmap, allocation, AI guide.
10. `docs/05-developer-modules.md` — module docs and coding-agent prompts.
11. `docs/ai-context/dev-N.md` — your personal context file.
12. `docker/DOCKER_COMMANDS_GUIDE.md` — Docker commands.

### 4. Developer assignment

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

### 5. Documents by responsibility

#### Developer 1
- `docs/05-developer-modules.md` - Module 01 User Service
- `docs/05-developer-modules.md` - API Gateway
- `docs/05-developer-modules.md` - Developer 1 - Coding Agent Prompt
- Security, JWT, RBAC, JWKS, gateway routes, error handling.

#### Developer 2
- `docs/05-developer-modules.md` - Module 02 Search Service
- `docs/05-developer-modules.md` - Module 03 Operator Service
- `docs/05-developer-modules.md` - Developer 2 - Coding Agent Prompt
- Search projections, operator approvals, analytics aggregates.

#### Developer 3
- `docs/05-developer-modules.md` - Module 04 Seat Service
- `docs/05-developer-modules.md` - Module 09 Admin Analytics
- `docs/05-developer-modules.md` - Developer 3 - Coding Agent Prompt
- Seat layout, Redis locks, expiry, concurrency.

#### Developer 4
- `docs/05-developer-modules.md` - Module 05 Booking Service
- `docs/05-developer-modules.md` - Module 06 Payment Service
- `docs/05-developer-modules.md` - Developer 4 - Coding Agent Prompt
- Booking lifecycle, saga, tickets, payments, refunds.

#### Developer 5
- `docs/05-developer-modules.md` - Module 07 Tracking Service
- `docs/05-developer-modules.md` - Module 08 Notification Service
- `docs/05-developer-modules.md` - Module 10 AI Recommendations
- `docs/05-developer-modules.md` - Developer 5 - Coding Agent Prompt
- Tracking, notifications, AI fallback.

### 6. How to use documentation as AI context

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

### 7. Prompt template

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

See the AI Prompt Templates section in this file for more templates.

### 8. Incremental generation workflow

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

### 9. Maintaining consistency

- Use the database schema from your module doc.
- Use the API paths and request/response shapes from your module doc.
- Use the Kafka event names and payloads from `EVENT_CATALOG.md` and `EVENT_PAYLOADS.md`.
- Use the error codes from `ERROR_HANDLING.md`.
- Use the common response envelope from `API_STANDARDS.md`.
- Use `common-lib` for shared DTOs and event envelopes.
- Keep service boundaries strict.

### 10. Independent work and integration

- Work on your own branch.
- Do not edit another developer's module.
- Agree on contracts before integration.
- Use mocks or stubs for dependent services.
- Follow `INTEGRATION_PLAN.md` and `DEVELOPER_COLLABORATION_GUIDELINES.md`.
- Raise contract changes through review.

### 11. Testing and review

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

### 12. Handling missing or conflicting information

1. Check `OPEN_DECISION_REGISTER.md`.
2. Check `ARCHITECTURE_CONSISTENCY_AUDIT.md`.
3. Check `MASTER_PROJECT_DOCUMENTATION.md`.
4. If still unclear, ask the team lead. Do not guess.
5. Do not silently change business requirements.
6. Mark unresolved items as TODO with a reference to the open decision ID.

### 13. Java 25 requirement

- Java 25 is mandatory.
- Set `java.version` to 25 in Maven.
- Use Spring Boot 3.x compatible with Java 25.
- Do not downgrade to Java 21.

### 14. Quick start checklist

1. Clone repository.
2. Read `docs/README.md`.
3. Read your coding-agent prompt.
4. Read your module docs.
5. Set up local environment from `LOCAL_DEVELOPMENT_SETUP.md`.
6. Start Docker Compose.
7. Run migrations.
8. Generate code incrementally.
9. Test and review.

### 15. Related documents

- AI Prompt Templates (this file)
- AI Code Review Checklist (this file)
- Developer Collaboration Guidelines (this file)
- Integration Plan (this file)
- `docs/09-final-review.md` (Architecture Consistency Audit)

## Route Nova – AI Prompt Templates

Use these templates with AI coding tools. Replace bracketed text.

### Template 1: Create a Flyway migration

```
Read `docs/02-database.md` (Database Architecture) and your module section in `docs/05-developer-modules.md`.

Task: Create Flyway migration V1__init.sql for [database name].
Use the table definitions in the module doc.
Use BIGINT identity, UUID public_id, TIMESTAMPTZ, NUMERIC for money.
Do not add tables not in the module doc.
Output: file path and SQL only.
```

### Template 2: Create JPA entity

```
Read the module doc and migration file.

Task: Create JPA entity for table [table name].
Match column names and types exactly.
Use enums for status fields.
Add getters and setters.
Do not add business logic.
Output: Java file only.
```

### Template 3: Create repository

```
Task: Create Spring Data JPA repository for [Entity].
Add finder methods listed in the module doc.
Do not add custom queries unless listed.
Output: Java file only.
```

### Template 4: Create service method

```
Task: Implement [method name] in [Service].
Follow business rules in the module doc.
Use idempotency where required.
Return the documented response shape.
Do not call other services directly; use events or documented APIs.
Output: Java method with imports.
```

### Template 5: Create controller

```
Task: Create REST controller for [resource].
Follow API_STANDARDS.md and ERROR_HANDLING.md.
Use documented paths and request/response shapes.
Apply role-based authorization.
Output: Java controller only.
```

### Template 6: Create unit tests

```
Task: Write JUnit 5 tests for [class].
Cover happy path and main failure cases.
Use Mockito for dependencies.
Do not test framework code.
Output: test class only.
```

### Template 7: Review generated code

```
Review the following code against:
- Module doc.
- API_STANDARDS.md.
- ERROR_HANDLING.md.
- SECURITY_ARCHITECTURE.md.
- DATABASE_OWNERSHIP.md.

List issues by severity: critical, major, minor.
Do not rewrite code unless asked.
```

## Route Nova – AI Code Review Checklist

Use this checklist before merging AI-generated code.

### Architecture
- [ ] Service owns only its database.
- [ ] No cross-service database access.
- [ ] No cross-service foreign keys.
- [ ] Service boundaries respected.

### Contracts
- [ ] API paths match module docs.
- [ ] Request and response shapes match docs.
- [ ] Error codes match ERROR_HANDLING.md.
- [ ] No shared contract changed without approval.

### Events
- [ ] Event names match EVENT_CATALOG.md.
- [ ] Payloads match EVENT_PAYLOADS.md.
- [ ] Idempotent consumers.
- [ ] Outbox used for publishing.

### Database
- [ ] Flyway migration present.
- [ ] Schema matches module doc.
- [ ] Indexes and constraints present.
- [ ] Monetary values use NUMERIC.

### Security
- [ ] JWT validated via JWKS where required.
- [ ] RBAC enforced at service level.
- [ ] Resource-level authorization present.
- [ ] Webhook signatures verified.
- [ ] Secrets not committed.

### Quality
- [ ] Code compiles on Java 25.
- [ ] Unit tests present and pass.
- [ ] No unused or dead code.
- [ ] Logging uses correlation ID.

### Testing
- [ ] Happy path tested.
- [ ] Failure cases tested.
- [ ] Concurrency tested where relevant.
- [ ] Integration tests use Testcontainers.

## Route Nova – Development Roadmap

### Phase 0: Documentation (current)
Complete docs package.

### Phase 1: Foundation (Dev 1)
Monorepo, common lib, user service, gateway, auth.

### Phase 2: Core domain (Dev 2, 3)
Operator service, search projections, seat service.

### Phase 3: Booking & payment (Dev 4)
Booking, payment, saga, tickets.

### Phase 4: Tracking & notifications (Dev 5)
Tracking, notification channels.

### Phase 5: Analytics & AI (Dev 2, 5)
Admin analytics, AI recommendations.

### Phase 6: Frontend integration
Web + mobile.

### Phase 7: Hardening
Performance, security, observability, E2E.

### Phase 8: Release
Docker compose production-like, docs.

## Route Nova – Five Developer Allocation

### Dev 1: Identity, Security, Gateway
Modules: 01 User Service, API Gateway, auth infra.
DB: user_db.

### Dev 2: Operator, Search
Modules: 02 Search, 03 Operator.
DB: search_db, operator_db.

### Dev 3: Seat, Admin Analytics
Modules: 04 Seat, 09 Admin Analytics.
DB: seat_db, analytics_db.

### Dev 4: Booking and Payment
Modules: 05 Booking, 06 Payment.
DB: booking_db, payment_db.

### Dev 5: Tracking, Notifications, AI
Modules: 07 Tracking, 08 Notification, 10 AI.
DB: tracking_db, notification_db, ai_db (approved OD-15).

### Shared coordination
All participate in contract reviews. No independent contract changes.

## Route Nova – Developer Collaboration Guidelines

### Git strategy
- Branch naming: feature/<dev>/<short-desc>, bugfix/<dev>/<short-desc>.
- Commit convention: type(scope): message (feat, fix, docs, chore, test).
- PR required for merge to main. At least 1 review.
- Merge strategy: squash merge.
- Resolve conflicts by rebasing feature branch.

### Coding standards
- Java naming: PascalCase classes, camelCase methods/fields.
- Package: com.routenova.<service>.
- DTOs: separate request/response, validation annotations.
- Exception handling: global handler, custom exceptions.
- Logging: SLF4J, structured.
- Validation: Jakarta Bean Validation.
- API responses: standard envelope.
- Migrations: Flyway V###.

### Cross-developer coordination
- Contract changes require PR + notification.
- DB ownership respected.
- Shared lib changes reviewed.
- Integration testing before merge to main.

### AI coding-agent coordination
1. Read common architecture docs.
2. Read assigned module docs.
3. Follow API/event contracts.
4. Implement only assigned services.
5. Avoid modifying others' logic.
6. Report cross-service changes.
7. Avoid independent contract changes.
8. Write tests.
9. Document deviations.

## Route Nova – Integration Plan

### Order
1. Dev 1: auth + gateway.
2. Dev 2 & 3: operator/search + seat in parallel.
3. Dev 4: booking + payment, integrate seat.
4. Dev 5: tracking + notification + AI.
5. All: end-to-end integration testing.

### Integration checkpoints
- CP1: Auth works, gateway routes.
- CP2: Operator publishes trip; search projection updated.
- CP3: Seat reserve + lock works.
- CP4: Booking + payment saga works.
- CP5: Tracking + notifications work.
- CP6: Full E2E booking journey.

### Contract review cadence
Weekly. All devs attend.

## Route Nova – Milestone Tracker

| Milestone | Status |
|---|---|
| M0 Documentation complete | In progress |
| M1 Auth & Gateway | Not started |
| M2 Operator & Search | Not started |
| M3 Seat Service | Not started |
| M4 Booking & Payment | Not started |
| M5 Tracking & Notifications | Not started |
| M6 Analytics & AI | Not started |
| M7 Frontend integration | Not started |
| M8 Hardening & release | Not started |

## Route Nova – Definition of Done

A module is complete only when:
- Requirements implemented.
- API contracts followed.
- DB migrations exist.
- Validation implemented.
- Security implemented.
- Unit tests pass.
- Integration tests pass.
- API docs available.
- Logging implemented.
- Error handling implemented.
- Kafka contracts followed.
- Integration tests with dependents pass.
- No critical known defects.
- Documentation updated.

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
