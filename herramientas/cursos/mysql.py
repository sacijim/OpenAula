"""Curso «Bases de datos con MySQL». Los scripts están en herramientas/curso_mysql/ y su salida es real."""
from pathlib import Path

from .comun import L, P

CLAVE = 'mysql'
TITULO = 'Bases de datos con MySQL'
CATEGORIA = 'Base de datos'
NIVEL = 'PRINCIPIANTE'
PRECIO = '0'
DESTACADO = False
PROGRAMAS = Path(__file__).resolve().parent.parent / 'curso_mysql'
EXTENSION = '.sql'
CARPETA_ZIP = 'bases-de-datos-con-mysql'
DESCRIPCION_ZIP = 'Los scripts SQL de la lección, listos para abrir en MySQL Workbench'
ZIP_COMPLETO = ('Instala MySQL y MySQL Workbench', 'Bases-de-datos-con-MySQL-scripts.zip')

CURSO = dict(
    descripcion=(
        'Aprende a diseñar, crear y consultar bases de datos con MySQL, el sistema de bases de datos de código '
        'abierto más usado en aplicaciones web. A lo largo del curso construyes la base de datos de una biblioteca '
        '(autores, libros, socios y préstamos) y la consultas de todas las formas que pide el trabajo real.\n\n'
        'Cada lección trae el script SQL completo y el resultado exacto que devuelve MySQL 8.4, para que compares '
        'con lo que ves en tu pantalla. Cada módulo termina con un cuestionario y el curso con una evaluación final '
        'y un proyecto: la base de datos de una academia.'),
    objetivos=(
        'Explicar qué es una base de datos relacional y para qué sirve un sistema gestor como MySQL.\n'
        'Diseñar un modelo entidad-relación y normalizarlo.\n'
        'Crear bases de datos y tablas con los tipos de datos y las restricciones correctas.\n'
        'Insertar, modificar y borrar datos sin dañar la información.\n'
        'Consultar con SELECT, filtros, funciones, agrupaciones y JOIN entre varias tablas.\n'
        'Usar subconsultas, vistas, índices y transacciones.\n'
        'Crear usuarios con los permisos justos y respaldar una base de datos.'),
    requisitos=(
        'Una computadora con Windows, macOS o Linux y 4 GB de RAM.\n'
        'Saber instalar programas. No hace falta saber programar.'),
    publico=(
        'Estudiantes de computación, sistemas o carreras afines.\n'
        'Personas que trabajan con datos en hojas de cálculo y quieren dar el salto a una base de datos.\n'
        'Programadores que necesitan guardar los datos de sus aplicaciones.'),
    etiquetas='mysql,sql,bases de datos,principiantes',
)

D = 'https://dev.mysql.com/doc/refman/8.4/en/'
ENLACES = {
    'manual': ('Manual de referencia de MySQL 8.4', 'Documentación oficial completa', D),
    'instalador': ('Descargas de MySQL Community', 'Instaladores oficiales de MySQL Server', 'https://dev.mysql.com/downloads/mysql/'),
    'workbench': ('MySQL Workbench', 'Descarga oficial de la herramienta visual', 'https://dev.mysql.com/downloads/workbench/'),
    'tipos': ('Tipos de datos (MySQL 8.4)', 'Números, textos, fechas y más', D + 'data-types.html'),
    'create': ('CREATE TABLE (MySQL 8.4)', 'Sintaxis completa para crear tablas', D + 'create-table.html'),
    'foraneas': ('Claves foráneas (MySQL 8.4)', 'Restricciones FOREIGN KEY', D + 'create-table-foreign-keys.html'),
    'insert': ('INSERT (MySQL 8.4)', 'Agregar filas', D + 'insert.html'),
    'update': ('UPDATE (MySQL 8.4)', 'Modificar filas', D + 'update.html'),
    'select': ('SELECT (MySQL 8.4)', 'Sintaxis completa de las consultas', D + 'select.html'),
    'texto': ('Funciones de texto (MySQL 8.4)', 'CONCAT, UPPER, CHAR_LENGTH y más', D + 'string-functions.html'),
    'fechas': ('Funciones de fecha (MySQL 8.4)', 'DATEDIFF, NOW, DATE_FORMAT y más', D + 'date-and-time-functions.html'),
    'agregado': ('Funciones de agregado (MySQL 8.4)', 'COUNT, SUM, AVG, MIN y MAX', D + 'aggregate-functions.html'),
    'join': ('JOIN (MySQL 8.4)', 'Combinar filas de varias tablas', D + 'join.html'),
    'subconsultas': ('Subconsultas (MySQL 8.4)', 'Consultas dentro de consultas', D + 'subqueries.html'),
    'vistas': ('CREATE VIEW (MySQL 8.4)', 'Vistas', D + 'create-view.html'),
    'indices': ('CREATE INDEX (MySQL 8.4)', 'Índices', D + 'create-index.html'),
    'explain': ('EXPLAIN (MySQL 8.4)', 'Cómo ejecuta MySQL una consulta', D + 'explain.html'),
    'transacciones': ('START TRANSACTION, COMMIT y ROLLBACK', 'Transacciones en MySQL 8.4', D + 'commit.html'),
    'grant': ('GRANT (MySQL 8.4)', 'Permisos de los usuarios', D + 'grant.html'),
    'mysqldump': ('mysqldump (MySQL 8.4)', 'Programa de respaldo', D + 'mysqldump.html'),
}

