# Module 05 – Booking Service (Dev 4)

**Owner:** Developer 4 (Booking Service). Travel feedback and rating data is owned by Booking Service.

## 1. Overview
Booking lifecycle, passengers, seats references, ticket generation (QR/PDF/WhatsApp), history, cancellation.

## 2. Business objectives
Create pending booking after seat reservation; confirm after payment; generate tickets; handle cancellation.

## 3. Scope
Booking creation, ID generation, passenger info, lifecycle, status, seat refs, boarding/dropping, QR/PDF, history, cancellation, validation support, confirmation. Optional accidental travel insurance. Travel rating and feedback after journey completion.

## 4. Functional requirements
FR-05-*.

## 5. Business rules
- Booking created only with valid active seat reservation.
- Status: PENDING_PAYMENT, CONFIRMED, CANCELLED, EXPIRED, FAILED.
- Cancellation may incur charges per operator policy.
- Ticket generated after confirmation.
- Accidental travel insurance is optional and selected during booking. If selected, insurance amount is added to total amount and recorded on the booking. Insurance is advisory; provider integration is a later stage.
- Travel feedback and rating can be submitted only by the passenger who owns a CONFIRMED booking, and only after the trip is completed. One feedback record per booking.

## 6. Database design (booking_db)

### bookings
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| pnr | VARCHAR(20) unique not null |
| user_public_id | UUID not null |
| trip_public_id | UUID not null |
| reservation_public_id | UUID not null |
| boarding_point | VARCHAR(100) not null |
| dropping_point | VARCHAR(100) not null |
| total_amount | NUMERIC(12,2) not null |
| insurance_opted | BOOLEAN not null default false |
| insurance_amount | NUMERIC(12,2) not null default 0 |
| status | VARCHAR(20) not null default PENDING_PAYMENT |
| idempotency_key | VARCHAR(100) unique |
| expires_at | TIMESTAMPTZ not null |
| confirmed_at | TIMESTAMPTZ null |
| cancelled_at | TIMESTAMPTZ null |
| created_at, updated_at |

### booking_passengers
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| full_name | VARCHAR(200) not null |
| age | INT not null |
| gender | VARCHAR(10) not null |
| seat_number | VARCHAR(10) not null |
| passenger_type | VARCHAR(20) default ADULT |

### booking_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| seat_number | VARCHAR(10) not null |
| price | NUMERIC(12,2) not null |

### travel_feedback
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_id | BIGINT FK bookings(id) unique |
| user_public_id | UUID not null |
| trip_public_id | UUID not null |
| rating | INT not null (1-5) |
| comment | VARCHAR(1000) |
| created_at | TIMESTAMPTZ not null default now() |

### tickets
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| booking_id | BIGINT FK bookings(id) unique |
| qr_code_data | TEXT not null |
| pdf_url | VARCHAR(500) |
| whatsapp_sent_at | TIMESTAMPTZ null |
| created_at |

### cancellations
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| booking_id | BIGINT FK bookings(id) |
| reason | VARCHAR(500) |
| charge_amount | NUMERIC(12,2) not null default 0 |
| refund_amount | NUMERIC(12,2) not null |
| status | VARCHAR(20) not null |
| requested_at | TIMESTAMPTZ not null default now() |
| processed_at | TIMESTAMPTZ null |

## 7. REST APIs
- POST /api/v1/bookings
  Request: { "tripId": "uuid", "reservationId": "uuid", "passengers": [{"name","age","gender","seatNumber"}], "boardingPoint","droppingPoint", "insuranceOpted": boolean, "idempotencyKey": "str" }
  Response 201: booking with status PENDING_PAYMENT.
- POST /api/v1/bookings/{id}/feedback
  Request: { "rating": 1-5, "comment": "str?" }
  Response 201: feedback record.
- GET /api/v1/trips/{tripId}/feedback
  Response: list of ratings and comments.
- GET /api/v1/trips/{tripId}/rating-summary
  Response: { "averageRating": number, "count": number }
- GET /api/v1/admin/feedback
  Response: paginated feedback records (admin only).
- GET /api/v1/admin/feedback/summary?operatorId&routeId
  Response: { "averageRating": number, "count": number } (admin only).
- GET /api/v1/bookings/{id}
- GET /api/v1/bookings (user history)
- POST /api/v1/bookings/{id}/cancel
  Request: { "reason": "str" }
- GET /api/v1/bookings/{id}/ticket
- GET /api/v1/bookings/pnr/{pnr}
- POST /api/v1/staff/tickets/validate
  Request: { "qrPayload": "str" }
  Response: { "valid": true, "bookingId", "passengerName", "seat", "trip", "boardingStatus" }
- POST /api/v1/staff/tickets/{bookingId}/board

## 8. Ticket validation API
- Auth: BUS_STAFF with assignment to trip.
- Checks: signature/QR validity, trip assignment, duplicate scan prevention (boarding status).
- Returns error codes: TICKET_INVALID, TICKET_NOT_FOUND, STAFF_NOT_ASSIGNED, ALREADY_BOARDED, TRIP_MISMATCH.

## 9. QR duplicate scan prevention
- tickets table boarding_status (NOT_BOARDED/BOARDED) + boarded_at + boarded_by_staff_id.
- Update with optimistic lock; second scan returns ALREADY_BOARDED.

## 10. Kafka
Produces: BookingCreated, BookingConfirmed, BookingCancelled, BookingExpired, TravelFeedbackSubmitted.
Consumes: PaymentSucceeded, PaymentFailed, SeatsConfirmed.

## 11. Cross-service deps
- Seat Service (reserve/confirm/release).
- Payment Service (via events).
- Operator Service (trip info, fares).
- User Service (auth).
- Notification (events).

## 12. Tests
- Booking creation with reservation.
- Payment success confirms booking.
- Cancellation flow.
- QR validation + duplicate scan.
- Idempotency.
- Insurance amount included in total.
- Feedback submission and one-per-booking rule.

## 13. Acceptance criteria
- End-to-end booking after payment.
- Ticket downloadable.
- Staff can validate once; duplicate blocked.

## 14. Coding-agent instructions
Implement booking-service. Integrate with Seat and Payment via contracts. Do not implement payment gateway.
