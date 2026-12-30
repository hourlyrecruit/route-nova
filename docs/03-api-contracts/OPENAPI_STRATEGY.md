# Route Nova – OpenAPI Strategy

- Springdoc OpenAPI 3 per service.
- Swagger UI at /swagger-ui.html (dev only, disabled in prod).
- OpenAPI JSON at /v3/api-docs.
- Gateway aggregates docs (optional springdoc aggregator).
- Contract-first for shared DTOs: define in common module, generate.
- CI validates no breaking changes (optional springdoc diff).

## Documentation requirements
Every endpoint documented with summary, params, request/response schemas, status codes, security.
