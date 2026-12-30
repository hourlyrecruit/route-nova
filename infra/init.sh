#!/usr/bin/env bash
set -e

create_role() {
  local role="$1"
  local password="$2"
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -c \
    "DO \$\$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname='${role}') THEN CREATE USER ${role} WITH PASSWORD '${password}'; END IF; END \$\$;"
}

create_db() {
  local db="$1"
  local owner="$2"
  if ! psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -tAc "SELECT 1 FROM pg_database WHERE datname='${db}'" | grep -q 1; then
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -c "CREATE DATABASE ${db} OWNER ${owner} TEMPLATE template0;"
  fi
}

# Passwords come only from environment variables; no hardcoded secrets.
create_role "user_svc" "${USER_DB_PASSWORD:?USER_DB_PASSWORD is required}"
create_role "search_svc" "${SEARCH_DB_PASSWORD:?SEARCH_DB_PASSWORD is required}"
create_role "operator_svc" "${OPERATOR_DB_PASSWORD:?OPERATOR_DB_PASSWORD is required}"
create_role "analytics_svc" "${ANALYTICS_DB_PASSWORD:?ANALYTICS_DB_PASSWORD is required}"
create_role "seat_svc" "${SEAT_DB_PASSWORD:?SEAT_DB_PASSWORD is required}"
create_role "booking_svc" "${BOOKING_DB_PASSWORD:?BOOKING_DB_PASSWORD is required}"
create_role "payment_svc" "${PAYMENT_DB_PASSWORD:?PAYMENT_DB_PASSWORD is required}"
create_role "tracking_svc" "${TRACKING_DB_PASSWORD:?TRACKING_DB_PASSWORD is required}"
create_role "notification_svc" "${NOTIFICATION_DB_PASSWORD:?NOTIFICATION_DB_PASSWORD is required}"
create_role "ai_svc" "${AI_DB_PASSWORD:?AI_DB_PASSWORD is required}"

create_db "user_db" "user_svc"
create_db "search_db" "search_svc"
create_db "operator_db" "operator_svc"
create_db "analytics_db" "analytics_svc"
create_db "seat_db" "seat_svc"
create_db "booking_db" "booking_svc"
create_db "payment_db" "payment_svc"
create_db "tracking_db" "tracking_svc"
create_db "notification_db" "notification_svc"
create_db "ai_db" "ai_svc"

echo "Route Nova databases initialized."