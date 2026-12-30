# Developer 1 - AI Context Package

Modules: User Service, API Gateway, auth infrastructure.
Databases: user_db.

## Files in this folder
- `CODING_AGENT_PROMPT.md` - start here.
- `MODULE_01_USER_SERVICE.md`
- `API_GATEWAY.md`
- `shared/` - shared contracts and architecture docs.

## Reading order
1. `CODING_AGENT_PROMPT.md`
2. `MODULE_01_USER_SERVICE.md`
3. `API_GATEWAY.md`
4. `shared/DATABASE_OWNERSHIP.md`
5. `shared/API_STANDARDS.md`
6. `shared/ERROR_HANDLING.md`
7. `shared/SECURITY_ARCHITECTURE.md`
8. `shared/ARCHITECTURE_DECISION_RECORDS.md`
9. `shared/OPEN_DECISION_REGISTER.md`
10. Other shared docs only when needed.

## How to use with an AI tool
1. Open the AI tool in the repository root.
2. Upload this whole folder.
3. Ask for one component at a time: migration, entity, repository, service, controller, tests.
4. After each step run `mvn -q compile` and `mvn -q test`.
5. Review the diff before the next step.

## Rules
- Java 25 only.
- Do not change shared contracts without approval.
- Do not access other services' databases.
- Keep service boundaries strict.