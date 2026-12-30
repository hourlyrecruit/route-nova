# Route Nova – Functional Requirements

Each requirement has an ID. FR-<module>-<number>.

## Module 01 User Service
- FR-01-01 Passenger registration with name, email, mobile.
- FR-01-02 OTP mobile verification.
- FR-01-03 Login and logout.
- FR-01-04 Password reset.
- FR-01-05 Google OAuth 2.0 login.
- FR-01-06 JWT access and refresh tokens.
- FR-01-07 RBAC for four roles.
- FR-01-08 Passenger profile management and saved passenger details.
- FR-01-09 Operator, admin, staff account management.
- FR-01-10 Account status management (active, suspended, pending).
- FR-01-11 JWKS endpoint.
- FR-01-12 Refresh token rotation and revocation.

## Module 02 Search Service
- FR-02-01 Search by source, destination, travel date.
- FR-02-02 One-way and round-trip search.
- FR-02-03 Filters: AC/non-AC, sleeper/seater, departure/arrival time, price range.
- FR-02-04 Fare comparison.
- FR-02-05 Route distance and duration.
- FR-02-06 Popular routes.
- FR-02-07 Recent searches / search history.
- FR-02-08 Read-optimized projections updated via Kafka.

## Module 03 Operator Service
- FR-03-01 Operator registration and verification.
- FR-03-02 Operator approval by admin.
- FR-03-03 Bus registration with images and facilities.
- FR-03-04 Physical seating configuration.
- FR-03-05 Route creation with stops.
- FR-03-06 Boarding and dropping points.
- FR-03-07 Fare configuration.
- FR-03-08 Trip schedules.
- FR-03-09 Bus and trip approval.
- FR-03-10 Operator dashboard APIs.

## Module 04 Seat Service
- FR-04-01 Dynamic seat layout per trip.
- FR-04-02 Seat availability query.
- FR-04-03 Temporary seat locking with expiry.
- FR-04-04 Concurrent booking prevention.
- FR-04-05 Ladies seat preference.
- FR-04-06 Seat price calculation.
- FR-04-07 Seat confirmation and release.
- FR-04-08 Seat reservation history.
- FR-04-09 WebSocket seat updates.

## Module 05 Booking Service
- FR-05-01 Booking creation with ID generation.
- FR-05-02 Passenger information capture.
- FR-05-03 Booking lifecycle and status.
- FR-05-04 Seat reservation references.
- FR-05-05 Boarding/dropping points on booking.
- FR-05-06 QR ticket generation.
- FR-05-07 PDF ticket download.
- FR-05-08 WhatsApp ticket integration.
- FR-05-09 Booking history.
- FR-05-10 Ticket cancellation.
- FR-05-11 Cancellation requests.
- FR-05-12 Ticket validation support.
- FR-05-13 Booking confirmation.
- FR-05-14 Optional accidental travel insurance selection during booking.
- FR-05-15 Travel rating and feedback submission after trip completion.
- FR-05-16 Trip rating summary and feedback listing.

## Module 06 Payment Service
- FR-06-01 UPI, card, net banking payments.
- FR-06-02 Payment order creation.
- FR-06-03 Server-side payment verification.
- FR-06-04 Signed webhook verification.
- FR-06-05 Failed payment handling.
- FR-06-06 Idempotent processing.
- FR-06-07 Refund processing.
- FR-06-08 Cancellation charges.
- FR-06-09 Coupon management.
- FR-06-10 Discount management.
- FR-06-11 Refund transaction history.

## Module 07 Tracking Service
- FR-07-01 Driver GPS updates.
- FR-07-02 Trip start and completion.
- FR-07-03 Current bus location.
- FR-07-04 GPS history.
- FR-07-05 Route visualisation data.
- FR-07-06 ETA calculation.
- FR-07-07 Delay detection.
- FR-07-08 Live location WebSocket broadcast.

## Module 08 Notification Service
- FR-08-01 Booking confirmation notification.
- FR-08-02 Payment success/failure notification.
- FR-08-03 Cancellation notification.
- FR-08-04 Refund notification.
- FR-08-05 Departure reminder.
- FR-08-06 Delay notification.
- FR-08-07 Boarding reminder.
- FR-08-08 Promotional offers.
- FR-08-09 Email, SMS, FCM, WhatsApp channels.
- FR-08-10 Notification history and delivery status.
- FR-08-11 Retry handling.

## Module 09 Admin Analytics
- FR-09-01 Passenger, operator, bus, route counts.
- FR-09-02 Booking reports.
- FR-09-03 Revenue reports.
- FR-09-04 Cancellation reports.
- FR-09-05 Refund reports.
- FR-09-06 Occupancy percentage.
- FR-09-07 Operator performance.
- FR-09-08 Complaints.
- FR-09-09 Suspicious booking patterns.
- FR-09-10 High-demand routes.
- FR-09-11 Additional schedule recommendations.
- FR-09-12 Travel feedback and rating aggregates.

## Module 10 AI Recommendations
- FR-10-01 Bus recommendations by preference.
- FR-10-02 Busy date prediction.
- FR-10-03 Alternative departure suggestions.
- FR-10-04 Route demand estimation.
- FR-10-05 Unusual booking pattern detection.
- FR-10-06 Fare recommendations.
- FR-10-07 Additional bus service recommendations.
