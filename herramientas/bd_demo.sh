#!/usr/bin/env bash
# Recrea la base de datos LOCAL de demostración desde cero (borra lo que tuviera).
# La necesitan limpia "mvn test" y capturar_pantallas.py. Detén antes el backend.
# Uso (Git Bash):  ./herramientas/bd_demo.sh
set -euo pipefail
cd "$(dirname "$0")/../openaula/database"
NOMBRE=openaula-mysql-local
DIR="$(command -v cygpath >/dev/null && cygpath -m "$PWD" || echo "$PWD")"
docker rm -f "$NOMBRE" >/dev/null 2>&1 || true
MSYS_NO_PATHCONV=1 docker run -d --name "$NOMBRE" -p 127.0.0.1:3306:3306 \
  -e MYSQL_ROOT_PASSWORD=rootlocal -e MYSQL_DATABASE=openaula \
  -e MYSQL_USER=openaula -e MYSQL_PASSWORD=openaula -e TZ=America/Lima \
  -v "$DIR/01_schema.sql:/docker-entrypoint-initdb.d/01_schema.sql:ro" \
  -v "$DIR/02_datos_iniciales.sql:/docker-entrypoint-initdb.d/02_datos_iniciales.sql:ro" \
  -v "$DIR/03_datos_demo.sql:/docker-entrypoint-initdb.d/03_datos_demo.sql:ro" \
  mysql:8.4 >/dev/null
for _ in $(seq 1 60); do
  if docker logs "$NOMBRE" 2>&1 | grep -q "ready for connections.*port: 3306"; then echo "Base demo lista"; exit 0; fi
  sleep 2
done
echo "MySQL no arrancó a tiempo; revisa: docker logs $NOMBRE" >&2; exit 1
