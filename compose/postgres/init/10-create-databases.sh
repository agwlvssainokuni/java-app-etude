#!/bin/bash
# 初回の起動（データのディレクトリが空のとき）にだけ実行される。
# アプリの DB（appdb）と Keycloak の DB（keycloakdb）を、それぞれの利用者の持ち物として作る。
set -euo pipefail

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
    -v app_password="$APP_DB_PASSWORD" \
    -v keycloak_password="$KEYCLOAK_DB_PASSWORD" <<'SQL'
CREATE ROLE app LOGIN PASSWORD :'app_password';
CREATE DATABASE appdb OWNER app ENCODING 'UTF8' TEMPLATE template0;

CREATE ROLE keycloak LOGIN PASSWORD :'keycloak_password';
CREATE DATABASE keycloakdb OWNER keycloak ENCODING 'UTF8' TEMPLATE template0;
SQL
