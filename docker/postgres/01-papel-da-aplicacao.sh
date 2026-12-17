#!/bin/sh
# Cria o papel da aplicação na primeira inicialização do volume (#110). O POSTGRES_USER é o dono do schema e
# roda as migrations; a aplicação conecta com APP_DB_USERNAME, que recebe só permissão de dados a cada
# inicialização (src/main/resources/db/migration/afterMigrate.sql).
set -eu

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
    -v app_user="$APP_DB_USERNAME" -v app_password="$APP_DB_PASSWORD" <<'SQL'
create role :"app_user" login password :'app_password';
SQL
