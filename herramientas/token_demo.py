# -*- coding: utf-8 -*-
"""
Genera un JWT válido para un usuario de demostración, firmado con la misma clave
que usa el backend (variable JWT_SECRETO). Solo para pruebas y capturas en local.

Usuarios de 03_datos_demo.sql: 1 admin, 2 instructora (Carla), 3 instructor (Jorge),
4 a 7 estudiantes (4 = Ana Torres).

Uso:  python token_demo.py 1
"""
import base64
import hashlib
import hmac
import json
import os
import sys
import time

ROLES = {1: "ADMINISTRADOR", 2: "INSTRUCTOR", 3: "INSTRUCTOR", 4: "ESTUDIANTE", 5: "ESTUDIANTE",
         6: "ESTUDIANTE", 7: "ESTUDIANTE"}


def b64(datos):
    return base64.urlsafe_b64encode(datos).rstrip(b"=").decode()


def token(usuario_id, secreto_b64=None):
    secreto = base64.b64decode(secreto_b64 or os.environ["JWT_SECRETO"])
    ahora = int(time.time())
    cabecera = {"alg": "HS256"}
    datos = {"iss": "openaula", "sub": str(usuario_id), "iat": ahora, "exp": ahora + 8 * 3600,
             "rol": ROLES.get(usuario_id, "ESTUDIANTE")}
    firmar = f"{b64(json.dumps(cabecera).encode())}.{b64(json.dumps(datos).encode())}"
    firma = hmac.new(secreto, firmar.encode(), hashlib.sha256).digest()
    return f"{firmar}.{b64(firma)}"


if __name__ == "__main__":
    print(token(int(sys.argv[1])))
