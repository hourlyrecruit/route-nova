# Module 10 – AI Recommendations (Dev 5)

## 1. Overview
AI-powered travel recommendations: bus recommendations, busy date prediction, alternative departures, demand estimation, unusual booking patterns, fare recommendations, additional service recommendations.

## 2. Business objectives
Improve passenger experience and operator revenue through data-driven suggestions.

## 3. Scope
Recommendation APIs, demand analytics, simple models first. Advanced ML later.

## 4. Functional requirements
FR-10-*.

## 5. Source data
- Historical bookings, searches, trips, occupancy, fares.
- Collected via Kafka events into analytics tables.

## 6. Data ownership
Dev 5 owns AI module. AI storage database is an open architectural decision (see OPEN_DECISION_REGISTER OD-15). Do not create ai_db yet. Until decided, AI tables may live in tracking_db under an `ai` schema owned by Dev 5. AI consumes Kafka events and analytics data; it does not access other services' databases.

## 7. Prediction approach
Initial: rule-based and statistical (moving averages, top routes, busy date by historical occupancy). Advanced ML (regression/forecasting) as later stage. No accuracy claims.

## 8. Fallback behaviour
If insufficient data, return popular routes / no recommendation. Never fail booking flow.

## 9. Privacy
Aggregate only; no PII in model inputs beyond user preferences (with consent).

## 10. REST APIs
- GET /api/v1/recommendations/buses?userId&source&destination&date
- GET /api/v1/recommendations/busy-dates?routeId
- GET /api/v1/recommendations/alternative-departures?tripId
- GET /api/v1/admin/recommendations/demand?routeId
- GET /api/v1/admin/recommendations/fare?routeId
- GET /api/v1/admin/recommendations/additional-services

## 11. Implementation stages
Stage 1: rule-based recommendations from aggregated data.
Stage 2: statistical demand estimation.
Stage 3: ML models (future).

## 12. Tests
- Recommendation logic unit tests.
- Empty data fallback tests.

## 13. Acceptance criteria
- Returns recommendations or graceful fallback.

## 14. Coding-agent instructions
Implement AI module within Dev 5 scope. Start simple. Do not block booking.
