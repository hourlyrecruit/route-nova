# Module 08 – Notification Service (Dev 5)

## 1. Overview
Multi-channel notifications: booking confirmation, payment success/failure, cancellation, refund, departure reminder, delay, boarding reminder, promotional offers. Channels: email, SMS, FCM, WhatsApp.

## 2. Business objectives
Reliable, retryable notification delivery with history and status.

## 3. Scope
Notification triggers, channel integrations, templates, history, delivery status, retry, DLQ.

## 4. Functional requirements
FR-08-*.

## 5. Business rules
- Idempotent by eventId/notification key.
- Retry failed deliveries up to 3 times then DLQ.
- User preferences respected (opt-in promotional).

## 6. Database design (notification_db)

### notifications
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| user_public_id | UUID not null |
| type | VARCHAR(50) not null |
| title | VARCHAR(200) |
| body | TEXT not null |
| channel | VARCHAR(20) not null (EMAIL/SMS/PUSH/WHATSAPP) |
| status | VARCHAR(20) not null default PENDING |
| idempotency_key | VARCHAR(100) unique |
| created_at, updated_at |

### notification_recipients
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| notification_id | BIGINT FK notifications(id) |
| address | VARCHAR(255) not null |
| channel | VARCHAR(20) not null |

### delivery_attempts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| notification_id | BIGINT FK notifications(id) |
| channel | VARCHAR(20) not null |
| status | VARCHAR(20) not null |
| provider_message_id | VARCHAR(100) |
| error_message | VARCHAR(500) |
| attempted_at | TIMESTAMPTZ not null default now() |

### notification_templates
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| code | VARCHAR(50) unique not null |
| channel | VARCHAR(20) not null |
| subject | VARCHAR(200) |
| body | TEXT not null |
| version | INT not null default 1 |

## 7. REST APIs
- GET /api/v1/notifications (user)
- GET /api/v1/notifications/{id}
- PATCH /api/v1/notifications/{id}/read
- POST /api/v1/admin/notifications/send (promotional)
- GET /api/v1/admin/notifications/templates

## 8. Kafka
Consumes: BookingCreated, BookingConfirmed, BookingCancelled, PaymentSucceeded, PaymentFailed, RefundCompleted, TripStarted, DelayDetected, TripCompleted.
Produces: none (maybe NotificationSent analytics).

## 9. Channel integration
- Email: SMTP/SendGrid.
- SMS: gateway.
- Push: FCM.
- WhatsApp: provider API.

## 10. Retry
Spring Retry / scheduled job. DLQ for exhausted.

## 11. Tests
- Consumer idempotency.
- Template rendering.
- Retry/DLQ.

## 12. Acceptance criteria
- Booking confirmation notification sent via at least one channel.

## 13. Coding-agent instructions
Implement notification-service. Consume events. Channel adapters pluggable.
