#!/usr/bin/env bash
# =============================================================
# Obtiene o renueva el certificado HTTPS gratuito de Let's Encrypt
# y lo copia a ./certs, que es de donde lo lee Nginx.
# Uso:  sudo ./scripts/certificados.sh
#
# Let's Encrypt comprueba el dominio por el puerto 80: Nginx se detiene unos segundos.
#
# La renovación semanal la programa preparar_servidor.sh. A mano:  sudo crontab -e  y agregar
#   0 4 * * 1 cd /home/USUARIO/openaula && ./scripts/certificados.sh >> /var/log/openaula-cert.log 2>&1
# =============================================================
set -euo pipefail
cd "$(dirname "$0")/.."
source .env

# El puerto 80 debe quedar libre unos segundos para que Let's Encrypt valide el dominio.
docker compose stop nginx || true
docker run --rm -p 80:80 -v /etc/letsencrypt:/etc/letsencrypt \
  certbot/certbot certonly --standalone --non-interactive --agree-tos --register-unsafely-without-email \
  --keep-until-expiring --cert-name "$DOMINIO" -d "$DOMINIO"

mkdir -p certs
cp -L "/etc/letsencrypt/live/$DOMINIO/fullchain.pem" certs/fullchain.pem
cp -L "/etc/letsencrypt/live/$DOMINIO/privkey.pem" certs/privkey.pem
chmod 600 certs/privkey.pem
chmod 644 certs/fullchain.pem

# Vuelve a arrancar Nginx con el certificado nuevo. Si aún no hay contenedores, no hace nada.
docker compose start nginx || true
echo "Certificado listo para $DOMINIO"
