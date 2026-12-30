# Route Nova — Docker Commands Guide

A practical reference for running, building, restarting, stopping, and troubleshooting Route Nova with Docker Compose on **Windows PowerShell**.

> **Start here:** Section 1 contains the commands you are most likely to use every day. The later sections explain what each command does, when to use it, and how to troubleshoot problems.

## Table of contents

1. [Daily commands — quick start](#1-daily-commands--quick-start)
2. [Project layout and Docker setup](#2-project-layout-and-docker-setup)
3. [First-time setup and validation](#3-first-time-setup-and-validation)
4. [Infrastructure services](#4-infrastructure-services)
5. [Application microservices](#5-application-microservices)
6. [Whole-project operations](#6-whole-project-operations)
7. [Docker concepts: build, start, restart, recreate](#7-docker-concepts-build-start-restart-recreate)
8. [PostgreSQL operations](#8-postgresql-operations)
9. [Logs, inspection, and troubleshooting](#9-logs-inspection-and-troubleshooting)
10. [Cleanup and data safety](#10-cleanup-and-data-safety)
11. [Common development workflows](#11-common-development-workflows)
12. [Command reference](#12-command-reference)

---

## 1. Daily commands — quick start

Run these commands from the **Route Nova repository root**. Replace a service name such as `operator-service` with the service you are working on.

### 1.1 Start the project

| What you want to do | Command | When to use it |
|---|---|---|
| Start infrastructure | `docker compose --env-file .env -f docker/docker-compose.yml up -d` | Start PostgreSQL, Redis, Kafka, and MinIO. Do this first. |
| Start all application services | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d` | Start the microservices after infrastructure is running. |
| Start one application service | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d operator-service` | Start one service and its declared dependencies. |
| Start the complete project | `docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml up -d` | Start infrastructure and applications together. |

### 1.2 Build and update application services

| What you want to do | Command | When to use it |
|---|---|---|
| Build all application images | `docker compose --env-file .env -f docker/docker-compose.apps.yml build` | Build images without starting containers. |
| Build and start all applications | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build` | Use after code or Dockerfile changes across services. |
| Rebuild and start one service | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build operator-service` | Normal choice after changing one microservice. |
| Rebuild one service without cache | `docker compose --env-file .env -f docker/docker-compose.apps.yml build --no-cache operator-service` | Use when a cached build may be causing a problem. Start it afterwards with `up -d operator-service`. |

### 1.3 Restart and recreate

| What you want to do | Command | When to use it |
|---|---|---|
| Restart all application containers | `docker compose --env-file .env -f docker/docker-compose.apps.yml restart` | Restart existing containers without rebuilding or reloading changed environment values. |
| Restart one application | `docker compose --env-file .env -f docker/docker-compose.apps.yml restart operator-service` | Restart a service when its image and environment have not changed. |
| Recreate all application containers | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate` | Apply changed environment variables or container settings to all applications. |
| Recreate one application | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate operator-service` | Apply changed environment or Compose settings to one service. |

> **Important:** `restart` does not reload new `.env` values. Use `up -d --force-recreate` when a container must receive changed environment variables. If the application image also changed, add `--build`.

### 1.4 Stop services

| What you want to do | Command | When to use it |
|---|---|---|
| Stop one application | `docker compose --env-file .env -f docker/docker-compose.apps.yml stop operator-service` | Temporarily stop one service but keep its container. |
| Stop all applications | `docker compose --env-file .env -f docker/docker-compose.apps.yml stop` | Temporarily stop the application containers. |
| Stop infrastructure | `docker compose --env-file .env -f docker/docker-compose.yml stop` | Temporarily stop PostgreSQL, Redis, Kafka, and MinIO. Stop applications first. |
| Stop and remove all project containers | `docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml down` | Shut down the project and remove its containers and project network. Persistent data is kept. |

### 1.5 Check status and view logs

| What you want to do | Command | When to use it |
|---|---|---|
| Check infrastructure | `docker compose --env-file .env -f docker/docker-compose.yml ps` | Check infrastructure container status. |
| Check applications | `docker compose --env-file .env -f docker/docker-compose.apps.yml ps` | Check application and readiness-helper status. |
| Check Route Nova containers | `docker ps --filter "label=com.docker.compose.project=infra"` | Show running containers belonging to this Compose project. |
| View all application logs | `docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 100` | Review recent application output. |
| Follow one service's logs | `docker compose --env-file .env -f docker/docker-compose.apps.yml logs -f operator-service` | Watch a service live; press `Ctrl+C` to stop following. |
| View PostgreSQL logs | `docker compose --env-file .env -f docker/docker-compose.yml logs --tail 100 postgres` | Investigate database startup or connection issues. |
| Check gateway health | `Invoke-RestMethod http://localhost:8080/actuator/health` | Check the API Gateway health endpoint from Windows. |

---

## 2. Project layout and Docker setup

### 2.1 Compose files

Route Nova uses two Compose files for local development and one production override:

| File | Purpose |
|---|---|
| `docker/docker-compose.yml` | Infrastructure: PostgreSQL, Redis, Kafka, and MinIO. Creates the `routenova-net` network. |
| `docker/docker-compose.apps.yml` | Application microservices and one-shot readiness helpers. Connects to `routenova-net` as an external network. |
| `docker/docker-compose.prod.yml` | Production-only override. Do not use it for normal local development. |

Both local Compose files use the Compose project name **`infra`**. Keep this name unless the project configuration is deliberately migrated; it is associated with the existing named volumes `infra_redis_data`, `infra_kafka_data`, and `infra_minio_data`.

Run commands from the repository root and include:

```powershell
--env-file .env
```

This explicitly loads the root `.env` for Compose variable substitution. The application Compose file also references the root `.env` using `env_file: ../.env` (path relative to the Compose file). Spring Boot containers receive their required variables through their Compose `environment` configuration. Spring Boot does not automatically load the root `.env` file just because Docker Compose uses it.

### 2.2 Environment files

| File | Purpose |
|---|---|
| `.env` | Local credentials and configuration. Keep it private and Git-ignored. |
| `.env.example` | Safe template with placeholder values. It can be committed. |

The environment file contains PostgreSQL settings, per-service database names, Redis, Kafka, MinIO, host ports, JWT settings, and third-party configuration. Never print or commit secret values.

### 2.3 Project network

| Item | Value |
|---|---|
| Compose project name | `infra` |
| Docker network | `routenova-net` |
| Network type | Bridge |
| Created by | `docker/docker-compose.yml` |
| Used by | Infrastructure and application containers |

Start infrastructure before applications because the applications Compose file expects `routenova-net` to exist.

### 2.4 Infrastructure services

Defined in `docker/docker-compose.yml`:

| Compose service | Container name | Image | Windows host port | Container port | Persistent storage |
|---|---|---|---:|---:|---|
| `postgres` | `postgres` | `postgres:16-alpine` | `127.0.0.1:5434` | `5432` | `database/postgres/data` → `/var/lib/postgresql/data` |
| `redis` | `routenova-redis` | `redis:7-alpine` | `127.0.0.1:6379` | `6379` | `infra_redis_data` |
| `kafka` | `routenova-kafka` | `apache/kafka:3.7.1` | `127.0.0.1:9092` | `29092` external listener; `kafka:9092` internal listener | `infra_kafka_data` |
| `minio` | `routenova-minio` | `alpine/minio:RELEASE.2025-10-15T17-29-55Z` | `127.0.0.1:9000` API; `127.0.0.1:9001` console | `9000`, `9001` | `infra_minio_data` |

The PostgreSQL container name is `postgres`. Confirm actual names with `docker ps` if the Compose configuration changes.

### 2.5 Application services

Defined in `docker/docker-compose.apps.yml`:

| Compose service | Container name | Dockerfile | Host port | Internal health port |
|---|---|---|---:|---:|
| `api-gateway` | `routenova-api-gateway` | `services/api-gateway/Dockerfile` | `8080` | `8080` |
| `user-service` | `routenova-user-service` | `services/user-service/Dockerfile` | Not published | `8081` |
| `search-service` | `routenova-search-service` | `services/search-service/Dockerfile` | Not published | `8082` |
| `operator-service` | `routenova-operator-service` | `services/operator-service/Dockerfile` | Not published | `8083` |
| `seat-service` | `routenova-seat-service` | `services/seat-service/Dockerfile` | Not published | `8084` |
| `booking-service` | `routenova-booking-service` | `services/booking-service/Dockerfile` | Not published | `8085` |
| `payment-service` | `routenova-payment-service` | `services/payment-service/Dockerfile` | Not published | `8086` |
| `tracking-service` | `routenova-tracking-service` | `services/tracking-service/Dockerfile` | Not published | `8087` |
| `notification-service` | `routenova-notification-service` | `services/notification-service/Dockerfile` | Not published | `8088` |
| `analytics-module` | `routenova-analytics-module` | `services/analytics-module/Dockerfile` | Not published | `8090` |
| `ai-module` | `routenova-ai-module` | `services/ai-module/Dockerfile` | Not published | `8091` |

All application images build from the repository root (`context: ..`, relative to `docker/`). Images use the naming pattern `infra-<service>:latest`. Java 25 is used in build and runtime images.

### 2.6 Readiness helper services

The applications Compose file includes one-shot helpers:

| Service | Container | Purpose |
|---|---|---|
| `wait-for-postgres` | `routenova-wait-for-postgres` | Waits for PostgreSQL readiness. |
| `wait-for-redis` | `routenova-wait-for-redis` | Waits for Redis to return `PONG`. |
| `wait-for-kafka` | `routenova-wait-for-kafka` | Waits until Kafka can list topics. |
| `infra-ready` | `routenova-infra-ready` | Completes after the three readiness checks succeed. |

Application services start after `infra-ready` succeeds. The API Gateway also waits for `user-service` to become healthy. A readiness helper showing `Exited (0)` is expected; it completed its one-time task successfully.

### 2.7 PostgreSQL databases

The project uses one shared PostgreSQL account (configured by `POSTGRES_USER`, currently intended to be `routenova`) for these nine databases:

`user_db`, `search_db`, `operator_db`, `seat_db`, `booking_db`, `payment_db`, `tracking_db`, `notification_db`, `analytics_db`.

- `docker/init.sh` creates the databases when PostgreSQL initializes a new, empty data directory. It is idempotent and preserves existing data.
- AI storage is currently interim in `tracking_db` (open decision OD-15); there is no separate AI database.
- Services use the shared credentials and their own database name.
- Do not create per-service database users unless the architecture decision changes.

---

## 3. First-time setup and validation

Run all commands from the repository root.

### 3.1 Check Docker Desktop and Compose

```powershell
docker --version
docker compose version
docker info
```

**Purpose:** Confirms the Docker CLI, Compose plugin, and Docker engine are available. If `docker info` cannot connect, start Docker Desktop and retry.

### 3.2 Move to the repository root

```powershell
cd "D:\Office Projects\route-nova"
```

Use your actual local project path if it differs.

### 3.3 Check the environment file

```powershell
Test-Path .env
```

If `.env` does not exist:

```powershell
Copy-Item .env.example .env
```

Then edit `.env` and set valid local values, especially `POSTGRES_PASSWORD` and `MINIO_ROOT_PASSWORD`. The PostgreSQL password in `.env` must match the password stored by the running PostgreSQL database account.

To list variable names without revealing values:

```powershell
Get-Content .env |
  Where-Object { $_ -match '^[A-Za-z_][A-Za-z0-9_]*=' } |
  ForEach-Object { ($_ -split '=', 2)[0] }
```

### 3.4 Validate Compose files

```powershell
docker compose --env-file .env -f docker/docker-compose.yml config --quiet
docker compose --env-file .env -f docker/docker-compose.apps.yml config --quiet
```

**Purpose:** Checks YAML structure and variable substitution. No output normally means validation succeeded.

Validate both files together:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml config --quiet
```

### 3.5 List available Compose services

```powershell
# Infrastructure services
docker compose --env-file .env -f docker/docker-compose.yml config --services

# Application services and readiness helpers
docker compose --env-file .env -f docker/docker-compose.apps.yml config --services

# Combined service list
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml config --services
```

Expected infrastructure services: `postgres`, `redis`, `kafka`, `minio`.

Expected application services: `api-gateway`, `user-service`, `search-service`, `operator-service`, `seat-service`, `booking-service`, `payment-service`, `tracking-service`, `notification-service`, `analytics-module`, `ai-module`, plus the readiness helpers listed in Section 2.6.

---

## 4. Infrastructure services

Commands in this section use only `docker/docker-compose.yml`.

### 4.1 Start all infrastructure services

```powershell
docker compose --env-file .env -f docker/docker-compose.yml up -d
```

**Purpose:** Creates the infrastructure containers if needed, creates `routenova-net`, pulls missing images, and starts PostgreSQL, Redis, Kafka, and MinIO.

### 4.2 Pull infrastructure images

```powershell
docker compose --env-file .env -f docker/docker-compose.yml pull
```

**Purpose:** Downloads the images declared by the Compose file. Use this when you want to fetch updated image versions before starting. It does not start containers.

The infrastructure file uses prebuilt images and has no `build:` sections, so `--build` does not build infrastructure images. To pull and start:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml pull
docker compose --env-file .env -f docker/docker-compose.yml up -d
```

### 4.3 Start one infrastructure service

```powershell
docker compose --env-file .env -f docker/docker-compose.yml up -d postgres
docker compose --env-file .env -f docker/docker-compose.yml up -d redis
docker compose --env-file .env -f docker/docker-compose.yml up -d kafka
docker compose --env-file .env -f docker/docker-compose.yml up -d minio
```

**Purpose:** Starts only the named infrastructure service and any dependencies declared for it.

### 4.4 Restart infrastructure

Restart all infrastructure containers:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml restart
```

Restart only PostgreSQL:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml restart postgres
```

**Use `restart`** when you only need to restart the existing container. It does not rebuild images or apply changed environment variables from `.env`.

### 4.5 Stop infrastructure

Stop containers but keep them:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml stop
```

Stop and remove the infrastructure containers and the network owned by this Compose file:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml down
```

`down` keeps the persistent data:

- PostgreSQL: `database/postgres/data`
- Redis: `infra_redis_data`
- Kafka: `infra_kafka_data`
- MinIO: `infra_minio_data`

It removes `routenova-net`. Stop applications first. Do not add `-v` for a normal shutdown.

### 4.6 Infrastructure logs

```powershell
# All infrastructure logs
docker compose --env-file .env -f docker/docker-compose.yml logs

# Last 100 lines from PostgreSQL
docker compose --env-file .env -f docker/docker-compose.yml logs --tail 100 postgres

# Follow all infrastructure logs live
docker compose --env-file .env -f docker/docker-compose.yml logs -f

# Follow one service live
docker compose --env-file .env -f docker/docker-compose.yml logs -f kafka
```

Press `Ctrl+C` to stop following logs. This does not stop the containers.

### 4.7 Infrastructure status and images

```powershell
# Compose status
docker compose --env-file .env -f docker/docker-compose.yml ps

# Infrastructure images
docker compose --env-file .env -f docker/docker-compose.yml images

# Container names, health, and published ports
docker ps --filter "name=postgres" --filter "name=routenova-redis" --filter "name=routenova-kafka" --filter "name=routenova-minio" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

---

## 5. Application microservices

Commands in this section use `docker/docker-compose.apps.yml`. Infrastructure must already be running and `routenova-net` must exist.

When a service is started, Compose also starts its declared dependencies, including readiness helpers. The API Gateway also depends on `user-service`.

### 5.1 Build all application images

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml build
```

**Purpose:** Builds the application images but does not start containers.

### 5.2 Start all application services

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d
```

**Purpose:** Creates or starts application containers using the images currently available. It does not force a rebuild.

### 5.3 Build and start all application services

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build
```

**Purpose:** Builds images when needed, then creates or updates and starts the application containers. Use after code or Dockerfile changes.

### 5.4 Start one application service

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d user-service
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d operator-service
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d booking-service
```

Replace the service name with any service listed in Section 2.5. If infrastructure is down, the readiness helpers may wait indefinitely; start infrastructure first.

### 5.5 Rebuild one service

Build, recreate if required, and start one service:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build operator-service
```

**Purpose:** Use this after changing that service's Java code, dependencies, or Dockerfile. It does not require rebuilding every application image or restarting infrastructure.

Build only, without starting:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml build operator-service
```

Build one service without cache:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml build --no-cache operator-service
```

After a build-only command, start or recreate the service:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate operator-service
```

### 5.6 Restart or recreate an application

Restart one existing container:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml restart operator-service
```

Recreate one container to apply changed environment or Compose settings:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate operator-service
```

Recreate all application containers:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate
```

A restart keeps the existing container configuration. Recreate when the container needs new environment values or updated Compose settings.

### 5.7 Stop an application

Stop one service but keep its container:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml stop operator-service
```

Stop all application containers but keep them:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml stop
```

Stop and remove all application containers and one-shot helpers:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml down
```

The application Compose file uses `routenova-net` as an external network, so its `down` command does not remove that network. It does not remove infrastructure or persistent data. Do not add `-v`.

Remove one stopped service container:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml rm -sf operator-service
```

### 5.8 Application logs

```powershell
# All application logs
docker compose --env-file .env -f docker/docker-compose.apps.yml logs

# One service
docker compose --env-file .env -f docker/docker-compose.apps.yml logs user-service

# Multiple services
docker compose --env-file .env -f docker/docker-compose.apps.yml logs user-service api-gateway

# Last 100 lines from one service
docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 100 booking-service

# Follow one service live
docker compose --env-file .env -f docker/docker-compose.apps.yml logs -f payment-service

# Include timestamps
docker compose --env-file .env -f docker/docker-compose.apps.yml logs -t --tail 100 operator-service
```

### 5.9 Application status and health

```powershell
# Application Compose status
docker compose --env-file .env -f docker/docker-compose.apps.yml ps

# All Route Nova containers in the infra Compose project
docker ps --filter "label=com.docker.compose.project=infra" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

# API Gateway health from Windows
Invoke-RestMethod http://localhost:8080/actuator/health
```

Healthy application containers should show `healthy`. Allow approximately 30–60 seconds after startup for health checks. The one-shot readiness helpers normally show `Exited (0)`; that is successful completion, not an application failure.

---

## 6. Whole-project operations

Use both local Compose files together when you want one command to manage infrastructure and applications. Keep the same `.env` file and project name.

### 6.1 Start the whole project

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml up -d
```

### 6.2 Build and start the whole project

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml up -d --build
```

This builds services that have a `build:` definition. Infrastructure services use prebuilt images, so pull them separately if you specifically need newer infrastructure images.

### 6.3 Restart the whole project

Restart existing containers without rebuilding or reloading environment values:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml restart
```

Recreate containers using the current images and Compose configuration:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml up -d --force-recreate
```

### 6.4 Stop the whole project

Stop containers but keep them:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml stop
```

Stop and remove containers and the project-owned network, while keeping persistent data:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml down
```

### 6.5 Whole-project logs and status

```powershell
# Status
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml ps

# All logs
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml logs --tail 100

# Follow all logs live
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml logs -f
```

### 6.6 Which Compose file should I use?

| Scope | Compose file argument |
|---|---|
| Infrastructure only | `-f docker/docker-compose.yml` |
| Applications only | `-f docker/docker-compose.apps.yml` |
| Whole local project | `-f docker/docker-compose.yml -f docker/docker-compose.apps.yml` |

Always include `--env-file .env` when running from the repository root.

---

## 7. Docker concepts: build, start, restart, recreate

These words are related, but they do different jobs.

| Operation | What it does | Makes a new image? | Makes a new container? | Applies changed `.env` values? |
|---|---|---:|---:|---:|
| `build` | Builds an image from the Dockerfile and build context. | Yes | No | No; build-time args are separate from runtime environment. |
| `pull` | Downloads an image from its registry. | Downloads an existing image | No | No |
| `create` | Creates a container from an image and its configuration, without starting it. | No | Yes | Yes, if the create command uses the current configuration. |
| `start` | Starts an existing stopped container. | No | No | No |
| `restart` | Stops and starts the same container. | No | No | No |
| `up -d` | Creates missing containers and starts services; recreates containers when Compose detects relevant configuration or image changes. | Only with `--build` | If needed | When a container is recreated |
| `up -d --force-recreate` | Recreates containers even if Compose does not detect a change. | No, unless `--build` is added | Yes | Yes |
| `stop` | Stops containers but keeps them. | No | No | No |
| `down` | Stops and removes Compose containers and project-owned networks. | No | Removes existing containers | Not applicable |

### Which command should I use?

- **Changed Java source code:** `up -d --build <service>`.
- **Changed Dockerfile:** `up -d --build <service>`.
- **Changed only `.env` runtime values:** `up -d --force-recreate <service>` or recreate all affected services.
- **Just want to restart a service:** `restart <service>`.
- **Container is stopped and configuration has not changed:** `start <service>` or `up -d <service>`.
- **Want to stop the project but keep data:** `down` (without `-v`).

### Useful build variations

Build all application images without cache:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml build --no-cache
```

Build and recreate one service without using its dependencies as targets (only when dependencies are already running and ready):

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build --no-deps operator-service
```

If parallel Maven builds fail because of resource pressure, limit parallel Compose builds temporarily:

```powershell
$env:COMPOSE_PARALLEL_LIMIT = "2"
docker compose --env-file .env -f docker/docker-compose.apps.yml build
Remove-Item Env:COMPOSE_PARALLEL_LIMIT
```

---

## 8. PostgreSQL operations

PostgreSQL runs in the container named `postgres`, defined in `docker/docker-compose.yml`.

### 8.1 Start, stop, and restart PostgreSQL

```powershell
# Start or create PostgreSQL
docker compose --env-file .env -f docker/docker-compose.yml up -d postgres

# Stop PostgreSQL but keep its container and data
docker compose --env-file .env -f docker/docker-compose.yml stop postgres

# Start the stopped container
docker compose --env-file .env -f docker/docker-compose.yml start postgres

# Restart the existing container
docker compose --env-file .env -f docker/docker-compose.yml restart postgres
```

### 8.2 PostgreSQL logs

```powershell
docker compose --env-file .env -f docker/docker-compose.yml logs --tail 100 postgres
docker compose --env-file .env -f docker/docker-compose.yml logs -f postgres
```

### 8.3 Open PostgreSQL CLI

```powershell
docker exec -it postgres psql -U routenova -d postgres
```

This opens `psql` inside the running PostgreSQL container, connecting as `routenova` to the `postgres` database. Use the actual `POSTGRES_USER` value if it differs.

Useful commands inside `psql`:

```sql
\l           -- list databases
\du          -- list roles/users
\c user_db   -- connect to user_db
\dt          -- list tables in the current database
\q           -- exit psql
```

Run a query directly from PowerShell without opening an interactive prompt:

```powershell
docker exec postgres psql -U routenova -d postgres -c "\l"
docker exec postgres psql -U routenova -d postgres -c "\du"
```

### 8.4 Change the PostgreSQL password

The password must match in two places: the PostgreSQL role and the root `.env` file.

1. Open PostgreSQL CLI:

   ```powershell
   docker exec -it postgres psql -U routenova -d postgres
   ```

2. At the `postgres=#` prompt, run:

   ```sql
   \password routenova
   ```

3. Enter the new password twice. The characters will not appear while typing. Exit `psql`:

   ```sql
   \q
   ```

4. Update `POSTGRES_PASSWORD` in the root `.env` with the same new password. Do not print or commit it.

5. Recreate the application containers so they receive the updated password:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate
   ```

6. Check application logs and database connectivity.

> Do not change only the `.env` value and expect PostgreSQL to change its stored role password. The SQL password change and `.env` update are separate steps. The PostgreSQL container does not need to be recreated just because the role password changed.

### 8.5 Verify PostgreSQL connectivity

```powershell
# Check whether PostgreSQL is accepting connections
docker exec postgres pg_isready -U routenova -d postgres

# Query the server version
docker exec postgres psql -U routenova -d postgres -tAc "select version()"

# List databases
docker exec postgres psql -U routenova -d postgres -c "\l"

# Show host port mapping
docker port postgres
```

Expected host mapping: `5432/tcp -> 127.0.0.1:5434`.

### 8.6 Database connection host and port

| Connection source | Host | Port | Example |
|---|---|---:|---|
| Spring Boot services inside `routenova-net` | `postgres` | `5432` | `jdbc:postgresql://postgres:5432/operator_db` |
| DBeaver or another tool on Windows | `localhost` | `5434` | Host `localhost`, port `5434` |

The Compose mapping is `127.0.0.1:${POSTGRES_HOST_PORT:-5434}:${POSTGRES_PORT:-5432}`. The host port is for Windows tools; containers on the Docker network connect directly to `postgres:5432`.

### 8.7 Inspect PostgreSQL environment safely

List only environment variable names, not values:

```powershell
docker inspect postgres --format "{{range .Config.Env}}{{println .}}{{end}}" |
  Where-Object { $_ -match "^(POSTGRES_|PG)" } |
  ForEach-Object { ($_ -split "=", 2)[0] }
```

List database-name entries from `.env`:

```powershell
Get-Content .env | Where-Object { $_ -match "_DB_NAME=" }
```

Avoid commands that print passwords into shared terminals, screenshots, or chat.

---

## 9. Logs, inspection, and troubleshooting

### 9.1 General Docker status

```powershell
# Running containers
docker ps

# All containers, including stopped ones
docker ps -a

# Images stored locally
docker images

# Networks
docker network ls

# Volumes
docker volume ls

# Route Nova containers only
docker ps --filter "label=com.docker.compose.project=infra"
```

`docker ps` without a filter shows containers from every project on the machine, including RevoCart. Use the project-label filter when you only want Route Nova.

### 9.2 Logs

```powershell
# Infrastructure logs
docker compose --env-file .env -f docker/docker-compose.yml logs --tail 100

# Application logs
docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 100

# One service
docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 200 payment-service

# Follow live logs
docker compose --env-file .env -f docker/docker-compose.apps.yml logs -f payment-service

# Logs with timestamps
docker compose --env-file .env -f docker/docker-compose.apps.yml logs -t --tail 100 payment-service
```

### 9.3 Inspect containers

```powershell
# Full container configuration and state
docker inspect routenova-user-service

# Container status and restart count
docker inspect --format "status={{.State.Status}} exit={{.State.ExitCode}} restarts={{.RestartCount}}" routenova-user-service

# Health status (only if the container defines a health check)
docker inspect --format "{{.State.Health.Status}}" routenova-user-service

# Recent health-check details
docker inspect --format "{{json .State.Health}}" routenova-user-service
```

If a container has no health check, `.State.Health` may be absent. Use its state and logs instead.

### 9.4 Inspect networks and volumes

```powershell
# Show containers connected to the Route Nova network
docker network inspect routenova-net

# Inspect named volumes
docker volume inspect infra_redis_data
docker volume inspect infra_kafka_data
docker volume inspect infra_minio_data

# Confirm the PostgreSQL host bind-mount directory exists
Test-Path database\postgres\data
```

### 9.5 Resource usage

```powershell
# Live resource usage for running containers
docker stats

# One-time snapshot
docker stats --no-stream

# Selected Route Nova containers
docker stats --no-stream postgres routenova-user-service routenova-api-gateway
```

### 9.6 Run a command inside a service container

```powershell
# Open a shell (if the image includes sh)
docker compose --env-file .env -f docker/docker-compose.apps.yml exec user-service sh

# Run a command without opening a shell
docker compose --env-file .env -f docker/docker-compose.apps.yml exec user-service printenv
```

Use `exec` only when the container is running. Minimal runtime images may not contain a shell or debugging utilities.

### 9.7 Copy files to or from a container

```powershell
# Copy a file from the host into a running container
docker compose --env-file .env -f docker/docker-compose.apps.yml cp .\local-file.txt user-service:/tmp/local-file.txt

# Copy a file from a container to the host
docker compose --env-file .env -f docker/docker-compose.apps.yml cp user-service:/tmp/output.txt .\output.txt
```

Use this for temporary debugging or file inspection. Do not use it as a substitute for the project's normal build or deployment process.

### 9.8 Show processes and Compose events

```powershell
# Processes running in application containers
docker compose --env-file .env -f docker/docker-compose.apps.yml top

# Stream Compose lifecycle events; press Ctrl+C to stop
docker compose --env-file .env -f docker/docker-compose.apps.yml events
```

### 9.9 Wait command — what it does

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml wait user-service
```

`wait` waits for the specified container to stop and then reports its exit code. It is **not** a command to wait until a service becomes healthy. Use `ps`, health checks, or the project's readiness helpers to check readiness.

### 9.10 PostgreSQL authentication or connection failure

1. Check PostgreSQL status and logs:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.yml ps postgres
   docker compose --env-file .env -f docker/docker-compose.yml logs --tail 100 postgres
   ```

2. Confirm the application uses the Docker-internal host and port (`postgres:5432`). Do not use `localhost:5434` in a container-to-container JDBC URL.

3. Inspect non-secret PostgreSQL connection variables in the application container:

   ```powershell
   docker inspect routenova-user-service --format "{{range .Config.Env}}{{println .}}{{end}}" |
     Select-String "^POSTGRES_HOST=|^POSTGRES_PORT=|^USER_DB_NAME="
   ```

4. Check that the password in `.env` matches the password stored by the PostgreSQL role. If they differ, follow Section 8.4. Do not delete database data.

5. Test connectivity from a temporary PostgreSQL client container on the Route Nova network:

   ```powershell
   docker run --rm --network routenova-net --env-file .env postgres:16-alpine sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h postgres -p 5432 -U "$POSTGRES_USER" -d postgres -tAc "select 1"'
   ```

   This command uses the password from `.env` without putting it directly in the command text. Avoid sharing its output alongside secrets or environment dumps.

6. Confirm the target database exists:

   ```powershell
   docker exec postgres psql -U routenova -d postgres -c "\l"
   ```

### 9.11 Application startup failure

```powershell
# Check application status
docker compose --env-file .env -f docker/docker-compose.apps.yml ps

# Inspect recent logs
docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 200 user-service

# Check exit code and restart count
docker inspect --format "exit={{.State.ExitCode}} restarts={{.RestartCount}}" routenova-user-service
```

Common causes include infrastructure not running, missing `routenova-net`, wrong database credentials, missing database, an application port conflict, or an outdated image.

After fixing the cause, rebuild and start the affected service if its code or image changed:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build user-service
```

If only its runtime environment changed, recreate without rebuilding:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate user-service
```

### 9.12 Port conflict

Check which Windows process is using port `8080`:

```powershell
Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue |
  Select-Object LocalAddress, LocalPort, State, OwningProcess
```

Check the Gateway container's published port:

```powershell
docker ps --filter "name=routenova-api-gateway" --format "{{.Names}} {{.Ports}}"
```

If you change a host port in `.env` (for example `GATEWAY_HOST_PORT`), recreate the affected container:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate api-gateway
```

Infrastructure host-port variables include `POSTGRES_HOST_PORT`, `REDIS_HOST_PORT`, `KAFKA_HOST_PORT`, `MINIO_API_HOST_PORT`, and `MINIO_CONSOLE_HOST_PORT`.

### 9.13 Unhealthy container

```powershell
# Check health state
docker inspect --format "{{.State.Health.Status}}" routenova-user-service

# Review health-check history
docker inspect --format "{{json .State.Health}}" routenova-user-service

# Review application logs
docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 100 user-service
```

Fix the underlying problem first, then recreate or rebuild the affected service as appropriate. Recreating a container without fixing the cause will usually not solve an application-level failure.

---

## 10. Cleanup and data safety

### 10.1 Understand the cleanup commands

| Command | Stops containers | Removes containers | Removes project network | Removes images | Removes persistent data |
|---|---:|---:|---:|---:|---:|
| `docker compose stop` | Yes | No | No | No | No |
| `docker compose down` | Yes | Yes | Yes, if owned by this Compose project | No | No |
| `docker compose down --rmi local` | Yes | Yes | Yes, if owned by this Compose project | Removes project-built local images | No |
| `docker compose down -v` | Yes | Yes | Yes, if owned by this Compose project | No | **Yes, named volumes** |

### 10.2 Safe stop and remove

Stop applications first:

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml down
```

Then stop infrastructure:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml down
```

Or stop both Compose files together:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml down
```

These commands remove containers and the project-owned network but preserve the PostgreSQL bind-mounted data and the Redis, Kafka, and MinIO named volumes.

### 10.3 Remove local application images

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml down --rmi local
```

This removes local images built by the application Compose project. The next build/start will need to build them again. It does not remove persistent data.

### 10.4 Destructive volume removal — avoid for routine work

> **WARNING: `down -v` removes named volumes declared by the Compose project. This can permanently delete stored data. Do not use it for normal stopping, restarting, rebuilding, or password changes.**

```powershell
# DESTRUCTIVE — do not run as a routine command
docker compose --env-file .env -f docker/docker-compose.yml down -v
```

For this project, the named volumes at risk are:

- `infra_redis_data`
- `infra_kafka_data`
- `infra_minio_data`

PostgreSQL currently uses a host bind mount at `database/postgres/data`, not a named volume, so this particular `down -v` does not remove that host folder. However, never assume database data is safe when using volume-removal commands, and never delete `database/postgres/data` during normal development.

### 10.5 Safety rules

- Never use `down -v` for routine stop, restart, or rebuild operations.
- Never delete `database/postgres/data` or the named volumes listed above during normal development.
- Do not use broad cleanup commands such as `docker system prune`, `docker system prune -a`, `docker volume prune`, `docker container prune`, `docker image prune -a`, or `docker network prune` for this project; they can affect unrelated projects.
- Do not stop, remove, rebuild, or modify RevoCart containers, images, networks, volumes, or data.
- Use targeted Route Nova Compose commands instead of machine-wide cleanup commands.

---

## 11. Common development workflows

### Workflow A — First-time startup

1. Check Docker:

   ```powershell
   docker --version
   docker compose version
   docker info
   ```

2. Check `.env`. If missing, create it from the example and then edit it:

   ```powershell
   Test-Path .env
   Copy-Item .env.example .env
   ```

   Run `Copy-Item` only if `.env` does not already exist; do not overwrite a working `.env`.

3. Validate both Compose files:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.yml config --quiet
   docker compose --env-file .env -f docker/docker-compose.apps.yml config --quiet
   ```

4. Start infrastructure:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.yml up -d
   ```

5. Check infrastructure status and wait for it to become healthy:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.yml ps
   docker compose --env-file .env -f docker/docker-compose.yml logs --tail 50
   ```

6. Build and start applications:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build
   ```

7. Verify application status and Gateway health:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml ps
   Invoke-RestMethod http://localhost:8080/actuator/health
   ```

### Workflow B — Daily startup

If the containers already exist and the code has not changed, no build is needed:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml up -d
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d
```

Then check status:

```powershell
docker ps --filter "label=com.docker.compose.project=infra" --format "table {{.Names}}\t{{.Status}}"
```

### Workflow C — You changed one microservice

Example: you changed `booking-service` code.

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build booking-service
docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 100 booking-service
docker compose --env-file .env -f docker/docker-compose.apps.yml ps booking-service
```

This rebuilds and updates the selected service. It does not rebuild PostgreSQL, Redis, Kafka, MinIO, or every other application.

### Workflow D — You changed an environment variable

For an application variable, recreate the affected application container(s):

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate operator-service
```

For a PostgreSQL host-port change, recreate PostgreSQL:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml up -d --force-recreate postgres
docker port postgres
```

For a PostgreSQL account password change, follow Workflow E below. A plain `restart` does not reload new environment values.

### Workflow E — You changed the PostgreSQL account password

1. Change the password in PostgreSQL using `\password routenova` (Section 8.4).
2. Update `POSTGRES_PASSWORD` in root `.env` to the same new value.
3. Recreate the application containers so they receive the updated credentials:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate
   ```

4. Check logs and verify database connectivity. PostgreSQL itself does not need to be recreated solely because its role password changed.

### Workflow F — PostgreSQL Compose configuration changed

If you changed PostgreSQL container settings in `docker/docker-compose.yml` (for example, a port mapping or health check), recreate only PostgreSQL:

```powershell
docker compose --env-file .env -f docker/docker-compose.yml up -d --force-recreate postgres
```

The existing bind mount `database/postgres/data` is reused, so the database data remains. Do not change the data path or delete the directory as part of a normal configuration update.

If `docker/init.sh` changes, remember that the official PostgreSQL initialization process runs scripts only when the data directory is empty. It will not rerun the script against an already initialized database. Do not delete the data directory to force it to run again.

### Workflow G — Stop everything safely

```powershell
docker compose --env-file .env -f docker/docker-compose.apps.yml down
docker compose --env-file .env -f docker/docker-compose.yml down
```

This removes the containers but keeps PostgreSQL, Redis, Kafka, and MinIO persistent data. Do not add `-v`.

### Workflow H — Troubleshoot a failed service

Example: `payment-service` is unhealthy or restarting.

1. Check its status:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml ps payment-service
   ```

2. Read recent logs:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml logs --tail 200 payment-service
   ```

3. Check exit code and restart count:

   ```powershell
   docker inspect --format "exit={{.State.ExitCode}} restarts={{.RestartCount}}" routenova-payment-service
   ```

4. Fix the actual cause, then rebuild if source or image changed:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build payment-service
   ```

5. Check status again:

   ```powershell
   docker compose --env-file .env -f docker/docker-compose.apps.yml ps payment-service
   ```

---

## 12. Command reference

| Operation | Command | Scope |
|---|---|---|
| Validate infrastructure Compose | `docker compose --env-file .env -f docker/docker-compose.yml config --quiet` | Infrastructure |
| Validate applications Compose | `docker compose --env-file .env -f docker/docker-compose.apps.yml config --quiet` | Applications |
| Start infrastructure | `docker compose --env-file .env -f docker/docker-compose.yml up -d` | Infrastructure |
| Stop infrastructure | `docker compose --env-file .env -f docker/docker-compose.yml down` | Infrastructure; data kept |
| Start all applications | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d` | Applications |
| Build all application images | `docker compose --env-file .env -f docker/docker-compose.apps.yml build` | Applications |
| Build and start all applications | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build` | Applications |
| Rebuild one service | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --build operator-service` | One application |
| Recreate one service | `docker compose --env-file .env -f docker/docker-compose.apps.yml up -d --force-recreate operator-service` | One application |
| Follow one service's logs | `docker compose --env-file .env -f docker/docker-compose.apps.yml logs -f operator-service` | One application |
| Start whole project | `docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml up -d` | Full project |
| Build and start whole project | `docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml up -d --build` | Full project |
| Stop whole project | `docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml down` | Full project; data kept |
| View whole-project logs | `docker compose --env-file .env -f docker/docker-compose.yml -f docker/docker-compose.apps.yml logs -f` | Full project |
| PostgreSQL CLI | `docker exec -it postgres psql -U routenova -d postgres` | Database |
| PostgreSQL port mapping | `docker port postgres` | Database |
| Gateway health | `Invoke-RestMethod http://localhost:8080/actuator/health` | Application |

---

## Final notes

- Run commands from the Route Nova repository root.
- Use the root `.env`; never commit it or expose its secret values.
- The Compose project name is `infra`; the shared network is `routenova-net`.
- Start infrastructure before applications when using the two Compose files separately.
- Docker services connect to PostgreSQL at `postgres:5432`. Windows tools such as DBeaver connect to `localhost:5434`.
- PostgreSQL data is stored in `database/postgres/data`. Do not delete it during normal development.
- `down` keeps persistent data. `down -v` removes named volumes and is destructive.
- Do not run broad Docker prune commands or modify RevoCart resources.
- `docker/docker-compose.prod.yml` is for production-only use; the commands in this guide are for local development.
