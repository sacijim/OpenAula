# OpenAula

Plataforma educativa web para gestionar cursos, lecciones, materiales, evaluaciones y matrículas, con inicio de sesión mediante Google y Microsoft para los roles de administrador, instructor y estudiante.

Funciones principales: roles y permisos configurables, cursos con estados, etiquetas, fecha de disponibilidad, portada e instructores colaboradores; secciones y lecciones con texto con formato; materiales; evaluaciones con calificación automática y manual; matrículas y avance; estadísticas por curso; notificaciones; y certificados de finalización verificables públicamente por código. Además, un asistente de estudio con IA (el Búho), una racha de días de estudio y un ranking semanal.

Proyecto del curso Taller VIII: Desarrollo de Aplicaciones II, Universidad Peruana Los Andes, 2026.

## Tecnologías

| Capa | Tecnología |
|------|------------|
| Base de datos | MySQL 8.4 |
| Backend | Java 21, Apache Maven, Spring Boot (Tomcat embebido), Spring Security, JPA |
| Frontend | React con Vite, React Router, Axios, servido por Apache Tomcat |
| Despliegue | Docker, Docker Compose, Azure, Let's Encrypt |

## Estructura

```
openaula/
├── database/        Scripts SQL (01 estructura, 02 datos iniciales, 03 demostración, 04 consultas)
├── backend/         API REST con Spring Boot
├── frontend/        Interfaz con React
├── semana03-poo/    Práctica de Java y programación orientada a objetos
├── scripts/         Certificados HTTPS y publicación en el servidor (actualizar_servidor.sh)
├── docker-compose.yml
└── .env.example
```

## Ejecución local (desarrollo)

Requisitos: JDK 21, Maven, MySQL 8, Node.js LTS.

1. Base de datos: ejecutar en MySQL `database/01_schema.sql`, `02_datos_iniciales.sql` y, opcionalmente, `03_datos_demo.sql`. Crear el usuario de la aplicación:
   ```sql
   CREATE USER 'openaula'@'localhost' IDENTIFIED BY 'openaula';
   GRANT ALL PRIVILEGES ON openaula.* TO 'openaula'@'localhost';
   ```
2. Backend (desde `backend/`):
   ```bash
   # Windows PowerShell: $env:JWT_SECRETO="..."  (generar con: openssl rand -base64 48)
   export JWT_SECRETO=<clave-base64-de-32-bytes-o-mas>
   export ADMIN_EMAILS=tu-correo@gmail.com
   export GOOGLE_CLIENT_ID=... GOOGLE_CLIENT_SECRET=...
   export MICROSOFT_CLIENT_ID=... MICROSOFT_CLIENT_SECRET=...
   mvn spring-boot:run
   ```
   La API queda en http://localhost:8080. En las consolas de Google y Microsoft, la URL de retorno de desarrollo es `http://localhost:8080/login/oauth2/code/google` (o `/microsoft`).
3. Frontend (desde `frontend/`):
   ```bash
   cp .env.example .env
   npm install
   npm run dev
   ```
   Abrir http://localhost:5173.
4. Entrar sin configurar Google ni Microsoft (solo en la propia computadora y con los datos de `03_datos_demo.sql`): arrancar el backend con `SPRING_PROFILES_ACTIVE=demo` y usar los botones de la página de inicio de sesión. Este acceso no existe en producción.

## Pruebas

```bash
cd backend
mvn test
```

Las pruebas de integración (`ApiSeguridadTest` y `FuncionesAvanzadasTest`) usan la base de datos local con los datos de `03_datos_demo.sql` recién cargados; cada prueba se deshace al terminar.

## Producción con Docker

1. Crear una máquina virtual Ubuntu (por ejemplo en Azure) con los puertos 22, 80, 443 y 8443 abiertos y una IP pública fija.
2. En el proveedor del dominio, crear dos registros A hacia esa IP: uno para el frontend (`DOMINIO`) y otro para la API (`DOMINIO_API`).
3. Instalar Docker, copiar el proyecto a una carpeta (por defecto `~/openaula`) y crear `.env` a partir de `.env.example`.
4. Registrar las URL de retorno `https://<DOMINIO_API>:8443/login/oauth2/code/google` y `https://<DOMINIO_API>:8443/login/oauth2/code/microsoft`.
5. Obtener el certificado (uno solo para los dos nombres) y levantar los servicios:
   ```bash
   sudo ./scripts/certificados.sh
   docker compose up -d --build
   ```
