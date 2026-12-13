#!/usr/bin/env bash
# =============================================================
# Obtiene o renueva el certificado HTTPS gratuito de Let's Encrypt
# y lo copia a ./certs para que Tomcat (frontend y backend) lo usen.
# Uso:  sudo ./scripts/certificados.sh
# Programar la renovación mensual:  sudo crontab -e  y agregar
#   0 4 1 * * cd /opt/openaula && ./scripts/certificados.sh >> /var/log/openaula-cert.log 2>&1
# =============================================================
set -euo pipefail
cd "$(dirname "$0")/.."
source .env

# El puerto 80 debe quedar libre unos segundos para que Let's Encrypt valide el dominio.
docker compose stop frontend || true

docker run --rm -p 80:80 \
  -v /etc/letsencrypt:/etc/letsencrypt \
  certbot/certbot certonly --standalone --non-interactive --agree-tos \
  --register-unsafely-without-email --keep-until-expiring --expand -d "$DOMINIO" -d "$DOMINIO_API"

mkdir -p certs
cp -L "/etc/letsencrypt/live/$DOMINIO/fullchain.pem" certs/fullchain.pem
cp -L "/etc/letsencrypt/live/$DOMINIO/privkey.pem" certs/privkey.pem
# Solo el usuario del backend (10001) puede leer la clave privada; Tomcat del frontend corre como root.
chown 10001:10001 certs/privkey.pem certs/fullchain.pem
chmod 600 certs/privkey.pem
chmod 644 certs/fullchain.pem

docker compose start frontend || true
echo "Certificado listo para $DOMINIO y $DOMINIO_API"
