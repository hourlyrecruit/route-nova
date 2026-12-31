# 04 - Event Contracts

## Contents

- [Route Nova – Kafka Architecture](#route-nova--kafka-architecture)
- [Route Nova – Event Catalog](#route-nova--event-catalog)
- [Route Nova – Event Payloads](#route-nova--event-payloads)
- [Route Nova – Retry and DLQ](#route-nova--retry-and-dlq)
- [Route Nova – WebSocket Contracts](#route-nova--websocket-contracts)

## Route Nova – Kafka Architecture

### 1. Topics
Naming: route-nova.<domain>.<event>.v<version>. Example: route-nova.booking.created.v1.

### 2. Partitions
Partition key = aggregate ID (bookingId, tripId, userId) to preserve ordering per aggregate.

### 3. Replication
Replication factor 3 in prod, 1 in dev.

### 4. Producers
Use transactional outbox. Write event to outbox table in same DB transaction. Separate publisher polls outbox and publishes to Kafka.

### 5. Consumers
Idempotent via inbox table (eventId). Manual ack after processing. Retry with backoff. DLQ on exhaustion.

### 6. Schema
JSON payloads with schemaVersion field. Backward compatible evolution.

### 7. Ordering
Per partition key ordering guaranteed.

### 8. Monitoring
Consumer lag metrics via Micrometer/Prometheus.

## Route Nova – Event Catalog

### User
- UserRegistered (publisher User)
- UserVerified (User)
- UserSuspended (User)

### Operator
- OperatorRegistered (Operator)
- OperatorApproved (Operator)
- OperatorRejected (Operator)
- BusCreated (Operator)
- BusUpdated (Operator)
- RoutePublished (Operator)
- RouteUpdated (Operator)
- TripPublished (Operator)
- TripUpdated (Operator)
- TripCancelled (Operator)
- FareUpdated (Operator)

### Search (consumer only)
- Consumes all Operator events above to update projections.

### Seat
- SeatsLocked (Seat)
- SeatsReleased (Seat)
- SeatsConfirmed (Seat)
- SeatsExpired (Seat)

### Booking
- BookingCreated (Booking)
- BookingConfirmed (Booking)
- BookingCancelled (Booking)
- BookingExpired (Booking)

### Payment
- PaymentOrderCreated (Payment)
- PaymentSucceeded (Payment)
- PaymentFailed (Payment)
- RefundInitiated (Payment)
- RefundCompleted (Payment)
- RefundFailed (Payment)

### Tracking
- TripStarted (Tracking)
- TripCompleted (Tracking)
- BusLocationUpdated (Tracking)
- DelayDetected (Tracking)

### Notification (consumer)
- Consumes Booking, Payment, Tracking events.

### Analytics (consumer, Dev 3)
- Consumes Booking, Payment, Tracking, Operator events.

### AI (consumer, Dev 5)
- Consumes Booking, Search events (batch).

## Route Nova – Event Payloads

Common envelope:
```json
{
  "eventId": "uuid",
  "eventType": "BookingCreated",
  "schemaVersion": 1,
  "occurredAt": "2026-...",
  "correlationId": "uuid",
  "producer": "booking-service",
  "payload": { }
}
```

### BusCreated
```json
{ "busId": "uuid", "operatorId": "uuid", "registrationNumber": "string", "seatCount": 40, "busType": "AC_SLEEPER", "facilities": ["wifi","charging"] }
```

### RoutePublished
```json
{ "routeId": "uuid", "operatorId": "uuid", "source": "Pune", "destination": "Bengaluru", "distanceKm": 840, "durationMin": 900 }
```

### TripPublished
```json
{ "tripId": "uuid", "busId": "uuid", "routeId": "uuid", "travelDate": "2026-...", "departureTime": "2026-...T20:00:00Z", "arrivalTime": "2026-...T...Z", "fare": 1200.00, "boardingPoints": [], "droppingPoints": [] }
```

### SeatsLocked
```json
{ "tripId": "uuid", "seatNumbers": ["A5","A6"], "userId": "uuid", "reservationId": "uuid", "expiresAt": "2026-...T...Z" }
```

### BookingCreated
```json
{ "bookingId": "uuid", "pnr": "RN12345", "userId": "uuid", "tripId": "uuid", "seatNumbers": ["A5"], "totalAmount": 1200.00, "boardingPoint": "string", "droppingPoint": "string" }
```

### PaymentSucceeded
```json
{ "paymentId": "uuid", "orderId": "uuid", "bookingId": "uuid", "amount": 1200.00, "currency": "INR", "gatewayPaymentId": "string", "paidAt": "2026-...T...Z" }
```

### PaymentFailed
```json
{ "orderId": "uuid", "bookingId": "uuid", "reason": "string", "failedAt": "2026-...T...Z" }
```

### RefundCompleted
```json
{ "refundId": "uuid", "paymentId": "uuid", "bookingId": "uuid", "amount": 1200.00, "status": "COMPLETED" }
```

### TripStarted
```json
{ "tripId": "uuid", "busId": "uuid", "startedAt": "2026-...T...Z" }
```

### BusLocationUpdated
```json
{ "tripId": "uuid", "busId": "uuid", "lat": 18.5, "lng": 73.8, "speedKmh": 60, "recordedAt": "2026-...T...Z" }
```

### DelayDetected
```json
{ "tripId": "uuid", "delayMinutes": 30, "reason": "traffic", "detectedAt": "2026-...T...Z" }
```

## Route Nova – Retry and DLQ

### Retry
- Consumer retry: 3 attempts with exponential backoff (1s, 5s, 25s).
- Then publish to DLQ topic: route-nova.<domain>.<event>.dlq.v1.

### DLQ handling
- Alert on DLQ message.
- Manual replay tooling (Spring Kafka).
- Reconciliation jobs for critical flows (payments, seats).

### Idempotency
- Consumers dedup by eventId via inbox table.
- Producers use outbox; publisher retries until ack.

### Poison messages
- Logged with payload (sanitized PII).
- Moved to DLQ; not retried automatically.

## Route Nova – WebSocket Contracts

### 1. Endpoints
- /ws/seats (seat availability updates)
- /ws/tracking (live bus location)
- /ws/notifications (user notifications)

### 2. Authentication
JWT in handshake (query param `token` or Authorization header). Connection rejected if invalid.

### 3. Seat updates
Subscribe topic: /topic/seats/{tripId}. Payload:
```json
{ "tripId": "uuid", "seatNumber": "A5", "status": "LOCKED|AVAILABLE|BOOKED", "updatedAt": "..." }
```

### 4. Tracking updates
Subscribe: /topic/tracking/{tripId}. Payload: BusLocationUpdated.

### 5. Notifications
User-specific queue: /user/queue/notifications. Payload: notification object.

### 6. Reconnection
Clients reconnect with exponential backoff and resubscribe. Server sends last known state on subscribe.
