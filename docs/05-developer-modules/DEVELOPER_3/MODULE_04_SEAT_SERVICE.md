# Module 04 – Seat Service (Dev 3)

## 1. Overview
Manages trip-specific seat inventory, locking, availability, confirmation, release, WebSocket updates.

## 2. Business objectives
Prevent duplicate booking. Temporary reservations with expiry. Real-time seat map.

## 3. Scope
Dynamic layout, trip seat inventory, availability, Redis locks, expiration, reservation history, confirmation, release, ladies preference, WebSocket.

## 4. Functional requirements
FR-04-*.

## 5. Business rules
- Physical bus seats copied to trip_seats when trip published.
- A seat can be AVAILABLE, LOCKED (reserved), BOOKED, BLOCKED.
- Lock duration: 10 min proposed (approval needed).
- Only one active reservation per seat per trip at a time.
- Ladies-only seats can only be booked by female passengers (enforced at booking; Seat Service stores flag).
- Price multiplier applied at booking.

## 6. Concurrency specification (detailed)

### Lock key format
`seat:lock:{tripId}:{seatNumber}` e.g. `seat:lock:TRIP-123:A5`.

### Lock ownership
Value = reservationId (UUID) + userId. Only owner can release/renew.

### Acquisition (atomic)
Use Redis SET NX PX:
```
SET seat:lock:{tripId}:{seatId} {reservationId}:{userId} NX PX 600000
```
If returns OK, lock acquired. Then DB update within transaction.

### Multi-seat reservation
- Acquire locks for all seats one by one with rollback on failure.
- Order seat numbers ascending to reduce deadlock.
- If any lock fails, release acquired locks and return SEAT_UNAVAILABLE.
- DB transaction updates all trip_seats to LOCKED with reservationId and expiresAt.

### Lock expiry
- Redis TTL 10 min. DB reservation expiresAt = now + 10 min.
- Scheduled job every minute expires reservations where expiresAt < now and status RESERVED -> release (set AVAILABLE, publish SeatsReleased).
- If Redis TTL expires first, DB reconciliation job also releases based on expiresAt.

### Renewal policy
- No renewal. New lock requires re-selection. (Proposed; approval needed.)

### Release policy
- On payment failure/cancellation/expiry: set trip_seat status AVAILABLE, reservation status RELEASED/EXPIRED, delete Redis key, publish SeatsReleased.
- Idempotent release.

### Database synchronization
- trip_seats.status and seat_reservations.status kept in sync within transaction.
- Redis is acceleration; DB is source of truth for final state. On Redis loss, DB reconciliation restores.

### Failure recovery
- Redis unavailable: return 503; no booking. Do not bypass lock.
- DB transaction failure after Redis lock: release Redis lock, return error.
- Duplicate requests: idempotency key; if reservation exists and active, return same.

### WebSocket publication
- On status change publish to /topic/seats/{tripId}.

## 7. Database design (seat_db)

### trip_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| trip_public_id | UUID not null |
| seat_number | VARCHAR(10) not null |
| row_no | INT not null |
| col_no | INT not null |
| deck | VARCHAR(10) not null |
| seat_type | VARCHAR(20) not null |
| ladies_only | BOOLEAN not null default false |
| price_multiplier | NUMERIC(5,2) not null default 1.00 |
| status | VARCHAR(20) not null default AVAILABLE |
| reservation_id | UUID null |
| locked_until | TIMESTAMPTZ null |
| version | BIGINT not null default 0 |
| created_at, updated_at |
Unique (trip_public_id, seat_number).

### seat_reservations
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| trip_public_id | UUID not null |
| user_public_id | UUID not null |
| seat_numbers | JSONB not null |
| status | VARCHAR(20) not null (RESERVED/CONFIRMED/RELEASED/EXPIRED) |
| expires_at | TIMESTAMPTZ not null |
| confirmed_at | TIMESTAMPTZ null |
| booking_public_id | UUID null |
| idempotency_key | VARCHAR(100) unique |
| created_at, updated_at |

### reservation_history
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| reservation_public_id | UUID not null |
| trip_public_id | UUID not null |
| seat_number | VARCHAR(10) not null |
| action | VARCHAR(20) not null |
| actor_public_id | UUID |
| created_at | TIMESTAMPTZ not null default now() |

### seat_locks
Not used. Redis is the lock authority; DB keeps reservation state. Audit of lock events goes to reservation_history.

## 8. REST APIs
- GET /api/v1/seats/trips/{tripId}/layout
  Response: seat map with status.
- POST /api/v1/seats/reserve
  Request: { "tripId": "uuid", "seatNumbers": ["A5"], "idempotencyKey": "str" }
  Response: { "reservationId": "uuid", "expiresAt": "...", "lockedSeats": [...] }
- POST /api/v1/seats/{reservationId}/confirm
  Request: { "bookingId": "uuid" }
- POST /api/v1/seats/{reservationId}/release
- GET /api/v1/seats/reservations/{id}

## 9. WebSocket
See WEBSOCKET_CONTRACTS. Publish on status change.

## 10. Kafka
Produces: SeatsLocked, SeatsReleased, SeatsConfirmed, SeatsExpired.
Consumes: TripPublished (Seat Service fetches bus physical seats and creates trip_seats).

## 11. Cross-service deps
- Operator Service: when a trip is published, Seat Service fetches the bus physical seats via GET /api/v1/trips/{id}/seats (or the TripPublished event payload) and creates trip_seats. Event triggers the fetch.

## 12. Tests
- Concurrency test: two parallel reserve requests for same seat -> one succeeds.
- Expiry test: reservation expires, seat available.
- Release idempotency.
- Redis failure returns 503.

## 13. Acceptance criteria
- No duplicate seat booking under concurrent requests.
- Lock expires and frees seat.
- WebSocket updates delivered.

## 14. Coding-agent instructions
Implement seat-service. Do not implement booking/payment. Follow concurrency spec exactly.
