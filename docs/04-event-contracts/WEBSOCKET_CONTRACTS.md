# Route Nova – WebSocket Contracts

## 1. Endpoints
- /ws/seats (seat availability updates)
- /ws/tracking (live bus location)
- /ws/notifications (user notifications)

## 2. Authentication
JWT in handshake (query param `token` or Authorization header). Connection rejected if invalid.

## 3. Seat updates
Subscribe topic: /topic/seats/{tripId}. Payload:
```json
{ "tripId": "uuid", "seatNumber": "A5", "status": "LOCKED|AVAILABLE|BOOKED", "updatedAt": "..." }
```

## 4. Tracking updates
Subscribe: /topic/tracking/{tripId}. Payload: BusLocationUpdated.

## 5. Notifications
User-specific queue: /user/queue/notifications. Payload: notification object.

## 6. Reconnection
Clients reconnect with exponential backoff and resubscribe. Server sends last known state on subscribe.
