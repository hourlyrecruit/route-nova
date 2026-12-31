# 02 - Database

## Contents

- [Route Nova – Database Architecture](#route-nova--database-architecture)
- [Route Nova – Database Ownership](#route-nova--database-ownership)
- [Route Nova – Database Relationships](#route-nova--database-relationships)
- [Route Nova – ER Diagrams](#route-nova--er-diagrams)
- [Route Nova – Indexing Strategy](#route-nova--indexing-strategy)
- [Route Nova – Database Migration Strategy](#route-nova--database-migration-strategy)

## Route Nova – Database Architecture

### 1. Strategy
- One PostgreSQL instance initially, separate database per service.
- Local development uses one shared PostgreSQL user (`routenova`) for all ten databases. Each service connects only to its own database. No cross-service DB access.
- The shared user is a local development choice. The design stays compatible with dedicated per-service users later (see DATABASE_OWNERSHIP.md).
- Flyway migrations per service.
- UTC timestamps (TIMESTAMPTZ).
- BIGINT IDENTITY for internal PKs. UUID for externally exposed IDs.
- NUMERIC for money.
- Soft delete where applicable (deleted_at).

### 2. Databases
user_db, search_db, operator_db, analytics_db, seat_db, booking_db, payment_db, tracking_db, notification_db, ai_db.

analytics_db is owned by Developer 3 / Admin Analytics. It consumes Kafka events and maintains its own read/reporting models. It does not access other services' databases.

AI storage database is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). AI tables live in `ai_db` under the `ai` schema. `tracking_db` is for Tracking only.

### 3. Common columns
- id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY (internal).
- public_id UUID UNIQUE NOT NULL DEFAULT gen_random_uuid() (external).
- created_at TIMESTAMPTZ NOT NULL DEFAULT now().
- updated_at TIMESTAMPTZ NOT NULL DEFAULT now().
- deleted_at TIMESTAMPTZ NULL (soft delete).

### 4. Migration
Each service has src/main/resources/db/migration/V*.sql.

### 5. Indexing
See INDEXING_STRATEGY.md.

### 6. Transactions
Documented per module.

## Route Nova – Database Ownership

| Database | Owner (Dev) | Service / Module |
|---|---|---|
| user_db | Dev 1 | User Service |
| search_db | Dev 2 | Search Service |
| operator_db | Dev 2 | Operator Service |
| analytics_db | Dev 3 | Admin Analytics |
| seat_db | Dev 3 | Seat Service |
| booking_db | Dev 4 | Booking Service |
| payment_db | Dev 4 | Payment Service |
| tracking_db | Dev 5 | Tracking Service |
| ai_db | Dev 5 | AI Recommendations (approved OD-15) |
| notification_db | Dev 5 | Notification Service |

Rules:
- Only owning service reads/writes its DB.
- No cross-service DB access.
- Cross-service references use public UUIDs stored as plain columns (no FK constraint).
- Admin Analytics owns analytics_db and consumes Kafka events to build read/reporting models. It does not query other services' databases.
- Admin Analytics is implemented by Developer 3.
- AI storage database is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). AI tables live in `ai_db` under the `ai` schema.

### Shared PostgreSQL account (local development)
- One shared account, `POSTGRES_USER` (default `routenova`), owns all ten databases.
- The password comes from `POSTGRES_PASSWORD`. No service has its own database user.
- Database isolation stays in force: each service connects only to its own database, even when the account is shared.
- AI storage uses `ai_db` (approved OD-15).

### Future migration to dedicated service users
1. Create one role per service with its own password (in `docker/init.sh` or a migration script).
2. Transfer ownership of each database to its service role: `ALTER DATABASE <db> OWNER TO <service_role>;`
3. Transfer owned objects inside each database: `REASSIGN OWNED BY routenova TO <service_role>;`
4. Replace the shared `POSTGRES_USER`/`POSTGRES_PASSWORD` values in `application.yml` with service-specific environment variables.
5. Keep the shared account as an administrator only, or remove it from the application services.

## Route Nova – Database Relationships

No cross-service foreign keys. Relationships across services are by public UUID stored as plain columns.

### Within services

#### user_db
- users 1..* user_roles
- users 1..* refresh_tokens
- users 1..1 passenger_profiles (optional)

#### operator_db
- operators 1..* buses
- buses 1..* bus_images, bus_facilities
- buses 1..* physical_seats
- operators 1..* routes
- routes 1..* route_stops
- routes 1..* trips
- trips 1..* trip_seats (copied from physical seats at publish)

#### seat_db
- trips (ref by UUID) 1..* trip_seats
- trip_seats 1..* seat_reservations
- seat_reservations 1..* reservation_history

#### booking_db
- bookings 1..* booking_passengers
- bookings 1..* booking_seats
- bookings 1..1 tickets
- bookings 1..* cancellations

#### payment_db
- payment_orders 1..* payment_attempts
- payment_orders 1..* payment_transactions
- payment_orders 1..* refunds
- coupons independent

#### tracking_db
- trips (ref) 1..* gps_points
- trips 1..* trip_status_events

#### notification_db
- notifications 1..* delivery_attempts
- notifications 1..* notification_recipients (optional)

#### search_db
- route_projections, trip_projections (denormalized, no FKs)

#### analytics_db
- Aggregated read/reporting models only; no FKs to service DBs.
- Populated by Kafka consumers.
- Tables: daily_booking_stats, operator_performance, route_demand, suspicious_booking_patterns.

## Route Nova – ER Diagrams

### user_db
```mermaid
erDiagram
  USER ||--o{ USER_ROLE : has
  USER ||--o{ REFRESH_TOKEN : has
  USER ||--o| PASSENGER_PROFILE : has
  USER {
    bigint id PK
    uuid public_id
    varchar email
    varchar mobile
    varchar password_hash
    varchar status
    timestamptz created_at
  }
```

### operator_db
```mermaid
erDiagram
  OPERATOR ||--o{ BUS : owns
  BUS ||--o{ PHYSICAL_SEAT : has
  BUS ||--o{ BUS_IMAGE : has
  OPERATOR ||--o{ ROUTE : owns
  ROUTE ||--o{ ROUTE_STOP : has
  ROUTE ||--o{ TRIP : has
  TRIP ||--o{ TRIP_SEAT : has
  TRIP ||--o{ FARE_CONFIG : has
```

### seat_db
```mermaid
erDiagram
  TRIP_SEAT ||--o{ SEAT_RESERVATION : has
  SEAT_RESERVATION ||--o{ RESERVATION_HISTORY : has
  SEAT_RESERVATION }o--|| BOOKING_REF : references
```

### booking_db
```mermaid
erDiagram
  BOOKING ||--o{ BOOKING_PASSENGER : has
  BOOKING ||--o{ BOOKING_SEAT : has
  BOOKING ||--o| TICKET : has
  BOOKING ||--o{ CANCELLATION : has
```

### payment_db
```mermaid
erDiagram
  PAYMENT_ORDER ||--o{ PAYMENT_ATTEMPT : has
  PAYMENT_ORDER ||--o{ PAYMENT_TRANSACTION : has
  PAYMENT_ORDER ||--o{ REFUND : has
  COUPON ||--o{ COUPON_USAGE : has
```

### tracking_db
```mermaid
erDiagram
  TRIP ||--o{ GPS_POINT : has
  TRIP ||--o{ TRIP_STATUS_EVENT : has
```

### notification_db
```mermaid
erDiagram
  NOTIFICATION ||--o{ DELIVERY_ATTEMPT : has
```

### search_db
```mermaid
erDiagram
  ROUTE_PROJECTION ||--o{ TRIP_PROJECTION : has
```

### analytics_db
```mermaid
erDiagram
  DAILY_BOOKING_STATS ||--o{ OPERATOR_PERFORMANCE : aggregates
  DAILY_BOOKING_STATS {
    date stat_date
    varchar source
    varchar destination
    bigint bookings
    numeric revenue
    bigint cancellations
  }
  OPERATOR_PERFORMANCE {
    uuid operator_id
    varchar period
    bigint bookings
    numeric revenue
    numeric avg_occupancy
    bigint cancellations
  }
  ROUTE_DEMAND {
    varchar source
    varchar destination
    varchar period
    bigint search_count
    bigint booking_count
  }
  SUSPICIOUS_BOOKING_PATTERN {
    uuid user_id
    varchar pattern
    timestamptz detected_at
  }
```

## Route Nova – Indexing Strategy

### General
- Index all FK columns (internal).
- Index status columns used in filters.
- Index created_at for time-range queries.
- Partial indexes for active rows (deleted_at IS NULL).

### Key indexes
- user_db.users(email), users(mobile), users(status).
- operator_db.trips(route_id, travel_date), trips(status), buses(operator_id).
- seat_db.trip_seats(trip_id, status), seat_reservations(trip_id, status), seat_reservations(expires_at).
- booking_db.bookings(user_id, created_at), bookings(status), bookings(pnr).
- payment_db.payment_orders(user_id, created_at), payment_transactions(gateway_payment_id), refunds(status).
- tracking_db.gps_points(trip_id, recorded_at).
- search_db.trip_projections(source, destination, travel_date), (source,destination).
- notification_db.notifications(user_id, created_at), delivery_attempts(status).

### Concurrency
- Unique constraints enforce idempotency (idempotency_key columns).
- Seat uniqueness: UNIQUE(trip_id, seat_number) on trip_seats; reservation guard via status + lock.

## Route Nova – Database Migration Strategy

### Tool
Flyway per service. Migrations in src/main/resources/db/migration/.

### Naming
V001__description.sql, V002__description.sql.

### Rules
- Never edit applied migrations. Add new ones.
- Backward-compatible changes preferred (add columns nullable first).
- Each migration reviewed in PR.
- Testcontainers runs migrations in integration tests.
- Seed data only in dev profile, separate R__ seed scripts.

### Rollback
Flyway rollback via new migration (no undo scripts initially). Document manual rollback steps for risky changes.
