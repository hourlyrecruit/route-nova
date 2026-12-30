# Route Nova – Database Ownership

| Database | Owner (Dev) | Service / Module |
|---|---|---|
| user_db | Dev 1 | User Service |
| search_db | Dev 2 | Search Service |
| operator_db | Dev 2 | Operator Service |
| analytics_db | Dev 3 | Admin Analytics |
| seat_db | Dev 3 | Seat Service |
| booking_db | Dev 4 | Booking Service |
| payment_db | Dev 4 | Payment Service |
| tracking_db | Dev 5 | Tracking Service (AI storage kept here until a dedicated decision; see OD-15) |
| notification_db | Dev 5 | Notification Service |

Rules:
- Only owning service reads/writes its DB.
- No cross-service DB access.
- Cross-service references use public UUIDs stored as plain columns (no FK constraint).
- Admin Analytics owns analytics_db and consumes Kafka events to build read/reporting models. It does not query other services' databases.
- Admin Analytics is implemented by Developer 3.
- AI storage database is an open architectural decision (OD-15). Until decided, AI tables may live in tracking_db under an `ai` schema owned by Dev 5.
