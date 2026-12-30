# Route Nova – Testing Strategy

## Levels
- Unit tests (JUnit 5 + Mockito).
- Repository tests (@DataJpaTest).
- Integration tests (Testcontainers: Postgres, Redis, Kafka).
- API tests (MockMvc / WebTestClient).
- Security tests.
- Kafka consumer tests.
- Concurrency tests.
- Contract tests (provider/consumer).

## Coverage targets
- 80% line coverage for business logic (aspirational).

## Test data
- Testcontainers with Flyway migrations.
- Seed data via test fixtures.

## CI
- Maven test per module.
- Fail on test failure.

## Tools
JUnit 5, Mockito, Testcontainers, Postman, Jest, React Testing Library.
