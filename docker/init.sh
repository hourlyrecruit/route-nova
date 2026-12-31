#!/usr/bin/env bash
set -e

: "${POSTGRES_USER:?POSTGRES_USER is required}"

create_db() {
  local db="$1"
  if ! psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -tAc "SELECT 1 FROM pg_database WHERE datname='${db}'" | grep -q 1; then
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -c "CREATE DATABASE ${db} OWNER \"${POSTGRES_USER}\" TEMPLATE template0;"
  else
    # Keep existing data. Only make sure the shared account owns the database.
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -c "ALTER DATABASE ${db} OWNER TO \"${POSTGRES_USER}\";"
  fi
}

# One shared PostgreSQL account owns all ten service databases.
for db in user_db search_db operator_db seat_db booking_db payment_db tracking_db notification_db analytics_db ai_db; do
  create_db "$db"
done

echo "Route Nova databases initialized with shared owner ${POSTGRES_USER}."