VIDEOS = {
    'Qué es una base de datos': ('SKOiEXlFNeM', ['knVwokXITGI']),
    'Instala MySQL y MySQL Workbench': ('Q3ysuUWfS4M', []),
    'El modelo relacional: tablas y claves': ('tyyhIsDmVM0', []),
    'Del problema al diseño: modelo entidad-relación': ('AArIcStS0TU', ['kvt2wE-q-yY']),
    'Crear la base de datos y sus tablas': ('ixR_3a3BhWY', []),
    'Agregar datos con INSERT': ('A6hC_9gn9GE', []),
    'Modificar y borrar con UPDATE y DELETE': ('Nl6hEdU__8I', []),
    'Consultar con SELECT, WHERE y ORDER BY': ('WimSXuCam5g', []),
    'Agrupar y resumir: COUNT, SUM, GROUP BY y HAVING': ('eVzmJv2B2wk', ['TZ3G8nZYwfc']),
    'Unir tablas con INNER JOIN': ('0BstRqp6Svg', []),
    'LEFT JOIN: incluir lo que no tiene pareja': ('nw6tK0E5iyo', []),
    'Subconsultas': ('xuASGBwNboU', []),
    'Vistas e índices': ('am4rTZpufIk', ['DOqzbuFcG6g']),
    'Transacciones: todo o nada': ('LXQhzcJ9cFI', []),
    'Usuarios, permisos y copias de seguridad': ('8cbSZ7i7w7Q', []),
}

