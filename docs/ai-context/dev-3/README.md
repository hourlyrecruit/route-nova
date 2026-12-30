# Developer 3 - AI Context Package

Modules: Seat Service, Admin Analytics.
Databases: seat_db, analytics_db.

## Files in this folder
- `CODING_AGENT_PROMPT.md` - start here.
- `MODULE_04_SEAT_SERVICE.md`
- `MODULE_09_ADMIN_ANALYTICS.md`
- `shared/` - shared contracts and architecture docs.

## Reading order
1. `CODING_AGENT_PROMPT.md`
2. `MODULE_04_SEAT_SERVICE.md`
3. `shared/DATABASE_OWNERSHIP.md`
4. `shared/API_STANDARDS.md`
5. `shared/ERROR_HANDLING.md`
6. `shared/EVENT_CATALOG.md`
7. `shared/EVENT_PAYLOADS.md`
8. `shared/SECURITY_ARCHITECTURE.md`
9. `shared/ARCHITECTURE_DECISION_RECORDS.md`
10. `shared/OPEN_DECISION_REGISTER.md`
11. Other shared docs only when needed.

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
- Test concurrency and seat locking carefully.