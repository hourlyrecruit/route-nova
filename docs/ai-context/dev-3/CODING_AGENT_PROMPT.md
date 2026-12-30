# Coding Agent Prompt – Developer 3 (Seat, Admin Analytics)

Read common docs + DEVELOPER_3/*.

Assigned: Module 04 Seat Service, Module 09 Admin Analytics.
Database ownership: seat_db, analytics_db.

Implement trip seat inventory, Redis distributed locks, expiry job, confirmation/release, WebSocket, Kafka.

Follow concurrency spec exactly: lock key format, atomic SET NX PX, multi-seat rollback, expiry, no renewal, DB sync, failure recovery.

Tests: concurrency, expiry, idempotency, Redis failure.

Completion: seat locking works under load; no duplicates.