SECCIONES = [
    ('Fundamentos', [
        L('Qué es una base de datos', 'LECTURA', 15, 'Datos, información y por qué una hoja de cálculo no siempre basta.', """
## Datos organizados
Una **base de datos** es un conjunto de datos organizados para guardarlos, buscarlos y actualizarlos de forma segura. Una biblioteca anota qué libros tiene, quiénes son sus socios y qué libro se llevó cada uno: eso es una base de datos.

## ¿Por qué no basta una hoja de cálculo?
Una hoja de cálculo funciona mientras los datos son pocos y los usa una persona. Cuando crecen aparecen problemas:
- **Duplicados**: el nombre del autor se escribe en cada libro y, si se corrige en una fila, las otras quedan mal.
- **Datos inválidos**: nada impide escribir «mil» en la columna de páginas.
- **Acceso simultáneo**: si dos personas editan a la vez, una puede borrar el cambio de la otra.
- **Permisos**: o puedes ver todo el archivo o nada.

## El sistema gestor de bases de datos
Un **SGBD** (sistema gestor de bases de datos) es el programa que guarda los datos y los entrega cuando se los piden. Controla que los datos cumplan las reglas, que varios usuarios trabajen a la vez sin pisarse y que cada uno vea solo lo que le corresponde. **MySQL** es un SGBD relacional de código abierto, usado por millones de sitios web.

## SQL
Al SGBD se le habla con **SQL** (Structured Query Language). Con SQL se crean tablas, se agregan y cambian datos y, sobre todo, se hacen preguntas:
`SELECT titulo FROM libros WHERE anio > 1990;`
En el resto del curso escribirás muchas consultas como esta.

## Ejercicio
Piensa en una tienda de tu barrio. ¿Qué datos debería guardar? Escribe tres «cosas» (por ejemplo, productos) y tres datos de cada una.
""", ['manual']),
        L('Instala MySQL y MySQL Workbench', 'PRACTICA', 30, 'Deja listo el servidor y la herramienta visual.', """
## Lo que vas a instalar
- **MySQL Server 8.4**: el servidor que guarda los datos. La versión 8.4 es LTS (soporte a largo plazo).
- **MySQL Workbench**: la aplicación para escribir consultas, ver resultados y diseñar diagramas.

## Pasos
1. Descarga MySQL Server desde la página oficial (enlace en los materiales) e instálalo.
2. Durante la instalación define la contraseña del usuario **root** (el administrador). Anótala en un lugar seguro.
3. Instala MySQL Workbench y crea una conexión a `localhost`, puerto `3306`, usuario `root`.
4. Abre la conexión y ejecuta este script con el botón del rayo (o Ctrl + Mayús + Enter):
{{codigo:00_version.sql}}

**Resultado:**
{{salida:00_version.sql}}

Las cuatro bases de datos que aparecen son del propio MySQL: guardan su configuración y estadísticas. No las modifiques.

> Si Workbench no conecta, revisa que el servicio «MySQL84» esté iniciado (en Windows, en *Servicios*).

## Cómo seguir el curso
Cada lección trae su script en la pestaña **Descargas**. Ábrelo en Workbench (*File > Open SQL Script*) y ejecútalo: tu resultado debe coincidir con el de la lección.
""", ['instalador', 'workbench'], 'https://dev.mysql.com/downloads/mysql/'),
        L('El modelo relacional: tablas y claves', 'LECTURA', 20, 'Tablas, filas, columnas y cómo se relacionan.', """
## Todo es una tabla
En una base de datos **relacional** los datos viven en **tablas**:
- Cada **fila** (o registro) es una cosa concreta: un libro.
- Cada **columna** (o campo) es un dato de esa cosa: su título, su año, sus páginas.
- Cada columna tiene un **tipo**: número entero, texto, fecha…

## Clave primaria
La **clave primaria** (PRIMARY KEY) identifica cada fila sin ambigüedad, como el número de DNI identifica a una persona. Nunca se repite y nunca queda vacía. Lo habitual es una columna `id` que MySQL numera sola con `AUTO_INCREMENT`.

## Clave foránea
Para decir «este libro es de este autor» no se copia el nombre del autor en el libro: se guarda el **id del autor**. Esa columna, `autor_id`, es una **clave foránea** (FOREIGN KEY): apunta a la clave primaria de otra tabla.

Beneficios:
- El nombre del autor está escrito **una sola vez**; si cambia, se corrige en un solo lugar.
- MySQL **impide** guardar un libro con un autor que no existe.

## Tipos de relación
- **Uno a muchos (1:N)**: un autor escribe muchos libros; cada libro tiene un autor. La clave foránea va en el lado «muchos» (libros).
- **Muchos a muchos (N:M)**: un socio se lleva muchos libros y un libro lo llevan muchos socios. Se resuelve con una tabla intermedia: **préstamos**, que tiene una clave foránea a cada lado.
- **Uno a uno (1:1)**: poco común; por ejemplo, una persona y su ficha médica.

## Ejercicio
En la biblioteca, ¿qué tabla necesita una clave foránea hacia socios? ¿Por qué no se guarda el nombre del socio en esa tabla?
""", ['foraneas']),
    ]),
    ('Diseño y creación', [
        L('Del problema al diseño: modelo entidad-relación', 'LECTURA', 25, 'Cómo pasar de una descripción en palabras a tablas bien hechas.', """
## Entidades, atributos y relaciones
Antes de escribir SQL se dibuja el **modelo entidad-relación (ER)**:
- **Entidades**: las «cosas» del problema (Autor, Libro, Socio, Préstamo). Serán tablas.
- **Atributos**: los datos de cada entidad (título, año…). Serán columnas.
- **Relaciones**: cómo se vinculan (un autor *escribe* libros). Serán claves foráneas.

## El problema de la biblioteca
«La biblioteca registra a sus autores con su país. Cada libro tiene un único autor, un año, un número de páginas y un precio. Los socios se inscriben con su nombre y un correo que no puede repetirse. Cada préstamo registra qué socio se llevó qué libro, el día que salió y el día en que se devolvió.»

## El modelo resultante
- autores (**id**, nombre, pais)
- libros (**id**, titulo, anio, paginas, precio, *autor_id*)
- socios (**id**, nombre, correo, alta)
- prestamos (**id**, *libro_id*, *socio_id*, salida, devolucion)

En **negrita** las claves primarias y en *cursiva* las foráneas.

## Normalización
Normalizar es ordenar las tablas para que cada dato esté en un solo lugar:
1. **Primera forma normal**: cada celda guarda un solo valor. Nada de «Rayuela, Bestiario» en una celda.
2. **Segunda forma normal**: cada columna depende de toda la clave primaria, no de una parte.
3. **Tercera forma normal**: ninguna columna depende de otra columna que no sea clave. El país depende del autor, no del libro: por eso está en autores.

> Señal de alerta: si para corregir un dato tienes que cambiar varias filas, el diseño no está normalizado.

## Ejercicio
Diseña el modelo de una tienda que vende productos de varias categorías a clientes, con pedidos que tienen varios productos y la cantidad de cada uno. ¿Cuál es la tabla intermedia?
"""),
        L('Crear la base de datos y sus tablas', 'PRACTICA', 30, 'CREATE DATABASE, CREATE TABLE y los tipos de datos.', """
## El script
{{codigo:01_crear.sql}}

**Resultado:**
{{salida:01_crear.sql}}

## Lo que hace cada parte
- `DROP DATABASE IF EXISTS` borra la base si ya existía, para poder repetir el script. **Cuidado**: en una base real borra todo.
- `CHARACTER SET utf8mb4` permite tildes, ñ y cualquier símbolo. `utf8mb4_spanish_ci` ordena según las reglas del español y no distingue mayúsculas al comparar.
- `USE biblioteca` indica en qué base trabajan las siguientes sentencias.
- `DESCRIBE libros` muestra las columnas: su tipo, si admiten nulos (`Null`) y qué clave tienen (`PRI` primaria, `MUL` índice de una foránea, `UNI` única).

## Tipos de datos más usados
- `INT`, `SMALLINT`, `TINYINT`: enteros de distinto tamaño.
- `DECIMAL(6,2)`: números exactos con decimales; ideal para dinero (6 dígitos, 2 decimales). No uses `FLOAT` para precios: redondea.
- `VARCHAR(n)`: texto de hasta n caracteres. `TEXT` para textos largos.
- `DATE`, `DATETIME`: fechas y fecha con hora.
- `BOOLEAN`: verdadero o falso (MySQL lo guarda como 0 y 1).

## NULL y NOT NULL
`NOT NULL` obliga a escribir un valor. Un `NULL` significa «no se sabe» o «no aplica»: la fecha de devolución de un préstamo vigente es `NULL`.

## Ejercicio
Crea la tabla `editoriales` (id, nombre único, ciudad) y agrega a `libros` la columna `editorial_id`. Pista: `ALTER TABLE libros ADD COLUMN editorial_id INT NULL;`
""", ['create', 'tipos']),
        L('Restricciones: la base de datos se defiende', 'PRACTICA', 20, 'Claves foráneas y CHECK impiden guardar datos inválidos.', """
## Ejemplo: intentos de guardar datos inválidos
{{codigo:02_restricciones.sql}}

**Resultado:** MySQL rechaza las dos filas inválidas y explica por qué.
{{salida:02_restricciones.sql}}

## Las restricciones
- **PRIMARY KEY**: identifica la fila; no se repite ni es nula.
- **FOREIGN KEY**: el valor debe existir en la tabla referida. El error 1452 dice qué restricción falló (`fk_libros_autor`).
- **UNIQUE**: no permite repetidos, aunque no sea la clave primaria (el correo de un socio).
- **CHECK**: una condición que cada fila debe cumplir (`paginas > 0`). El error 3819 la nombra.
- **NOT NULL** y **DEFAULT**: obligatorio y valor por omisión.

## Por qué en la base de datos y no solo en el programa
Aunque la aplicación valide los datos, las restricciones protegen ante cualquier otro camino: una importación masiva, un error de programación o alguien que escribe SQL a mano. Es la última línea de defensa.

> Pon nombre a tus restricciones (`CONSTRAINT fk_libros_autor …`): los mensajes de error serán mucho más claros.

## Ejercicio
Agrega a `socios` una restricción que impida fechas de alta anteriores al año 2000 y comprueba el error con un INSERT.
""", ['foraneas']),
    ]),
    ('Manipular datos', [
        L('Agregar datos con INSERT', 'PRACTICA', 25, 'Cargar filas una a una o varias a la vez.', """
## El script con los datos de la biblioteca
{{codigo:03_insertar.sql}}

**Resultado:**
{{salida:03_insertar.sql}}

## Cómo se escribe INSERT
`INSERT INTO tabla (columna1, columna2) VALUES (valor1, valor2);`
- Se nombran las columnas: así el orden queda claro y las que no se nombran toman su valor por omisión (o `NULL`).
- Varias filas se separan con comas en un solo `INSERT`: es más rápido que muchos `INSERT` sueltos.
- Los textos y las fechas van entre comillas simples; las fechas en formato `'AAAA-MM-DD'`.
- No se escribe el `id`: lo pone `AUTO_INCREMENT`.

## AUTO_INCREMENT no reutiliza números
Un `INSERT` que falla también **gasta** el número que iba a usar. Por eso el script reinicia el contador de las tablas vacías: sin esa línea, los libros habrían empezado en el id 3 (por los dos intentos fallidos de la lección anterior) y los préstamos habrían apuntado a libros inexistentes. Nunca supongas qué id tendrá una fila: consúltalo.

## Orden de carga
Primero las tablas «padre» (autores, socios) y después las «hijas» (libros, préstamos): una clave foránea solo acepta valores que ya existen.

## Ejercicio
Agrega un autor nuevo y dos libros suyos. Usa `LAST_INSERT_ID()` para obtener el id del autor recién creado.
""", ['insert']),
        L('Modificar y borrar con UPDATE y DELETE', 'PRACTICA', 25, 'Cambiar datos sin dañar el resto de la tabla.', """
## Ejemplo
{{codigo:04_modificar.sql}}

**Resultado:**
{{salida:04_modificar.sql}}

## UPDATE
`UPDATE tabla SET columna = valor WHERE condición;`
- `SET` puede usar el valor actual: `precio = ROUND(precio * 1.10, 2)` sube 10 %.
- `ROW_COUNT()` dice cuántas filas cambió la última sentencia.

## DELETE
`DELETE FROM tabla WHERE condición;` borra las filas que cumplen la condición. Una fila con préstamos no se puede borrar mientras alguna clave foránea apunte a ella: la base de datos lo impide.

## La regla de oro: WHERE
Sin `WHERE`, `UPDATE` cambia **todas** las filas y `DELETE` las borra **todas**. Antes de ejecutar:
1. Escribe primero un `SELECT` con el mismo `WHERE` y revisa qué filas saldrían.
2. Si estás en producción, trabaja dentro de una transacción (lo verás más adelante) para poder deshacer.

> Workbench trae activado el «Safe Updates»: rechaza UPDATE y DELETE sin WHERE sobre una clave. Déjalo activado mientras aprendes.

## Ejercicio
Baja 5 soles los libros publicados antes de 1970 y comprueba el cambio con un SELECT.
""", ['update']),
    ]),
    ('Consultas', [
        L('Consultar con SELECT, WHERE y ORDER BY', 'PRACTICA', 25, 'Elegir columnas, filtrar filas y ordenar.', """
## Ejemplo
{{codigo:05_select.sql}}

**Resultado:**
{{salida:05_select.sql}}

## Partes de una consulta
- `SELECT`: qué columnas mostrar (`*` muestra todas, pero conviene nombrarlas).
- `FROM`: de qué tabla.
- `WHERE`: qué filas, con operadores `=`, `<>`, `<`, `>`, `<=`, `>=` y lógicos `AND`, `OR`, `NOT`.
- `ORDER BY`: el orden, `ASC` (ascendente, por omisión) o `DESC`.
- `LIMIT`: cuántas filas como máximo.

## Columnas calculadas y alias
`ROUND(precio * 0.9, 2) AS con_descuento` calcula un valor nuevo para cada fila y le pone nombre. El dato guardado no cambia.

## El orden en que MySQL lo evalúa
Se escribe `SELECT … FROM … WHERE … ORDER BY … LIMIT`, pero se procesa así: primero `FROM`, luego `WHERE`, después `SELECT` y al final `ORDER BY` y `LIMIT`. Por eso un alias del `SELECT` se puede usar en `ORDER BY`, pero no en `WHERE`.

## Ejercicio
Muestra los libros publicados después de 1980 que cuestan menos de 50 soles, ordenados por año.
""", ['select']),
        L('Filtros y funciones', 'PRACTICA', 25, 'LIKE, BETWEEN, IN, valores nulos, textos y fechas.', """
## Ejemplo
{{codigo:06_funciones.sql}}

**Resultado:**
{{salida:06_funciones.sql}}

## Filtros útiles
- `LIKE '%amor%'`: contiene «amor». `%` es cualquier cantidad de caracteres y `_` exactamente uno. Con la colación del curso no distingue mayúsculas.
- `BETWEEN 1980 AND 1995`: incluye los dos extremos.
- `IN ('Chile', 'Argentina')`: igual a alguno de la lista.
- `IS NULL` / `IS NOT NULL`: la única forma correcta de preguntar por nulos. `pais = NULL` nunca es verdadero.

## Funciones
- Texto: `UPPER`, `LOWER`, `CHAR_LENGTH` (caracteres), `CONCAT`, `SUBSTRING`, `TRIM`, `REPLACE`.
- Números: `ROUND`, `CEIL`, `FLOOR`, `ABS`.
- Fechas: `CURDATE()`, `NOW()`, `DATEDIFF(fin, inicio)` (días entre fechas), `YEAR(fecha)`, `DATE_FORMAT`.

> `LENGTH` cuenta bytes y `CHAR_LENGTH` caracteres: en «Lucía» la tilde ocupa dos bytes, así que `LENGTH` daría 6.

## Ejercicio
Lista los socios cuyo correo termina en `.test`, con su nombre en minúsculas y el mes en que se dieron de alta.
""", ['texto', 'fechas']),
        L('Agrupar y resumir: COUNT, SUM, GROUP BY y HAVING', 'PRACTICA', 30, 'Totales, promedios y totales por grupo.', """
## Ejemplo
{{codigo:07_agrupar.sql}}

**Resultado:**
{{salida:07_agrupar.sql}}

## Funciones de agregado
Resumen muchas filas en un valor: `COUNT(*)` (cuántas filas), `SUM`, `AVG`, `MIN` y `MAX`. Ignoran los `NULL` (salvo `COUNT(*)`).

## GROUP BY
Arma un grupo por cada valor distinto de la columna y calcula el agregado de cada grupo: cuántos libros tiene cada autor. Regla: cada columna del `SELECT` debe estar en el `GROUP BY` o dentro de una función de agregado.

## WHERE o HAVING
- `WHERE` filtra **filas** antes de agrupar.
- `HAVING` filtra **grupos** después de agrupar; por eso puede usar `COUNT(*)`.

## Ejercicio
¿Cuántos préstamos tuvo cada libro? Muestra solo los libros prestados más de una vez.
""", ['agregado']),
    ]),
    ('Relacionar tablas', [
        L('Unir tablas con INNER JOIN', 'PRACTICA', 30, 'Combinar filas relacionadas de varias tablas.', """
## Ejemplo
{{codigo:08_inner_join.sql}}

**Resultado:**
{{salida:08_inner_join.sql}}

## Cómo funciona
`INNER JOIN autores a ON a.id = l.autor_id` combina cada libro con **su** autor: la condición `ON` dice qué filas se corresponden, normalmente la clave foránea con la primaria.
- `l` y `a` son **alias** de las tablas: evitan escribir el nombre completo y aclaran de qué tabla es cada columna.
- Se pueden encadenar varios `JOIN`: el préstamo une al socio y al libro.
- `INNER JOIN` (o solo `JOIN`) muestra **solo** las filas que tienen pareja en las dos tablas.

## Errores comunes
- Olvidar el `ON` o poner una condición incorrecta multiplica las filas (cada libro con todos los autores).
- Una columna que existe en las dos tablas (como `id`) debe llevar su alias: `l.id`.

## Ejercicio
Muestra el título de cada libro prestado a Lucía Ramos con el nombre de su autor.
""", ['join']),
        L('LEFT JOIN: incluir lo que no tiene pareja', 'PRACTICA', 25, 'Encontrar lo que falta: autores sin libros, libros nunca prestados.', """
## Ejemplo
{{codigo:09_left_join.sql}}

**Resultado:**
{{salida:09_left_join.sql}}

## LEFT JOIN
Conserva **todas** las filas de la tabla de la izquierda, aunque no tengan pareja en la derecha. Donde no hay pareja, las columnas de la derecha quedan en `NULL`.
- «Autor anónimo» aparece con 0 libros: `COUNT(l.id)` no cuenta los `NULL`. Con `COUNT(*)` habría contado 1, por eso se cuenta una columna de la tabla derecha.
- `WHERE p.id IS NULL` después de un `LEFT JOIN` es la forma clásica de buscar lo que **no** existe: libros que nunca se prestaron.

## RIGHT JOIN
Es lo mismo con la tabla de la derecha como principal. Casi siempre se prefiere reordenar las tablas y usar `LEFT JOIN`, que se lee mejor.

## Ejercicio
Lista todos los socios con la cantidad de préstamos que tienen sin devolver, incluidos los que no tienen ninguno.
""", ['join']),
        L('Subconsultas', 'PRACTICA', 25, 'Usar el resultado de una consulta dentro de otra.', """
## Ejemplo
{{codigo:10_subconsultas.sql}}

**Resultado:**
{{salida:10_subconsultas.sql}}

## Tres formas de usarlas
- **Un valor**: `WHERE precio > (SELECT AVG(precio) FROM libros)` compara contra un único número calculado.
- **Una lista**: `WHERE id IN (SELECT …)` compara contra varios valores.
- **Existencia**: `WHERE EXISTS (SELECT 1 FROM …)` pregunta si hay al menos una fila. La subconsulta usa columnas de la consulta de afuera (`s.id`): se llama **correlacionada**.

## ¿Subconsulta o JOIN?
Muchas preguntas se resuelven de las dos formas. Usa la que se lea más clara; MySQL suele optimizar ambas de manera parecida. Para comprobar la diferencia, compara sus planes con `EXPLAIN`.

## Ejercicio
Muestra los autores cuyos libros suman más de 700 páginas en total, usando una subconsulta con `GROUP BY` y `HAVING`.
""", ['subconsultas']),
    ]),
    ('Más allá de las consultas', [
        L('Vistas e índices', 'PRACTICA', 30, 'Consultas con nombre y búsquedas más rápidas.', """
## Ejemplo
{{codigo:11_vistas_indices.sql}}

**Resultado:**
{{salida:11_vistas_indices.sql}}

## Vistas
Una **vista** es una consulta guardada con nombre que se usa como si fuera una tabla. Sirve para:
- No repetir un JOIN complicado en cada consulta.
- Dar a otros usuarios acceso solo a ciertas columnas.
La vista no copia los datos: cada vez que se consulta, ejecuta su `SELECT`.

## Índices
Un **índice** es como el índice alfabético de un libro: en lugar de leer todas las páginas, se va directo a la correcta.
- `EXPLAIN` muestra cómo ejecutará MySQL la consulta. Sin índice: `type = ALL` y `rows = 9` (lee toda la tabla). Con índice: `type = ref` y `rows = 1`.
- Las claves primarias, las únicas y las foráneas ya tienen índice.
- Crea índices en columnas que usas mucho en `WHERE`, `JOIN` u `ORDER BY`.

> Los índices aceleran las lecturas pero hacen un poco más lentas las escrituras y ocupan espacio: no indexes todo.

## Ejercicio
Crea una vista `v_prestamos_pendientes` con el socio, el libro y los días transcurridos, y consúltala.
""", ['vistas', 'indices', 'explain']),
        L('Transacciones: todo o nada', 'PRACTICA', 25, 'Agrupar cambios para que ocurran juntos o no ocurran.', """
## Ejemplo
{{codigo:12_transacciones.sql}}

**Resultado:** dentro de la transacción los precios cambian; después del `ROLLBACK` vuelven a ser los originales.
{{salida:12_transacciones.sql}}

## Qué es una transacción
Un conjunto de cambios que se trata como **una sola operación**. El ejemplo clásico es una transferencia: restar de una cuenta y sumar a otra deben ocurrir juntas; si solo ocurre la primera, el dinero desaparece.
- `START TRANSACTION`: empieza.
- `COMMIT`: confirma todos los cambios.
- `ROLLBACK`: los deshace todos.

## Propiedades ACID
- **Atomicidad**: todo o nada.
- **Consistencia**: la base pasa de un estado válido a otro válido.
- **Aislamiento**: otras conexiones no ven los cambios a medias.
- **Durabilidad**: lo confirmado sobrevive a un corte de luz.

> Por omisión MySQL trabaja en modo *autocommit*: cada sentencia suelta se confirma sola. Las tablas InnoDB (las de este curso) admiten transacciones.

## Ejercicio
Registra un préstamo nuevo y, en la misma transacción, actualiza un contador de préstamos del socio. Prueba primero con ROLLBACK y después con COMMIT.
""", ['transacciones']),
        L('Usuarios, permisos y copias de seguridad', 'PRACTICA', 25, 'Cada aplicación con los permisos justos y respaldos periódicos.', """
## Ejemplo
{{codigo:13_usuarios.sql}}

**Resultado:**
{{salida:13_usuarios.sql}}

## Principio del mínimo privilegio
Una aplicación no debería conectarse como **root**. Se crea un usuario con solo los permisos que necesita:
- `CREATE USER 'nombre'@'host' IDENTIFIED BY 'clave';` El host `%` permite conectarse desde cualquier equipo; `localhost`, solo desde el mismo servidor.
- `GRANT SELECT, INSERT, UPDATE ON biblioteca.* TO …` da permisos sobre todas las tablas de la base. Este usuario no puede borrar filas ni tablas.
- `REVOKE` quita permisos y `DROP USER` elimina el usuario.

## Copias de seguridad
`mysqldump` genera un archivo SQL con la estructura y los datos, que permite reconstruir la base:
`mysqldump -u root -p biblioteca > respaldo_biblioteca.sql`
Para restaurarla en una base vacía:
`mysql -u root -p biblioteca < respaldo_biblioteca.sql`

> Un respaldo que nunca se probó restaurar no es un respaldo. Programa copias automáticas y guárdalas fuera del servidor.

## Ejercicio
Crea un usuario `lector` que solo pueda consultar la vista `v_catalogo` y comprueba que no puede leer la tabla `socios`.
""", ['grant', 'mysqldump']),
        L('Proyecto final: la base de datos de una academia', 'PRACTICA', 60, 'Diseña, crea y consulta una base de datos completa.', """
## Enunciado
Una academia necesita registrar sus **cursos** (nombre y créditos de 1 a 6), sus **alumnos** (nombre y correo único) y las **matrículas** de cada alumno en cada curso, con su **nota** de 0 a 20 (puede estar pendiente). Un alumno no puede matricularse dos veces en el mismo curso.

Debes responder:
1. Por curso: matriculados, promedio, mejor nota y cantidad de aprobados (11 o más).
2. Por alumno: créditos aprobados.
3. Las notas pendientes de registrar.

Intenta resolverlo antes de mirar la solución.

## Una solución
{{codigo:14_proyecto.sql}}

**Resultado:**
{{salida:14_proyecto.sql}}

## Qué observar
- La clave primaria de matrículas es **compuesta** `(alumno_id, curso_id)`: así es imposible matricular dos veces al mismo alumno en el mismo curso.
- `CHECK (nota BETWEEN 0 AND 20)` y `NULL` para la nota pendiente.
- `SUM(m.nota >= 11)` cuenta aprobados: en MySQL una comparación vale 1 si es verdadera y 0 si es falsa.
- `CASE WHEN … THEN … END` suma los créditos solo de los cursos aprobados, y `COALESCE(…, 0)` convierte en 0 el `NULL` de quien no aprobó ninguno.
- `LEFT JOIN` en el primer reporte para que un curso sin matrículas también aparezca.

¡Felicitaciones por llegar al final! Rinde la evaluación final para obtener tu certificado.
"""),
    ]),
]

