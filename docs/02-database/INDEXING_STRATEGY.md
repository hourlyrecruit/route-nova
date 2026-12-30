# Route Nova – Indexing Strategy

## General
- Index all FK columns (internal).
- Index status columns used in filters.
- Index created_at for time-range queries.
- Partial indexes for active rows (deleted_at IS NULL).

## Key indexes
- user_db.users(email), users(mobile), users(status).
- operator_db.trips(route_id, travel_date), trips(status), buses(operator_id).
- seat_db.trip_seats(trip_id, status), seat_reservations(trip_id, status), seat_reservations(expires_at).
- booking_db.bookings(user_id, created_at), bookings(status), bookings(pnr).
- payment_db.payment_orders(user_id, created_at), payment_transactions(gateway_payment_id), refunds(status).
- tracking_db.gps_points(trip_id, recorded_at).
- search_db.trip_projections(source, destination, travel_date), (source,destination).
- notification_db.notifications(user_id, created_at), delivery_attempts(status).

## Concurrency
- Unique constraints enforce idempotency (idempotency_key columns).
- Seat uniqueness: UNIQUE(trip_id, seat_number) on trip_seats; reservation guard via status + lock.
