# Route Nova – Database Architecture

## 1. Strategy
- One PostgreSQL instance initially, separate database per service.
- Local development uses one shared PostgreSQL user (`routenova`) for all nine databases. Each service connects only to its own database. No cross-service DB access.
- The shared user is a local development choice. The design stays compatible with dedicated per-service users later (see DATABASE_OWNERSHIP.md).
- Flyway migrations per service.
- UTC timestamps (TIMESTAMPTZ).
- BIGINT IDENTITY for internal PKs. UUID for externally exposed IDs.
- NUMERIC for money.
- Soft delete where applicable (deleted_at).

## 2. Databases
user_db, search_db, operator_db, analytics_db, seat_db, booking_db, payment_db, tracking_db, notification_db.

analytics_db is owned by Developer 3 / Admin Analytics. It consumes Kafka events and maintains its own read/reporting models. It does not access other services' databases.

AI storage database is an open decision (see OPEN_DECISION_REGISTER OD-15). Interim decision: AI storage uses `tracking_db` (`TRACKING_DB_NAME=tracking_db`, no separate AI database). AI tables live in `tracking_db` under an `ai` schema owned by Developer 5 until a separate database is approved.

## 3. Common columns
- id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY (internal).
- public_id UUID UNIQUE NOT NULL DEFAULT gen_random_uuid() (external).
- created_at TIMESTAMPTZ NOT NULL DEFAULT now().
- updated_at TIMESTAMPTZ NOT NULL DEFAULT now().
- deleted_at TIMESTAMPTZ NULL (soft delete).

## 4. Migration
Each service has src/main/resources/db/migration/V*.sql.

## 5. Indexing
See INDEXING_STRATEGY.md.

## 6. Transactions
Documented per module.