O, V, R = 'OPCION_MULTIPLE', 'VERDADERO_FALSO', 'RESPUESTA_CORTA'
VF = lambda verdad: [('Verdadero', verdad), ('Falso', not verdad)]  # noqa: E731

CUESTIONARIOS = [
    [P(O, '¿Qué es un SGBD?', [('El programa que guarda los datos y controla su acceso', True), ('Un lenguaje de programación', False), ('Una hoja de cálculo', False), ('Un tipo de dato', False)]),
     P(O, '¿Qué identifica cada fila de una tabla sin repetirse?', [('La clave primaria', True), ('La clave foránea', False), ('El nombre de la tabla', False), ('Un índice cualquiera', False)]),
     P(V, 'En una relación uno a muchos, la clave foránea va en la tabla del lado «muchos».', VF(True)),
     P(R, '¿Qué palabra de SQL se usa para consultar datos? Escribe solo la palabra.', 'SELECT')],
    [P(O, '¿Qué tipo de dato conviene para guardar precios?', [('DECIMAL', True), ('FLOAT', False), ('VARCHAR', False), ('DATE', False)]),
     P(O, '¿Qué restricción impide que dos socios tengan el mismo correo?', [('UNIQUE', True), ('CHECK', False), ('DEFAULT', False), ('AUTO_INCREMENT', False)]),
     P(V, 'Una clave foránea permite guardar un valor que no existe en la tabla referida.', VF(False)),
     P(O, 'Según la tercera forma normal, ¿dónde va el país del autor?', [('En la tabla autores', True), ('En la tabla libros', False), ('En la tabla préstamos', False), ('En todas', False)])],
    [P(O, '¿Qué pasa si ejecutas DELETE FROM socios; sin WHERE?', [('Se borran todas las filas', True), ('No se borra nada', False), ('Se borra la tabla y su estructura', False), ('Da un error de sintaxis', False)]),
     P(V, 'Un INSERT que falla también consume un número de AUTO_INCREMENT.', VF(True)),
     P(O, '¿Qué devuelve ROW_COUNT() después de un UPDATE?', [('Cuántas filas cambió', True), ('Cuántas filas tiene la tabla', False), ('El último id insertado', False), ('La hora del cambio', False)]),
     P(R, '¿Qué función devuelve el id generado por el último INSERT? Escribe solo su nombre, sin paréntesis.', 'LAST_INSERT_ID')],
    [P(O, '¿Cómo se pregunta si una columna no tiene valor?', [('pais IS NULL', True), ('pais = NULL', False), ('pais == NULL', False), ("pais = ''", False)]),
     P(O, '¿Qué cláusula filtra grupos después de agrupar?', [('HAVING', True), ('WHERE', False), ('ORDER BY', False), ('LIMIT', False)]),
     P(V, "BETWEEN 1980 AND 1995 incluye los años 1980 y 1995.", VF(True)),
     P(O, "¿Qué encuentra LIKE '%amor%'?", [('Textos que contienen «amor» en cualquier parte', True), ('Solo textos que empiezan con «amor»', False), ('Solo el texto «amor»', False), ('Textos de cuatro letras', False)]),
     P(R, '¿Qué palabra ordena de mayor a menor en ORDER BY?', 'DESC')],
    [P(O, '¿Qué muestra INNER JOIN?', [('Solo las filas con pareja en ambas tablas', True), ('Todas las filas de la izquierda', False), ('Todas las filas de ambas tablas', False), ('Solo las filas sin pareja', False)]),
     P(O, '¿Cómo se buscan libros que nunca se prestaron?', [('LEFT JOIN con préstamos y WHERE p.id IS NULL', True), ('INNER JOIN con préstamos', False), ('SELECT * FROM prestamos', False), ('GROUP BY libro_id', False)]),
     P(V, 'Con LEFT JOIN, COUNT(*) devuelve 0 para un autor sin libros.', VF(False)),
     P(O, '¿Qué subconsulta usa columnas de la consulta de afuera?', [('Una subconsulta correlacionada', True), ('Una vista', False), ('Un índice', False), ('Una transacción', False)])],
    [P(O, '¿Qué indica type = ALL en EXPLAIN?', [('Que se lee toda la tabla', True), ('Que se usa un índice', False), ('Que la consulta tiene un error', False), ('Que se leen todas las bases', False)]),
     P(O, '¿Qué deshace los cambios de una transacción?', [('ROLLBACK', True), ('COMMIT', False), ('START TRANSACTION', False), ('DROP', False)]),
     P(V, 'Una vista guarda una copia de los datos.', VF(False)),
     P(O, '¿Qué principio dice que la aplicación no debe conectarse como root?', [('Mínimo privilegio', True), ('Normalización', False), ('Atomicidad', False), ('Integridad referencial', False)]),
     P(R, '¿Qué programa de MySQL genera un respaldo en un archivo SQL?', 'mysqldump')],
]

