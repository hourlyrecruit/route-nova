# Route Nova – Database Migration Strategy

## Tool
Flyway per service. Migrations in src/main/resources/db/migration/.

## Naming
V001__description.sql, V002__description.sql.

## Rules
- Never edit applied migrations. Add new ones.
- Backward-compatible changes preferred (add columns nullable first).
- Each migration reviewed in PR.
- Testcontainers runs migrations in integration tests.
- Seed data only in dev profile, separate R__ seed scripts.

## Rollback
Flyway rollback via new migration (no undo scripts initially). Document manual rollback steps for risky changes.
