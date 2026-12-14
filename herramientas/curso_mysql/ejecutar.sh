#!/usr/bin/env bash
# Ejecuta cada script del curso de MySQL en un MySQL 8.4 temporal (Docker) y guarda su salida REAL en salidas/.
# Se ejecutan en orden porque cada uno parte de lo que dejó el anterior, como en las lecciones.
set -euo pipefail
cd "$(dirname "$0")"
NOMBRE=openaula-curso-mysql
docker rm -f "$NOMBRE" >/dev/null 2>&1 || true
docker run -d --name "$NOMBRE" -e MYSQL_ROOT_PASSWORD=raiz -e TZ=America/Lima mysql:8.4 >/dev/null
trap 'docker rm -f "$NOMBRE" >/dev/null 2>&1 || true' EXIT
until docker exec "$NOMBRE" mysql -uroot -praiz -e "SELECT 1" >/dev/null 2>&1; do sleep 2; done
rm -rf salidas && mkdir salidas
for f in [0-9][0-9]_*.sql; do
  # --table dibuja los resultados como en la consola; -vvv no se usa para no repetir cada sentencia.
  # Los errores (por ejemplo, una restricción que se viola a propósito) también quedan en la salida.
  docker exec -i "$NOMBRE" mysql -uroot -praiz --table --default-character-set=utf8mb4 --force < "$f" \
    2>&1 | grep -v "Using a password on the command line" > "salidas/${f%.sql}.txt" || true
  echo "ok $f"
done
