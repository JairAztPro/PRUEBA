#!/bin/bash
# Se ejecuta UNA sola vez, cuando MySQL inicializa un volumen vacío.
# Crea la base de pruebas y da permisos al usuario de la aplicación, para correr
# "mvnw clean verify" contra este MySQL (CHIPZONE_TEST_DB_URL, ver README).
set -euo pipefail
mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS bd_chipzone_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON bd_chipzone_test.* TO '${MYSQL_USER}'@'%';
FLUSH PRIVILEGES;
SQL
