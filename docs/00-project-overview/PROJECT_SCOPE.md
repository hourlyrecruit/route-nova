# Route Nova – Project Scope

## 1. In scope

### Passenger-facing
- Registration, login, logout, password reset, OTP verification, Google OAuth.
- Profile management and saved passenger details.
- Bus search with filters and sorting.
- One-way and round-trip search.
- Seat selection and temporary reservation.
- Booking creation and ticket generation (QR + PDF).
- Online payment and payment status.
- Booking history and status tracking.
- Ticket cancellation and refund status.
- Live bus tracking (WebSocket).
- Notifications (email, SMS, push, WhatsApp).
- Rating and feedback.
- Search history and popular routes.

### Operator-facing
- Operator registration and verification.
- Operator approval workflow.
- Bus registration with images and facilities.
- Physical seating configuration.
- Route creation with stops and boarding/dropping points.
- Fare configuration.
- Trip schedule creation.
- Bus and trip approval.
- Operator dashboard APIs.

### Admin-facing
- User, operator, bus, route management.
- Payment, complaint, report management.
- Analytics: counts, revenue, occupancy, performance, fraud detection.
- High-demand route analysis and schedule recommendations.

### Bus staff-facing
- Staff account creation and activation.
- Assignment to operator, bus and trip.
- QR ticket validation.
- Boarding status updates.
- Trip access restrictions.

### Platform
- API Gateway with routing and auth.
- Microservices with separate databases.
- Kafka eventing, Redis locking, WebSocket real-time.
- Docker Compose local deployment.
- Observability baseline.

## 2. Out of scope (initial)
- Kubernetes.
- Eureka.
- Production ML.
- Multi-currency.
- Offline-first mobile.
- Loyalty program.
- Frontend web application (React.js).
- Frontend mobile application (React Native).
- Frontend UI/UX, components, pages, routing, state management.

Frontend development will happen in separate projects after backend APIs are ready.

## 3. Module ownership
See docs/08-project-management/FIVE_DEVELOPER_ALLOCATION.md.

## 4. Success criteria
- Five developers can implement in parallel using coding-agent prompts.
- All ten modules documented with DB, API, events, tests.
- Booking/payment saga documented.
- Seat locking concurrency spec complete.
