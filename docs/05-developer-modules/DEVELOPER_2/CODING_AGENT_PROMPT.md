# Coding Agent Prompt – Developer 2 (Operator, Search)

Read common docs first. Then DEVELOPER_2/*.

Assigned: Module 02 Search, Module 03 Operator.

Database ownership: search_db, operator_db.

Boundaries: implement search-service, operator-service. Do not implement others.

Implementation sequence:
1. operator-service migrations + entities.
2. Operator CRUD + approval.
3. Event publishing via outbox.
4. search-service migrations + projections.
5. Kafka consumers for projections.
6. Search APIs.
7. Tests + Docker.

Security: JWT via gateway headers, RBAC operator/admin.

Completion: operator can manage buses/routes/trips; search works; analytics endpoints return data.
