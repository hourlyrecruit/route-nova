# Route Nova – Microservices Design

## 1. Services

### User Service (user_db) – Dev 1
Identity, auth, JWT, OAuth, OTP, RBAC, JWKS, refresh rotation.

### Search Service (search_db) – Dev 2
Read-optimized search projections. Consumes Operator events. No authoritative bus/route records.

### Operator Service (operator_db) – Dev 2
Authoritative buses, routes, stops, trips, fares, schedules, approvals.

### Seat Service (seat_db) – Dev 3
Seat layout, inventory, locking, availability, WebSocket updates.

### Booking Service (booking_db) – Dev 4
Booking lifecycle, passengers, tickets, QR/PDF, cancellation.

### Payment Service (payment_db) – Dev 4
Razorpay, payment orders/attempts/transactions, webhooks, refunds, coupons.

### Tracking Service (tracking_db) – Dev 5
GPS, trip status, location broadcast, ETA, delay.

### Notification Service (notification_db) – Dev 5
Multi-channel notifications, history, retry, DLQ.

## 2. Additional modules
- Module 09 Admin Analytics backend – Dev 3.
- Module 10 AI Recommendations – Dev 5.

## 3. Service boundaries
Each service owns business logic and DB. Cross-service communication only via REST/Kafka/WebSocket. No DB sharing.

## 4. State machines
Booking and payment saga state machines in BOOKING_PAYMENT_SAGA.md. Seat reservation states in Module 04 doc.