6. Frontend: `https://<DOMINIO>` · API: `https://<DOMINIO_API>:8443`

**Servidor nuevo (Debian 13 o Ubuntu 24.04), en tres pasos:**

1. Desde la PC, enviar el código: `SOLO_COPIAR=1 SERVIDOR=usuario@<servidor> ./scripts/actualizar_servidor.sh`
2. En el servidor: `cd openaula && sudo ./scripts/preparar_servidor.sh` (instala Docker, crea el `.env` con claves aleatorias y programa la renovación del certificado).
3. Apuntar los dos dominios a la IP y ejecutar `sudo ./scripts/certificados.sh && sudo docker compose up -d --build`.

**Si el servidor ya usa los puertos 80 y 443** con otra aplicación: en `.env` poner `URL_WEB=https://<DOMINIO>:8444`, `PUERTO_WEB=8444` y `PUERTO_HTTP=127.0.0.1:8085`, abrir los puertos 8444 y 8443, y crear `cloudflare.ini` para validar el certificado por DNS (ver `scripts/certificados.sh`). La aplicación queda en `https://<DOMINIO>:8444`.

Para publicar cambios posteriores desde la PC de desarrollo: `SERVIDOR=usuario@<servidor> ./scripts/actualizar_servidor.sh` (sube el código y reconstruye; no toca `.env` ni los certificados del servidor).

## Integración y despliegue continuos (GitHub Actions)

El archivo `.github/workflows/ci-cd.yml` se ejecuta en cada pull request y en cada push a `main`:

1. Pruebas del backend (`mvn -B test`) contra un MySQL 8.4 desechable cargado con los datos de demostración.
2. Compilación del frontend.
3. Validación de `docker compose config`.
4. Solo si todo pasa y es un push a `main`: despliegue por SSH con `scripts/actualizar_servidor.sh`.

Para activar el despliegue, en GitHub crear el environment `produccion` (Settings > Environments) y cargar estos secretos. Mientras falten, el trabajo de despliegue solo muestra una advertencia.

| Secreto | Contenido |
|---------|-----------|
| `SSH_HOST` | Dominio o IP de la máquina virtual |
| `SSH_USUARIO` | Usuario de la VM con permiso para usar Docker y escribir en `~/openaula` |
| `SSH_CLAVE` | Clave privada SSH exclusiva para el despliegue (sin frase de paso) |
| `SSH_KNOWN_HOSTS` | Salida de `ssh-keyscan <host>`, comprobada contra la huella de la VM |
| `SSH_PUERTO` | Opcional; 22 por defecto |

Conviene además proteger la rama `main` para que solo acepte pull requests con los controles en verde.

## Búho asistente (opcional)

El botón del búho responde dudas sobre las lecciones con la API de Gemini. Se activa poniendo `GEMINI_API_KEY` en el `.env` del servidor (clave de Google AI Studio). En el plan gratuito Google puede usar y revisar lo que se envía; en el de pago, no. Sus condiciones exigen que quienes usen la aplicación sean mayores de 18 años. Sin clave, la plataforma funciona igual y el panel avisa que el asistente no está activado.

- `ASISTENTE_MODELO` (por defecto `gemini-3.5-flash-lite`) y `ASISTENTE_LIMITE_HORA` (30 preguntas por usuario y hora).
- Al proveedor se le envía la pregunta, los últimos turnos, el catálogo publicado, el avance del estudiante y la lección abierta si tiene acceso. No se envían nombres, correos ni preguntas o respuestas de evaluaciones.
- Las instrucciones le piden no resolver tareas ni evaluaciones; es una ayuda, no un control infalible.

## Seguridad

- Inicio de sesión delegado en Google y Microsoft (OAuth 2.0); la plataforma no guarda contraseñas.
- API sin sesiones protegida con JWT firmado (HS256) y permisos por rol verificados con `@PreAuthorize`.
- Consultas parametrizadas con JPA contra la inyección SQL.
- Validación de entradas, URL limitadas a http/https, escapado de React y Política de Seguridad de Contenido contra XSS.
- Subida de archivos con lista blanca de extensiones, nombres aleatorios y descarga forzada; las portadas se validan además por la firma real del archivo.
- Texto con formato de las lecciones convertido en elementos de React: nunca se interpreta HTML.
- MySQL sin puertos públicos; backend en contenedor con usuario sin privilegios.
