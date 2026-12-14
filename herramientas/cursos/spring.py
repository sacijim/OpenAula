"""Curso «APIs REST con Spring Boot». Proyecto real en herramientas/curso_spring/biblioteca-api; salidas de ejecutar.sh."""
from pathlib import Path

from .comun import L, P

CLAVE = 'spring'
TITULO = 'APIs REST con Spring Boot y MySQL'
CATEGORIA = 'Programación'
NIVEL = 'INTERMEDIO'
PRECIO = '39.00'
DESTACADO = True
PROGRAMAS = Path(__file__).resolve().parent.parent / 'curso_spring'
EXTENSION = '.java'
PROYECTO = 'biblioteca-api'
ZIP_RUTAS = True
CARPETA_ZIP = 'apis-con-spring-boot'
DESCRIPCION_ZIP = 'Los archivos de la lección, con sus carpetas dentro del proyecto Maven'
ZIP_COMPLETO = ('Crea el proyecto con Spring Initializr y Maven', 'Biblioteca-API-proyecto-completo.zip')

CURSO = dict(
    descripcion=(
        'Construye paso a paso una API REST profesional con Java, Spring Boot y MySQL: la API de una biblioteca '
        'con libros y autores, validación de datos, errores claros, paginación, seguridad con usuarios y roles, '
        'pruebas automáticas y despliegue con Docker.\n\n'
        'Todo el código del curso es un solo proyecto Maven que se abre en NetBeans. Cada respuesta de la API '
        'que ves en las lecciones (los 200, 201, 400, 401, 403, 404 y 409) salió de ejecutar ese proyecto de '
        'verdad contra MySQL 8.4 con Spring Boot 4.2, al igual que el resultado de las pruebas y de Docker.'),
    objetivos=(
        'Explicar qué es una API REST: recursos, métodos HTTP, códigos de estado y JSON.\n'
        'Crear un proyecto Spring Boot con Maven y entender su estructura.\n'
        'Organizar el código en capas: controlador, servicio y repositorio, con inyección de dependencias.\n'
        'Guardar y consultar datos en MySQL con Spring Data JPA, sin inyección SQL.\n'
        'Validar los datos de entrada y devolver errores claros con ProblemDetail.\n'
        'Paginar, ordenar y buscar resultados.\n'
        'Proteger la API con Spring Security: usuarios, contraseñas cifradas y roles.\n'
        'Escribir pruebas unitarias y de integración, y desplegar con Docker.'),
    requisitos=(
        'Saber programar en Java: clases, objetos, listas y excepciones (el curso «Programación desde cero con Java» '
        'cubre todo lo necesario).\n'
        'Conocer SQL básico (SELECT, INSERT y claves foráneas).\n'
        'Java JDK 21, NetBeans y MySQL 8 instalados.'),
    publico=(
        'Estudiantes de Ingeniería de Sistemas que quieren construir el backend de sus proyectos.\n'
        'Programadores Java que quieren pasar a desarrollo web.\n'
        'Desarrolladores frontend que quieren entender y construir la API que consumen.'),
    etiquetas='spring boot,java,api rest,mysql,backend',
)

SB = 'https://docs.spring.io/'
ENLACES = {
    'metodos': ('Métodos HTTP (MDN)', 'GET, POST, PUT, DELETE y los demás', 'https://developer.mozilla.org/es/docs/Web/HTTP/Methods'),
    'estados': ('Códigos de estado HTTP (MDN)', 'Qué significa cada código', 'https://developer.mozilla.org/es/docs/Web/HTTP/Status'),
    'initializr': ('Spring Initializr', 'Generador oficial de proyectos', 'https://start.spring.io/'),
    'boot': ('Documentación de Spring Boot', 'Referencia oficial', SB + 'spring-boot/index.html'),
    'mvc': ('Controladores en Spring MVC', 'Anotaciones @RestController, @GetMapping...', SB + 'spring-framework/reference/web/webmvc/mvc-controller.html'),
    'di': ('Inyección de dependencias', 'Documentación de Spring Framework', SB + 'spring-framework/reference/core/beans/dependencies/factory-collaborators.html'),
    'config': ('Configuración externa', 'application.properties, variables de entorno y perfiles', SB + 'spring-boot/reference/features/external-config.html'),
    'sql': ('Bases de datos SQL en Spring Boot', 'schema.sql, data.sql y JPA', SB + 'spring-boot/reference/data/sql.html'),
    'repos': ('Repositorios de Spring Data', 'Conceptos básicos', SB + 'spring-data/jpa/reference/repositories/core-concepts.html'),
    'consultas': ('Métodos de consulta de Spring Data JPA', 'Consultas derivadas y @Query', SB + 'spring-data/jpa/reference/jpa/query-methods.html'),
    'validacion': ('Validación en Spring Boot', 'Bean Validation', SB + 'spring-boot/reference/io/validation.html'),
    'errores': ('Respuestas de error en Spring MVC', 'ProblemDetail y @ExceptionHandler', SB + 'spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html'),
    'rfc9457': ('RFC 9457: Problem Details', 'El estándar del formato de error', 'https://www.rfc-editor.org/rfc/rfc9457'),
    'paginas': ('Soporte web de Spring Data', 'Pageable, ordenamiento y serialización de páginas', SB + 'spring-data/commons/reference/repositories/core-extensions.html'),
    'basic': ('HTTP Basic en Spring Security', 'Autenticación con usuario y clave', SB + 'spring-security/reference/servlet/authentication/passwords/basic.html'),
    'autorizacion': ('Autorizar peticiones HTTP', 'authorizeHttpRequests y roles', SB + 'spring-security/reference/servlet/authorization/authorize-http-requests.html'),
    'pruebas': ('Pruebas en Spring Boot', 'Guía oficial de testing', SB + 'spring-boot/reference/testing/index.html'),
    'docker': ('Dockerfiles para Spring Boot', 'Guía oficial', SB + 'spring-boot/reference/packaging/container-images/dockerfiles.html'),
}

