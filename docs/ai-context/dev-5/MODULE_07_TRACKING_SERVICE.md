# Module 07 – Tracking Service (Dev 5)

## 1. Overview
GPS tracking, trip start/completion, current location, history, route visualisation, ETA, delay detection, WebSocket broadcast.

## 2. Business objectives
Live bus tracking for passengers; ETA; delay notifications.

## 3. Scope
Driver GPS updates, trip start/completion, current location, GPS history, route data, ETA, delay detection, live updates.

## 4. Functional requirements
FR-07-*.

## 5. Business rules
- Only assigned driver/staff can update GPS for a trip.
- Trip must be started before location broadcast.
- Delay detection: if actual departure > scheduled by 15 min.

## 6. Database design (tracking_db)

### trips_tracking
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID unique not null |
| bus_public_id | UUID not null |
| status | VARCHAR(20) not null default SCHEDULED |
| started_at | TIMESTAMPTZ null |
| completed_at | TIMESTAMPTZ null |
| created_at, updated_at |

### gps_points
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID not null |
| lat | NUMERIC(10,7) not null |
| lng | NUMERIC(10,7) not null |
| speed_kmh | NUMERIC(6,2) |
| heading | NUMERIC(5,2) |
| recorded_at | TIMESTAMPTZ not null |
| received_at | TIMESTAMPTZ not null default now() |

Index (trip_public_id, recorded_at).

### trip_status_events
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| trip_public_id | UUID not null |
| event_type | VARCHAR(30) not null |
| payload | JSONB |
| occurred_at | TIMESTAMPTZ not null default now() |

## 7. REST APIs
- POST /api/v1/tracking/trips/{tripId}/start
- POST /api/v1/tracking/trips/{tripId}/complete
- POST /api/v1/tracking/trips/{tripId}/location
  Request: { "lat": number, "lng": number, "speedKmh": number, "heading": number, "recordedAt": "..." }
- GET /api/v1/tracking/trips/{tripId}/location
- GET /api/v1/tracking/trips/{tripId}/history?from&to
- GET /api/v1/tracking/trips/{tripId}/eta

## 8. ETA calculation
Simple implementation: remaining distance divided by current average speed. Google Maps Distance Matrix is optional and may be added later. Advanced routing is a later stage.

## 9. Kafka
Produces: TripStarted, TripCompleted, BusLocationUpdated, DelayDetected.
Consumes: TripPublished (create tracking trip), TripCancelled.

## 10. WebSocket
Publish location updates to /topic/tracking/{tripId}.

## 11. Cross-service deps
- Operator Service (route data).
- Notification Service (via events).

## 12. Tests
- GPS update auth.
- Trip start/completion.
- Delay detection.
- WebSocket broadcast.

## 13. Acceptance criteria
- Passenger can view live location and ETA.

## 14. Coding-agent instructions
Implement tracking-service. Secure GPS updates. Broadcast via WebSocket.
