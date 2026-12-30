# Module 03 – Operator Service (Dev 2)

## 1. Overview
Owns authoritative buses, routes, stops, trips, fares, schedules, approvals.

## 2. Business objectives
Operator registration/verification, bus & trip management, admin approval before searchable.

## 3. Scope
Operator, bus, route, trip, fare, boarding/dropping points, approval, dashboard APIs. Out of scope: search projections (Search Service).

## 4. Functional requirements
FR-03-*.

## 5. Business rules
- Operator must be APPROVED before creating trips.
- Bus must be APPROVED before trips.
- Trip must be APPROVED before appearing in search.
- Physical seats copied to trip_seats when trip published (Seat Service creates inventory via event or sync).

## 6. Database design (operator_db)

### operators
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| user_public_id | UUID not null |
| company_name | VARCHAR(200) not null |
| gst_number | VARCHAR(50) |
| verification_status | VARCHAR(20) not null default PENDING |
| approved_by | UUID null |
| approved_at | TIMESTAMPTZ null |
| created_at, updated_at |

### buses
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| operator_id | BIGINT FK operators(id) |
| registration_number | VARCHAR(50) not null |
| bus_name | VARCHAR(100) |
| bus_type | VARCHAR(30) not null |
| total_seats | INT not null |
| ac | BOOLEAN not null |
| sleeper | BOOLEAN not null |
| status | VARCHAR(20) not null default PENDING_APPROVAL |
| created_at, updated_at |

### bus_images
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| image_url | VARCHAR(500) not null |
| sort_order | INT not null default 0 |

### bus_facilities
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| facility | VARCHAR(50) not null |
Unique (bus_id, facility).

### physical_seats
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| bus_id | BIGINT FK buses(id) |
| seat_number | VARCHAR(10) not null |
| row_no | INT not null |
| col_no | INT not null |
| deck | VARCHAR(10) not null default LOWER |
| seat_type | VARCHAR(20) not null |
| ladies_only | BOOLEAN not null default false |
| price_multiplier | NUMERIC(5,2) not null default 1.00 |
Unique (bus_id, seat_number).

### routes
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| operator_id | BIGINT FK operators(id) |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| distance_km | NUMERIC(10,2) |
| duration_min | INT |
| status | VARCHAR(20) not null default DRAFT |
| created_at, updated_at |

### route_stops
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| route_id | BIGINT FK routes(id) |
| stop_name | VARCHAR(100) not null |
| stop_order | INT not null |
| arrival_offset_min | INT |
| departure_offset_min | INT |
| point_type | VARCHAR(10) not null default BOTH |
Unique (route_id, stop_order).

### boarding/dropping points
Stored as route_stops with point_type (BOARDING, DROPPING, BOTH). No separate tables.

### trips
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| public_id | UUID unique not null |
| bus_id | BIGINT FK buses(id) |
| route_id | BIGINT FK routes(id) |
| operator_id | BIGINT FK operators(id) |
| travel_date | DATE not null |
| departure_time | TIMESTAMPTZ not null |
| arrival_time | TIMESTAMPTZ not null |
| base_fare | NUMERIC(12,2) not null |
| status | VARCHAR(20) not null default DRAFT |
| created_at, updated_at |

### fares (trip-level overrides)
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_id | BIGINT FK trips(id) |
| seat_type | VARCHAR(20) not null |
| fare | NUMERIC(12,2) not null |
Unique (trip_id, seat_type).

## 7. REST APIs
Operators:
- POST /api/v1/operators/register
- GET /api/v1/operators/me
- POST /api/v1/operators/buses
- GET /api/v1/operators/buses
- POST /api/v1/operators/buses/{id}/images
- POST /api/v1/operators/routes
- GET /api/v1/operators/routes
- POST /api/v1/operators/routes/{id}/stops
- POST /api/v1/operators/trips
- GET /api/v1/operators/trips
- PATCH /api/v1/operators/trips/{id}
- GET /api/v1/operators/dashboard

Admin:
- PATCH /api/v1/admin/operators/{id}/approve
- PATCH /api/v1/admin/buses/{id}/approve
- PATCH /api/v1/admin/trips/{id}/approve
- GET /api/v1/admin/operators

Public:
- GET /api/v1/buses/{id}
- GET /api/v1/routes/{id}
- GET /api/v1/trips/{id}

Search rebuild support:
- GET /api/v1/operators/export/trips?updatedAfter= (for Search Service projection rebuild)

## 8. Kafka
Produces: OperatorRegistered, OperatorApproved, BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.
Consumes none.

## 9. Cross-service deps
- User Service (auth).
- Seat Service: when trip published, Seat Service fetches bus physical seats via GET /api/v1/trips/{id}/seats (or the TripPublished event payload) and creates trip_seats. Event triggers the fetch.

## 10. Tests
- CRUD tests.
- Approval workflow tests.
- Event publishing tests.

## 11. Acceptance criteria
- Operator can create bus/route/trip; admin approves; trip appears in search via event.

## 12. Coding-agent instructions
Implement operator-service. Publish events via outbox. Do not create search projections.
