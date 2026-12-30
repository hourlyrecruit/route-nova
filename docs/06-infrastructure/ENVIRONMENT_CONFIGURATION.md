# Route Nova – Environment Configuration

## .env.example
`infra/.env.example` lists all variables with dummy values. Copy to `infra/.env` and replace dummy values.

Key variables:
- POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_HOST_PORT
- Per-service DB URL, username, password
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

## Rules
- Never hardcode secrets in source code or Dockerfiles.
- Use env vars or secret managers.
- Docker Compose reads `infra/.env`.
- Spring Boot reads env vars via `application.yml`.

## Profiles
Spring profiles: local, docker, prod. Configure via `SPRING_PROFILES_ACTIVE`. Use application.yml plus env overrides.