# Route Nova – Database Architecture

## 1. Strategy
- One PostgreSQL instance initially, separate database per service.
- Separate credentials per service. No cross-service DB access.
- Flyway migrations per service.
- UTC timestamps (TIMESTAMPTZ).
- BIGINT IDENTITY for internal PKs. UUID for externally exposed IDs.
- NUMERIC for money.
- Soft delete where applicable (deleted_at).

## 2. Databases
user_db, search_db, operator_db, analytics_db, seat_db, booking_db, payment_db, tracking_db, notification_db.

analytics_db is owned by Developer 3 / Admin Analytics. It consumes Kafka events and maintains its own read/reporting models. It does not access other services' databases.

AI storage database is an open decision (see OPEN_DECISION_REGISTER OD-15). Until decided, AI tables may live in tracking_db under an `ai` schema owned by Developer 5. Do not create ai_db yet.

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
