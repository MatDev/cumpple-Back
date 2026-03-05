#!/bin/bash
# Crea múltiples bases de datos en el mismo servidor PostgreSQL
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
    CREATE DATABASE cumpple_auth;
    CREATE DATABASE cumpple_users;
    CREATE DATABASE cumpple_calendar;
    GRANT ALL PRIVILEGES ON DATABASE cumpple_auth TO $POSTGRES_USER;
    GRANT ALL PRIVILEGES ON DATABASE cumpple_users TO $POSTGRES_USER;
    GRANT ALL PRIVILEGES ON DATABASE cumpple_calendar TO $POSTGRES_USER;
EOSQL
