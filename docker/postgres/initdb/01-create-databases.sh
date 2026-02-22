#!/usr/bin/env sh
set -eu

# Postgres official image runs scripts in /docker-entrypoint-initdb.d
# only when initializing a brand-new data directory.

create_db_if_missing() {
  db="$1"
  exists="$(psql -U "$POSTGRES_USER" -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='${db}'")"
  if [ "$exists" != "1" ]; then
    echo "Creating database: $db"
    createdb -U "$POSTGRES_USER" "$db"
  else
    echo "Database already exists: $db"
  fi
}

create_db_if_missing "todoapp_local"
create_db_if_missing "todoapp_uat"
create_db_if_missing "todoapp_prod"