FINAL = [
    P(O, '¿Qué es una clave foránea?', [('Una columna que apunta a la clave primaria de otra tabla', True), ('La primera columna de toda tabla', False), ('Un índice obligatorio', False), ('Una contraseña de la base', False)]),
    P(O, '¿Cómo se resuelve una relación muchos a muchos?', [('Con una tabla intermedia', True), ('Con dos claves primarias en la misma tabla', False), ('Repitiendo los datos', False), ('Con una vista', False)]),
    P(V, 'utf8mb4 permite guardar tildes y la letra ñ.', VF(True)),
    P(O, '¿Qué hace CHECK (paginas > 0)?', [('Rechaza filas con 0 o menos páginas', True), ('Cuenta las páginas', False), ('Crea un índice', False), ('Ordena por páginas', False)]),
    P(O, '¿Qué conviene hacer antes de un UPDATE en producción?', [('Probar el mismo WHERE con un SELECT', True), ('Borrar la tabla', False), ('Desactivar las claves foráneas', False), ('Nada', False)]),
    P(R, '¿Qué cláusula limita la cantidad de filas devueltas? Escribe solo la palabra.', 'LIMIT'),
    P(O, '¿Dónde se puede usar COUNT(*) para filtrar?', [('En HAVING', True), ('En WHERE', False), ('En FROM', False), ('En ON', False)]),
    P(V, 'Cada columna del SELECT debe estar en el GROUP BY o dentro de una función de agregado.', VF(True)),
    P(O, '¿Qué devuelve LEFT JOIN cuando no hay pareja a la derecha?', [('NULL en las columnas de la derecha', True), ('Un error', False), ('Ninguna fila', False), ('Ceros', False)]),
    P(O, '¿Para qué sirve un índice?', [('Para encontrar filas sin leer toda la tabla', True), ('Para guardar respaldos', False), ('Para dar permisos', False), ('Para validar correos', False)]),
    P(V, 'Una transacción confirmada con COMMIT sobrevive a un corte de luz.', VF(True)),
    P(O, '¿Qué otorga GRANT SELECT ON biblioteca.* TO usuario?', [('Permiso de consultar todas las tablas de biblioteca', True), ('Permiso total en el servidor', False), ('Permiso de borrar tablas', False), ('Nada', False)]),
]

ANUNCIO = ('¡Bienvenida y bienvenido al curso de MySQL!',
           'Empieza instalando MySQL y Workbench: desde la lección 5 trabajarás con la base de datos de la biblioteca. '
           'Ejecuta los scripts en orden, porque cada uno parte de lo que dejó el anterior. Si una consulta no te da el '
           'mismo resultado, compárala línea por línea con la de la lección o pregúntale a Koda.')
