#!/usr/bin/env bash
# =============================================================
# Publica los cambios locales en el servidor de Azure.
# Se ejecuta en la PC de desarrollo (Git Bash en Windows, o Linux/macOS):
#
#   ./scripts/actualizar_servidor.sh            # backend + frontend
#   ./scripts/actualizar_servidor.sh frontend   # solo uno de los servicios
#
# Qué hace:
#   1. Empaqueta el código (sin node_modules, target, .env ni certificados).
#   2. Lo copia por SSH a /opt/openaula en la VM.
#   3. En la VM: docker compose up -d --build (solo reconstruye lo que cambió).
# El .env y los certificados del servidor NO se tocan: viven solo allá.
# =============================================================
set -euo pipefail
cd "$(dirname "$0")/.."

SERVIDOR="${SERVIDOR:-openaula@openaula.aurx.pro}"   # usuario@host de la VM
DESTINO=/opt/openaula
SERVICIOS="${*:-backend frontend}"

PAQUETE="$(mktemp -d)/openaula.tar.gz"
tar --exclude='./frontend/node_modules' --exclude='./frontend/dist' \
    --exclude='./backend/target' --exclude='./backend/uploads' \
    --exclude='./semana03-poo/target' --exclude='./.env' --exclude='./certs' \
    -czf "$PAQUETE" .
echo "Paquete: $(du -h "$PAQUETE" | cut -f1)"

scp -q "$PAQUETE" "$SERVIDOR:/tmp/openaula.tar.gz"
ssh "$SERVIDOR" "set -e
  cd $DESTINO
  tar -xzf /tmp/openaula.tar.gz && rm /tmp/openaula.tar.gz
  docker compose up -d --build $SERVICIOS
  docker image prune -f > /dev/null
  docker compose ps"
echo "Listo: https://openaula.aurx.pro"
