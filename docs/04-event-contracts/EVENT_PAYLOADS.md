# Route Nova – Event Payloads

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

## BusCreated
```json
{ "busId": "uuid", "operatorId": "uuid", "registrationNumber": "string", "seatCount": 40, "busType": "AC_SLEEPER", "facilities": ["wifi","charging"] }
```

## RoutePublished
```json
{ "routeId": "uuid", "operatorId": "uuid", "source": "Pune", "destination": "Bengaluru", "distanceKm": 840, "durationMin": 900 }
```

## TripPublished
```json
{ "tripId": "uuid", "busId": "uuid", "routeId": "uuid", "travelDate": "2026-...", "departureTime": "2026-...T20:00:00Z", "arrivalTime": "2026-...T...Z", "fare": 1200.00, "boardingPoints": [], "droppingPoints": [] }
```

## SeatsLocked
```json
{ "tripId": "uuid", "seatNumbers": ["A5","A6"], "userId": "uuid", "reservationId": "uuid", "expiresAt": "2026-...T...Z" }
```

## BookingCreated
```json
{ "bookingId": "uuid", "pnr": "RN12345", "userId": "uuid", "tripId": "uuid", "seatNumbers": ["A5"], "totalAmount": 1200.00, "boardingPoint": "string", "droppingPoint": "string" }
```

## PaymentSucceeded
```json
{ "paymentId": "uuid", "orderId": "uuid", "bookingId": "uuid", "amount": 1200.00, "currency": "INR", "gatewayPaymentId": "string", "paidAt": "2026-...T...Z" }
```

## PaymentFailed
```json
{ "orderId": "uuid", "bookingId": "uuid", "reason": "string", "failedAt": "2026-...T...Z" }
```

## RefundCompleted
```json
{ "refundId": "uuid", "paymentId": "uuid", "bookingId": "uuid", "amount": 1200.00, "status": "COMPLETED" }
```

## TripStarted
```json
{ "tripId": "uuid", "busId": "uuid", "startedAt": "2026-...T...Z" }
```

## BusLocationUpdated
```json
{ "tripId": "uuid", "busId": "uuid", "lat": 18.5, "lng": 73.8, "speedKmh": 60, "recordedAt": "2026-...T...Z" }
```

## DelayDetected
```json
{ "tripId": "uuid", "delayMinutes": 30, "reason": "traffic", "detectedAt": "2026-...T...Z" }
```
