# Route Nova

Route Nova is a backend platform built with Java 25 and Spring Boot microservices.
PostgreSQL, Redis, Kafka and MinIO run in Docker. Each service owns one database.

## Project structure

```text
route-nova/
├── .env                        # Local values and credentials (not committed)
├── .env.example                # Sample configuration with placeholder values
├── .gitignore
├── docker/
│   ├── docker-compose.yml      # PostgreSQL, Redis, Kafka, MinIO, network
│   ├── docker-compose.apps.yml # Backend microservices
│   ├── docker-compose.prod.yml # Production override
│   └── init.sh                 # Creates the nine service databases
├── services/
│   ├── api-gateway/
│   ├── user-service/
│   ├── search-service/
│   ├── operator-service/
│   ├── seat-service/
│   ├── booking-service/
│   ├── payment-service/
│   ├── tracking-service/
│   ├── notification-service/
│   ├── analytics-module/
│   └── ai-module/
├── database/postgres/data/     # Local PostgreSQL data (not committed)
└── docs/
    └── DOCKER_COMMANDS_GUIDE.md
```

Each service keeps its own `Dockerfile` inside its service folder.

## Requirements

- Docker Desktop with Docker Compose v2
- Java 25 and Maven 3.9 (only for local builds outside Docker)

## First-time setup

Run all commands from the repository root.

1. Create the local environment file and set real local values.

   ```powershell
   Copy-Item .env.example .env
   ```

   Do not commit `.env` and do not print its secret values.

2. Validate the Compose configuration.

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.yml config --quiet
   docker compose --env-file .env -f docker/docker-compose.apps.yml config --quiet
   ```

3. Start the infrastructure.

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.yml up -d
   ```

4. Build and start the applications.

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build
   ```

5. Check status and health.

   ```powershell
   docker ps --filter "label=com.docker.compose.project=infra" --format "table {{.Names}}\t{{.Status}}"
   Invoke-RestMethod http://localhost:8080/actuator/health
   ```

## Daily use

```powershell
# Start infrastructure, then applications
docker compose --env-file .env -f docker/docker-compose.yml up -d
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d

# Stop applications, then infrastructure (keeps all data)
docker compose --env-file .env -f docker/docker-compose.apps.yml down
docker compose --env-file .env -f docker/docker-compose.yml down
```

Never use `docker compose down -v` as a normal stop command. It deletes named volumes and their data.
Do not delete `database/postgres/data`.

## Ports

| Component | Host address |
|---|---|
| API Gateway | `http://localhost:8080` |
| PostgreSQL (host tools only, e.g. DBeaver) | `localhost:5434` |
| Redis | `localhost:6379` |
| Kafka | `localhost:9092` |
| MinIO API / console | `http://localhost:9000` / `http://localhost:9001` |

Inside Docker, services use `postgres:5432`, `redis:6379` and `kafka:9092`.
Services share one PostgreSQL account and own one database each:
`user_db`, `search_db`, `operator_db`, `seat_db`, `booking_db`, `payment_db`,
`tracking_db`, `notification_db`, `analytics_db`. AI storage is interim in `tracking_db`.

## Documentation

- [Docker Commands Guide](docs/DOCKER_COMMANDS_GUIDE.md)
- [Docker Compose](docs/06-infrastructure/DOCKER_COMPOSE.md)
- [Local Development Setup](docs/06-infrastructure/LOCAL_DEVELOPMENT_SETUP.md)
- [Environment Configuration](docs/06-infrastructure/ENVIRONMENT_CONFIGURATION.md)
- [Documentation Index](docs/README.md)
