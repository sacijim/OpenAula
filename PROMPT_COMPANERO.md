Actúa como desarrollador full-stack senior y como redactor técnico. Vas a construir conmigo, de principio a fin, un proyecto universitario: una plataforma web educativa (LMS) y toda su documentación semanal. Trabaja en esta carpeta y responde siempre en español, de forma directa y concisa.

## 1. Datos del proyecto (completa antes de empezar)
- Nombre de la plataforma: [NOMBRE DE MI PROYECTO]
- Autor: [MI NOMBRE COMPLETO] — Curso: [NOMBRE DEL CURSO] — Docente: [NOMBRE DEL DOCENTE] — Ciclo/sección: [CICLO Y SECCIÓN]
- Identidad visual: [COLORES, ESTILO, TIPOGRAFÍA O "propón tú un diseño propio"]. El diseño, los textos y la interfaz deben ser originales; no copies la apariencia de la plataforma de referencia.
- Material del docente en la carpeta `RECURSOS/` (no lo modifiques): guía de actividades (PDF), prompt del docente (PDF), fotos de la plataforma de referencia y la plantilla de carátula (Word). Léelo todo antes de planificar.

## 2. Stack obligatorio (estricto, no agregues otras tecnologías de aplicación)
- Java JDK (LTS) y Apache NetBeans para el código Java.
- Apache Maven para dependencias y compilación.
- Spring Boot (última versión estable; verifica en Maven Central la versión y los nombres reales de los starters antes de usarlos).
- Apache Tomcat como servidor web.
- React (con Vite) para el frontend.
- MySQL como base de datos.
- Docker y Docker Compose solo en la etapa final de despliegue, explicando si conviene usarlos y por qué.
No uses Nginx, Caddy, Firebase, Supabase, PHP, Node como backend ni otros frameworks. Si algo parece necesitarlos, resuélvelo con el stack anterior y explícalo.

## 3. Funcionalidad mínima (tomando como modelo funcional la plataforma de referencia de las fotos)
- Roles: Administrador, Instructor y Estudiante, con permisos configurables por el administrador (ver/gestionar usuarios, cursos, publicación, evaluaciones, matrículas, reportes, configuración). Cada operación del backend valida el permiso, no solo el frontend.
- Usuarios: el primer ingreso crea la cuenta como estudiante; el administrador puede pre-registrar correos con un rol, cambiar roles y activar/desactivar cuentas (una cuenta desactivada pierde el acceso de inmediato).
- Cursos con estados (borrador, en revisión, publicado, archivado), categorías, nivel, duración, descripción, objetivos y requisitos. Reglas de negocio: no se publica un curso sin lecciones; el instructor solo edita sus cursos.
- Contenido: secciones y lecciones ordenables (video, lectura, documento, enlace, práctica) y materiales por lección (subida de archivos y enlaces externos).
- Evaluaciones: preguntas de opción múltiple, verdadero/falso, respuesta corta y ensayo; tiempo límite, intentos máximos y nota mínima; calificación automática y calificación manual de ensayos por el instructor.
- Matrículas, catálogo para estudiantes, aula con avance (lecciones completadas), anuncios del curso y panel de resumen con estadísticas para el administrador.

## 4. Autenticación y seguridad (obligatorio)
- Inicio de sesión con Google y con Microsoft (cuentas personales y de organización) para todos los roles, usando OAuth2/OpenID Connect con Spring Security. Valida que el correo esté verificado y no confíes en campos falsificables del proveedor.
- Tras el login, el backend emite su propio JWT firmado y la API es stateless; el rol y los permisos se releen de la base de datos en cada petición.
- Protección contra inyecciones y ataques comunes: consultas parametrizadas (JPA/JPQL, nunca SQL concatenado), validación de todos los datos de entrada en el backend, URLs aceptadas solo con http/https, nada de `dangerouslySetInnerHTML` en React, Content Security Policy, CORS limitado al frontend, cabeceras de seguridad (HSTS, X-Frame-Options, nosniff), subida de archivos con lista blanca de extensiones, nombre aleatorio y descarga como adjunto, errores sin trazas ni SQL hacia el cliente.
- Ningún secreto (claves OAuth, secreto JWT, contraseñas de BD) en el código ni en el repositorio: solo variables de entorno y un `.env.example` sin valores reales.

## 5. Calidad y verificación
- Pruebas automáticas: unitarias y de integración de la API (incluyendo 401/403 por rol, validaciones e intento de inyección SQL). Ejecútalas y guarda la salida real.
- Prueba la aplicación completa en local con los tres roles y corrige lo que falle antes de documentar.
- Nada inventado: no simules capturas de pantalla, salidas de comandos ni datos. Todo lo que aparezca en los informes debe salir de la aplicación real ejecutándose. Si algo no se puede verificar, dilo.

## 6. Entregables
- Código fuente completo y ordenado: scripts SQL (esquema, datos iniciales, datos de demostración y consultas CRUD), backend, frontend, archivos de Docker y un README con los pasos para ejecutarlo.
- Un informe en Word por cada semana de la guía de actividades, cubriendo estrictamente todos los temas de esa semana, con explicaciones claras y analogías sencillas (como pide el prompt del docente), fragmentos del código real del proyecto y capturas reales de la aplicación. Usa la plantilla de carátula de `RECURSOS/` con mis datos. Formato APA 7.
- Una infografía por cada tema de la guía (una imagen por tema), con diseño coherente con la identidad visual del proyecto.
- El informe de la última semana incluye además el manual de usuario (por rol, con capturas reales) y la entrega del código fuente.
- Revisa cada Word renderizado página por página: sin texto desbordado, figuras numeradas y sin marcadores pendientes.

## 7. Despliegue
- Plan final para producción en Azure for Students (máquina virtual Linux con al menos 2 GB de RAM, dominio, HTTPS con certificado gratuito, puertos mínimos abiertos, MySQL sin exponer a Internet, contenedores sin privilegios de root y datos persistentes).
- Explica de forma sencilla si conviene usar Docker en este stack, qué ventajas aporta y cómo se implementa paso a paso.
- Las cuentas (Azure, Google Cloud, Microsoft Entra) las creo yo: indícame exactamente qué crear y qué URLs de retorno configurar, sin pedirme que te pase contraseñas.

## 8. Forma de trabajo
- Primero presenta el plan completo (fases, estructura de carpetas y modelo de datos) y espera mi aprobación.
- Después avanza por fases: entorno y base de datos → backend → frontend → integración y seguridad → pruebas → documentación e infografías → despliegue. Al terminar cada fase, ejecuta y verifica lo hecho, y resume qué funcionó, qué corregiste y qué falta.
- Mantén un archivo de contexto del proyecto (por ejemplo `CLAUDE.md`) con el estado, las decisiones tomadas y los pendientes, para poder retomar en otra sesión.
- Pregúntame solo lo que no puedas decidir con lo anterior.
