#!/usr/bin/env bash
# =============================================================
# Publica el código en el servidor.
# Lo ejecuta GitHub Actions al integrar en main, o a mano desde la PC de desarrollo
# (Git Bash en Windows, o Linux/macOS):
#
#   ./scripts/actualizar_servidor.sh            # backend + frontend
#   ./scripts/actualizar_servidor.sh frontend   # solo uno de los servicios
#
# Variables opcionales:
#   SERVIDOR       usuario@host del servidor
#   DESTINO        carpeta en el servidor (por defecto "openaula", dentro del inicio del usuario)
#   SSH_OPCIONES   opciones de ssh (clave, puerto...)
#
# Qué hace:
#   1. Empaqueta solo lo necesario para construir y correr (sin documentos, .git ni compilados).
#   2. Lo envía por SSH (por la entrada estándar, sin scp) a la carpeta DESTINO.
#   3. En el servidor: docker compose up -d --build (solo reconstruye lo que cambió).
# El .env y los certificados del servidor NO se tocan: viven solo allá.
# =============================================================
set -euo pipefail
cd "$(dirname "$0")/.."

SERVIDOR="${SERVIDOR:-maricielo@198.245.52.24}"
DESTINO="${DESTINO:-openaula}"
SERVICIOS="${*:-backend frontend}"
read -r -a OPCIONES <<< "${SSH_OPCIONES:-}"

# En el servidor se borran antes las carpetas de código fuente, para que un archivo
# eliminado en el repositorio no siga compilándose allá.
tar --exclude='frontend/node_modules' --exclude='frontend/dist' --exclude='frontend/.env' \
    --exclude='backend/target' --exclude='backend/uploads' \
    -czf - backend frontend database scripts docker-compose.yml .env.example README.md |
  ssh ${OPCIONES[@]+"${OPCIONES[@]}"} "$SERVIDOR" "set -e
    paquete=\$(mktemp)
    cat > \"\$paquete\"
    cd $DESTINO
    rm -rf backend/src frontend/src
    tar -xzf \"\$paquete\"
    rm -f \"\$paquete\"
    docker compose up -d --build $SERVICIOS
    docker image prune -f > /dev/null
    docker compose ps"
echo "Publicado en $SERVIDOR"
