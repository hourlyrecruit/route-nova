# API Gateway (Dev 1)

## Responsibilities
- Routing to services.
- JWT validation via JWKS.
- Rate limiting.
- CORS.
- Request logging with correlation ID.
- WebSocket proxy.

## Routes
See docs/03-api-contracts/API_GATEWAY_ROUTES.md.

## Filters
- Auth filter: validate JWT, extract claims, add X-User-Id, X-User-Role headers to downstream.
- Rate limit filter: Redis token bucket per IP/user.
- Correlation ID filter: generate/propagate X-Correlation-Id.

## Security
- Public paths: /api/v1/auth/**, /api/v1/.well-known/**, swagger in dev.
- All other paths require valid JWT.

## Implementation
Spring Cloud Gateway. Reactive. YAML route config. Shared with monorepo.

## Tests
- Route resolution tests.
- Auth filter tests.
- Rate limit tests.
