# 00 - Project Overview

## Contents

- [ROUTE NOVA](#route-nova)
- [Route Nova – Project Overview](#route-nova--project-overview)
- [Route Nova – Project Scope](#route-nova--project-scope)
- [Route Nova – Business Requirements](#route-nova--business-requirements)
- [Route Nova – Functional Requirements](#route-nova--functional-requirements)
- [Route Nova – Non-Functional Requirements](#route-nova--non-functional-requirements)
- [Route Nova – Glossary](#route-nova--glossary)

## ROUTE NOVA

### Master Project Documentation

**Project Type:** Online Bus Booking and Travel Management Platform  
**Architecture:** Microservices Architecture  
**Development Approach:** Backend First  
**Repository Structure:** Monorepo  
**Backend Language:** Java 25  
**Frontend:** React.js and React Native  
**Database:** PostgreSQL  
**Initial Deployment:** Docker Compose

---

## 1. Project Overview

Route Nova is a smart online bus booking and travel management platform designed to simplify the process of searching, comparing, booking and managing bus journeys. The platform aims to provide passengers with a convenient digital experience while helping bus operators manage their vehicles, routes, schedules, fares, reservations and daily operations through dedicated management dashboards.

The platform will connect passengers, bus operators, administrators and bus staff through a centralized digital ecosystem. Passengers will be able to search for available buses based on their source, destination and journey date, compare different operators, view bus facilities, select seats through an interactive seating layout, complete online payments and receive digital tickets containing QR codes. They will also be able to access booking history, manage cancellations and refunds, receive travel notifications and track their buses during active journeys.

Bus operators will have a dedicated management interface through which they can register their organizations, add buses, configure seating arrangements, define routes, boarding and dropping points, set fares and publish trip schedules. Operator-submitted information will go through the required administrative approval process before buses and schedules become available for passenger searches.

Administrators will manage the overall platform, including passenger accounts, operator registrations, bus approvals, schedules, complaints, transactions and platform performance. Bus staff will use authorized accounts to validate passenger tickets by scanning QR codes and updating boarding information.

Route Nova will also incorporate analytics and AI-powered capabilities to help identify travel patterns, understand route demand, improve recommendations and support better operational decisions.

The overall objective is to develop a scalable, secure and reliable online bus booking platform that combines booking management, payment processing, seat reservation, real-time tracking, notifications, administration and intelligent travel recommendations.

## 2. Project Objectives

The primary objectives of Route Nova are:

1. Provide passengers with a convenient online bus search and booking experience.
2. Allow passengers to compare buses, operators, fares and travel schedules.
3. Provide interactive seat selection with real-time availability.
4. Prevent duplicate bookings and concurrent reservation conflicts.
5. Integrate secure online payment processing and refund management.
6. Generate digital tickets with QR-code-based verification.
7. Provide live bus location tracking and estimated arrival information.
8. Give bus operators an independent platform for managing buses, routes and schedules.
9. Allow administrators to monitor and manage platform activities.
10. Automate notifications related to bookings, payments and journeys.
11. Use analytics to understand business performance and route demand.
12. Introduce AI-based recommendations and travel-demand predictions.

## 3. User Roles

The platform will support the following primary user roles.

### 3.1 Passenger

Passengers are the primary customers of the platform. They can create accounts, authenticate themselves, manage personal profiles, search for buses, compare travel options, select seats, make payments, receive tickets, track journeys, cancel bookings and submit feedback.

Passengers will also be able to save frequently used passenger information and access their previous and upcoming bookings.

### 3.2 Bus Operator

Bus operators are responsible for managing their transportation businesses through the platform. They can register their organizations, submit verification information, manage buses, configure seating arrangements, create routes, boarding and dropping points, fares and journey schedules.

Operator activities and submitted information will be subject to the applicable administrative approval process.

### 3.3 Administrator

Administrators manage the platform's overall operations. Their responsibilities include managing users, reviewing operator registrations, approving buses and schedules, monitoring bookings and payments, handling complaints, reviewing reports and monitoring platform performance.

Platform-wide permissions will be restricted to authorized administrative accounts.

### 3.4 Bus Staff

Bus staff are responsible for operational activities during journeys. Authorized staff members can access assigned trip information, scan passenger QR tickets, verify ticket validity and update boarding status.

Staff access will be restricted to their authorized operator and assigned trips.

The administrative hierarchy will distinguish Super Admin, Admin and Operator Admin permissions. Exact provisioning and permission policies will be finalized in the security specifications.

## 4. Project Modules

Route Nova is divided into ten major functional modules. These modules collectively cover the passenger experience, operator management, booking lifecycle, journey operations and intelligent platform capabilities.

### Module 01: User Registration and Authentication

The User Registration and Authentication module manages user identity, account registration, authentication and access control throughout the platform. It provides the foundation for secure access to passenger, operator, administrator and bus staff functionalities.

Passengers and operators will be able to register using their required personal or organizational information. The registration process will include email and mobile number verification using OTP-based authentication. Users will be able to log in, log out, reset forgotten passwords and manage their profiles.

The module will support Google OAuth 2.0 authentication alongside conventional authentication. JWT-based authentication will be used to secure communication between frontend applications and backend services. Role-Based Access Control will ensure that users can access only the resources and operations permitted by their roles.

The service will also manage refresh tokens, token revocation, password hashing, account status and authentication-related security operations.

**Major functionalities:**
- Passenger registration and login.
- Operator registration and authentication.
- Administrative and staff account management.
- Email and mobile OTP verification.
- Google OAuth 2.0 integration.
- JWT access and refresh tokens.
- Password reset and account recovery.
- Role-based access control.
- User profile management.
- Authentication and authorization.

**Responsible Service:** User Service.

### Module 02: Bus Search and Route Management

The Bus Search and Route Management module allows passengers to discover available buses according to their travel requirements.

Passengers will enter their departure location, destination and journey date to retrieve available buses. The search functionality will display relevant information, including bus operator, departure time, estimated arrival time, journey duration, available seats, bus category, facilities and ticket prices.

Users will be able to filter and compare results according to AC or non-AC facilities, sleeper or seater configurations, operator preferences, price ranges and departure timings.

The module will also maintain popular routes and recent search information to improve the passenger experience.

To maintain independent service boundaries, the Search Service will maintain its own read-oriented data projections based on approved bus, route, trip and fare information received from the Operator Service through Kafka events.

**Major functionalities:**
- Search buses by source and destination.
- Search by journey date.
- One-way and round-trip search.
- Operator-based filtering.
- AC and non-AC filtering.
- Sleeper and seater filtering.
- Fare and departure-time filtering.
- Journey duration and arrival information.
- Available-seat information.
- Popular routes.
- Recent search history.

**Responsible Service:** Search Service.

### Module 03: Bus Operator Management

The Bus Operator Management module provides transportation companies with the functionality required to manage their bus operations through the platform.

Operators will be able to register their organizations and submit the required verification information. After completing the registration and approval process, operators can manage their vehicles, seating configurations, routes, boarding points, dropping points, fares and journey schedules.

Each physical bus will have its own vehicle information and seating configuration. Operators can define whether a vehicle is AC or non-AC, sleeper or seater, and specify its seating capacity and available facilities.

Operators can create trip schedules by associating a bus with a route and a particular journey date and time. Administrative approval will control when eligible buses and schedules become publicly searchable.

The module will provide dedicated operator dashboards for monitoring and managing operational activities.

**Major functionalities:**
- Operator registration and verification.
- Operator profile management.
- Bus registration and management.
- Bus image and facility management.
- Seating configuration management.
- Route creation and management.
- Boarding and dropping point management.
- Fare management.
- Trip and schedule management.
- Administrative approval workflow.
- Operator dashboard.

**Responsible Service:** Operator Service.

### Module 04: Interactive Seat Selection and Reservation

The Interactive Seat Selection and Reservation module manages seat availability, temporary reservations and final seat allocation.

Passengers will be able to view the actual seating arrangement of a selected bus and choose their preferred seats before proceeding to payment.

The system will display available, temporarily reserved and confirmed seats using distinguishable visual states. When a passenger selects a seat, the Seat Service will create a temporary reservation so that another passenger cannot reserve the same seat during the active reservation period.

Redis will be used for distributed coordination and temporary seat locking. PostgreSQL will maintain authoritative reservation records and enforce final seat allocation through transactions, constraints and appropriate concurrency-control mechanisms.

For example, if Passenger A temporarily reserves seat A5, Passenger B must not be allowed to reserve the same seat while Passenger A's reservation remains active. If the reservation expires without successful payment, the seat will become available again.

The module will also support applicable seating preferences, including ladies' seat rules where enabled by the operator and approved business policies.

**Major functionalities:**
- Dynamic bus seating layout.
- Real-time seat availability.
- Temporary seat reservation.
- Redis distributed locking.
- Reservation expiration.
- Concurrent booking prevention.
- Seat confirmation after successful payment.
- Seat release after payment failure.
- Seat reservation history.
- Applicable seat preference rules.

**Responsible Service:** Seat Service.

### Module 05: Booking and Ticket Generation

The Booking and Ticket Generation module manages the complete passenger booking lifecycle, from creating a booking request to issuing a confirmed digital ticket.

After selecting seats, passengers will provide the required passenger details, including name, age and relevant contact information. The booking process will also support applicable optional services, such as accidental travel insurance, according to the finalized business policies.

The Booking Service will create a pending booking and coordinate with the Seat Service and Payment Service to complete the reservation process.

After successful payment verification and final seat confirmation, the booking will be marked as confirmed. The platform will generate a digital ticket containing booking details, passenger information, seat allocation, boarding and dropping information and a unique QR code.

Tickets will be accessible through the passenger application and may be delivered through supported communication channels, including email and WhatsApp.

Bus staff will be able to scan the ticket QR code and verify its validity using authorized backend APIs.

**Major functionalities:**
- Booking creation.
- Passenger information management.
- Seat allocation.
- Booking confirmation.
- Unique booking ID generation.
- Digital ticket generation.
- QR code generation.
- PDF ticket generation.
- Booking history.
- Booking cancellation.
- Boarding and dropping information.
- Ticket verification by bus staff.

**Responsible Service:** Booking Service.

### Module 06: Payment and Refund Management

The Payment and Refund Management module handles online financial transactions associated with passenger bookings.

The platform will integrate a supported payment gateway, with Razorpay as the proposed initial provider. Passengers will be able to complete payments using supported methods such as UPI, debit and credit cards and net banking.

The Payment Service will create payment orders, communicate with the payment gateway and independently verify payment results. The platform will not trust frontend payment-success responses as proof of successful transactions.

Signed gateway webhooks and server-side verification will be used to validate payment status, transaction amounts and payment references.

The module will also support promotional coupons, discounts, applicable cancellation charges and refund processing. Refund requests will be tracked through defined processing states, and reconciliation mechanisms will help identify discrepancies between payment records and booking records.

The Booking Service will coordinate the booking lifecycle, while the Payment Service remains the owner of payment transactions and refunds.

**Major functionalities:**
- Payment order creation.
- Razorpay integration.
- UPI, card and net banking payments.
- Payment verification.
- Signed webhook processing.
- Failed payment handling.
- Duplicate transaction prevention.
- Coupon and promotional discount management.
- Cancellation charge calculation.
- Full and partial refunds.
- Refund tracking.
- Payment reconciliation.

**Responsible Service:** Payment Service.

### Module 07: Live Bus Tracking

The Live Bus Tracking module provides passengers with real-time information about the location and journey progress of their booked buses.

During an active trip, the driver's authorized mobile application will periodically collect GPS coordinates and send location updates to the backend. The Tracking Service will process these updates and make relevant information available to authorized passengers and operational users.

Passengers will be able to view the bus location on a map, understand its progress along the journey and access estimated arrival information.

The module will also manage trip status changes, such as trip started, delayed and completed. WebSocket communication will be used to distribute relevant real-time updates to connected clients.

Google Maps or another approved mapping provider will be used for map display and relevant geographical services.

**Major functionalities:**
- GPS location updates.
- Real-time bus location.
- Map-based journey visualization.
- Route progress.
- Estimated arrival time.
- Trip start and completion status.
- Delay information.
- Real-time WebSocket updates.
- Authorized tracking access.
- Trip location history.

**Responsible Service:** Tracking Service.

### Module 08: Notification Management

The Notification Management module provides automated communication between the platform and its users.

Passengers, operators and staff will receive notifications related to important platform activities. These may include account registration, booking confirmation, payment success or failure, booking cancellation, refund status, journey reminders and bus delays.

The platform will use Apache Kafka to process notification-related events asynchronously. The Notification Service will consume relevant events and deliver messages through configured communication providers.

Firebase Cloud Messaging will support mobile push notifications. Email and SMS providers will handle other communication requirements. WhatsApp integration will support approved ticket-delivery and communication workflows.

The module will maintain notification records, delivery attempts, templates and user notification preferences.

**Major functionalities:**
- Booking confirmation notifications.
- Payment notifications.
- Cancellation and refund notifications.
- Journey reminders.
- Boarding reminders.
- Bus delay notifications.
- Email notifications.
- SMS notifications.
- Push notifications through FCM.
- WhatsApp ticket delivery.
- Notification history.
- Delivery retries and failure tracking.

**Responsible Service:** Notification Service.

### Module 09: Admin Dashboard and Analytics

The Admin Dashboard and Analytics module provides administrators with centralized visibility into platform operations and business performance.

The dashboard will present information about registered passengers, operators, buses, routes, bookings, payments and journeys. Administrators will be able to monitor booking trends, revenue, cancellations, refunds, operator performance and route popularity.

The analytics functionality will help identify high-demand routes, occupancy patterns, travel trends and operational performance. These insights can support better business planning and help operators understand demand across different routes and travel periods.

The analytics module will maintain its own reporting and read-model data. It will receive relevant information through Kafka events instead of directly querying other microservices' databases.

**Major functionalities:**
- Passenger statistics.
- Operator statistics.
- Bus and route statistics.
- Daily and monthly booking reports.
- Revenue reports.
- Cancellation and refund reports.
- Operator performance analysis.
- Route popularity analysis.
- Seat occupancy analysis.
- Complaint monitoring.
- Booking anomaly indicators.
- Demand and operational analytics.

**Responsible Developer:** Developer 2.

**Implementation:** Admin Analytics module using its own reporting data store, with `analytics_db` proposed as its database.

### Module 10: AI-Powered Smart Travel Recommendations

The AI-Powered Smart Travel Recommendations module introduces intelligent capabilities to improve passenger recommendations and support platform decision-making.

The system will analyze approved historical information, including search patterns, booking activity, route demand, travel dates and other relevant operational information.

Based on available data, the platform can recommend suitable buses and alternative departure times, identify potentially busy travel dates, estimate route demand and provide useful travel suggestions.

The AI capabilities may also help identify unusual booking patterns and support fare-related recommendations for operators. Any pricing suggestions will initially be advisory rather than automatically changing published fares.

The module will be developed progressively according to available data quality, model evaluation results and business requirements. It will not claim prediction accuracy without proper validation.

**Major functionalities:**
- Personalized bus recommendations.
- Alternative departure suggestions.
- Travel-date demand prediction.
- Route-demand forecasting.
- Travel pattern analysis.
- Unusual booking pattern detection.
- Fare recommendation support.
- Additional travel-service recommendations.

**Responsible Developer:** Developer 5.

**Implementation:** AI recommendation capabilities integrated with the platform. Final model architecture and persistent storage decisions will be determined during detailed technical design.

## 5. System Architecture

Route Nova will follow a microservices architecture in which major business capabilities are implemented as independently manageable backend services.

Each service will have its own business responsibility, database ownership, API contracts and development lifecycle. Services will communicate through REST APIs for synchronous operations and Apache Kafka for asynchronous event-driven communication.

WebSocket communication will be used for real-time functionality, particularly seat availability updates and live bus tracking.

The project will use a monorepo structure so that all backend services, frontend applications, infrastructure configurations and technical documentation can be maintained within one repository.

Although the codebase will be maintained together, individual backend services will remain independently buildable and deployable.

### 5.1 Core Microservices

The initial backend architecture will contain eight core business microservices:

1. User Service
2. Search Service
3. Operator Service
4. Seat Service
5. Booking Service
6. Payment Service
7. Tracking Service
8. Notification Service

Admin Analytics and AI Recommendations will be additional functional modules owned by Developers 2 and 5 respectively.

### 5.2 API Gateway

Spring Cloud Gateway will serve as the single entry point for frontend applications accessing backend APIs.

The gateway will route incoming requests to the appropriate microservices and provide centralized routing, cross-cutting request handling and security integration.

It will also support the routing of real-time WebSocket connections where required.

### 5.3 Database Architecture

PostgreSQL will be the primary relational database.

Each microservice will own and manage its database. Services will not directly access databases belonging to other services, and cross-service foreign keys will not be used.

For local development, multiple logical PostgreSQL databases may run within a single PostgreSQL container.

The ten databases are:

- `user_db`
- `search_db`
- `operator_db`
- `seat_db`
- `booking_db`
- `payment_db`
- `tracking_db`
- `notification_db`
- `analytics_db` (approved, owned by Dev 3)
- `ai_db` (approved, owned by Dev 5, OD-15)

### 5.4 Booking and Payment Coordination

The booking process requires coordination between Seat Service, Booking Service and Payment Service.

Booking Service will orchestrate the overall booking workflow. Seat Service will manage seat reservations, and Payment Service will manage gateway transactions and refunds.

The Saga pattern will be used to coordinate distributed operations and handle failures through compensating actions.

Transactional outbox, idempotency keys, consumer deduplication, retry mechanisms and dead-letter queues will help improve reliability.

Redis will provide distributed coordination for temporary seat reservations, while PostgreSQL will remain the authoritative source for confirmed seat allocations.

## 6. Technologies and Technology Stack

### 6.1 Backend Technologies

| Technology | Purpose |
|---|---|
| Java 25 | Primary backend programming language |
| Spring Boot 3.x | Backend application development |
| Spring Cloud Gateway | Centralized API gateway |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database access |
| Hibernate | ORM implementation |
| Maven | Dependency and build management |
| Spring Web | REST API development |
| Bean Validation | Request validation |
| Flyway | Database schema migrations |
| Spring Actuator | Health checks and application monitoring |
| Micrometer | Application metrics |

### 6.2 Frontend Technologies

| Technology | Purpose |
|---|---|
| React.js | Web application development |
| TypeScript | Type-safe frontend development |
| Redux Toolkit | Global application state management |
| React Router | Frontend navigation |
| Material UI or Tailwind CSS | User interface and styling |
| Axios or Fetch API | Backend API communication |
| React Native | Android and iOS mobile applications |
| Google Maps integration | Map display and location visualization |

The web application will support passenger, operator and administrative interfaces. The mobile application will support relevant passenger and operational workflows.

### 6.3 Database and Storage

| Technology | Purpose |
|---|---|
| PostgreSQL | Relational database |
| Redis | Temporary seat locks, caching and coordination |
| Object Storage | Bus images, generated tickets and other media |
| Flyway | Version-controlled database migrations |

The object storage provider will be finalized separately. The architecture will allow an S3-compatible storage solution.

### 6.4 Messaging and Real-Time Communication

| Technology | Purpose |
|---|---|
| Apache Kafka | Asynchronous event communication |
| WebSocket | Live seat availability and bus tracking updates |
| Redis | Distributed locks and temporary state |

Kafka will support event communication between services without requiring every operation to depend on synchronous service-to-service calls.

### 6.5 Authentication and Security

| Technology | Purpose |
|---|---|
| JWT | Token-based authentication |
| RSA | Asymmetric JWT signing |
| JWKS | Public-key distribution and verification |
| OAuth 2.0 | Google authentication and service authorization patterns |
| Spring Security | Security enforcement |
| RBAC | Role-based access control |
| BCrypt or Argon2 | Password hashing |

Services will apply their own authorization checks rather than relying exclusively on the API Gateway.

### 6.6 External Integrations

| Integration | Purpose |
|---|---|
| Razorpay | Payment processing |
| Firebase Cloud Messaging | Mobile push notifications |
| Email provider | Email communication |
| SMS provider | OTP and SMS notifications |
| WhatsApp provider | Digital ticket delivery and notifications |
| Google Maps | Map visualization and geographical services |

Provider selection and production credentials will be finalized before the relevant integrations are implemented.

### 6.7 DevOps and Deployment

| Technology | Purpose |
|---|---|
| Docker | Containerization |
| Docker Compose | Initial local environment and deployment |
| Git | Source-code version control |
| GitHub | Repository hosting and collaboration |
| GitHub Actions | CI/CD automation |
| Maven | Build and packaging |
| Environment Variables | Runtime configuration |
| `.env.example` | Configuration template |

The initial development environment will use Docker Compose to run PostgreSQL, Redis, Kafka and the required backend services.

Production deployment architecture will be defined separately.

### 6.8 Testing and Quality Assurance

| Technology | Purpose |
|---|---|
| JUnit 5 | Java unit testing |
| Mockito | Mocking dependencies |
| Testcontainers | Integration testing with real infrastructure |
| Postman | REST API testing |
| Spring Cloud Contract | Service contract testing, if adopted |
| Jest | Frontend testing |
| React Testing Library | React component testing |
| k6 | Performance and load testing |

Testing will cover service-level functionality, security, concurrency, API contracts, event processing, payment workflows and end-to-end booking scenarios.

### 6.9 Logging and Monitoring

The platform will use structured application logging and monitoring to support operational visibility.

The proposed observability stack includes:

- SLF4J and Logback for application logging.
- Spring Boot Actuator for health and operational endpoints.
- Micrometer for metrics.
- OpenTelemetry for distributed tracing.
- Prometheus for metrics collection.
- Grafana for dashboards and monitoring.

Correlation IDs will be propagated across service requests and Kafka events to help trace complete business workflows.

## 7. Communication Architecture

Route Nova will use three primary communication mechanisms.

**REST APIs:** Used for synchronous communication, such as searching buses, retrieving passenger profiles, creating bookings and requesting payment orders.

**Apache Kafka:** Used for asynchronous business events, such as operator approvals, trip publication, payment success, booking confirmation, refunds and notification processing.

**WebSocket:** Used for real-time updates, such as temporary seat availability changes and GPS location updates.

The communication mechanism will be selected according to business requirements rather than using synchronous REST for every service interaction.

## 8. Booking Lifecycle

The complete booking lifecycle will involve multiple services.

1. Passenger searches for available buses.
2. Passenger selects a bus and views its seating arrangement.
3. Passenger selects seats.
4. Seat Service validates availability and creates temporary reservations.
5. Booking Service creates a pending booking.
6. Payment Service creates an order with the payment gateway.
7. Passenger completes payment.
8. Payment Service verifies the payment through trusted gateway responses or signed webhooks.
9. Payment Service publishes the payment result through Kafka.
10. Booking Service processes the payment event.
11. Booking Service requests final seat confirmation.
12. Seat Service confirms the reservation if it remains valid.
13. Booking Service marks the booking as confirmed.
14. Ticket generation produces the QR code and PDF.
15. Notification Service sends the booking confirmation.

If payment succeeds but the seat cannot be confirmed, the platform must follow an explicit recovery or refund process. It must never silently confirm a booking without a valid seat allocation.

## 9. Database Design Principles

The platform will follow the database-per-service principle.

Each service will maintain its own tables, repositories, entities and migration history.

Common database standards will include:

- BIGINT identity-based internal primary keys.
- UUIDs for externally exposed resource identifiers where appropriate.
- Numeric data types for monetary values.
- UTC-based timestamp storage using TIMESTAMPTZ.
- Appropriate indexes and unique constraints.
- Foreign keys only within the owning service database.
- Flyway-based version-controlled schema migrations.
- Audit information for important business operations.
- Transactions for critical state changes.

No service will directly read or modify another service's database.

## 10. Security Architecture

Security will be implemented at both the API Gateway and individual microservice levels.

JWT access tokens will be signed using RSA private keys and verified using corresponding public keys. JWKS will provide a mechanism for services to obtain the public keys required for token verification.

Spring Security will enforce role-based and resource-level authorization.

Operator users will only be able to manage resources belonging to their authorized organization. Bus staff will only be able to validate tickets for their assigned trips.

Payment webhooks will require signature verification, and all sensitive credentials will be managed outside source control.

The system will also implement input validation, secure password hashing, token revocation, rate limiting where appropriate and audit logging for sensitive operations.

## 11. Developer Allocation

The initial backend development work will be distributed among five developers.

| Developer | Assigned modules and responsibilities |
|---|---|
| Developer 1 | Module 01 – User Service, API Gateway and security infrastructure |
| Developer 2 | Modules 02 and 03 – Search Service and Operator Service |
| Developer 3 | Module 04 – Seat Service and reservation management; Module 09 – Admin Analytics |
| Developer 4 | Modules 05 and 06 – Booking Service and Payment Service |
| Developer 5 | Modules 07 and 08 – Tracking and Notification Services; Module 10 – AI Recommendations |

Each developer will receive detailed technical documentation containing functional requirements, database design, APIs, event contracts, security requirements, workflows and testing criteria.

The five-developer allocation currently describes backend ownership. Full web and mobile frontend implementation will require a separately defined workstream and resource allocation.

## 12. Development Approach

Development will follow a backend-first approach.

The first stage will establish shared infrastructure, database configuration, authentication, API Gateway and common API and event standards.

The next stage will implement the business services according to their dependencies. Database migrations, REST contracts, Kafka events and service security will be defined before dependent services are integrated.

After the backend APIs and contracts are stable, frontend applications will be developed and integrated with the backend through the API Gateway.

Testing will take place continuously, including unit testing, integration testing, contract testing, security testing and end-to-end business workflow testing.

## 13. Reliability and Scalability

Route Nova will be designed to handle concurrent passenger activity, particularly during seat selection and payment processing.

The platform will use database transactions, unique constraints, Redis coordination and idempotent processing to prevent duplicate bookings and inconsistent payment outcomes.

Kafka will help decouple asynchronous operations and support retry mechanisms when dependent services are temporarily unavailable.

Services will expose health checks and metrics to support monitoring and operational troubleshooting.

Each microservice will be independently buildable and deployable, allowing future scaling according to workload requirements.

## 14. Future Enhancement Possibilities

The architecture will allow future expansion, subject to business requirements and technical evaluation.

Potential enhancements include:

- Advanced travel-demand forecasting.
- More sophisticated personalized recommendations.
- Multi-language support.
- Additional payment providers.
- Advanced operator performance dashboards.
- Improved fraud and anomaly detection.
- More detailed route optimization.
- Automated operational reporting.
- Expanded mobile functionality.
- Production-grade cloud deployment and autoscaling.

These enhancements are not all part of the initial implementation scope.

## 15. Conclusion

Route Nova is planned as a comprehensive online bus booking and travel management platform that connects passengers, bus operators, administrators and bus staff through a centralized digital system.

The platform combines ten functional modules covering identity management, bus search, operator operations, seat reservations, bookings, payments, live tracking, notifications, administration and AI-powered recommendations.

Its backend will use Java 25, Spring Boot and a microservices architecture, supported by PostgreSQL, Redis, Apache Kafka and WebSocket communication. React.js and React Native will provide the web and mobile experiences.

The project will initially follow a monorepo and Docker Compose-based development approach, with independent service database ownership and clearly defined service contracts.

The objective is to build a maintainable, secure, scalable and reliable platform that can support the complete bus travel lifecycle, from discovering a bus to completing a journey.

---

**Document Classification:** Master Project Overview  
**Document Status:** Baseline Project Documentation – Subject to approved detailed technical specifications and open business decisions.

## Route Nova – Project Overview

### 1. Project identity

- Project name: Route Nova.
- Project type: Smart online bus booking and travel management platform.
- Delivery model: Web application and mobile application.
- Architecture: Microservices.
- Backend language: Java 25.
- Status: Documentation and architecture planning phase. No business microservice implementation has started.

### 2. Purpose

Route Nova connects passengers, bus operators, administrators and bus staff on one platform. The platform allows passengers to search buses, select seats, pay online, receive tickets, track buses, cancel bookings and get refunds. Operators manage buses, routes, schedules and fares. Administrators manage users, operators, payments, complaints and reports. Bus staff validate tickets and update boarding status.

### 3. Source of requirements

Primary source: two requirement recordings transcribed as PDFs.

- AUD-20261230-WA0005.pdf – full requirement walkthrough.
- Standard recording 1.pdf – shortened walkthrough of the same requirements.

Both recordings describe the same ten modules. Where the two recordings differ in wording, the meaning is the same. No conflicting business requirement was found between them.

### 4. Roles

Four user roles.

1. Passenger – search, book, pay, cancel, track, rate.
2. Bus Operator – add buses, routes, schedules, fares, manage bookings.
3. Administrator – manage users, operators, payments, complaints, reports.
4. Bus Staff – verify tickets, update boarding status, update trip information.

### 5. Modules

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

### 6. Confirmed requirements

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

### 7. Proposed technical decisions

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

### 8. Business assumptions

- Operators need admin approval before their buses appear in search.
- Seat lock duration is 10 minutes (approved, OD-01).
- Cancellation charges are operator-configured percentages (approved, OD-02).
- Ladies seat preference is operator-configured per seat (approved, OD-09).
- Refund processing time depends on gateway (typically 5-7 business days).
- AI features start with rule-based and simple ML models after operational data exists.

### 9. Unresolved questions

See `docs/08-project-management.md` (Open Decision Register). Summary:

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

### 10. Out of scope for initial implementation

- Kubernetes deployment.
- Eureka service discovery.
- Production-grade ML models.
- Real-time chat.
- Loyalty/points system (not mentioned).
- Multi-currency.
- Offline-first mobile.

### 11. Navigation

See docs/README.md.

## Route Nova – Project Scope

### 1. In scope

#### Passenger-facing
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

#### Operator-facing
- Operator registration and verification.
- Operator approval workflow.
- Bus registration with images and facilities.
- Physical seating configuration.
- Route creation with stops and boarding/dropping points.
- Fare configuration.
- Trip schedule creation.
- Bus and trip approval.
- Operator dashboard APIs.

#### Admin-facing
- User, operator, bus, route management.
- Payment, complaint, report management.
- Analytics: counts, revenue, occupancy, performance, fraud detection.
- High-demand route analysis and schedule recommendations.

#### Bus staff-facing
- Staff account creation and activation.
- Assignment to operator, bus and trip.
- QR ticket validation.
- Boarding status updates.
- Trip access restrictions.

#### Platform
- API Gateway with routing and auth.
- Microservices with separate databases.
- Kafka eventing, Redis locking, WebSocket real-time.
- Docker Compose local deployment.
- Observability baseline.

### 2. Out of scope (initial)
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

### 3. Module ownership
See `docs/08-project-management.md` (Five Developer Allocation).

### 4. Success criteria
- Five developers can implement in parallel using coding-agent prompts.
- All ten modules documented with DB, API, events, tests.
- Booking/payment saga documented.
- Seat locking concurrency spec complete.

## Route Nova – Business Requirements

Source: requirement recordings (PDFs). Confirmed requirements only.

### BR-01 Passenger journey
A passenger can search buses by source, destination and travel date, compare operators/prices/facilities, view real-time seat availability, select seats via interactive layout, book, pay online, download ticket with QR, track bus via GPS, cancel, check refund status, receive notifications, rate journey.

### BR-02 Operator journey
An operator can register and be verified/approved, add buses with images and facilities, configure seating, create routes with stops and boarding/dropping points, set fares, create trip schedules. Buses become searchable only after admin approval.

### BR-03 Admin journey
An admin manages users, operators, payments, complaints, reports. Admin sees counts, revenue, cancellations, refunds, operator performance, popular routes, occupancy, fraud patterns, high-demand routes and schedule recommendations.

### BR-04 Bus staff journey
Bus staff verifies passenger tickets by scanning QR, updates boarding status and trip information. Only staff assigned to the trip may validate.

### BR-05 Seat integrity
No duplicate seat booking. Temporary seat reservation with automatic expiry. Concurrent booking prevention.

### BR-06 Payment integrity
Never confirm booking only because frontend reports payment success. Verify payment server-side via gateway/webhook. Idempotent processing.

### BR-07 Notifications
Automated notifications for booking confirmation, payment success/failure, cancellation, refund, departure reminder, delay, boarding reminder, promotional offers via email, SMS, push, WhatsApp.

### BR-08 Tracking
Live bus tracking via GPS device or driver app, WebSocket broadcast to passengers, ETA, delay detection, trip start/completion.

### BR-09 AI
Recommendations, busy date prediction, alternative departures, demand estimation, unusual pattern detection, fare recommendations.

### BR-10 Multi-channel
Web and mobile (Android/iOS) for passenger, operator, admin.

## Route Nova – Functional Requirements

Each requirement has an ID. FR-<module>-<number>.

### Module 01 User Service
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

### Module 02 Search Service
- FR-02-01 Search by source, destination, travel date.
- FR-02-02 One-way and round-trip search.
- FR-02-03 Filters: AC/non-AC, sleeper/seater, departure/arrival time, price range.
- FR-02-04 Fare comparison.
- FR-02-05 Route distance and duration.
- FR-02-06 Popular routes.
- FR-02-07 Recent searches / search history.
- FR-02-08 Read-optimized projections updated via Kafka.

### Module 03 Operator Service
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

### Module 04 Seat Service
- FR-04-01 Dynamic seat layout per trip.
- FR-04-02 Seat availability query.
- FR-04-03 Temporary seat locking with expiry.
- FR-04-04 Concurrent booking prevention.
- FR-04-05 Ladies seat preference.
- FR-04-06 Seat price calculation.
- FR-04-07 Seat confirmation and release.
- FR-04-08 Seat reservation history.
- FR-04-09 WebSocket seat updates.

### Module 05 Booking Service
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

### Module 06 Payment Service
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

### Module 07 Tracking Service
- FR-07-01 Driver GPS updates.
- FR-07-02 Trip start and completion.
- FR-07-03 Current bus location.
- FR-07-04 GPS history.
- FR-07-05 Route visualisation data.
- FR-07-06 ETA calculation.
- FR-07-07 Delay detection.
- FR-07-08 Live location WebSocket broadcast.

### Module 08 Notification Service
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

### Module 09 Admin Analytics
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

### Module 10 AI Recommendations
- FR-10-01 Bus recommendations by preference.
- FR-10-02 Busy date prediction.
- FR-10-03 Alternative departure suggestions.
- FR-10-04 Route demand estimation.
- FR-10-05 Unusual booking pattern detection.
- FR-10-06 Fare recommendations.
- FR-10-07 Additional bus service recommendations.

## Route Nova – Non-Functional Requirements

### NFR-01 Performance
- Search response under 2 seconds for typical queries.
- Seat lock acquisition under 200 ms.
- Payment webhook processing under 5 seconds.

### NFR-02 Availability
- 99.9% target for booking and payment paths (aspirational; not measured initially).

### NFR-03 Concurrency
- No duplicate seat booking under concurrent requests.
- Idempotent payment processing.

### NFR-04 Security
- JWT RSA signing, refresh rotation, RBAC, resource-level authorization, webhook signature verification, secret management, CORS, rate limiting, WebSocket auth.

### NFR-05 Scalability
- Horizontally scalable stateless services.
- Redis and Kafka support scale-out.

### NFR-06 Observability
- Structured JSON logs, correlation IDs, tracing, metrics, health checks.

### NFR-07 Data integrity
- Separate DB per service, no cross-service DB access, no cross-service FKs.

### NFR-08 Auditability
- Audit columns on mutable entities.

### NFR-09 Maintainability
- Flyway migrations, OpenAPI docs, contract tests.

### NFR-10 Privacy
- PII handling, minimal data in events, data retention policy (to be defined).

## Route Nova – Glossary

- Passenger: end user who books travel.
- Bus Operator: company managing buses/routes/trips.
- Administrator: platform operator with full control.
- Bus Staff: employee who validates tickets and updates boarding.
- Trip: scheduled journey of a bus on a date.
- Physical Bus: vehicle identity and seating config.
- Trip Seat: seat instance for a specific trip.
- Seat Lock: temporary reservation with expiry.
- Reservation: confirmed seat allocation after payment.
- Booking: passenger travel reservation aggregate.
- PNR/Booking ID: unique booking reference.
- Saga: distributed transaction with compensating actions.
- Outbox: table for reliable event publishing.
- Projection: denormalized read model in Search Service.
- JWKS: JSON Web Key Set endpoint for JWT verification.
- DLQ: dead-letter queue for failed events.
