-- =============================================================
-- OpenAula - Script 03: datos de DEMOSTRACIÓN (opcional)
-- Sirve para probar la plataforma y tomar capturas.
-- No ejecutar en producción. Los correos usan el dominio
-- reservado example.com, por lo que no pertenecen a nadie.
-- =============================================================
USE openaula;

SET NAMES utf8mb4;

INSERT INTO usuarios (id, email, nombre, proveedor, rol_id) VALUES
  (1, 'admin@example.com',       'Administrador General', 'GOOGLE',    1),
  (2, 'docente.java@example.com', 'Carla Mendoza Ríos',   'MICROSOFT', 2),
  (3, 'docente.bd@example.com',   'Jorge Salas Paredes',  'GOOGLE',    2),
  (4, 'ana.torres@example.com',   'Ana Torres Quispe',    'GOOGLE',    3),
  (5, 'luis.campos@example.com',  'Luis Campos Huamán',   'MICROSOFT', 3),
  (6, 'rosa.vega@example.com',    'Rosa Vega Lazo',       'GOOGLE',    3),
  (7, 'diego.paz@example.com',    'Diego Paz Orihuela',   'MICROSOFT', 3);

-- ---------------- Curso 1: Java desde cero ----------------
INSERT INTO cursos (id, titulo, descripcion, objetivos, requisitos, publico_objetivo, nivel, duracion_min,
                    estado, destacado, etiquetas, categoria_id, instructor_id, publicado_en)
VALUES (1, 'Java desde cero',
 'Curso para personas que quieren aprender a programar desde lo más básico. Se aprende cómo funciona Java, cómo escribir los primeros programas y cómo usar variables, operadores, decisiones y ciclos.',
 'Escribir programas sencillos en Java.\nComprender variables, tipos de datos y operadores.\nUsar estructuras de decisión y repetición.',
 'No hay requisitos.',
 'Estudiantes que inician en la programación.',
 'PRINCIPIANTE', 300, 'PUBLICADO', TRUE, 'java, poo, netbeans', 1, 2, NOW());

INSERT INTO secciones (id, curso_id, titulo, orden) VALUES
  (1, 1, 'Introducción a la programación y Java', 1),
  (2, 1, 'Variables y operadores', 2);

INSERT INTO lecciones (id, seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden) VALUES
  (1, 1, '¿Qué es la programación?', 'LECTURA', 20,
   'Qué hace un programador y cómo una computadora sigue instrucciones.',
   '## Instrucciones en orden\nProgramar es escribir **instrucciones ordenadas** para que una computadora las ejecute.\n\nUna receta de cocina es un buen ejemplo:\n- Cada paso es una instrucción.\n- Si cambias el orden de los pasos, *el resultado cambia*.\n\nUn programa funciona igual: la computadora sigue cada instrucción en el orden indicado.',
   NULL, 1),
  (2, 1, 'Instalación del JDK', 'VIDEO', 15,
   'Preparación del entorno para programar en Java.',
   'El JDK (Java Development Kit) contiene el compilador y las herramientas para crear programas Java.\nDespués de instalarlo, el comando java -version debe mostrar la versión instalada.',
   NULL, 2),
  (3, 1, 'Mi primer programa', 'PRACTICA', 25,
   'Escribir, compilar y ejecutar un Hola Mundo.',
   'Crea la clase HolaMundo con un método main que imprima un saludo con System.out.println.\nCompílalo y ejecútalo desde NetBeans.',
   NULL, 3),
  (4, 2, 'Tipos de datos y variables', 'LECTURA', 20,
   'int, double, boolean y String.',
   'Una variable es una caja con nombre donde se guarda un dato.\nEl tipo de dato indica qué se puede guardar: números enteros (int), decimales (double), verdadero o falso (boolean) y textos (String).',
   NULL, 1),
  (5, 2, 'Operadores aritméticos y lógicos', 'LECTURA', 20,
   'Suma, resta, comparaciones y operadores lógicos.',
   'Los operadores aritméticos (+, -, *, /, %) calculan valores.\nLos operadores de comparación (==, !=, >, <) y lógicos (&&, ||, !) producen verdadero o falso.',
   NULL, 2);

INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) VALUES
  (2, 'Documentación oficial de Java', 'Sitio de documentación de Java', 'ENLACE', 'https://docs.oracle.com/en/java/', TRUE);

