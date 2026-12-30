# Route Nova – Booking and Payment Saga

## 1. Orchestration
Booking Service is the Saga orchestrator. It coordinates Seat Service and Payment Service through REST calls and Kafka events. No other service orchestrates this flow.

## 2. Happy path
1. Passenger selects seats.
2. Seat Service validates availability.
3. Seat Service acquires Redis locks (key: seat:lock:{tripId}:{seatId}).
4. Seat Service persists reservations (status RESERVED, expiresAt).
5. Booking Service creates pending booking (status PENDING_PAYMENT).
6. Payment Service creates gateway payment order.
7. Passenger completes payment.
8. Gateway sends signed webhook.
9. Payment Service verifies payment.
10. Payment Service publishes PaymentSucceeded (outbox).
11. Booking Service consumes the event (idempotent).
12. Booking Service requests seat confirmation (idempotent API).
13. Seat Service confirms reservation (status CONFIRMED).
14. Booking Service confirms booking (status CONFIRMED).
15. Booking Service generates ticket.
16. Notification Service sends booking confirmation.

## 3. Idempotent seat APIs
- POST /api/v1/seats/{reservationId}/confirm with header Idempotency-Key.
  - If already CONFIRMED, return 200 with current state. No duplicate side effects.
- POST /api/v1/seats/{reservationId}/release with header Idempotency-Key.
  - If already RELEASED/EXPIRED, return 200. No duplicate side effects.
- Booking Service stores reservationId and uses the same idempotency key on retries.

## 4. Race conditions
- Reservation expiry vs confirmation: if expiresAt < now when confirm arrives, Seat Service returns 409 SEAT_RESERVATION_EXPIRED and releases the seat. Booking Service then triggers refund.
- Duplicate confirm requests: idempotent; second returns current state.
- Payment success after expiry: refund workflow (see section 7).
- Concurrent booking creation: idempotency key on booking prevents duplicates.

## 5. Failure scenarios
- Payment succeeds but seat reservation expired: Payment Service triggers refund (compensating). Booking marked FAILED_PAYMENT_EXPIRED. Notify passenger.
- Payment succeeds but Booking Service is unavailable: Payment event stays in Kafka; Booking consumes when back. Idempotent. Reconciliation job checks.
- Seat Service is unavailable: Booking retries with backoff; if timeout, refund.
- Redis is unavailable: Seat Service returns 503; no lock; booking cannot proceed.
- Kafka is unavailable: Outbox holds events; publish when restored.
- Duplicate webhooks: idempotency key on PaymentTransaction; ignore duplicate.
- Duplicate payment attempts: idempotency key on order.
- Duplicate booking requests: idempotency key on booking.
- Event delivery failure: retry + DLQ.
- Consumer processing failure: retry + DLQ + alert.
- Ticket generation failure: booking stays CONFIRMED, ticket generation retried async; passenger notified when ready.
- Seat reservation succeeds but booking creation fails: Seat reservation stays RESERVED until expiry; reconciliation job releases orphaned reservations after expiry. No invalid booking created.

## 6. Long-pending payments
- Payment order has expiresAt. If not paid within the window, order moves to EXPIRED and reservation is released.
- Reconciliation job flags payments stuck in PENDING beyond threshold.

## 7. Refund workflow
- Refund states: INITIATED, PROCESSING, COMPLETED, FAILED.
- Idempotent by refund idempotency key and gateway refund id.
- Partial refunds supported (amount <= paid amount).
- Refund webhooks update refund status.
- Reconciliation job compares refunds vs cancellation requests daily.

## 8. State machines

### Booking status
- PENDING_PAYMENT -> CONFIRMED (trigger: PaymentSucceeded + seat confirmed)
- PENDING_PAYMENT -> FAILED_PAYMENT (trigger: PaymentFailed)
- PENDING_PAYMENT -> EXPIRED (trigger: reservation expired)
- CONFIRMED -> CANCELLED (trigger: cancellation request processed)
- No other transitions allowed.

### Payment status
- CREATED -> PENDING (trigger: payment attempt)
- PENDING -> SUCCEEDED (trigger: verified webhook)
- PENDING -> FAILED (trigger: failed webhook or timeout)
- SUCCEEDED -> REFUND_INITIATED (trigger: cancellation)
- REFUND_INITIATED -> REFUNDED (trigger: refund completed)
- REFUND_INITIATED -> REFUND_FAILED (trigger: refund failed)
- No transition from FAILED to SUCCEEDED.

### Seat reservation status
- AVAILABLE -> RESERVED (trigger: lock acquired)
- RESERVED -> CONFIRMED (trigger: idempotent confirm)
- RESERVED -> AVAILABLE (trigger: expiry or release)
- CONFIRMED -> (terminal; cancellation releases via new reservation flow)
- No RESERVED -> CONFIRMED after expiry.

### Ticket status
- PENDING -> GENERATED (trigger: ticket created)
- GENERATED -> BOARDED (trigger: staff scan)
- BOARDED -> (terminal)
- Duplicate scan returns ALREADY_BOARDED.

## 9. PostgreSQL protection
- Unique constraints and status checks enforce final seat allocation.
- Optimistic locking (version column) on trip_seats prevents lost updates.
- Transactions wrap multi-seat updates.

## 10. Idempotency
- Booking: idempotencyKey per request.
- Payment order: idempotencyKey.
- Webhook: event id dedup via WebhookEvent table.
- Consumer: inbox pattern with eventId.
- Seat confirm/release: idempotency key.

## 11. Outbox and inbox
- Outbox table in each publishing service.
- Inbox table in each consuming service for dedup.

## 12. Reconciliation
- Daily job compares payments vs bookings; flags mismatches.
- Refund retry job.
- Orphaned reservation cleanup after expiry.

## 13. Principle
A successful payment must never silently produce an invalid seat allocation. If seat cannot be confirmed after payment, explicit refund or approved recovery workflow.
