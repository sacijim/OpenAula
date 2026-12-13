#!/usr/bin/env bash
# =============================================================
# Obtiene o renueva el certificado HTTPS gratuito de Let's Encrypt
# y lo copia a ./certs para que Tomcat (frontend y backend) lo usen.
# Uso:  sudo ./scripts/certificados.sh
#
# Dos formas de demostrar que el dominio es nuestro:
#   - Por el puerto 80 (normal). Detiene el frontend unos segundos.
#   - Por DNS con Cloudflare, si existe el archivo cloudflare.ini. Es la que sirve cuando
#     otra aplicación ocupa el puerto 80. El archivo lleva una sola línea y permisos 600:
#       dns_cloudflare_api_token = <token con permiso Zone:DNS:Edit solo del dominio>
#
# La renovación semanal la programa preparar_servidor.sh. A mano:  sudo crontab -e  y agregar
#   0 4 * * 1 cd /home/USUARIO/openaula && ./scripts/certificados.sh >> /var/log/openaula-cert.log 2>&1
# =============================================================
set -euo pipefail
cd "$(dirname "$0")/.."
source .env

COMUNES=(--non-interactive --agree-tos --register-unsafely-without-email --keep-until-expiring
         --expand --cert-name "$DOMINIO" -d "$DOMINIO" -d "$DOMINIO_API")

if [ -f cloudflare.ini ]; then
  chmod 600 cloudflare.ini
  docker run --rm \
    -v /etc/letsencrypt:/etc/letsencrypt \
    -v "$PWD/cloudflare.ini:/cloudflare.ini:ro" \
    certbot/dns-cloudflare certonly --dns-cloudflare --dns-cloudflare-credentials /cloudflare.ini \
    --dns-cloudflare-propagation-seconds 30 "${COMUNES[@]}"
else
  # El puerto 80 debe quedar libre unos segundos para que Let's Encrypt valide el dominio.
  docker compose stop frontend || true
  docker run --rm -p 80:80 -v /etc/letsencrypt:/etc/letsencrypt \
    certbot/certbot certonly --standalone "${COMUNES[@]}"
fi

mkdir -p certs
cp -L "/etc/letsencrypt/live/$DOMINIO/fullchain.pem" certs/fullchain.pem
cp -L "/etc/letsencrypt/live/$DOMINIO/privkey.pem" certs/privkey.pem
# Solo el usuario del backend (10001) puede leer la clave privada; Tomcat del frontend corre como root.
chown 10001:10001 certs/privkey.pem certs/fullchain.pem
chmod 600 certs/privkey.pem
chmod 644 certs/fullchain.pem

# Tomcat y Spring leen el certificado al arrancar. Si aún no hay contenedores, no hace nada.
docker compose restart frontend backend || true
echo "Certificado listo para $DOMINIO y $DOMINIO_API"
