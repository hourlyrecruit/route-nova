# Module 01 – User Service (Dev 1)

## 1. Overview
Owns identity, authentication, authorization, profiles, tokens.

## 2. Business objectives
Secure registration/login for all four roles. JWT/OAuth/OTP. RBAC.

## 3. Scope
Registration, OTP, login/logout, password reset, Google OAuth, JWT access/refresh, RBAC, profiles, JWKS, account status.

## 4. Out of scope
Business data of other services.

## 5. Roles & permissions
- SUPER_ADMIN: full platform control.
- ADMIN: manage users, operators, payments, complaints, reports.
- OPERATOR_ADMIN: manage own company buses, routes, trips, staff.
- BUS_STAFF: validate tickets and update boarding for assigned trips.
- PASSENGER: search, book, pay, cancel, track, rate.

RBAC enforced at gateway and service level. Resource-level checks required.

## 6. Functional requirements
See FUNCTIONAL_REQUIREMENTS.md FR-01-*.

## 7. Business rules
- Email and mobile unique.
- OTP expires in 5 min (proposed).
- Refresh token rotation on each refresh; old token revoked.
- Account statuses: PENDING, ACTIVE, SUSPENDED, DELETED.

## 8. Workflows
### Registration
1. POST /auth/register with name,email,mobile,password,role.
2. Send OTP to mobile.
3. POST /auth/verify-otp.
4. Account ACTIVE.

### Login
1. POST /auth/login.
2. Validate credentials.
3. Issue access + refresh tokens.

### Google OAuth
1. Frontend gets Google id_token.
2. POST /auth/oauth/google.
3. Verify with Google, create/link user, issue tokens.

### Password reset
1. POST /auth/forgot-password (email/mobile).
2. Send reset token.
3. POST /auth/reset-password.

## 9. Database design (user_db)

### users
| Column | Type | PK | FK | Null | Default | Unique | Check | Desc |
|---|---|---|---|---|---|---|---|---|
| id | BIGINT | PK |  | no | identity |  |  | internal |
| public_id | UUID |  |  | no | gen_random_uuid() | yes |  | external |
| email | VARCHAR(255) |  |  | no |  | yes |  | login |
| mobile | VARCHAR(20) |  |  | yes |  | yes |  | OTP target |
| password_hash | VARCHAR(255) |  |  | yes |  |  |  | bcrypt |
| role | VARCHAR(20) |  |  | no |  |  | IN (...) | role |
| status | VARCHAR(20) |  |  | no | PENDING |  |  | status |
| google_subject | VARCHAR(255) |  |  | yes |  | yes |  | oauth |
| created_at | TIMESTAMPTZ |  |  | no | now() |  |  | audit |
| updated_at | TIMESTAMPTZ |  |  | no | now() |  |  | audit |
| deleted_at | TIMESTAMPTZ |  |  | yes |  |  |  | soft delete |

Indexes: email, mobile, status, role.

### otp_verifications
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) |
| otp_hash | VARCHAR(255) not null |
| purpose | VARCHAR(30) not null |
| expires_at | TIMESTAMPTZ not null |
| consumed_at | TIMESTAMPTZ null |
| created_at | TIMESTAMPTZ not null default now() |

### refresh_tokens
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) |
| token_hash | VARCHAR(255) unique not null |
| family_id | UUID not null |
| expires_at | TIMESTAMPTZ not null |
| revoked_at | TIMESTAMPTZ null |
| replaced_by | BIGINT null FK refresh_tokens(id) |
| created_at | TIMESTAMPTZ not null default now() |

### passenger_profiles
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| full_name | VARCHAR(200) |
| gender | VARCHAR(10) |
| date_of_birth | DATE |
| saved_passengers | JSONB |
| created_at, updated_at |

### operator_accounts
Role-specific profile table for operator users.
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| company_name | VARCHAR(200) not null |
| gst_number | VARCHAR(50) |
| verification_status | VARCHAR(20) not null default PENDING |
| approved_by | BIGINT null |
| approved_at | TIMESTAMPTZ null |

### staff_accounts
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| user_id | BIGINT FK users(id) unique |
| operator_public_id | UUID not null |
| assigned_bus_public_id | UUID null |
| status | VARCHAR(20) not null |

### jwks_keys
| Column | Type |
|---|---|
| id | BIGINT PK identity |
| key_id | VARCHAR(100) unique not null |
| public_key_pem | TEXT not null |
| algorithm | VARCHAR(20) not null default RS256 |
| active | BOOLEAN not null default true |
| created_at | TIMESTAMPTZ not null default now() |

Private key stored in secret manager / env, not in DB.

## 10. REST APIs

### Auth
- POST /api/v1/auth/register
  Request: { "name": "str", "email": "str", "mobile": "str", "password": "str", "role": "PASSENGER|OPERATOR" }
  Response 201: { "userId": "uuid", "status": "PENDING" }
- POST /api/v1/auth/verify-otp
  Request: { "userId": "uuid", "otp": "str", "purpose": "REGISTRATION" }
  Response 200: { "accessToken": "str", "refreshToken": "str" }
- POST /api/v1/auth/login
  Request: { "emailOrMobile": "str", "password": "str" }
  Response 200: { "accessToken": "str", "refreshToken": "str", "user": { "id","role","name" } }
- POST /api/v1/auth/refresh
  Request: { "refreshToken": "str" }
  Response 200: { "accessToken": "str", "refreshToken": "str" }
- POST /api/v1/auth/logout
  Request: { "refreshToken": "str" }
  Response 204
- POST /api/v1/auth/forgot-password
  Request: { "emailOrMobile": "str" }
  Response 202
- POST /api/v1/auth/reset-password
  Request: { "token": "str", "newPassword": "str" }
  Response 204
- POST /api/v1/auth/oauth/google
  Request: { "idToken": "str" }
  Response 200: tokens + user

### Users
- GET /api/v1/users/me
- PATCH /api/v1/users/me
- GET /api/v1/users/{id} (admin)
- PATCH /api/v1/users/{id}/status (admin)

### JWKS
- GET /api/v1/.well-known/jwks.json (public)

## 11. Validation
- Email valid format. Mobile 10 digits. Password min 8 with complexity. Role allowed.

## 12. Error codes
AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_EXPIRED, AUTH_FORBIDDEN, VALIDATION_ERROR, DUPLICATE_RESOURCE, RESOURCE_NOT_FOUND.

## 13. Kafka
Produces: UserRegistered, UserVerified, UserSuspended. Consumes none.

## 14. Cross-service deps
None outbound. Others depend on JWKS.

## 15. Security
RSA keys, bcrypt, OTP hash, refresh rotation, RBAC, rate limit auth endpoints. Service-to-service uses client credentials or short-lived service JWT.

## 16. Transactions
- Registration: user + otp in one transaction.
- Refresh: revoke old + issue new in one transaction.

## 17. Idempotency
- Register idempotent by email/mobile? Return existing if pending.

## 18. Failure handling
- Google OAuth failure -> 401.
- Expired OTP -> 422 OTP_EXPIRED.

## 19. Tests
- Unit: password hashing, token generation.
- Integration: register/login flow with Testcontainers.
- Security: invalid token, expired token, role access.

## 20. Acceptance criteria
- User can register, verify OTP, login, get JWT.
- Refresh rotation works.
- JWKS serves public key.

## 21. Dev sequence
1. DB migrations.
2. Entities/repos.
3. Auth services.
4. JWT/JWKS.
5. Controllers.
6. Tests.

## 22. Coding-agent instructions
Read common docs + this module. Implement only user-service and gateway auth. Do not touch other services. Follow API standards and error format.
