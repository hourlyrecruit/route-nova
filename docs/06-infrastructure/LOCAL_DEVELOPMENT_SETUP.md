# Route Nova – Local Development Setup

## Prerequisites
- Java 25
- Maven 3.9+
- Docker and Docker Compose

## Steps
1. Copy `infra/.env.example` to `infra/.env`.
2. Fill secrets in `infra/.env`.
3. Start infrastructure:
   ```
   docker compose --env-file infra/.env up -d postgres redis kafka minio
   ```
4. Wait for health checks:
   ```
   docker compose --env-file infra/.env ps
   ```
5. Run a service locally:
   ```
   mvn -pl services/user-service spring-boot:run
   ```
   Set env vars from `infra/.env` or export them.
6. Or run all services in Docker:
   ```
   docker compose --env-file infra/.env up -d
   ```
7. Verify gateway: `http://localhost:8080/actuator/health`.
8. Swagger UI: `http://localhost:8081/swagger-ui.html`.

## Running one service independently
Use Spring Boot run with env vars:
```
export USER_DB_URL=jdbc:postgresql://localhost:5433/user_db
export USER_DB_USER=user_svc
export USER_DB_PASSWORD=change_me
mvn -pl services/user-service spring-boot:run
```

## Troubleshooting
- Port 5432 conflict: use host port 5433 (already configured).
- Kafka not ready: wait 30 seconds and retry.
- MinIO bucket missing: run `minio-init` service.
- Service cannot resolve hostname: ensure container is on `routenova-net`.
- Flyway auth failure: check env vars and database exists.

## JWT keys
```
openssl genrsa -out private.pem 2048
openssl rsa -in private.pem -pubout -out public.pem
```
Base64-encode and store in `.env` or mount as files. Never commit keys.