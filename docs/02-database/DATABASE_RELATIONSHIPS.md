# Route Nova – Database Relationships

No cross-service foreign keys. Relationships across services are by public UUID stored as plain columns.

## Within services

### user_db
- users 1..* user_roles
- users 1..* refresh_tokens
- users 1..1 passenger_profiles (optional)

### operator_db
- operators 1..* buses
- buses 1..* bus_images, bus_facilities
- buses 1..* physical_seats
- operators 1..* routes
- routes 1..* route_stops
- routes 1..* trips
- trips 1..* trip_seats (copied from physical seats at publish)

### seat_db
- trips (ref by UUID) 1..* trip_seats
- trip_seats 1..* seat_reservations
- seat_reservations 1..* reservation_history

### booking_db
- bookings 1..* booking_passengers
- bookings 1..* booking_seats
- bookings 1..1 tickets
- bookings 1..* cancellations

### payment_db
- payment_orders 1..* payment_attempts
- payment_orders 1..* payment_transactions
- payment_orders 1..* refunds
- coupons independent

### tracking_db
- trips (ref) 1..* gps_points
- trips 1..* trip_status_events

### notification_db
- notifications 1..* delivery_attempts
- notifications 1..* notification_recipients (optional)

### search_db
- route_projections, trip_projections (denormalized, no FKs)

### analytics_db
- Aggregated read/reporting models only; no FKs to service DBs.
- Populated by Kafka consumers.
- Tables: daily_booking_stats, operator_performance, route_demand, suspicious_booking_patterns.
