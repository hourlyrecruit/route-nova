# 06 - Infrastructure

## Contents

- [Route Nova – Monorepo Structure](#route-nova--monorepo-structure)
- [Route Nova – Docker Compose](#route-nova--docker-compose)
- [Route Nova – Environment Configuration](#route-nova--environment-configuration)
- [Route Nova – Local Development Setup](#route-nova--local-development-setup)
- [Route Nova – Secrets Management](#route-nova--secrets-management)
- [Route Nova – Observability](#route-nova--observability)

## Route Nova – Monorepo Structure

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
    ai-module/ (AI storage approved in ai_db, OD-15)
  database/
    postgres/data/ (local PostgreSQL data, not committed)
  docker/
    docker-compose.yml
    docker-compose.apps.yml
    docker-compose.prod.yml
    init.sh
  .env (local only, not committed)
  .env.example
  docs/
  README.md
```

### Module conventions
- Each service: src/main/java/com/routenova/<service>/, resources, db/migration.
- Admin Analytics and AI Recommendations are separate modules, not nested in operator-service or tracking-service. They own their own code and (for analytics) their own database.
- AI storage database is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). Implementation is pending.
- Common lib: DTOs, exceptions, security, event envelopes, Kafka config.
- Maven parent manages versions.

### Frontend scope
- React.js web app and React Native mobile app are out of scope for this repository.
- Frontend folders are not in this repo. Frontend projects are separate and start after backend APIs are ready.
- No frontend code, components, pages, routing or state management here.
- Backend must provide OpenAPI/Swagger docs, auth contracts, error standards, WebSocket contracts, gateway routes, CORS config and API versioning.

### Shared library changes
Require review; version bump.

## Route Nova – Docker Compose

Route Nova uses two separate Compose files. Infrastructure and applications do not share one file.

### Files
- `docker/docker-compose.yml` – shared infrastructure only.
- `docker/docker-compose.apps.yml` – backend applications only.

### Infrastructure services
- postgres (one container; init script creates all service databases)
- redis
- kafka (KRaft mode, no Zookeeper; internal and host listeners)
- minio (S3-compatible storage)

### Application services
- api-gateway
- user-service
- search-service
- operator-service
- seat-service
- booking-service
- payment-service
- tracking-service
- notification-service
- analytics-module
- ai-module

### Docker images
- Build image: `maven:3.9-eclipse-temurin-25`
- Runtime image: `eclipse-temurin:25-jre`
- Java 25 is mandatory.

### Docker network
- Name: `routenova-net`.
- Infra file creates the network.
- Apps file uses it as an external network.
- Start infrastructure before applications.

### Database init
`docker/init.sh` runs on a new data directory. It creates ten databases owned by the shared PostgreSQL account (`POSTGRES_USER`, default `routenova`). The script is idempotent: an existing database is kept and its owner is set to the shared account. Each service connects only to its own database with the shared credentials. No per-service users are created.

### Kafka listeners
- Internal: `PLAINTEXT://kafka:9092` for containers.
- Host: `EXTERNAL://localhost:${KAFKA_HOST_PORT:-9092}`.
- Containers use `kafka:9092`. Host tools use `localhost:9092`.

### Health checks
- PostgreSQL: `pg_isready`
- Redis: `redis-cli ping`
- Kafka: topic list
- MinIO: HTTP health
- Spring Boot services: `/actuator/health`
- `depends_on` uses `condition: service_healthy` within the apps file.

### Volumes
- PostgreSQL data directory: `database/postgres/data` (host bind mount, owned by Route Nova only).
- `redis_data`
- `kafka_data`
- `minio_data`
- Volumes are not removed by normal `down`.
- Do not share the PostgreSQL directory or volume with RevoCart.

### Ports (host)
- Only API Gateway is published by apps: `127.0.0.1:${GATEWAY_HOST_PORT:-8080}`.
- Internal service ports stay private in the Docker network.
- Infrastructure host ports: postgres `${POSTGRES_HOST_PORT:-5434}` (container name `postgres`), redis 6379, kafka 9092, minio 9000 and 9001.

### Start infrastructure
```bash
docker compose --env-file .env \
  -f docker/docker-compose.yml up -d
```

### Start backend applications
```bash
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml up -d --build
```

### Stop applications (keep volumes)
```bash
docker compose --env-file .env -f docker/docker-compose.apps.yml down
```

### Stop infrastructure
```bash
docker compose --env-file .env -f docker/docker-compose.yml down
```

### View containers
```bash
docker ps
```

### View application logs
```bash
docker compose --env-file .env -f docker/docker-compose.apps.yml logs -f
```

### Rebuild one service
```bash
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml build user-service
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml up -d user-service
```

### Troubleshooting
- Start infrastructure first. Applications need postgres, redis, and kafka.
- If an app exits on startup, check logs: `docker compose --env-file .env -f docker/docker-compose.apps.yml logs <service>`.
- Port conflicts: change host ports in `.env`.
- Flyway auth failure: check DB env vars and that the database exists.
- Service hostname not found: ensure the container is on `routenova-net`.

### Production differences
- Use a separate production override file.
- Bind secrets from a secret manager, not `.env`.
- Do not publish infrastructure ports to the host.
- Use external managed databases and message brokers when available.

## Route Nova – Environment Configuration

### .env.example
`.env.example` lists all variables with dummy values. Copy to `.env` and replace dummy values.

Key variables:
- POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_HOST, POSTGRES_PORT, POSTGRES_HOST_PORT
- Per-service database name: USER_DB_NAME, SEARCH_DB_NAME, OPERATOR_DB_NAME, SEAT_DB_NAME, BOOKING_DB_NAME, PAYMENT_DB_NAME, TRACKING_DB_NAME, NOTIFICATION_DB_NAME, ANALYTICS_DB_NAME, AI_DB_NAME (no per-service URL, username or password)
- AI storage is approved as a dedicated `ai_db` owned by ai-module (Dev 5) (OD-15). `AI_DB_NAME` is added when the AI module is implemented.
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

### PostgreSQL credentials
- Local development uses one shared PostgreSQL user: `POSTGRES_USER` (default `routenova`).
- All services read the shared password from `POSTGRES_PASSWORD`.
- Each service builds its JDBC URL from `POSTGRES_HOST`, `POSTGRES_PORT`, and its own `*_DB_NAME` variable. Docker services use `postgres:5432`; host tools use `localhost:5434`.
- Do not add per-service database user or password variables.

### Rules
- Never hardcode secrets in source code or Dockerfiles.
- Use env vars or secret managers.
- Docker Compose reads `.env`.
- Spring Boot reads env vars via `application.yml`.

### Profiles
Spring profiles: local, docker, prod. Configure via `SPRING_PROFILES_ACTIVE`. Use application.yml plus env overrides.

## Route Nova – Local Development Setup

### Prerequisites
- Java 25
- Maven 3.9+
- Docker and Docker Compose

### Steps
1. Copy `.env.example` to `.env`.
2. Fill secrets in `.env`.
3. Start infrastructure:
   ```bash
   docker compose --env-file .env \
     -f docker/docker-compose.yml up -d
   ```
4. Wait for health checks:
   ```bash
   docker compose --env-file .env \
     -f docker/docker-compose.yml ps
   ```
5. Start backend applications:
   ```bash
   docker compose --env-file .env \
     -f docker/docker-compose.apps.yml up -d --build
   ```
6. Verify gateway: `http://127.0.0.1:8080/actuator/health`.
7. Swagger UI: `http://127.0.0.1:8081/swagger-ui.html`.

### PostgreSQL local configuration
Route Nova uses one shared PostgreSQL account for local development:
- User: `routenova`
- Password: from `POSTGRES_PASSWORD` in `.env` (example value: `change_me`).
- Host port: `5434` (container port `5432`).
- Data directory: `database/postgres/data`.

All ten services use this shared account. Each service has its own database:
`user_db`, `search_db`, `operator_db`, `seat_db`, `booking_db`, `payment_db`, `tracking_db`, `notification_db`, `analytics_db`, `ai_db`.

AI storage uses `ai_db` (approved OD-15).
RevoCart has its own container, port, and storage. Route Nova does not share them.

### Running one service locally
Use Spring Boot run with env vars:
```
export POSTGRES_HOST=localhost
export POSTGRES_PORT=5434
export POSTGRES_USER=routenova
export POSTGRES_PASSWORD=change_me
# Optional: export USER_DB_NAME=user_db (defaults to user_db)
mvn -pl services/user-service spring-boot:run
```

### Running one service in Docker
```bash
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml build user-service
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml up -d user-service
```

### Troubleshooting
- Port 5432 conflict: use host port 5434 (already configured).
- Kafka not ready: wait 30 seconds and retry.
- Service cannot resolve hostname: ensure container is on `routenova-net`.
- Flyway auth failure: check env vars and database exists.
- Applications fail to start: ensure infrastructure is healthy first.

### JWT keys
```
openssl genrsa -out private.pem 2048
openssl rsa -in private.pem -pubout -out public.pem
```
Base64-encode and store in `.env`. Never commit keys.

## Route Nova – Secrets Management

- Never commit secrets. .env gitignored. .env.example committed with dummy values.
- Local: .env file.
- CI: repository secrets.
- Production: cloud secret manager (AWS Secrets Manager / GCP Secret Manager / Vault).
- JWT private key only in User Service.
- Rotate keys periodically; support multiple active keys via key_id.
- Webhook secrets per environment.

## Route Nova – Observability

### Standards
- Structured JSON logs (logback-spring.xml).
- Correlation ID (X-Correlation-Id) in MDC.
- Trace ID via OpenTelemetry.
- Request ID per request.

### Actuator
- /actuator/health, /info, /metrics, /prometheus.

### Metrics
- Micrometer + Prometheus.
- Kafka consumer lag.
- DB connection pool (HikariCP).
- Redis health.

### Tracing
- OpenTelemetry Java agent or Spring Boot 3 micrometer tracing.

### Dashboards
- Grafana: service health, latency, error rate, Kafka lag.

### Error monitoring
- Sentry or equivalent (optional).

### Logging conventions
- No PII in logs (mask emails/mobiles).
- Log business events at INFO, errors at ERROR with stack trace.
