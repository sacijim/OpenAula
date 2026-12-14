#!/usr/bin/env bash
# =============================================================
# Publica el código en el servidor.
# Lo ejecuta GitHub Actions al integrar en main, o a mano desde la PC de desarrollo
# (Git Bash en Windows, o Linux/macOS):
#
#   ./scripts/actualizar_servidor.sh            # todos los servicios
#   ./scripts/actualizar_servidor.sh frontend   # solo uno de los servicios
#
# Variables:
#   SERVIDOR       usuario@host del servidor (obligatoria)
#   SOLO_COPIAR    =1 envía el código sin levantar nada (primera vez en un servidor nuevo)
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

SERVIDOR="${SERVIDOR:?Indica SERVIDOR=usuario@host}"
DESTINO="${DESTINO:-openaula}"
SERVICIOS="$*"
read -r -a OPCIONES <<< "${SSH_OPCIONES:-}"

# En el servidor se borran antes las carpetas de código fuente, para que un archivo
# eliminado en el repositorio no siga compilándose allá.
tar --exclude='frontend/node_modules' --exclude='frontend/dist' --exclude='frontend/.env' \
    --exclude='backend/target' --exclude='backend/uploads' \
    -czf - backend frontend database nginx scripts docker-compose.yml .env.example README.md |
  ssh ${OPCIONES[@]+"${OPCIONES[@]}"} "$SERVIDOR" "set -e
    paquete=\$(mktemp)
    cat > \"\$paquete\"
    mkdir -p $DESTINO
    cd $DESTINO
    rm -rf backend/src frontend/src
    tar -xzf \"\$paquete\"
    rm -f \"\$paquete\"
    [ '${SOLO_COPIAR:-}' = 1 ] && exit 0
    docker compose up -d --build $SERVICIOS
    # Un cambio en la configuración de Nginx solo se aplica al reiniciarlo.
    docker compose restart nginx
    # Apuntes (PDF) y código (ZIP) del curso incluido: se copian a la carpeta de materiales del backend.
    if [ -d database/materiales_curso ]; then docker compose cp database/materiales_curso/. backend:/app/materiales/; fi
    docker image prune -f > /dev/null
    docker compose ps"
echo "Publicado en $SERVIDOR"
