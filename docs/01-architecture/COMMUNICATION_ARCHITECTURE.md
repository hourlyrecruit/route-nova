# Route Nova – Communication Architecture

## 1. Synchronous (REST)
Used for immediate request-response: auth, search, booking creation, payment order, seat lock, trip queries.

## 2. Asynchronous (Kafka)
Used for events: booking created, payment succeeded/failed, seat confirmed/released, trip published/updated, notification triggers, analytics ingestion.

## 3. Real-time (WebSocket)
Used for seat availability updates, live bus tracking, notification push to connected clients.

## 4. Patterns
- Transactional outbox for critical event publishing.
- Idempotent consumers.
- Retry with backoff and DLQ.
- Saga for booking/payment.

## 5. Gateway
Spring Cloud Gateway handles routing, auth, rate limiting, CORS. Internal services not exposed directly.
