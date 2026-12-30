# Route Nova – Developer Collaboration Guidelines

## Git strategy
- Branch naming: feature/<dev>/<short-desc>, bugfix/<dev>/<short-desc>.
- Commit convention: type(scope): message (feat, fix, docs, chore, test).
- PR required for merge to main. At least 1 review.
- Merge strategy: squash merge.
- Resolve conflicts by rebasing feature branch.

## Coding standards
- Java naming: PascalCase classes, camelCase methods/fields.
- Package: com.routenova.<service>.
- DTOs: separate request/response, validation annotations.
- Exception handling: global handler, custom exceptions.
- Logging: SLF4J, structured.
- Validation: Jakarta Bean Validation.
- API responses: standard envelope.
- Migrations: Flyway V###.

## Cross-developer coordination
- Contract changes require PR + notification.
- DB ownership respected.
- Shared lib changes reviewed.
- Integration testing before merge to main.

## AI coding-agent coordination
1. Read common architecture docs.
2. Read assigned module docs.
3. Follow API/event contracts.
4. Implement only assigned services.
5. Avoid modifying others' logic.
6. Report cross-service changes.
7. Avoid independent contract changes.
8. Write tests.
9. Document deviations.
