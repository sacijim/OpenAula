# OpenAula — contexto para Claude Code

Proyecto individual de **Maricielo Sarai Cerrón Villar** (UPLA, Ingeniería de Sistemas y Computación) para el curso del Ing. Raúl Enrique Fernández Bejarano. Se continúa aquí desde una sesión de chat en la que se construyó casi todo; este archivo resume lo hecho, las decisiones y lo que falta.

## Cómo trabajar con Ale

- Responder en **español**, directo y conciso.
- **Nada inventado**: ni capturas simuladas, ni salidas de comandos falsas, ni datos sin fuente. Si algo no se puede verificar, decirlo.
- Diseños y marcas generales y universales; **sin referencias culturales peruanas** (andinas, etc.).
- Formato de los **Word**: APA 7 con **interlineado sencillo**, títulos **solo en negrita y en negro** (sin colores), **sin tablas**, sin líneas bajo los títulos, negrita solo en títulos (no en etiquetas del cuerpo). Fuente Arial 11.

## La tarea

1. `RECURSOS/GuiaActividades.pdf`: guía oficial con 8 semanas y sus temas. Cumplirla estrictamente.
2. `RECURSOS/Sesion10.pdf`: prompt del docente (lecciones con analogías simples; stack **estricto**: Java JDK, NetBeans, Maven, Tomcat, Spring Boot, React, MySQL; al final, despliegue explicando si conviene Docker).
3. Fotos `RECURSOS/WhatsApp Image ...jpeg`: la plataforma de referencia (plataformaacademy.tech, "Leo Academy") — roles y permisos, cursos con estados, secciones/lecciones, materiales, evaluaciones con tipos de pregunta, matrículas.
4. Entregables (todo se sube junto al final):
   - **Un Word por semana** con todos sus temas + **una infografía por tema** (40 en total).
   - Semana 08 incluye el **manual de usuario** y el **código fuente**.
   - Carátula: `RECURSOS/TARIKU FINAL RSU - con anexos - copia.docx` (se usa como plantilla).
5. Requisitos extra pedidos por Ale: **login con Google y Microsoft para todos los roles**, **seguridad contra inyecciones**, usar **solo** lo que pide el prompt. Despliegue en **Azure for Students** (12 meses, 100 USD de crédito).

## Estructura de esta carpeta

```
OPENAULA/
├── CLAUDE.md                 este archivo
├── RECURSOS/                 material del docente (no modificar)
├── openaula/                 CÓDIGO FUENTE (entregable)
│   ├── database/             01_schema, 02_datos_iniciales, 03_datos_demo, 04_consultas_crud
│   ├── backend/              Spring Boot (Maven), paquete com.openaula
│   ├── frontend/             React + Vite, servido por Tomcat en producción
│   ├── semana03-poo/         práctica Java/POO (compila y corre)
│   ├── scripts/certificados.sh
│   ├── docker-compose.yml, .env.example, README.md, .gitignore
├── ENTREGABLES/SemanaXX/     Informe Semana XX.docx + Infografias/Sxx_Tn.png
└── herramientas/             generadores (Python) de infografías e informes
    ├── generar_todo.py       regenera todo
    ├── infografias_datos.py  texto de las 40 infografías
    ├── contenido_*.py        texto de cada informe (bloques p/h2/ul/ol/code/fig/info)
    ├── fuente.py             cita fragmentos REALES del código (fragmento(ruta, inicio, fin))
    ├── capturar_pantallas.py capturas con Playwright
    ├── token_demo.py         JWT de usuarios demo para pruebas locales
    └── capturas/             imágenes y salidas reales que usan los informes
```

## Estado

| Pieza | Estado |
|---|---|
| Base de datos (20 tablas, 10 permisos, datos iniciales y demo) | Probada en MySQL 8.4 (2026-12-11) |
| Frontend React | Probado contra el backend con los 3 roles (2026-12-10); `npm run build` sin errores |
| Semana 03 POO | Compila y corre; salida en `herramientas/capturas/salida_poo.txt` |
| Infografías (40) | Listas |
| Informes 1–8 y manual | Regenerados con capturas y salidas reales (2026-12-10); revisados en PDF: sin `[pendiente`, figuras numeradas, índice con páginas |
| Backend Spring Boot | Boot 4.2.0; compila, arranca contra MySQL (ddl validate OK) y `mvn test` 35/35 (salida en `herramientas/capturas/mvn_test.txt`) |
| Docker / Compose | Probado en local (2026-12-10): build, HTTPS, redirección 80→443, API, OAuth, CSP sin errores, persistencia |
| Despliegue Azure | No hecho. Azure CLI instalado; la cuenta conectada NO es Azure for Students (ver punto 4) |

