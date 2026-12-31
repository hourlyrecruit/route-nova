# Workload Balance Note

## Current assignment (from docs/08-project-management.md, AI Assisted Development Guide)

| Developer | Modules | Count |
|---|---|---|
| Developer 1 | User Service, API Gateway, auth infrastructure | 2 |
| Developer 2 | Search Service, Operator Service, Admin Analytics | 3 |
| Developer 3 | Seat Service | 1 |
| Developer 4 | Booking Service, Payment Service | 2 |
| Developer 5 | Tracking Service, Notification Service, AI Recommendations | 3 |

This is uneven by module count. Developer 3 has one module. Developers 2 and 5 have three.

## Proposed balanced option (for team lead approval)

| Developer | Modules | Count |
|---|---|---|
| Developer 1 | User Service, API Gateway, auth infrastructure | 2 |
| Developer 2 | Search Service, Operator Service | 2 |
| Developer 3 | Seat Service, Admin Analytics | 2 |
| Developer 4 | Booking Service, Payment Service | 2 |
| Developer 5 | Tracking Service, Notification Service, AI Recommendations | 3 |

This moves Admin Analytics from Developer 2 to Developer 3. Developer 5 keeps three modules because they are tightly coupled.

## Decision
Approved. Admin Analytics moved from Developer 2 to Developer 3.

- `docs/08-project-management.md` updated.
- Module 09 Admin Analytics moved to Developer 3 in `docs/05-developer-modules.md` and `dev-3.md`.
- Coding Agent Prompt sections updated for both developers.