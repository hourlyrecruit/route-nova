# Route Nova – Business Requirements

Source: requirement recordings (PDFs). Confirmed requirements only.

## BR-01 Passenger journey
A passenger can search buses by source, destination and travel date, compare operators/prices/facilities, view real-time seat availability, select seats via interactive layout, book, pay online, download ticket with QR, track bus via GPS, cancel, check refund status, receive notifications, rate journey.

## BR-02 Operator journey
An operator can register and be verified/approved, add buses with images and facilities, configure seating, create routes with stops and boarding/dropping points, set fares, create trip schedules. Buses become searchable only after admin approval.

## BR-03 Admin journey
An admin manages users, operators, payments, complaints, reports. Admin sees counts, revenue, cancellations, refunds, operator performance, popular routes, occupancy, fraud patterns, high-demand routes and schedule recommendations.

## BR-04 Bus staff journey
Bus staff verifies passenger tickets by scanning QR, updates boarding status and trip information. Only staff assigned to the trip may validate.

## BR-05 Seat integrity
No duplicate seat booking. Temporary seat reservation with automatic expiry. Concurrent booking prevention.

## BR-06 Payment integrity
Never confirm booking only because frontend reports payment success. Verify payment server-side via gateway/webhook. Idempotent processing.

## BR-07 Notifications
Automated notifications for booking confirmation, payment success/failure, cancellation, refund, departure reminder, delay, boarding reminder, promotional offers via email, SMS, push, WhatsApp.

## BR-08 Tracking
Live bus tracking via GPS device or driver app, WebSocket broadcast to passengers, ETA, delay detection, trip start/completion.

## BR-09 AI
Recommendations, busy date prediction, alternative departures, demand estimation, unusual pattern detection, fare recommendations.

## BR-10 Multi-channel
Web and mobile (Android/iOS) for passenger, operator, admin.
