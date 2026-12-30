# Module 06 – Payment Service (Dev 4)

## 1. Overview
Razorpay integration, payment orders/attempts/transactions, webhook verification, refunds, coupons, discounts.

## 2. Business objectives
Secure payment, idempotent processing, automated refunds, coupon/discount management.

## 3. Scope
UPI/cards/netbanking, order creation, attempts, server-side verification, signed webhooks, failure handling, idempotency, refunds, cancellation charges, coupons, discounts, refund history.

## 4. Functional requirements
FR-06-*.

## 5. Business rules
- Never confirm booking based on frontend success. Verify via webhook/server.
- Idempotent by idempotency key and gateway payment id.
- Refund amount = paid amount - cancellation charge.

## 6. Database design (payment_db)

### payment_orders
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_public_id | UUID not null |
| user_public_id | UUID not null |
| amount | NUMERIC(12,2) not null |
| currency | VARCHAR(3) not null default INR |
| status | VARCHAR(20) not null default CREATED |
| gateway_order_id | VARCHAR(100) |
| idempotency_key | VARCHAR(100) unique |
| expires_at | TIMESTAMPTZ |
| created_at, updated_at |

### payment_attempts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| order_id | BIGINT FK payment_orders(id) |
| method | VARCHAR(20) |
| status | VARCHAR(20) not null |
| gateway_payment_id | VARCHAR(100) |
| error_code | VARCHAR(50) |
| error_message | VARCHAR(500) |
| attempted_at | TIMESTAMPTZ not null default now() |

### payment_transactions
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| order_id | BIGINT FK payment_orders(id) |
| gateway_payment_id | VARCHAR(100) unique |
| amount | NUMERIC(12,2) not null |
| status | VARCHAR(20) not null |
| signature_verified | BOOLEAN not null default false |
| webhook_event_id | VARCHAR(100) |
| created_at |

### webhook_events
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| event_id | VARCHAR(100) unique not null |
| event_type | VARCHAR(50) not null |
| payload | JSONB not null |
| processed | BOOLEAN not null default false |
| received_at | TIMESTAMPTZ not null default now() |

### refunds
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| payment_transaction_id | BIGINT FK payment_transactions(id) |
| booking_public_id | UUID not null |
| amount | NUMERIC(12,2) not null |
| reason | VARCHAR(500) |
| status | VARCHAR(20) not null default INITIATED |
| gateway_refund_id | VARCHAR(100) |
| created_at, updated_at |

### coupons
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| code | VARCHAR(50) unique not null |
| discount_type | VARCHAR(20) not null (PERCENT/FLAT) |
| discount_value | NUMERIC(12,2) not null |
| max_discount | NUMERIC(12,2) |
| min_order_amount | NUMERIC(12,2) |
| valid_from | TIMESTAMPTZ not null |
| valid_until | TIMESTAMPTZ not null |
| usage_limit | INT |
| used_count | INT not null default 0 |
| active | BOOLEAN not null default true |

### coupon_usages
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| coupon_id | BIGINT FK coupons(id) |
| user_public_id | UUID not null |
| booking_public_id | UUID not null |
| used_at | TIMESTAMPTZ not null default now() |

## 7. REST APIs
- POST /api/v1/payments/orders
  Request: { "bookingId": "uuid", "amount": 1200.00, "couponCode": "str?" }
  Response: { "orderId": "uuid", "gatewayOrderId": "str", "amount", "currency" }
- POST /api/v1/payments/verify
  Request: { "orderId": "uuid", "gatewayPaymentId": "str", "signature": "str" }
  Response: { "status": "SUCCEEDED" }
- POST /api/v1/payments/webhook (Razorpay) (public, signature verified)
- POST /api/v1/payments/{id}/refund
  Request: { "amount": number, "reason": "str" }
- GET /api/v1/payments/{id}
- GET /api/v1/payments/bookings/{bookingId}
- POST /api/v1/coupons/validate
- CRUD /api/v1/admin/coupons

## 8. Webhook verification
- Verify X-Razorpay-Signature using HMAC SHA256 with webhook secret.
- Dedup by event id in webhook_events.
- On payment.captured: mark transaction SUCCEEDED, publish PaymentSucceeded.
- On payment.failed: publish PaymentFailed.

## 9. Kafka
Produces: PaymentOrderCreated, PaymentSucceeded, PaymentFailed, RefundInitiated, RefundCompleted, RefundFailed.
Consumes: BookingCancelled (to trigger refund). BookingCreated is not consumed; booking link comes from the payment order request.

## 10. Cross-service deps
- Booking Service via events.
- User Service auth.

## 11. Tests
- Webhook signature verification.
- Duplicate webhook idempotency.
- Refund flow.
- Coupon validation.

## 12. Acceptance criteria
- Payment success via webhook confirms booking.
- Duplicate webhook ignored.
- Refund processed.

## 13. Coding-agent instructions
Implement payment-service. Verify payments server-side only.
