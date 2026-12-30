# Module 09 – Admin Analytics (Dev 3)

## 1. Overview
Backend analytics for admin dashboard. Consumes events from all services. Provides reports.

## 2. Business objectives
Counts, revenue, occupancy, performance, fraud detection, high-demand routes, schedule recommendations.

## 3. Scope
Analytics APIs and data aggregation. Implemented as a separate `analytics` module in the monorepo with its own database `analytics_db` (owned by Dev 3). It consumes Kafka events and maintains read/reporting models. It does not access other services' databases.

## 4. Functional requirements
FR-09-*.

## 5. Data sources
- Booking events, Payment events, Tracking events, Operator data, User counts.

## 6. Analytics storage
Tables in analytics_db:
- daily_booking_stats (date, route, bookings, revenue, cancellations)
- operator_performance (operator_id, period, bookings, revenue, avg_occupancy, cancellations)
- route_demand (source, destination, period, search_count, booking_count)
- suspicious_booking_patterns (user_id, pattern, detected_at)
- travel_feedback_stats (operator_id, route_id, period, avg_rating, count)

## 7. REST APIs
- GET /api/v1/admin/analytics/overview
- GET /api/v1/admin/analytics/bookings?from&to&groupBy
- GET /api/v1/admin/analytics/revenue?from&to&groupBy
- GET /api/v1/admin/analytics/occupancy?routeId
- GET /api/v1/admin/analytics/operators/{id}/performance
- GET /api/v1/admin/analytics/high-demand-routes
- GET /api/v1/admin/analytics/suspicious-bookings
- GET /api/v1/admin/analytics/complaints (complaints data source to be defined)
- GET /api/v1/admin/analytics/feedback/summary?operatorId&routeId
- GET /api/v1/admin/analytics/feedback/trends?from&to

## 8. Implementation approach
Start with SQL aggregations over replicated projection tables populated by Kafka consumers. Advanced ML later.

## 9. Tests
- Aggregation tests.
- Event consumer tests.

## 10. Acceptance criteria
- Dashboard endpoints return correct aggregates from sample data.

## 11. Coding-agent instructions
Implement analytics within Dev 3 scope. Consume events idempotently.