INSERT INTO evaluaciones (id, curso_id, leccion_id, titulo, instrucciones, minimo_aprobar, tiempo_limite_min, intentos_max, orden_aleatorio, estado)
VALUES (1, 1, NULL, 'Evaluación: fundamentos de Java',
        'Responde todas las preguntas. Tienes dos intentos.', 70, 15, 2, FALSE, 'PUBLICADA');

INSERT INTO preguntas (id, evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada) VALUES
  (1, 1, 'OPCION_MULTIPLE', '¿Qué herramienta contiene el compilador de Java?', 2, 1, NULL),
  (2, 1, 'VERDADERO_FALSO', 'Una variable de tipo int puede guardar el valor 3.5.', 1, 2, NULL),
  (3, 1, 'RESPUESTA_CORTA', '¿Qué tipo de dato guarda un texto?', 1, 3, 'String'),
  (4, 1, 'ENSAYO', 'Explica con tus palabras qué es un programa.', 2, 4, NULL);

INSERT INTO opciones (pregunta_id, texto, correcta) VALUES
  (1, 'El JDK', TRUE),
  (1, 'El navegador web', FALSE),
  (1, 'MySQL Workbench', FALSE),
  (2, 'Verdadero', FALSE),
  (2, 'Falso', TRUE);

INSERT INTO anuncios (curso_id, autor_id, titulo, contenido) VALUES
  (1, 2, 'Bienvenidos al curso', 'Revisen la primera sección antes de la próxima semana.');

-- ---------------- Curso 2: Bases de datos ----------------
INSERT INTO cursos (id, titulo, descripcion, objetivos, requisitos, publico_objetivo, nivel, duracion_min,
                    estado, destacado, etiquetas, disponible_hasta, categoria_id, instructor_id, publicado_en)
VALUES (2, 'Fundamentos de bases de datos con MySQL',
 'Aprende a diseñar tablas, relacionarlas y consultarlas con SQL.',
 'Diseñar un modelo entidad-relación.\nCrear tablas con claves primarias y foráneas.\nEscribir consultas INSERT, SELECT, UPDATE y DELETE.',
 'Conocimientos básicos de computación.',
 'Estudiantes de ingeniería y público en general.',
 'PRINCIPIANTE', 240, 'PUBLICADO', FALSE, 'sql, mysql', '2027-07-31', 2, 3, NOW());

INSERT INTO secciones (id, curso_id, titulo, orden) VALUES
  (3, 2, 'Modelo relacional', 1);

INSERT INTO lecciones (id, seccion_id, titulo, tipo, duracion_min, descripcion, contenido, orden) VALUES
  (6, 3, 'Tablas, filas y columnas', 'LECTURA', 15, 'Cómo se organiza la información.',
   'Una tabla es como una hoja de cálculo: cada fila es un registro y cada columna un dato del registro.', 1),
  (7, 3, 'Claves primarias y foráneas', 'LECTURA', 20, 'Identificar y relacionar registros.',
   'La clave primaria identifica cada fila, como el DNI identifica a una persona.\nLa clave foránea apunta a la clave primaria de otra tabla y así las relaciona.', 2);

-- ---------------- Curso 3: borrador ----------------
INSERT INTO cursos (id, titulo, descripcion, nivel, duracion_min, estado, destacado, categoria_id, instructor_id)
VALUES (3, 'Redes: cómo se comunica Internet',
 'Conceptos básicos de redes de computadoras.', 'PRINCIPIANTE', 120, 'BORRADOR', FALSE, 3, 2);

-- Jorge colabora como segundo instructor en el curso de Redes
INSERT INTO curso_instructores (curso_id, usuario_id) VALUES (3, 3);

-- ---------------- Matrículas ----------------
INSERT INTO matriculas (id, curso_id, estudiante_id) VALUES
  (1, 1, 4), (2, 1, 5), (3, 1, 6), (4, 2, 4), (5, 2, 7);

INSERT INTO lecciones_completadas (matricula_id, leccion_id) VALUES
  (1, 1), (1, 2), (1, 3), (2, 1);

ALTER TABLE usuarios  AUTO_INCREMENT = 100;
ALTER TABLE cursos    AUTO_INCREMENT = 100;
ALTER TABLE secciones AUTO_INCREMENT = 100;
ALTER TABLE lecciones AUTO_INCREMENT = 100;
ALTER TABLE evaluaciones AUTO_INCREMENT = 100;
ALTER TABLE preguntas AUTO_INCREMENT = 100;
ALTER TABLE matriculas AUTO_INCREMENT = 100;
