#!/usr/bin/env bash
# =============================================================
# Deja listo un VPS recién creado (Debian 13 o Ubuntu 24.04). Se ejecuta una sola vez,
# en el servidor, desde la carpeta del proyecto:
#
#   sudo ./scripts/preparar_servidor.sh
#
# Hace:
#   1. Instala Docker y Docker Compose desde los repositorios del sistema.
#   2. Crea 2 GB de memoria de intercambio si no hay ninguna (la compilación los agradece).
#   3. Permite que tu usuario maneje Docker sin sudo (equivale a darle permisos de administrador).
#   4. Crea el .env con claves aleatorias, si aún no existe (nunca pisa uno existente).
#   5. Programa la revisión semanal del certificado HTTPS.
# Variables opcionales: DOMINIO y DOMINIO_API.
# =============================================================
set -euo pipefail
cd "$(dirname "$0")/.."

[ "$(id -u)" -eq 0 ] || { echo "Ejecútalo con sudo." >&2; exit 1; }
USUARIO="${SUDO_USER:-root}"
DOMINIO="${DOMINIO:-openaula.cieker.xyz}"
DOMINIO_API="${DOMINIO_API:-api.$DOMINIO}"

echo "== Paquetes"
export DEBIAN_FRONTEND=noninteractive
apt-get update -qq
# Ubuntu llama al complemento "docker-compose-v2"; Debian 13, "docker-compose".
if apt-cache show docker-compose-v2 > /dev/null 2>&1; then
  apt-get install -y -qq docker.io docker-compose-v2 ca-certificates curl cron openssl
else
  apt-get install -y -qq docker.io docker-cli docker-compose ca-certificates curl cron openssl
fi
systemctl enable --now docker cron
docker compose version

echo "== Memoria de intercambio"
if [ -z "$(swapon --noheadings --show)" ]; then
  fallocate -l 2G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile > /dev/null
  swapon /swapfile
  grep -q '^/swapfile ' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

if [ "$USUARIO" != root ]; then
  usermod -aG docker "$USUARIO"
fi

echo "== Archivo .env"
if [ -f .env ]; then
  echo ".env ya existe: no se toca."
else
  umask 077
  sed -e "s|^DOMINIO=.*|DOMINIO=$DOMINIO|" \
      -e "s|^DOMINIO_API=.*|DOMINIO_API=$DOMINIO_API|" \
      -e "s|^DB_ROOT_CLAVE=.*|DB_ROOT_CLAVE=$(openssl rand -hex 24)|" \
      -e "s|^DB_CLAVE=.*|DB_CLAVE=$(openssl rand -hex 24)|" \
      -e "s|^JWT_SECRETO=.*|JWT_SECRETO=$(openssl rand -base64 48 | tr -d '\n')|" \
      -e "s|^ADMIN_EMAILS=.*|ADMIN_EMAILS=|" \
      .env.example > .env
  chown "$USUARIO" .env
  echo ".env creado. Faltan, cuando los tengas: ADMIN_EMAILS, claves de Google/Microsoft y GEMINI_API_KEY."
fi

echo "== Renovación del certificado"
TAREA="0 4 * * 1 cd $PWD && ./scripts/certificados.sh >> /var/log/openaula-cert.log 2>&1"
{ crontab -l 2>/dev/null | grep -v 'scripts/certificados.sh' || true; echo "$TAREA"; } | crontab -

cat <<FIN

Servidor listo. Sigue:
  1. En el DNS, registros A de $DOMINIO y $DOMINIO_API hacia la IP de este servidor (sin proxy).
  2. sudo ./scripts/certificados.sh
  3. sudo docker compose up -d --build
Cierra la sesión y vuelve a entrar para usar docker sin sudo.
FIN