## Pendientes, en orden

### 1. Compilar y arreglar el backend — HECHO (2026-12-10)
- Maven: el que trae NetBeans (`C:\Program Files\NetBeans-25\netbeans\java\maven\bin\mvn`), JDK 26. MySQL local: contenedor `openaula-mysql-local` (mysql:8.4, 127.0.0.1:3306, scripts 01–03).
- Arreglo: Jackson 3 rechazaba primitivos omitidos en los records → `spring.jackson.deserialization.fail-on-null-for-primitives=false`.
- Instalados con winget (2026-12-10): Python 3.14.10 (`%LOCALAPPDATA%\Programs\Python\Python314`) y Node.js 26.15.0 LTS (`C:\Program Files\nodejs`).

Notas originales:
- `openaula/backend/pom.xml` usa `spring-boot-starter-parent` **4.0.0** y los starters de Spring Boot 4 (`spring-boot-starter-webmvc`, `spring-boot-starter-security-oauth2-client`, `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-security-test`). Verificar la última versión estable y los nombres reales de los starters; si algo no existe, ajustar (con Boot 3.5 serían `spring-boot-starter-web`, `spring-boot-starter-oauth2-client`, `spring-boot-starter-oauth2-resource-server`, `spring-boot-starter-test`, `spring-security-test`).
- `mvn -q compile` y corregir errores. Puntos con más riesgo: `SecurityConfig` (NimbusJwtEncoder con `ImmutableSecret`, cadenas de filtros), `NoResourceFoundException` en el manejador global, Jackson con records.
- Levantar MySQL local con `database/01..03` (usuario `openaula`/`openaula`) y arrancar con:
  `JWT_SECRETO=$(openssl rand -base64 48)` y `mvn spring-boot:run`. Hibernate usa `ddl-auto=validate`: si falla, alinear entidad y SQL (el SQL manda).
- `mvn test`: `PerfilExternoTest` (unitario) y `ApiSeguridadTest` (integración contra la BD demo). Guardar la salida en `herramientas/capturas/mvn_test.txt` (resumen de Maven con los tests pasados).

### 2. Probar la app completa — HECHO (2026-12-10)
- Recorridos admin, instructora y estudiante en el navegador + pruebas de API: todo funcionó. Seguridad verificada: 403 entre roles/cursos ajenos, 401 al desactivar usuario, inyección SQL sin resultados, `javascript:` rechazado, `<script>` mostrado como texto, subida con lista blanca (.html/.exe → 409), descarga `attachment` + `nosniff`.
- Arreglos: secreto JWT con `strip()` (un `\r` de Windows tumbaba el arranque), mensaje 404 neutro ("Evaluación (id 2) no existe"), plurales en el frontend (`plural()` en `utilidades.js`), fecha del intento con `fechaHora()`.
- Ejecución local: `java -jar openaula/backend/target/openaula.jar` (no `mvn spring-boot:run`: al detener Maven queda vivo el proceso Java). Frontend: `.claude/launch.json` → "frontend". Al terminar las pruebas se recreó la BD con datos demo limpios.
- Notas: el parámetro de búsqueda es `texto`; la subida de archivos se probó por API (el navegador integrado no elige archivos).

Notas originales:
- Frontend: `cd openaula/frontend && npm install && npm run dev` (`.env` con `VITE_API_URL=http://localhost:8080`).
- Para entrar sin OAuth en local: `python herramientas/token_demo.py 1` y guardar el token en `localStorage.openaula_token` (1 admin, 2 instructora Carla, 3 instructor Jorge, 4–7 estudiantes).
- Recorrer: admin (personas, roles, publicar), instructora (curso, contenido, materiales, evaluación, anuncios, calificar ensayo), estudiante (catálogo, matrícula, aula, rendir, resultado). Corregir lo que falle.

