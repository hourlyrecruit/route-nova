# Route Nova – Project Overview

## 1. Project identity

- Project name: Route Nova.
- Project type: Smart online bus booking and travel management platform.
- Delivery model: Web application and mobile application.
- Architecture: Microservices.
- Backend language: Java 25.
- Status: Documentation and architecture planning phase. No business microservice implementation has started.

## 2. Purpose

Route Nova connects passengers, bus operators, administrators and bus staff on one platform. The platform allows passengers to search buses, select seats, pay online, receive tickets, track buses, cancel bookings and get refunds. Operators manage buses, routes, schedules and fares. Administrators manage users, operators, payments, complaints and reports. Bus staff validate tickets and update boarding status.

## 3. Source of requirements

Primary source: two requirement recordings transcribed as PDFs.

- AUD-20261230-WA0005.pdf – full requirement walkthrough.
- Standard recording 1.pdf – shortened walkthrough of the same requirements.

Both recordings describe the same ten modules. Where the two recordings differ in wording, the meaning is the same. No conflicting business requirement was found between them.

## 4. Roles

Four user roles.

1. Passenger – search, book, pay, cancel, track, rate.
2. Bus Operator – add buses, routes, schedules, fares, manage bookings.
3. Administrator – manage users, operators, payments, complaints, reports.
4. Bus Staff – verify tickets, update boarding status, update trip information.

## 5. Modules

Ten modules.

1. User Service – identity, security, JWT, OAuth, OTP, RBAC.
2. Search Service – bus search, filters, read projections.
3. Operator Service – operator, bus, route, trip, fare management.
4. Seat Service – seat layout, inventory, locking, availability.
5. Booking Service – booking lifecycle, tickets, cancellation.
6. Payment Service – payments, refunds, coupons.
7. Tracking Service – GPS, live location, ETA.
8. Notification Service – email, SMS, push, WhatsApp.
9. Admin Analytics – reports, dashboards, fraud detection.
10. AI Recommendations – demand, recommendations, busy dates.

## 6. Confirmed requirements

Confirmed means stated in the requirement recordings.

- Search buses by source, destination and travel date.
- Compare operators, prices and facilities.
- Real-time seat availability.
- Interactive seat selection layout.
- Online booking and payment.
- QR code tickets and PDF download.
- GPS bus tracking.
- Ticket cancellation and refund status.
- SMS, email and push notifications.
- Rating and travel feedback.
- Four user roles.
- OTP mobile verification.
- Google OAuth 2.0 login.
- JWT authentication and RBAC.
- One-way and round-trip search.
- Filters: AC/non-AC, sleeper/seater, departure/arrival time, price range.
- Route distance, popular routes, recent searches.
- Operator registration, verification, bus images, seating capacity, AC/sleeper/seater config, boarding/dropping points, fares, schedules.
- Admin approval before a bus becomes searchable.
- Dynamic seat layout, available/booked/locked seats, ladies seat preference, temporary reservation, lock expiry, concurrent booking prevention.
- Booking ID, passenger info (name, age, WhatsApp, email), cancellation insurance, accidental insurance, free/paid cancellation, seat number, boarding/dropping points, booking confirmation, QR, PDF, WhatsApp integration, booking history, status tracking.
- Bus staff scans QR to validate ticket.
- Payments: UPI, debit/credit cards, net banking, gateway integration, status verification, failed payment handling, refund calculation, cancellation charges, refund history.
- Never confirm booking only because frontend says payment succeeded. Verify server-side.
- Tracking: GPS, real-time location, route visualisation, ETA, boarding point info, delay notifications, trip start/completion, driver app sends GPS periodically, WebSocket updates.
- Notifications: booking confirmation, payment success/failure, cancellation, refund, departure reminder, delay, boarding reminder, promotional offers. Tech: Kafka, FCM, email, SMS.
- Admin: registered passengers, operators, buses, routes, daily/monthly bookings, revenue, cancellation, refund reports, operator performance, popular routes, occupancy %, complaints, fraud detection, high-demand route analysis, schedule recommendations.
- AI: bus recommendations by preference, busy date prediction, alternative departure suggestions, route demand estimation, unusual booking pattern detection, fare recommendations, additional service recommendations using historical demand.
- Tech stack as listed in section 7.

## 7. Proposed technical decisions

These are proposed by the architect, not stated in the recordings. They need approval.

- Java 25 (recording mentions Java 25 or Java 21; Java 25 is chosen per project decision).
- PostgreSQL only. Recording mentions "vector database, Postgre, MySQL Workbench"; MySQL is not adopted. PostgreSQL is the standard.
- No vector database in initial scope. AI module starts with relational historical data and simple models.
- Spring Cloud Gateway instead of Eureka/Kubernetes initially.
- Separate database per service.
- Redis for distributed locks.
- Kafka for async events.
- Flyway for migrations.
- JWT RSA signing with JWKS.
- Razorpay as payment gateway example.

## 8. Business assumptions

- Operators need admin approval before their buses appear in search.
- Seat lock duration is proposed as 10 minutes (not stated; needs approval).
- Cancellation charges are operator-configured percentages (not stated; needs approval).
- Ladies seat preference is operator-configured per seat (not stated; needs approval).
- Refund processing time depends on gateway (typically 5-7 business days).
- AI features start with rule-based and simple ML models after operational data exists.

## 9. Unresolved questions

See docs/08-project-management/OPEN_DECISION_REGISTER.md. Summary:

- Exact seat lock duration.
- Cancellation charge policy and free-cancellation window.
- Whether round-trip booking is one booking or two linked bookings.
- Offline QR validation requirement.
- WhatsApp integration provider.
- Email/SMS providers.
- Whether passengers can choose seats for return trip in round-trip search.
- Refund policy for partial seat cancellation.
- Whether operators can set per-seat pricing.
- AI model hosting and data retention policy.
- Admin roles (super admin vs operator admin).

## 10. Out of scope for initial implementation

- Kubernetes deployment.
- Eureka service discovery.
- Production-grade ML models.
- Real-time chat.
- Loyalty/points system (not mentioned).
- Multi-currency.
- Offline-first mobile.

## 11. Navigation

See docs/README.md.