VIDEOS = {
    'Qué es una API REST': ('u2Ms34GE14U', ['4fZKFQjkNw0']),
    'Crea el proyecto con Spring Initializr y Maven': ('qjNNpyKYLLg', ['8X2acANBuLk']),
    'Tu primer endpoint': ('8X2acANBuLk', []),
    'Capas e inyección de dependencias': ('v9xEpMFsLck', ['tYhONLofto8']),
    'Configuración: properties y variables de entorno': ('-Te1JIZ270M', ['WSGs9fbmK1E']),
    'Entidades JPA y tablas de MySQL': ('ajU38ZUBro0', []),
    'Repositorios con Spring Data': ('6Vy0rS9Obog', ['iIPh3Qiv3bg']),
    'El controlador REST: CRUD completo': ('jUZd3RJiHfM', ['1ha_gGKEwmw']),
    'DTO y validación': ('Y_OItSikU4w', ['1BCcPeaPwPU']),
    'Errores claros con ProblemDetail': ('Lrj3RVaGV48', ['1irSMMj331o']),
    'Paginación, orden y búsqueda': ('3TjS1uYxGV8', []),
    'Spring Security: usuarios, claves y roles': ('fmKkU5uuNr0', []),
    'Pruebas unitarias con JUnit y Mockito': ('j9k3epjUgr8', ['LTgr99OPmhc']),
    'Pruebas de integración con MockMvc': ('LTgr99OPmhc', []),
    'Empaquetar y desplegar con Docker': ('qcE4A81OAI0', ['be4MGeGxaNs']),
}

J = 'biblioteca-api/src/main/java/com/ejemplo/biblioteca/'
R = 'biblioteca-api/src/main/resources/'
T = 'biblioteca-api/src/test/java/com/ejemplo/biblioteca/'