### 3. Capturas y salidas reales para los informes — HECHO (2026-12-10)
- 18 capturas reales en `herramientas/capturas/` (Playwright). `capturar_pantallas.py` ahora también hace rendir/resultado/calificar: la estudiante 4 rinde de verdad la evaluación 1 (requiere BD demo recién cargada).
- 5 salidas `api_*.txt` con curl real; el cuerpo JSON va en archivo UTF-8 (`-d @curso.json`) porque Git Bash en Windows rompe las tildes en argumentos. Python en Windows: usar `PYTHONIOENCODING=utf-8`.
- Informes regenerados y revisados en PDF (LibreOffice + PyMuPDF). Arreglo: entradas largas del índice se pegaban al número de página → `right_indent` en `indice()` de `generar_informes.py`.
- Dependencias instaladas: python-docx, pillow, playwright + Chromium; LibreOffice para numerar el índice y revisar los Word.

Notas originales:
- `python herramientas/capturar_pantallas.py` genera la mayoría; faltan `rendir.png`, `resultado.png` y `calificar.png` (requieren que la estudiante 4 rinda la evaluación 1, que tiene un ensayo).
- Lista completa que esperan los informes: login, admin_resumen, usuarios_instructores, roles_permisos, admin_cursos, categorias, matriculas, curso_general, curso_contenido, modal_leccion, modal_materiales, evaluacion_editor, catalogo, aula, rendir, resultado, calificar, sin_permiso.
- Salidas de la API (texto: comando curl + respuesta JSON real) en `herramientas/capturas/`: `api_crear_curso.txt`, `api_actualizar_curso.txt` (listar + PUT), `api_eliminar_curso.txt`, `api_validacion.txt` (título vacío + imagen `javascript:` → 400), `api_regla_negocio.txt` (publicar curso sin lecciones → 409). Hoy el Word de la Semana 04 muestra `[pendiente: ...]` en esos lugares.
- Regenerar: `cd herramientas && python generar_todo.py informes` (requiere `pip install python-docx pillow playwright`; LibreOffice opcional para numerar el índice). Revisar los Word renderizados página por página: nada desbordado, figuras numeradas, sin `[pendiente`.

### 4. Docker y despliegue en Azure (con Ale) — Docker local PROBADO (2026-12-10)
- `docker compose up -d --build` con `.env` de prueba (DOMINIO=localhost) y certificado autofirmado ECDSA en `certs/`: los 3 contenedores arrancan; 80 → 302 a HTTPS; 443 sirve React (rutas con rewrite); API 8443 con HSTS/X-Frame/nosniff; CSP inyectada; recorrido con Playwright de los 3 roles sin errores de CORS ni CSP; redirección OAuth correcta a Google y Microsoft (`redirect_uri` = `https://<dominio>:8443/login/oauth2/code/...`); MySQL sin puertos publicados; backend como uid 10001; subida de archivos al volumen OK; datos persisten tras `docker compose restart`.
- Arreglo: se quitó `type="RSA"` del `<Certificate>` en `frontend/tomcat/server.xml` (certbot genera ECDSA por defecto).
- Al terminar: `docker compose down -v`, y se borraron `.env` y `certs/` de prueba. La primera construcción tarda ~10 min (dependencias de Maven).
- Falta solo lo que requiere las cuentas de Ale (abajo).

Notas originales:
- Probar `docker compose up -d --build` en local (sin certificados el frontend/backend en perfil prod no arrancan; para prueba local se puede usar un certificado autofirmado en `certs/`).
- Ale debe crear con sus cuentas: VM Ubuntu LTS en Azure (≥2 GB RAM; la B1s gratuita tiene 1 GB, poca), NSG con 22/80/443/8443, etiqueta DNS; cliente OAuth en Google Cloud; registro de app en Microsoft Entra (cuentas de cualquier organización y personales). URLs de retorno: `https://<dominio>:8443/login/oauth2/code/google` y `.../microsoft`.
- No escribir secretos en el repo. `.env` solo en el servidor.
- Tras desplegar, agregar al informe de la Semana 08 capturas reales del sitio publicado con HTTPS.

