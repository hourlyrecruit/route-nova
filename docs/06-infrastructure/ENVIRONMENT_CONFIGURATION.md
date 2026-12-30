# Route Nova – Environment Configuration

## .env.example
`.env.example` lists all variables with dummy values. Copy to `.env` and replace dummy values.

Key variables:
- POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_HOST, POSTGRES_PORT, POSTGRES_HOST_PORT
- Per-service database name: USER_DB_NAME, SEARCH_DB_NAME, OPERATOR_DB_NAME, SEAT_DB_NAME, BOOKING_DB_NAME, PAYMENT_DB_NAME, TRACKING_DB_NAME, NOTIFICATION_DB_NAME, ANALYTICS_DB_NAME (no per-service URL, username or password)
- AI storage is interim in `tracking_db` (OD-15). There is no separate AI database or AI_DB_URL.
- REDIS_HOST, REDIS_PORT, REDIS_HOST_PORT
- KAFKA_BOOTSTRAP_SERVERS, KAFKA_HOST_PORT
- JWT_PRIVATE_KEY, JWT_PUBLIC_KEY
- GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET
- RAZORPAY_KEY_ID, RAZORPAY_KEY_SECRET, RAZORPAY_WEBHOOK_SECRET
- FCM_SERVER_KEY
- SMTP_*, SMS_*, WHATSAPP_*
- GOOGLE_MAPS_API_KEY
- CORS_ALLOWED_ORIGINS
- MINIO_ROOT_USER, MINIO_ROOT_PASSWORD, MINIO_BUCKET, MINIO_ENDPOINT
- MINIO_API_HOST_PORT, MINIO_CONSOLE_HOST_PORT

## PostgreSQL credentials
- Local development uses one shared PostgreSQL user: `POSTGRES_USER` (default `routenova`).
- All services read the shared password from `POSTGRES_PASSWORD`.
- Each service builds its JDBC URL from `POSTGRES_HOST`, `POSTGRES_PORT`, and its own `*_DB_NAME` variable. Docker services use `postgres:5432`; host tools use `localhost:5434`.
- Do not add per-service database user or password variables.

## Rules
- Never hardcode secrets in source code or Dockerfiles.
- Use env vars or secret managers.
- Docker Compose reads `.env`.
- Spring Boot reads env vars via `application.yml`.

## Profiles
Spring profiles: local, docker, prod. Configure via `SPRING_PROFILES_ACTIVE`. Use application.yml plus env overrides.