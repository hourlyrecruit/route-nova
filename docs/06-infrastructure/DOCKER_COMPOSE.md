# Route Nova – Docker Compose

Route Nova uses two separate Compose files. Infrastructure and applications do not share one file.

## Files
- `docker/docker-compose.yml` – shared infrastructure only.
- `docker/docker-compose.apps.yml` – backend applications only.

## Infrastructure services
- postgres (one container; init script creates all service databases)
- redis
- kafka (KRaft mode, no Zookeeper; internal and host listeners)
- minio (S3-compatible storage)

## Application services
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

## Docker images
- Build image: `maven:3.9-eclipse-temurin-25`
- Runtime image: `eclipse-temurin:25-jre`
- Java 25 is mandatory.

## Docker network
- Name: `routenova-net`.
- Infra file creates the network.
- Apps file uses it as an external network.
- Start infrastructure before applications.

## Database init
`docker/init.sh` runs on a new data directory. It creates nine databases owned by the shared PostgreSQL account (`POSTGRES_USER`, default `routenova`). The script is idempotent: an existing database is kept and its owner is set to the shared account. Each service connects only to its own database with the shared credentials. No per-service users are created.

## Kafka listeners
- Internal: `PLAINTEXT://kafka:9092` for containers.
- Host: `EXTERNAL://localhost:${KAFKA_HOST_PORT:-9092}`.
- Containers use `kafka:9092`. Host tools use `localhost:9092`.

## Health checks
- PostgreSQL: `pg_isready`
- Redis: `redis-cli ping`
- Kafka: topic list
- MinIO: HTTP health
- Spring Boot services: `/actuator/health`
- `depends_on` uses `condition: service_healthy` within the apps file.

## Volumes
- PostgreSQL data directory: `database/postgres/data` (host bind mount, owned by Route Nova only).
- `redis_data`
- `kafka_data`
- `minio_data`
- Volumes are not removed by normal `down`.
- Do not share the PostgreSQL directory or volume with RevoCart.

## Ports (host)
- Only API Gateway is published by apps: `127.0.0.1:${GATEWAY_HOST_PORT:-8080}`.
- Internal service ports stay private in the Docker network.
- Infrastructure host ports: postgres `${POSTGRES_HOST_PORT:-5434}` (container name `postgres`), redis 6379, kafka 9092, minio 9000 and 9001.

## Start infrastructure
```bash
docker compose --env-file .env \
  -f docker/docker-compose.yml up -d
```

## Start backend applications
```bash
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml up -d --build
```

## Stop applications (keep volumes)
```bash
docker compose --env-file .env -f docker/docker-compose.apps.yml down
```

## Stop infrastructure
```bash
docker compose --env-file .env -f docker/docker-compose.yml down
```

## View containers
```bash
docker ps
```

## View application logs
```bash
docker compose --env-file .env -f docker/docker-compose.apps.yml logs -f
```

## Rebuild one service
```bash
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml build user-service
docker compose --env-file .env \
  -f docker/docker-compose.apps.yml up -d user-service
```

## Troubleshooting
- Start infrastructure first. Applications need postgres, redis, and kafka.
- If an app exits on startup, check logs: `docker compose --env-file .env -f docker/docker-compose.apps.yml logs <service>`.
- Port conflicts: change host ports in `.env`.
- Flyway auth failure: check DB env vars and that the database exists.
- Service hostname not found: ensure the container is on `routenova-net`.

## Production differences
- Use a separate production override file.
- Bind secrets from a secret manager, not `.env`.
- Do not publish infrastructure ports to the host.
- Use external managed databases and message brokers when available.