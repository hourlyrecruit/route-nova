# Route Nova – API Gateway Routes

Spring Cloud Gateway routes.

| Path prefix | Service | Auth |
|---|---|---|
| /api/v1/auth/** | user-service | public (some) |
| /api/v1/users/** | user-service | JWT |
| /.well-known/jwks.json | user-service | public |
| /api/v1/search/** | search-service | optional JWT |
| /api/v1/operators/** | operator-service | JWT (operator/admin) |
| /api/v1/buses/** | operator-service | mixed |
| /api/v1/routes/** | operator-service | mixed |
| /api/v1/trips/** | operator-service | mixed |
| /api/v1/seats/** | seat-service | JWT |
| /api/v1/bookings/** | booking-service | JWT |
| /api/v1/payments/** | payment-service | JWT (webhook public, signature verified) |
| /api/v1/coupons/** | payment-service | mixed |
| /api/v1/tracking/** | tracking-service | JWT |
| /api/v1/notifications/** | notification-service | JWT |
| /api/v1/recommendations/** | tracking-service (AI module) | mixed |
| /api/v1/admin/** | operator-service / analytics / payment | JWT (admin) |
| /api/v1/staff/** | booking-service / operator-service | JWT (staff) |

WebSocket endpoints: /ws/seats/**, /ws/tracking/**, /ws/notifications/**.

Rate limiting: per user/IP. CORS allow-list configured.