SECCIONES = [
    ('Fundamentos de las API REST', [
        L('Qué es una API REST', 'LECTURA', 20, 'Recursos, métodos HTTP, códigos de estado y JSON.', """
## Una API es un mesero
En un restaurante no entras a la cocina: le pides al mesero, él lleva el pedido y vuelve con el plato. Una **API** (interfaz de programación) cumple ese papel entre programas: la aplicación web o móvil (el **cliente**) pide datos y la API (el **servidor**) responde, sin que el cliente sepa cómo está guardado todo por dentro.

## REST en cuatro ideas
1. **Recursos con dirección**: cada cosa tiene una URL. `/api/libros` es la colección de libros; `/api/libros/4` es un libro.
2. **Métodos HTTP como verbos**:
   - `GET`: leer. No cambia nada.
   - `POST`: crear.
   - `PUT`: reemplazar (editar todo el recurso).
   - `DELETE`: borrar.
3. **Códigos de estado** que dicen cómo salió: `200` bien, `201` creado, `204` hecho sin contenido, `400` datos inválidos, `401` falta identificarse, `403` no tienes permiso, `404` no existe, `409` conflicto con una regla, `500` error del servidor.
4. **Sin estado**: cada petición trae todo lo necesario (incluida la identificación). El servidor no recuerda la petición anterior, lo que permite atender a miles de clientes.

## JSON
El formato de los datos:
```
{
  "id": 4,
  "titulo": "Ficciones",
  "anio": 1944,
  "autor": "Jorge Luis Borges"
}
```

## El proyecto del curso
Construirás la API de una biblioteca:
- `GET /api/libros`: lista paginada, con búsqueda y orden.
- `GET /api/libros/{id}`: un libro.
- `POST`, `PUT` y `DELETE`: solo el administrador.

## Ejercicio
Para una API de una tienda, escribe qué método y qué URL usarías para: ver los productos, ver el producto 7, crear un producto y borrar el producto 7.
""", ['metodos', 'estados']),
        L('Crea el proyecto con Spring Initializr y Maven', 'PRACTICA', 30, 'El esqueleto del proyecto y su archivo pom.xml.', """
## Spring Initializr
En el sitio oficial (enlace en los materiales) eliges:
- **Project**: Maven. **Language**: Java. **Spring Boot**: la última versión estable (este curso usa 4.2.0).
- **Group** `com.ejemplo`, **Artifact** `biblioteca-api`, **Java** 21.
- **Dependencias**: Spring Web, Spring Data JPA, Validation, Spring Security y MySQL Driver.

Descargas un ZIP, lo descomprimes y lo abres en NetBeans con *Archivo > Abrir proyecto*. NetBeans reconoce el `pom.xml` y descarga las librerías la primera vez.

> En la pestaña **Descargas** de esta lección está el proyecto completo del curso, listo para abrir.

## El pom.xml
{{codigo:biblioteca-api/pom.xml}}

- `parent`: Spring Boot fija versiones compatibles de todas las librerías; por eso las dependencias no llevan versión.
- Cada **starter** trae un grupo de librerías: `webmvc` incluye Spring MVC, Jackson (JSON) y **Tomcat embebido**.
- `scope test`: solo para las pruebas; no viaja en el `.jar` final.
- `spring-boot-maven-plugin` arma un `.jar` ejecutable con todo adentro.

## La estructura
```
biblioteca-api/
├── pom.xml
└── src/
    ├── main/java/com/ejemplo/biblioteca/   el código
    ├── main/resources/                     configuración y SQL
    └── test/java/com/ejemplo/biblioteca/   las pruebas
```

## La clase principal
{{codigo:biblioteca-api/src/main/java/com/ejemplo/biblioteca/BibliotecaApplication.java}}

`@SpringBootApplication` activa la configuración automática y busca componentes en su paquete y subpaquetes: por eso todas las clases van dentro de `com.ejemplo.biblioteca`. La anotación de paginación se explica en el módulo 4.

## Ejercicio
Genera tu propio proyecto en Spring Initializr y compara su `pom.xml` con el del curso.
""", ['initializr', 'boot']),
        L('Tu primer endpoint', 'PRACTICA', 25, 'Un controlador que responde JSON.', """
## El controlador
{{codigo:@@controlador/HolaController.java}}

- `@RestController`: la clase atiende peticiones HTTP y lo que devuelve se convierte en JSON.
- `@GetMapping("/api/hola")`: este método responde a `GET /api/hola`.
- `@RequestParam`: lee un parámetro de la URL (`?nombre=Ana`); si no viene, usa `mundo`.

## Arrancar
Con el botón *Run* de NetBeans o con `mvn spring-boot:run`. La consola termina así (salida real, recortada):
{{salida:arranque}}

Tomcat ya escucha en el puerto 8081 (configurado en `application.properties`, que verás en el módulo 2).

## Probar con curl
`curl` viene incluido en Windows 10 y 11. También puedes usar Postman (ver el video complementario).
{{salida:hola}}

`curl -i` muestra la línea de estado (`HTTP/1.1 200`); en el curso el cuerpo JSON se muestra con sangría para leerlo mejor.

## Ejercicio
Agrega `GET /api/hora`, que devuelva la hora actual del servidor (`LocalTime.now()`).
""", ['mvc']),
    ]),
    ('Spring por dentro', [
        L('Capas e inyección de dependencias', 'LECTURA', 25, 'Controlador, servicio y repositorio: quién hace qué.', """
## Tres capas, como en un restaurante
- **Controlador** (el mesero): recibe el pedido HTTP, valida el formato y responde. No decide reglas.
- **Servicio** (el cocinero): aplica las reglas del negocio («no puede haber dos libros con el mismo ISBN»).
- **Repositorio** (la despensa): guarda y busca datos en MySQL.

Cada capa solo habla con la de abajo. Así puedes cambiar MySQL por otra base de datos sin tocar el controlador, y probar las reglas sin levantar un servidor.

## Inyección de dependencias
El servicio necesita los repositorios, pero **no los crea** con `new`: los pide en su constructor y Spring se los entrega.
```
@Service
public class LibroService {
    private final LibroRepository libros;
    private final AutorRepository autores;

    public LibroService(LibroRepository libros, AutorRepository autores) {
        this.libros = libros;
        this.autores = autores;
    }
}
```
Al arrancar, Spring crea un objeto de cada clase marcada con `@RestController`, `@Service`, `@Repository` o `@Configuration` (los **beans**) y los conecta entre sí. A esto se le llama **inversión de control**: no eres tú quien arma las piezas, es el contenedor de Spring.

## Por qué por constructor
- Los campos pueden ser `final`: nunca quedan sin valor.
- En una prueba puedes pasar repositorios simulados: `new LibroService(repoFalso, otroRepoFalso)`. Lo harás en el módulo 5.
- Evita `@Autowired` sobre campos: oculta las dependencias y complica las pruebas.

## Ejercicio
Dibuja el recorrido de `POST /api/libros`: ¿qué clase recibe la petición, cuál revisa el ISBN repetido y cuál ejecuta el INSERT?
""", ['di']),
        L('Configuración: properties y variables de entorno', 'PRACTICA', 25, 'Separar la configuración (y las claves) del código.', """
## application.properties
{{codigo:biblioteca-api/src/main/resources/application.properties}}

## Variables de entorno con valor por omisión
`${DB_URL:jdbc:mysql://localhost:3306/biblioteca...}` significa: usa la variable de entorno `DB_URL`; si no existe, usa lo que va después de los dos puntos. Así el mismo `.jar` funciona en tu computadora, en pruebas y en el servidor sin recompilar.

## Las claves nunca en el código
`biblioteca.admin.clave=${ADMIN_CLAVE}` no tiene valor por omisión: si olvidas definir la variable, la aplicación **no arranca**. Es preferible a arrancar con una clave conocida por todos. Las claves van en variables de entorno o en un archivo `.env` que **no** se sube al repositorio.

En NetBeans: clic derecho en el proyecto > *Propiedades* > *Run* > *Environment*. En una terminal de Windows (PowerShell):
```
$env:DB_CLAVE = "tu-clave"
$env:ADMIN_CLAVE = "otra-clave"
$env:LECTOR_CLAVE = "otra-mas"
mvn spring-boot:run
```

## Leer un valor en el código
Con `@Value("${biblioteca.admin.usuario}")` en un parámetro o campo, como en `SeguridadConfig` (módulo 5).

## Perfiles
Con `application-prod.properties` y la variable `SPRING_PROFILES_ACTIVE=prod`, Spring suma esa configuración a la base. Sirve para diferencias entre desarrollo y producción (por ejemplo, el nivel de los registros).

## Ejercicio
Cambia el puerto a 9090 **sin tocar el archivo**, solo con la variable de entorno `SERVER_PORT`. ¿Qué tiene prioridad?
""", ['config']),
    ]),
    ('Datos con JPA y MySQL', [
        L('Entidades JPA y tablas de MySQL', 'PRACTICA', 35, 'Clases Java que representan filas de una tabla.', """
## Primero, las tablas
{{codigo:biblioteca-api/src/main/resources/schema.sql}}

Y los datos de ejemplo:
{{codigo:biblioteca-api/src/main/resources/data.sql}}

Con `spring.sql.init.mode=always`, Spring ejecuta ambos archivos al arrancar. `IF NOT EXISTS` e `INSERT IGNORE` permiten reiniciar sin errores ni duplicados. Con `ddl-auto=validate`, Hibernate **no** modifica tablas: solo comprueba que las entidades coincidan con ellas y, si no, la aplicación no arranca. El SQL es la fuente de verdad.

## La entidad Autor
{{codigo:@@modelo/Autor.java}}

## La entidad Libro
{{codigo:@@modelo/Libro.java}}

## Anotaciones clave
- `@Entity` y `@Table(name = "libros")`: la clase corresponde a esa tabla.
- `@Id` y `@GeneratedValue(strategy = IDENTITY)`: la clave primaria la genera MySQL (`AUTO_INCREMENT`).
- `@Column`: detalles de la columna (obligatoria, única, largo).
- `@ManyToOne` + `@JoinColumn(name = "autor_id")`: muchos libros pertenecen a un autor; es la clave foránea.
- `FetchType.LAZY`: el autor no se carga hasta que se usa. Evita consultas de más.
- Constructor `protected` vacío: JPA lo necesita para crear los objetos al leer de la base.

## Así quedan los datos en MySQL
{{salida:mysql_libros}}

## Ejercicio
Agrega a `autores` la columna `nacimiento DATE` en el SQL y en la entidad (`LocalDate`). Arranca sin agregarla a la entidad: ¿qué pasa con `validate`?
""", ['sql']),
        L('Repositorios con Spring Data', 'PRACTICA', 30, 'Consultas sin escribir la implementación.', """
## El repositorio más simple
{{codigo:@@repositorio/AutorRepository.java}}

Al extender `JpaRepository<Autor, Long>` (entidad y tipo de su id), Spring crea en tiempo de ejecución una clase con `findAll`, `findById`, `save`, `delete`, `count`, `existsById` y más.

## Consultas propias
{{codigo:@@repositorio/LibroRepository.java}}

- **Consultas derivadas**: Spring lee el nombre del método. `existsByIsbn(isbn)` genera `... WHERE isbn = ?`; `existsByIsbnAndIdNot` agrega `AND id <> ?`. Otras palabras: `findBy`, `countBy`, `Containing`, `OrderBy`, `Between`.
- **@Query**: para consultas más complejas, escritas en **JPQL** (sobre entidades y atributos, no tablas).
- **@EntityGraph**: trae el autor junto con el libro en la misma consulta, en vez de una consulta extra por cada libro (el problema «N+1»).

## Sin inyección SQL
`:texto` es un **parámetro**: el valor viaja separado de la consulta y MySQL nunca lo interpreta como código. Si alguien busca `' OR 1=1 --`, simplemente no encuentra libros con ese título. Nunca armes consultas concatenando texto del usuario.

## Ejercicio
Agrega `List<Libro> findByAnioBetweenOrderByAnio(int desde, int hasta)` y úsalo en un endpoint `GET /api/libros/entre?desde=1900&hasta=1970`.
""", ['repos', 'consultas']),
        L('El servicio: reglas del negocio y transacciones', 'PRACTICA', 35, 'Donde viven las decisiones de la aplicación.', """
## El servicio completo
{{codigo:@@servicio/LibroService.java}}

## Reglas
- No se crea un libro si su ISBN ya existe: se lanza `ReglaNegocioException`, que el manejador de errores convertirá en **409** (módulo 4).
- Si el libro o el autor no existen, `NoEncontradoException` → **404**.
- `Optional.orElseThrow` evita los `null`: o hay libro o hay excepción.

## Transacciones
- `@Transactional(readOnly = true)` en la clase: por omisión todo es de solo lectura (más eficiente).
- `@Transactional` en `crear`, `actualizar` y `eliminar`: si algo falla a mitad de camino, MySQL deshace todos los cambios de esa operación. O se hace todo o no se hace nada.
- En `actualizar` no hay `save`: la entidad leída dentro de la transacción está «vigilada» por JPA, que al terminar ejecuta el `UPDATE` de lo que cambió.

## Entidades adentro, DTO afuera
El servicio recibe y devuelve **DTO** (`LibroDto.Solicitud` y `LibroDto.Respuesta`), nunca la entidad. Así la API no expone columnas internas por accidente, y un cambio en la tabla no rompe a los clientes. Los DTO se ven en el módulo 4.

## Ejercicio
Agrega la regla: no se puede borrar un libro si `ejemplares` es mayor que 0 (debe quedar en 0 antes). Lanza `ReglaNegocioException` con un mensaje claro.
""", ['repos']),
    ]),
    ('Una API REST completa', [
        L('El controlador REST: CRUD completo', 'PRACTICA', 40, 'Crear, leer, actualizar y borrar con los códigos HTTP correctos.', """
## El controlador
{{codigo:@@controlador/LibroController.java}}

## Leer
{{salida:obtener}}

## Crear: 201 Created
`ResponseEntity.created(uri)` responde **201** y agrega la cabecera `Location` con la dirección del nuevo recurso. (El usuario `admin` y su clave se explican en el módulo 5.)
{{salida:crear}}

## Actualizar
{{salida:actualizar}}

## Borrar: 204 No Content
Después de borrarlo, pedirlo de nuevo da 404:
{{salida:eliminar}}

## Anotaciones
- `@RequestMapping("/api/libros")` en la clase: prefijo común.
- `@PathVariable`: toma el `{id}` de la URL.
- `@RequestBody`: convierte el JSON del cuerpo en un objeto Java.
- `@Valid`: valida ese objeto antes de entrar al método (siguiente lección).

## Ejercicio
Crea un `AutorController` con `GET /api/autores` y `GET /api/autores/{id}` que devuelvan un DTO con id, nombre y país.
""", ['mvc', 'estados']),
        L('DTO y validación', 'PRACTICA', 35, 'Rechazar datos inválidos antes de que lleguen al negocio.', """
## Los DTO como records
{{codigo:@@dto/LibroDto.java}}

Un `record` es una clase inmutable con constructor, getters, `equals` y `toString` incluidos. Ideal para datos que solo viajan.

## Bean Validation
Las anotaciones describen las reglas de cada campo: `@NotBlank` (texto no vacío), `@Size`, `@Pattern` (expresión regular), `@Min`, `@Max`, `@NotNull`. Con `@Valid` en el controlador, si alguna falla el método **ni siquiera se ejecuta** y Spring lanza `MethodArgumentNotValidException`.

Se usa `Integer` y no `int`: un `int` omitido valdría 0 sin avisar; un `Integer` omitido es `null` y `@NotNull` lo detecta.

## Lo que responde la API
Datos inválidos (400) y una regla de negocio rota (409):
{{salida:validacion}}

El cliente recibe **todos** los errores a la vez, por campo, y puede mostrarlos junto a cada casilla del formulario.

## Validar no es solo comodidad
Es seguridad: nunca confíes en lo que envía el cliente, aunque tu propio frontend ya lo valide. Cualquiera puede enviar peticiones con curl.

## Ejercicio
Agrega al DTO la regla de que el título no puede empezar con un número (`@Pattern`) y prueba con curl.
""", ['validacion']),
        L('Errores claros con ProblemDetail', 'PRACTICA', 30, 'Un formato estándar para todos los errores.', """
## Las excepciones propias
{{codigo:@@error/NoEncontradoException.java}}
{{codigo:@@error/ReglaNegocioException.java}}

## El manejador global
{{codigo:@@error/ManejadorErrores.java}}

- `@RestControllerAdvice`: esta clase atiende las excepciones de **todos** los controladores.
- `@ExceptionHandler(Tipo.class)`: qué excepción atiende cada método.
- `ProblemDetail`: el formato estándar de errores HTTP (RFC 9457), con `status`, `title` y `detail`. Se le pueden agregar propiedades, como `campos` en los errores de validación.

## Por qué un solo lugar
- Los controladores y servicios quedan limpios: solo lanzan excepciones con un mensaje claro.
- Todas las respuestas de error tienen la misma forma: el frontend las maneja con un solo código.
- Nunca se envía al cliente el detalle interno de un error (trazas, consultas SQL): daría pistas a un atacante.

## Ejemplo real
{{salida:obtener}}

## Ejercicio
Maneja `DataIntegrityViolationException` (por ejemplo, borrar un autor que tiene libros) y responde 409 con un mensaje entendible.
""", ['errores', 'rfc9457']),
        L('Paginación, orden y búsqueda', 'PRACTICA', 30, 'Listas grandes en páginas, ordenadas y filtradas.', """
## Nunca devuelvas todo
Una tabla con 100 000 libros no cabe en una respuesta. Con **paginación** el cliente pide de a pocos: `?page=0&size=10`.

## Cómo está hecho
En el controlador, el parámetro `Pageable` se arma solo a partir de la URL:
- `page`: número de página (empieza en 0).
- `size`: cuántos por página.
- `sort=campo,asc|desc`: orden.
`@PageableDefault(size = 10, sort = "titulo")` define los valores cuando no vienen.

El repositorio devuelve `Page<Libro>`, y el servicio lo convierte con `.map(LibroDto.Respuesta::de)`.

## La respuesta completa
{{salida:listar}}

El bloque `page` dice cuántos elementos hay en total y cuántas páginas: con eso el frontend dibuja los botones de «anterior» y «siguiente». Ese formato estable lo activa `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` en la clase principal.

## Buscar y ordenar
Títulos que contienen «de», de dos en dos; y los tres más recientes:
{{salida:buscar}}

## Ejercicio
Pide la página 1 con `size=2` en la búsqueda «de». ¿Cuántos libros trae y por qué?
""", ['paginas']),
    ]),
    ('Seguridad y pruebas', [
        L('Spring Security: usuarios, claves y roles', 'PRACTICA', 40, 'Quién puede hacer qué en la API.', """
## La configuración
{{codigo:@@config/SeguridadConfig.java}}

## Autenticación y autorización
- **Autenticación**: ¿quién eres? Aquí con **HTTP Basic**: usuario y clave en la cabecera `Authorization` (`curl -u usuario:clave`). Solo es seguro con **HTTPS**, que cifra la cabecera.
- **Autorización**: ¿qué puedes hacer? `GET` es público; lo demás exige el rol `ADMIN`.

## 401 y 403 no son lo mismo
{{salida:seguridad}}

- **401 Unauthorized**: no te identificaste o la clave es incorrecta.
- **403 Forbidden**: te identificaste bien, pero tu rol no tiene permiso (el lector intentando borrar).

## Contraseñas
`PasswordEncoderFactories.createDelegatingPasswordEncoder()` usa **BCrypt**: guarda un resumen con sal que no se puede revertir. Incluso si alguien ve la memoria o la base de datos, no obtiene las claves.

## Otras decisiones
- `STATELESS`: no hay sesión en el servidor; cada petición se identifica sola.
- CSRF desactivado: protege formularios con cookies de sesión, y esta API no usa cookies.
- `anyRequest().denyAll()`: lo que no está previsto se niega. Mejor negar por omisión que olvidar proteger algo.

> En proyectos grandes, los usuarios viven en la base de datos y se usan tokens (JWT) o inicio de sesión con Google y Microsoft (OAuth2), como en OpenAula. La idea de roles y permisos es la misma.

## Ejercicio
Agrega un rol `BIBLIOTECARIO` que pueda crear y editar libros pero no borrarlos.
""", ['basic', 'autorizacion']),
        L('Pruebas unitarias con JUnit y Mockito', 'PRACTICA', 35, 'Probar las reglas sin base de datos ni servidor.', """
## La prueba
{{codigo:biblioteca-api/src/test/java/com/ejemplo/biblioteca/LibroServiceTest.java}}

## Las piezas
- **JUnit 5**: `@Test` marca cada prueba; `@BeforeEach` prepara antes de cada una.
- **Mockito**: `mock(LibroRepository.class)` crea un repositorio de mentira. Con `when(...).thenReturn(...)` decides qué responde, y con `verify(..., never()).save(any())` compruebas que **no** se guardó nada.
- **AssertJ**: `assertThat(...).isEqualTo(...)` y `assertThatThrownBy(...)` se leen como frases.

Como el servicio recibe sus dependencias por constructor, se prueba con un simple `new`. Esta es la gran ventaja de la inyección de dependencias.

## Patrón Preparar, Actuar, Comprobar
Cada prueba tiene tres partes: preparar los datos (`when`), ejecutar lo que se prueba (`servicio.crear`) y comprobar el resultado (`assertThat`). Una prueba, un comportamiento; el nombre lo describe: `rechazaUnIsbnRepetido`.

## Ejecutarlas
`mvn test` o *Test* en NetBeans. El resultado real de todo el proyecto está en la lección siguiente.

## Ejercicio
Escribe la prueba de `actualizar` cuando el ISBN nuevo ya lo tiene otro libro.
""", ['pruebas']),
        L('Pruebas de integración con MockMvc', 'PRACTICA', 35, 'Probar la API completa: seguridad, validación, base de datos.', """
## La prueba
{{codigo:biblioteca-api/src/test/java/com/ejemplo/biblioteca/LibroApiTest.java}}

## Qué cambia frente a la unitaria
- `@SpringBootTest` levanta **toda** la aplicación, conectada a MySQL de verdad.
- `MockMvc` simula peticiones HTTP sin abrir un puerto: pasan por la seguridad, la validación, el controlador, el servicio y la base de datos.
- `@Transactional` en la prueba deshace los cambios al terminar cada prueba: la base queda como estaba.
- `httpBasic("admin", ...)` agrega las credenciales; `jsonPath("$.titulo")` revisa un campo del JSON de respuesta.

## Resultado real de mvn test
{{salida:mvn_test}}

Las 9 pruebas (3 unitarias y 6 de integración) pasan. Las de integración tardan más porque arrancan Spring y se conectan a MySQL.

## ¿Cuántas de cada tipo?
Muchas unitarias (rápidas, prueban reglas) y algunas de integración para los recorridos importantes (que la seguridad y la validación estén bien conectadas).

## Ejercicio
Agrega una prueba que compruebe que un `PUT` con un ISBN de otro libro responde 409.
""", ['pruebas']),
    ]),
    ('Despliegue', [
        L('Empaquetar y desplegar con Docker', 'PRACTICA', 45, 'Del código al servidor: .jar, imagen y Docker Compose.', """
## 1. El .jar
`mvn package` compila, ejecuta las pruebas y genera `target/biblioteca-api.jar`, con Tomcat y todas las librerías adentro (por eso pesa unos 58 MB):
{{salida:jar}}

Se ejecuta en cualquier computadora con Java 21: `java -jar target/biblioteca-api.jar`.

## 2. La imagen de Docker
{{codigo:biblioteca-api/Dockerfile}}

- `eclipse-temurin:21-jre`: solo lo necesario para ejecutar Java.
- La aplicación corre con un usuario sin privilegios, no como root.

{{salida:docker_imagen}}

## 3. Ejecutarla junto a MySQL
Resultado real: los dos contenedores en marcha, la aplicación con el usuario `app` (uid 10001) y respondiendo:
{{salida:docker}}

## 4. Docker Compose
Para no escribir comandos largos, un archivo describe todo el sistema:
{{codigo:biblioteca-api/compose.yaml}}

Y las claves van en un `.env` aparte (este es el ejemplo; el real nunca se sube):
{{codigo:biblioteca-api/.env.example}}

`docker compose up -d --build` construye y levanta todo; `docker compose down` lo detiene (los datos quedan en el volumen).

## ¿Conviene Docker?
- **Sí**, cuando quieres que el servidor tenga exactamente lo mismo que probaste, levantar la base de datos con un comando y actualizar sin instalar nada a mano.
- **Puede no hacer falta** en un servidor pequeño con una sola aplicación: basta Java 21, MySQL y el `.jar` como servicio del sistema.

## Antes de publicar
- HTTPS obligatorio (HTTP Basic envía la clave en cada petición).
- MySQL sin puertos públicos (en el Compose no tiene `ports`).
- Claves largas y distintas en el `.env` del servidor.

¡Terminaste el curso! Rinde la evaluación final para obtener tu certificado.
""", ['docker']),
    ]),
]

