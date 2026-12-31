# Route Nova - Documentation Index

Each numbered file holds one documentation section. Use the table of contents in each file to jump to a topic.

- [Docker Commands Guide](../docker/DOCKER_COMMANDS_GUIDE.md)
- [AI Context Packages](ai-context/README.md) - one file per developer with only the docs needed for their modules

## 00 - Project Overview

File: [00-project-overview.md](00-project-overview.md)

- [ROUTE NOVA](00-project-overview.md#route-nova)
- [Route Nova – Project Overview](00-project-overview.md#route-nova--project-overview)
- [Route Nova – Project Scope](00-project-overview.md#route-nova--project-scope)
- [Route Nova – Business Requirements](00-project-overview.md#route-nova--business-requirements)
- [Route Nova – Functional Requirements](00-project-overview.md#route-nova--functional-requirements)
- [Route Nova – Non-Functional Requirements](00-project-overview.md#route-nova--non-functional-requirements)
- [Route Nova – Glossary](00-project-overview.md#route-nova--glossary)

## 01 - Architecture

File: [01-architecture.md](01-architecture.md)

- [Route Nova – System Architecture](01-architecture.md#route-nova--system-architecture)
- [Route Nova – Microservices Design](01-architecture.md#route-nova--microservices-design)
- [Route Nova – Service Dependency Matrix](01-architecture.md#route-nova--service-dependency-matrix)
- [Route Nova – Service Contract Matrix](01-architecture.md#route-nova--service-contract-matrix)
- [Route Nova – Communication Architecture](01-architecture.md#route-nova--communication-architecture)
- [Route Nova – Security Architecture](01-architecture.md#route-nova--security-architecture)
- [Route Nova – Booking and Payment Saga](01-architecture.md#route-nova--booking-and-payment-saga)
- [Route Nova – Architecture Decision Records](01-architecture.md#route-nova--architecture-decision-records)

## 02 - Database

File: [02-database.md](02-database.md)

- [Route Nova – Database Architecture](02-database.md#route-nova--database-architecture)
- [Route Nova – Database Ownership](02-database.md#route-nova--database-ownership)
- [Route Nova – Database Relationships](02-database.md#route-nova--database-relationships)
- [Route Nova – ER Diagrams](02-database.md#route-nova--er-diagrams)
- [Route Nova – Indexing Strategy](02-database.md#route-nova--indexing-strategy)
- [Route Nova – Database Migration Strategy](02-database.md#route-nova--database-migration-strategy)

## 03 - API Contracts

File: [03-api-contracts.md](03-api-contracts.md)

- [Route Nova – API Standards](03-api-contracts.md#route-nova--api-standards)
- [Route Nova – API Gateway Routes](03-api-contracts.md#route-nova--api-gateway-routes)
- [Route Nova – Error Handling](03-api-contracts.md#route-nova--error-handling)
- [Route Nova – OpenAPI Strategy](03-api-contracts.md#route-nova--openapi-strategy)

## 04 - Event Contracts

File: [04-event-contracts.md](04-event-contracts.md)

- [Route Nova – Kafka Architecture](04-event-contracts.md#route-nova--kafka-architecture)
- [Route Nova – Event Catalog](04-event-contracts.md#route-nova--event-catalog)
- [Route Nova – Event Payloads](04-event-contracts.md#route-nova--event-payloads)
- [Route Nova – Retry and DLQ](04-event-contracts.md#route-nova--retry-and-dlq)
- [Route Nova – WebSocket Contracts](04-event-contracts.md#route-nova--websocket-contracts)

## 05 - Developer Modules

File: [05-developer-modules.md](05-developer-modules.md)

- [Developer 1 - User Service, API Gateway](05-developer-modules.md#developer-1---user-service-api-gateway)
  - [Module 01 – User Service (Dev 1)](05-developer-modules.md#module-01--user-service-dev-1)
  - [API Gateway (Dev 1)](05-developer-modules.md#api-gateway-dev-1)
  - [Developer 1 - Coding Agent Prompt](05-developer-modules.md#developer-1---coding-agent-prompt)
- [Developer 2 - Search Service, Operator Service](05-developer-modules.md#developer-2---search-service-operator-service)
  - [Module 02 – Search Service (Dev 2)](05-developer-modules.md#module-02--search-service-dev-2)
  - [Module 03 – Operator Service (Dev 2)](05-developer-modules.md#module-03--operator-service-dev-2)
  - [Developer 2 - Coding Agent Prompt](05-developer-modules.md#developer-2---coding-agent-prompt)
- [Developer 3 - Seat Service, Admin Analytics](05-developer-modules.md#developer-3---seat-service-admin-analytics)
  - [Module 04 – Seat Service (Dev 3)](05-developer-modules.md#module-04--seat-service-dev-3)
  - [Module 09 – Admin Analytics (Dev 3)](05-developer-modules.md#module-09--admin-analytics-dev-3)
  - [Developer 3 - Coding Agent Prompt](05-developer-modules.md#developer-3---coding-agent-prompt)
- [Developer 4 - Booking Service, Payment Service](05-developer-modules.md#developer-4---booking-service-payment-service)
  - [Module 05 – Booking Service (Dev 4)](05-developer-modules.md#module-05--booking-service-dev-4)
  - [Module 06 – Payment Service (Dev 4)](05-developer-modules.md#module-06--payment-service-dev-4)
  - [Developer 4 - Coding Agent Prompt](05-developer-modules.md#developer-4---coding-agent-prompt)
- [Developer 5 - Tracking Service, Notification Service, AI Recommendations](05-developer-modules.md#developer-5---tracking-service-notification-service-ai-recommendations)
  - [Module 07 – Tracking Service (Dev 5)](05-developer-modules.md#module-07--tracking-service-dev-5)
  - [Module 08 – Notification Service (Dev 5)](05-developer-modules.md#module-08--notification-service-dev-5)
  - [Module 10 – AI Recommendations (Dev 5)](05-developer-modules.md#module-10--ai-recommendations-dev-5)
  - [Developer 5 - Coding Agent Prompt](05-developer-modules.md#developer-5---coding-agent-prompt)

## 06 - Infrastructure

File: [06-infrastructure.md](06-infrastructure.md)

- [Route Nova – Monorepo Structure](06-infrastructure.md#route-nova--monorepo-structure)
- [Route Nova – Docker Compose](06-infrastructure.md#route-nova--docker-compose)
- [Route Nova – Environment Configuration](06-infrastructure.md#route-nova--environment-configuration)
- [Route Nova – Local Development Setup](06-infrastructure.md#route-nova--local-development-setup)
- [Route Nova – Secrets Management](06-infrastructure.md#route-nova--secrets-management)
- [Route Nova – Observability](06-infrastructure.md#route-nova--observability)

## 07 - Testing

File: [07-testing.md](07-testing.md)

- [Route Nova – Testing Strategy](07-testing.md#route-nova--testing-strategy)
- [Route Nova – Service Test Cases](07-testing.md#route-nova--service-test-cases)
- [Route Nova – Integration Testing](07-testing.md#route-nova--integration-testing)
- [Route Nova – Performance Testing](07-testing.md#route-nova--performance-testing)
- [Route Nova – Security Testing](07-testing.md#route-nova--security-testing)

## 08 - Project Management

File: [08-project-management.md](08-project-management.md)

- [Route Nova – AI-Assisted Development Guide](08-project-management.md#route-nova--ai-assisted-development-guide)
- [Route Nova – AI Prompt Templates](08-project-management.md#route-nova--ai-prompt-templates)
- [Route Nova – AI Code Review Checklist](08-project-management.md#route-nova--ai-code-review-checklist)
- [Route Nova – Development Roadmap](08-project-management.md#route-nova--development-roadmap)
- [Route Nova – Five Developer Allocation](08-project-management.md#route-nova--five-developer-allocation)
- [Route Nova – Developer Collaboration Guidelines](08-project-management.md#route-nova--developer-collaboration-guidelines)
- [Route Nova – Integration Plan](08-project-management.md#route-nova--integration-plan)
- [Route Nova – Milestone Tracker](08-project-management.md#route-nova--milestone-tracker)
- [Route Nova – Definition of Done](08-project-management.md#route-nova--definition-of-done)
- [Route Nova – Open Decision Register](08-project-management.md#route-nova--open-decision-register)

## 09 - Final Review

File: [09-final-review.md](09-final-review.md)

- [Route Nova – Documentation Completion Report](09-final-review.md#route-nova--documentation-completion-report)
- [Route Nova – Architecture Consistency Audit](09-final-review.md#route-nova--architecture-consistency-audit)
