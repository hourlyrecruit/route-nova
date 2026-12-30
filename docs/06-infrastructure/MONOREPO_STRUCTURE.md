# Route Nova – Monorepo Structure

```
route-nova/
  pom.xml (parent)
  common-lib/
  services/
    user-service/
    api-gateway/
    search-service/
    operator-service/
    seat-service/
    booking-service/
    payment-service/
    tracking-service/
    notification-service/
    analytics-module/ (owns analytics_db)
    ai-module/ (owns ai_db)
  infra/
    docker-compose.yml
    .env.example
  docs/
```

## Module conventions
- Each service: src/main/java/com/routenova/<service>/, resources, db/migration.
- Admin Analytics and AI Recommendations are separate modules, not nested in operator-service or tracking-service. They own their own code and (for analytics) their own database.
- AI storage database decision (OD-15) resolved: ai-module owns a dedicated ai_db.
- Common lib: DTOs, exceptions, security, event envelopes, Kafka config.
- Maven parent manages versions.

## Frontend scope
- React.js web app and React Native mobile app are out of scope for this repository.
- Frontend folders are not in this repo. Frontend projects are separate and start after backend APIs are ready.
- No frontend code, components, pages, routing or state management here.
- Backend must provide OpenAPI/Swagger docs, auth contracts, error standards, WebSocket contracts, gateway routes, CORS config and API versioning.

## Shared library changes
Require review; version bump.