### 5. Confirmar con Ale (no adivinar)
- Nombre del curso: CONFIRMADO por Ale (2026-12-11): "TALLER VIII: DESARROLLO DE APLICACIONES II", el de la carátula (la guía dice "Taller VII", no usarlo).
- Ciclo IV y sección A1: CONFIRMADOS (salen de la carátula de Maricielo, que firma el proyecto).

### 6. Mejoras según la plataforma de referencia — HECHO (2026-12-11)
- Comparación con las 17 fotos: se agregaron certificados (emisión automática al completar lecciones + aprobar evaluaciones publicadas, código OA-XXXX-XXXX con SecureRandom, verificación pública `/verificar/:codigo`, emisión manual/revocación con el permiso nuevo CERTIFICADOS_GESTIONAR), estadísticas por curso, notificaciones (campana), editor de lecciones con formato (marcas tipo Markdown → elementos React, sin HTML), etiquetas, "disponible hasta", portada subida (PNG/JPG/WEBP con verificación de firma) e instructores colaboradores (`curso_instructores`; regla en `ControlAcceso`/`Curso.esInstructor`).
- Descartado a propósito: pagos (Yape/Plin, dinero real), "Generar con IA" y asistente IA (fuera del stack), paquetes SCORM.
- Tablas nuevas: `curso_instructores`, `notificaciones`, `certificados`; columnas nuevas en `cursos`: `etiquetas`, `disponible_hasta`, `portada_archivo`.
- Pruebas nuevas: `FuncionesAvanzadasTest` (12). Arreglo encontrado al probar: `IntentoService.enviar` hace `flush()` para que el resultado traiga `respuestaId`.
- Frontend: menú plegable en móvil, botón volver arriba, `Campo` asocia label↔control, rutas nuevas también en `frontend/tomcat/WEB-INF/rewrite.config`.
- Documentos: informes S02 (20 tablas, ER nuevo), S04, S05/S06, S07 (gestión educativa), S08 (pruebas, dos subdominios), manual e infografías S02T2/S07T2/S08T7 actualizados; 23 capturas reales (`capturar_pantallas.py [portada.png]` hace el recorrido completo; requiere BD demo recién cargada). Diagrama ER: `herramientas/generar_er.py` (Graphviz, lee information_schema y copia la imagen a ENTREGABLES/Semana02).
- Autoría del proyecto: Maricielo Sarai Cerrón Villar (carátulas, pie de infografías y referencia del manual).

### 7. Rediseño «plano técnico + mapa de metro» y revisión general — HECHO (2026-12-11)
- **Diseño (2026-12-11):** el «plano técnico + mapa de metro» fue DESCARTADO por Ale. Ahora: plataforma de cursos con ilustraciones SVG propias por tema (`componentes/Portada.jsx`), tarjetas con volumen, fuentes Bricolage Grotesque + Figtree (`@fontsource-variable`) y **dos diseños a elegir por el usuario** (solo dos, pedido de Ale): **Bosque** (principal: pino, salvia, ocre) y **Atardecer** (crema, coral, sol). Los colores son dos juegos de variables `[data-tema]` en `estilos.css`; no escribir colores fijos fuera de ahí. Selector al pie del menú (`SelectorTema.jsx`, `tema.js`), se guarda en `localStorage` (por navegador, no en la BD). El certificado siempre usa Bosque. Las páginas ocupan todo el ancho: no volver a poner `max-width` en `.contenido`. `Trayecto.jsx` ya no existe. PENDIENTE cuando Ale lo apruebe: infografías (`generar_infografias.py` aún usa Barlow y las líneas; después quitar `@fontsource/barlow`), capturas, textos de S05/S07/manual que describen líneas y estaciones o citan `Trayecto.jsx` (agregar el selector de diseño al manual), y regenerar los Word.
- **Backend:** listados sin N+1 (`contarContenido`, `@BatchSize`); 405/415/400 en vez de 500; `ArchivoInvalidoException` (413/415); solo el responsable o un administrador elimina un curso; al borrar curso/sección se borran sus archivos tras confirmar la transacción; verdadero/falso exige respuesta marcada.
- **Seguridad:** `LimitePeticionesFilter` (60/min por IP en acceso OAuth, verificación de certificados y tokens rechazados → 429; no limita el uso con sesión porque un aula comparte IP); `server.forward-headers-strategy=none` (no hay proxy: si algún día se pone uno, cambiarlo). Dependencias: `npm audit` 0 y 100 librerías Maven sin avisos en OSV.
- **Pruebas:** 35/35 (`RobustezTest` y `AccesoDemoTest` nuevas). `mvn test` y las capturas necesitan BD limpia: `herramientas/bd_demo.sh` (con el backend detenido). Salidas de la API: `herramientas/capturar_api.sh`.
- **Entrar en local sin Google/Microsoft:** arrancar el backend con `SPRING_PROFILES_ACTIVE=demo`; el login en `npm run dev` muestra botones Administrador/Instructor/Estudiante (`config/AccesoDemo.java`, perfil `demo & !prod`, solo loopback y cuentas @example.com; el panel no entra en `npm run build`). NUNCA usar ese perfil en el servidor.
- **Docker:** vuelto a probar con todo lo anterior (3 roles, CSP, fuente, 404 propia, 429).
- **Informes:** releídos; se corrigió S08, que afirmaba que la plataforma ya estaba publicada. Al desplegar de verdad, actualizar S08 tema 6 («Alcance de esta etapa») y agregar capturas del sitio.

