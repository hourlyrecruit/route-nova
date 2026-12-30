# Route Nova – Service Test Cases

## User Service
- Register success/duplicate.
- OTP verify success/expired/invalid.
- Login success/failure.
- Refresh rotation.
- OAuth link.
- RBAC access.

## Search Service
- Search with filters.
- Projection update on events.
- Idempotent consumer.

## Operator Service
- Operator register/approve.
- Bus/route/trip CRUD.
- Trip publish event.

## Seat Service
- Layout.
- Reserve success/concurrent conflict.
- Expiry release.
- Confirm/release idempotency.

## Booking Service
- Create booking.
- Confirm on payment event.
- Cancel + refund trigger.
- QR validation + duplicate scan.

## Payment Service
- Order creation.
- Webhook verification + idempotency.
- Refund.
- Coupon validation.

## Tracking Service
- GPS update auth.
- Trip start/complete.
- Delay detection.

## Notification Service
- Event consumption idempotency.
- Channel delivery + retry.

## Analytics
- Aggregation correctness.

## AI
- Recommendation + fallback.