for _, _lecciones in SECCIONES:
    for _l in _lecciones:
        _l['contenido'] = _l['contenido'].replace('{{codigo:@@', '{{codigo:' + J)

O, V, R = 'OPCION_MULTIPLE', 'VERDADERO_FALSO', 'RESPUESTA_CORTA'
VF = lambda verdad: [('Verdadero', verdad), ('Falso', not verdad)]  # noqa: E731

CUESTIONARIOS = [
    [P(O, '¿Qué método HTTP se usa para crear un recurso?', [('POST', True), ('GET', False), ('PUT', False), ('DELETE', False)]),
     P(O, '¿Qué código responde una API cuando el recurso pedido no existe?', [('404', True), ('400', False), ('401', False), ('500', False)]),
     P(V, 'GET /api/libros/4 debería modificar el libro 4.', VF(False)),
     P(O, '¿Qué anotación hace que una clase responda peticiones HTTP con JSON?', [('@RestController', True), ('@Service', False), ('@Entity', False), ('@Repository', False)]),
     P(R, '¿Qué archivo de Maven declara las dependencias del proyecto? Escribe su nombre completo.', 'pom.xml')],
    [P(O, '¿En qué capa va la regla «no puede haber dos libros con el mismo ISBN»?', [('En el servicio', True), ('En el controlador', False), ('En la entidad', False), ('En el pom.xml', False)]),
     P(O, '¿Cuál es la forma recomendada de recibir dependencias?', [('Por el constructor', True), ('Con new dentro de la clase', False), ('Con @Autowired en campos', False), ('Con variables estáticas', False)]),
     P(V, 'Con ${ADMIN_CLAVE} sin valor por omisión, la aplicación no arranca si falta la variable de entorno.', VF(True)),
     P(V, 'Es buena práctica escribir la clave de la base de datos en application.properties y subirla al repositorio.', VF(False))],
    [P(O, '¿Qué hace spring.jpa.hibernate.ddl-auto=validate?', [('Comprueba que las entidades coincidan con las tablas, sin modificarlas', True), ('Crea las tablas desde cero', False), ('Borra la base de datos', False), ('Desactiva JPA', False)]),
     P(O, '¿Qué anotación representa la relación «muchos libros, un autor»?', [('@ManyToOne', True), ('@OneToOne', False), ('@ManyToMany', False), ('@JoinTable', False)]),
     P(O, '¿Por qué :texto en la consulta @Query evita la inyección SQL?', [('Porque el valor viaja como parámetro, separado de la consulta', True), ('Porque JPQL no permite comillas', False), ('Porque MySQL filtra los ataques', False), ('No la evita', False)]),
     P(R, 'Completa el nombre del método derivado que comprueba si existe un libro con cierto ISBN: ____ByIsbn', 'exists'),
     P(V, 'Si un método @Transactional falla a la mitad, se deshacen los cambios de esa operación.', VF(True))],
    [P(O, '¿Qué código debe responder un POST que creó el recurso?', [('201', True), ('200', False), ('204', False), ('202', False)]),
     P(O, '¿Qué anotación activa la validación del cuerpo de la petición?', [('@Valid', True), ('@Validated en la entidad', False), ('@Check', False), ('@NotNull en el controlador', False)]),
     P(O, '¿Qué código corresponde a un ISBN repetido en este curso?', [('409', True), ('400', False), ('404', False), ('500', False)]),
     P(V, 'Un @RestControllerAdvice atiende las excepciones de todos los controladores.', VF(True)),
     P(R, '¿Qué parámetro de la URL indica cuántos elementos trae cada página?', 'size')],
    [P(O, 'Un usuario se identificó bien pero su rol no permite borrar. ¿Qué código recibe?', [('403', True), ('401', False), ('404', False), ('409', False)]),
     P(O, '¿Qué algoritmo usa el codificador de contraseñas del curso?', [('BCrypt', True), ('MD5', False), ('Base64', False), ('Ninguno: texto plano', False)]),
     P(O, '¿Para qué sirve Mockito en las pruebas unitarias?', [('Para simular dependencias, como los repositorios', True), ('Para levantar MySQL', False), ('Para medir el rendimiento', False), ('Para generar el .jar', False)]),
     P(V, 'Una prueba con @SpringBootTest y MockMvc pasa por la seguridad y la validación reales.', VF(True))],
    [P(O, '¿Qué comando genera el .jar ejecutable?', [('mvn package', True), ('mvn clean', False), ('java -jar', False), ('docker ps', False)]),
     P(V, 'En el archivo compose del curso, MySQL publica su puerto 3306 hacia internet.', VF(False)),
     P(O, '¿Por qué la imagen corre la aplicación con un usuario que no es root?', [('Para que, si la vulneran, tenga menos permisos', True), ('Porque Java no funciona como root', False), ('Para que pese menos', False), ('Por obligación de Maven', False)])],
]

