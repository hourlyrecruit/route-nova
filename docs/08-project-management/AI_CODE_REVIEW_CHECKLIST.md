# Route Nova – AI Code Review Checklist

Use this checklist before merging AI-generated code.

## Architecture
- [ ] Service owns only its database.
- [ ] No cross-service database access.
- [ ] No cross-service foreign keys.
- [ ] Service boundaries respected.

## Contracts
- [ ] API paths match module docs.
- [ ] Request and response shapes match docs.
- [ ] Error codes match ERROR_HANDLING.md.
- [ ] No shared contract changed without approval.

## Events
- [ ] Event names match EVENT_CATALOG.md.
- [ ] Payloads match EVENT_PAYLOADS.md.
- [ ] Idempotent consumers.
- [ ] Outbox used for publishing.

## Database
- [ ] Flyway migration present.
- [ ] Schema matches module doc.
- [ ] Indexes and constraints present.
- [ ] Monetary values use NUMERIC.

## Security
- [ ] JWT validated via JWKS where required.
- [ ] RBAC enforced at service level.
- [ ] Resource-level authorization present.
- [ ] Webhook signatures verified.
- [ ] Secrets not committed.

## Quality
- [ ] Code compiles on Java 25.
- [ ] Unit tests present and pass.
- [ ] No unused or dead code.
- [ ] Logging uses correlation ID.

## Testing
- [ ] Happy path tested.
- [ ] Failure cases tested.
- [ ] Concurrency tested where relevant.
- [ ] Integration tests use Testcontainers.