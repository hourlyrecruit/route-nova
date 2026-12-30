# Route Nova – Security Architecture

## 1. Authentication
- JWT access tokens (short-lived, 15 minutes). Decided (OD-13).
- Refresh tokens (long-lived, proposed 7 days) with rotation and revocation.
- RSA signing (RS256). Private key only in User Service. JWKS endpoint for verification.
- Google OAuth 2.0.
- OTP mobile verification.

## 2. Authorization roles
- SUPER_ADMIN: full platform control, including admin management and system config.
- ADMIN: manage users, operators, payments, complaints, reports.
- OPERATOR_ADMIN: manage own company buses, routes, trips, staff, bookings view.
- BUS_STAFF: validate tickets and update boarding for assigned trips only.
- PASSENGER: search, book, pay, cancel, track, rate.

## 3. Permissions and resource-level authorization
- Operator resources (bus, route, trip) editable only by owning operator or admin.
- Staff actions allowed only for trips assigned to that staff member.
- Passenger booking data visible only to booking owner, operator of the trip, or admin.
- Analytics endpoints restricted to ADMIN and SUPER_ADMIN.

## 4. Passwords
- BCrypt hashing.

## 5. Gateway
- Validates JWT via JWKS.
- Rate limiting.
- CORS allow-list.

## 6. Service-to-service authentication
- Do not use one shared secret header.
- Use service-specific identities with scoped permissions.
- Preferred approach: OAuth 2.0 Client Credentials or short-lived service JWT issued by User Service (or a dedicated auth component).
- Each service has its own client id/secret and allowed scopes (e.g., seat-service can call operator-service read APIs).
- Rotate credentials regularly. Store secrets in a secret manager. Never commit secrets.

## 7. Secrets
- Never committed. .env.example only. Local dev uses .env (gitignored).

## 8. Webhook security
- Razorpay signature verification using webhook secret.

## 9. WebSocket auth
- JWT passed in connection handshake (query or header). Validated before subscription.

## 10. Token lifetimes (proposed, for approval)
- Access token: 15 min.
- Refresh token: 7 days.
- OTP validity: 5 min.
- Seat lock: 10 min.
- Service token: short-lived (proposed 5 min) with rotation.

## 11. Production vs local

### JWT key distribution
- User Service is the only owner of the RSA private key.
- Local development: keypair is auto-generated on startup when JWT_PRIVATE_KEY and JWT_PUBLIC_KEY are empty. Keys can also be provided as base64-encoded PEM via .env.
- Production: provide base64-encoded PEM keys from a secret manager (vault/KMS). Load them through environment variables. Never commit real keys.
- Public key is published through the JWKS endpoint (/api/v1/.well-known/jwks.json) for gateway and service verification.
- Rotate keys by issuing a new key id; keep the old public key available until tokens signed with it expire.

### Token logging
- OTP and password reset tokens are secrets.
- They are logged only when APP_DEV_LOG_SECRETS=true (local development).
- Default is false. Never enable in production.
- Use the application logger, not System.out, when logging is enabled.
