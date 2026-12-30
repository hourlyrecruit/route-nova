# Route Nova – Local Development Setup

## Prerequisites
- Java 25
- Maven 3.9+
- Docker and Docker Compose

## Steps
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

## PostgreSQL local configuration
Route Nova uses one shared PostgreSQL account for local development:
- User: `routenova`
- Password: from `POSTGRES_PASSWORD` in `.env` (example value: `change_me`).
- Host port: `5434` (container port `5432`).
- Data directory: `database/postgres/data`.

All nine services use this shared account. Each service has its own database:
`user_db`, `search_db`, `operator_db`, `seat_db`, `booking_db`, `payment_db`, `tracking_db`, `notification_db`, `analytics_db`.

AI storage uses `tracking_db` until a separate AI database is approved.
RevoCart has its own container, port, and storage. Route Nova does not share them.

## Running one service locally
Use Spring Boot run with env vars:
```
export POSTGRES_HOST=localhost
export POSTGRES_PORT=5434
export POSTGRES_USER=routenova
export POSTGRES_PASSWORD=change_me
# Optional: export USER_DB_NAME=user_db (defaults to user_db)
mvn -pl services/user-service spring-boot:run
```

## Running one service in Docker
```bash
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml build user-service
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml up -d user-service
```

## Troubleshooting
- Port 5432 conflict: use host port 5434 (already configured).
- Kafka not ready: wait 30 seconds and retry.
- Service cannot resolve hostname: ensure container is on `routenova-net`.
- Flyway auth failure: check env vars and database exists.
- Applications fail to start: ensure infrastructure is healthy first.

## JWT keys
```
openssl genrsa -out private.pem 2048
openssl rsa -in private.pem -pubout -out public.pem
```
Base64-encode and store in `.env`. Never commit keys.