### Despliegue: estado al 2026-12-11
- Dominio previsto: frontend `openaula.aurx.pro`, API `api.openaula.aurx.pro:8443` (DNS en Cloudflare, registros A en modo "DNS only"). Compose y `certificados.sh` ya usan `DOMINIO` y `DOMINIO_API`. Script de publicación: `openaula/scripts/actualizar_servidor.sh`.
- Azure CLI conectado a `u03322b@ms.upla.edu.pe` (cuenta de facturación de Maricielo): es una cuenta gratuita convertida a pago por uso (`PayAsYouGo`, límite de gasto Off). Los 200 USD de bienvenida vencieron el 2026-11-06 (saldo 0). Quedan "12 meses gratis": 750 h/mes de B1s, B2pts v2 o B2ats v2 (todas de 1 GB RAM). NO crear recursos sin que Ale elija: (C) activar Azure for Students, (A) VM gratis de 1 GB con todo en Docker, o (B) VM gratis + MySQL administrado.

## Decisiones de diseño (no revertir sin motivo)

- **Auth**: OAuth2 login (Google OIDC; Microsoft por Graph `/v1.0/me` con endpoint `common`, scope `User.Read`, sin `openid` para evitar el problema del issuer multi-tenant). Email de Microsoft = `userPrincipalName` (no `mail`, que es falsificable); se rechazan invitados `#EXT#`. Google exige `email_verified`.
- Tras el login, el backend emite un **JWT HS256 propio** (8 h) y redirige a `FRONTEND_URL/auth/callback#token=...`. La API es **stateless**; `ConvertidorJwt` relee rol y permisos de la BD en cada petición (usuario desactivado = 401 inmediato).
- Roles: ADMINISTRADOR, INSTRUCTOR, ESTUDIANTE. Primer ingreso = ESTUDIANTE; `ADMIN_EMAILS` promueve a admin; el admin puede pre-registrar correos con rol. 9 permisos (`@PreAuthorize("hasAuthority(...)")`); el admin siempre conserva USUARIOS_GESTIONAR y CONFIGURACION_GESTIONAR.
- Seguridad: JPQL con parámetros, Bean Validation en DTO (records), URLs solo http/https (`Validaciones.URL_SEGURA`), React sin `dangerouslySetInnerHTML`, CSP inyectada solo en build (plugin en `vite.config.js`), subida de archivos con lista blanca + UUID + `attachment`, CORS solo al frontend, cabeceras HSTS/X-Frame/nosniff, MySQL sin puertos públicos, backend como usuario no root.
- Producción: frontend en **Tomcat 11** (puertos 80/443, redirige a HTTPS, rewrite de rutas React) y backend con Tomcat embebido en **8443** con certificado PEM de Let's Encrypt (`application-prod.properties`). Sin Nginx/Caddy para respetar el stack.
- `spring.jpa.hibernate.ddl-auto=validate`: los scripts SQL son la fuente de verdad del esquema.
