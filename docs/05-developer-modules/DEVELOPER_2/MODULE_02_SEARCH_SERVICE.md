# Module 02 – Search Service (Dev 2)

## 1. Overview
Read-optimized search over buses/trips. Consumes Operator events to maintain projections. Does not own authoritative bus/route data.

## 2. Business objectives
Fast source/destination/date search with filters, fare comparison, popular routes, search history.

## 3. Scope
Search APIs, filters, projections, search history, popular routes. Out of scope: authoritative bus/route management.

## 4. Functional requirements
FR-02-*.

## 5. Business rules
- Only APPROVED trips appear in search.
- Search results sorted by departure time default.
- Projections eventually consistent (seconds).

## 6. Workflows
### Search
1. GET /search?source&destination&date&filters.
2. Query trip_projections with filters.
3. Return paginated results with fare and seat count from projection. Live availability is fetched from Seat Service on the trip detail page.

## 7. Database design (search_db)

### route_projections
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| route_public_id | UUID unique not null |
| operator_public_id | UUID not null |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| distance_km | NUMERIC(10,2) |
| duration_min | INT |
| active | BOOLEAN not null default true |
| updated_at | TIMESTAMPTZ not null default now() |

### trip_projections
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID unique not null |
| bus_public_id | UUID not null |
| route_public_id | UUID not null |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| travel_date | DATE not null |
| departure_time | TIMESTAMPTZ not null |
| arrival_time | TIMESTAMPTZ not null |
| bus_type | VARCHAR(30) |
| ac | BOOLEAN |
| sleeper | BOOLEAN |
| total_seats | INT not null |
| available_seats | INT not null |
| base_fare | NUMERIC(12,2) not null |
| facilities | JSONB |
| status | VARCHAR(20) not null |
| updated_at | TIMESTAMPTZ not null default now() |

Indexes: (source,destination,travel_date), (source,destination), status, travel_date.

### search_history
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_public_id | UUID null |
| source | VARCHAR(100) |
| destination | VARCHAR(100) |
| travel_date | DATE |
| created_at | TIMESTAMPTZ not null default now() |

### popular_routes
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| source | VARCHAR(100) not null |
| destination | VARCHAR(100) not null |
| search_count | BIGINT not null default 0 |
| booking_count | BIGINT not null default 0 |
| updated_at | TIMESTAMPTZ not null default now() |
Unique (source,destination).

## 8. REST APIs
- GET /api/v1/search/trips
  Query: source, destination, travelDate, returnDate?, ac?, sleeper?, minPrice?, maxPrice?, departureFrom?, departureTo?, page, size, sort.
  Response: paginated trip projections.
- GET /api/v1/search/trips/{tripId}
- GET /api/v1/search/popular-routes
- GET /api/v1/search/history (auth)
- DELETE /api/v1/search/history/{id}

## 9. Kafka
Consumes: BusCreated, BusUpdated, RoutePublished, RouteUpdated, TripPublished, TripUpdated, TripCancelled, FareUpdated.
Producer: none (maybe SearchPerformed analytics).

## 10. Event handling
- Idempotent by eventId.
- Upsert projections.
- TripCancelled -> mark status CANCELLED, remove from default search.
- Duplicate/out-of-order: use occurredAt/updatedAt to ignore older.

## 11. Projection rebuild
- Admin endpoint to rebuild from Operator (via replay events or bulk fetch). Operator Service provides bulk export API for rebuild.

## 12. Cross-service deps
- Operator Service (bulk export for rebuild, trip info).
- Seat Service (live availability on detail page).

## 13. Tests
- Consumer tests with Kafka testcontainers.
- Search query tests.
- Idempotency/out-of-order tests.

## 14. Acceptance criteria
- Search returns approved trips with filters.
- Projections updated within seconds of Operator event.

## 15. Coding-agent instructions
Implement search-service only. Consume events. Do not write authoritative bus data.