FINAL = [
    P(O, '¿Qué significa que una API REST sea sin estado?', [('Cada petición trae todo lo necesario, incluida la identificación', True), ('No usa base de datos', False), ('No devuelve códigos de estado', False), ('Solo acepta GET', False)]),
    P(O, '¿Qué método HTTP reemplaza un recurso existente?', [('PUT', True), ('POST', False), ('GET', False), ('HEAD', False)]),
    P(O, '¿Qué capa debe ejecutar las consultas a MySQL?', [('El repositorio', True), ('El controlador', False), ('El DTO', False), ('El manejador de errores', False)]),
    P(V, 'La entidad JPA debería devolverse directamente como respuesta de la API.', VF(False)),
    P(O, '¿Qué valida @Pattern(regexp = "\\\\d{13}") en el ISBN?', [('Que tenga exactamente 13 dígitos', True), ('Que tenga 13 letras', False), ('Que no esté vacío', False), ('Que sea único', False)]),
    P(O, '¿Qué respuesta da la API del curso al borrar un libro con éxito?', [('204 sin cuerpo', True), ('200 con el libro', False), ('201', False), ('404', False)]),
    P(R, '¿Qué clase de Spring representa el formato estándar de errores (RFC 9457)?', 'ProblemDetail'),
    P(O, 'Sin credenciales, ¿qué devuelve un POST a /api/libros?', [('401', True), ('403', False), ('400', False), ('201', False)]),
    P(V, 'HTTP Basic solo es seguro sobre HTTPS.', VF(True)),
    P(O, '¿Qué hace @Transactional en una prueba de integración?', [('Deshace los cambios al terminar cada prueba', True), ('Hace la prueba más rápida', False), ('Desactiva la seguridad', False), ('Crea la base de datos', False)]),
    P(O, '¿Dónde deben ir las claves del servidor?', [('En variables de entorno o un .env que no se sube al repositorio', True), ('En el código Java', False), ('En el pom.xml', False), ('En data.sql', False)]),
    P(O, '¿Qué evita @EntityGraph(attributePaths = "autor") en la búsqueda?', [('Una consulta extra por cada libro (problema N+1)', True), ('La inyección SQL', False), ('Los errores 404', False), ('La paginación', False)]),
]

ANUNCIO = ('¡Bienvenida y bienvenido al curso de APIs con Spring Boot!',
           'Descarga el proyecto completo desde la lección «Crea el proyecto con Spring Initializr y Maven» y ábrelo en '
           'NetBeans. Antes de ejecutarlo define las variables DB_CLAVE, ADMIN_CLAVE y LECTOR_CLAVE (se explica en la '
           'lección de configuración). Si algo no arranca, compara el mensaje de la consola con las salidas de las '
           'lecciones o pregúntale a Koda.')
