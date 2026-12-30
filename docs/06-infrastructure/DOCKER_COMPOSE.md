# Route Nova – Docker Compose

## Services
- postgres (one container; init script creates 10 databases: 9 core + analytics_db + ai_db)
- redis
- kafka (KRaft mode, no Zookeeper)
- minio (S3-compatible storage for files, images, tickets)
- minio-init (creates the default bucket)
- user-service, api-gateway, search-service, operator-service, seat-service, booking-service, payment-service, tracking-service, notification-service, analytics-module, ai-module

## Docker images
- Build image: `maven:3.9-eclipse-temurin-25`
- Runtime image: `eclipse-temurin:25-jre`
- Java 25 is mandatory.

## Database init
`infra/init.sh` creates service users and databases using environment variables. Each service connects only to its own database. No hardcoded passwords.

## Networking
Internal Docker network `routenova-net`. Services use service names as hostnames. Never use `localhost` between containers.

## Health checks
- PostgreSQL: `pg_isready`
- Redis: `redis-cli ping`
- Kafka: topic list
- MinIO: HTTP health
- Spring Boot services: `/actuator/health`
- `depends_on` uses `condition: service_healthy`.

## Volumes
- `postgres_data`
- `redis_data`
- `kafka_data`
- `minio_data`

## Ports (host)
- gateway 8080
- user 8081, search 8082, operator 8083, seat 8084, booking 8085, payment 8086, tracking 8087, notification 8088, analytics 8090, ai 8091
- postgres 5433 (host; avoids local PostgreSQL on 5432), redis 6379, kafka 9092
- minio API 9000, console 9001

## Commands
Start all:
```
docker compose --env-file infra/.env up -d
```

Start infrastructure only:
```
docker compose --env-file infra/.env up -d postgres redis kafka minio
```

Rebuild one service:
```
docker compose --env-file infra/.env build user-service
docker compose --env-file infra/.env up -d user-service
```

Logs:
```
docker compose --env-file infra/.env logs -f user-service
```

Stop:
```
docker compose --env-file infra/.env down
```

Stop and remove volumes:
```
docker compose --env-file infra/.env down -v
```

Production override:
```
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## RevoCart reference
The RevoCart Docker configuration was not accessible in this workspace. If you have it, provide the path and we will align naming, health-check, and volume conventions.