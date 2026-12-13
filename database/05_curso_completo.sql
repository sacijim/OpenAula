-- =============================================================
-- OpenAula: curso completo «Programación desde cero con Java»
-- Generado por herramientas/generar_curso_completo.py (no editar a mano).
-- Requiere 01_schema.sql y 02_datos_iniciales.sql. Si el curso ya existe no inserta nada,
-- así que se puede volver a ejecutar sin duplicarlo.
-- =============================================================
SET NAMES utf8mb4;

-- Autor del curso: una cuenta de instructor del equipo (no inicia sesión por sí misma).
INSERT INTO usuarios (email, nombre, rol_id) SELECT 'equipo@openaula.cieker.xyz', 'Equipo OpenAula', id FROM roles
  WHERE nombre = 'INSTRUCTOR' AND NOT EXISTS (SELECT 1 FROM usuarios WHERE email = 'equipo@openaula.cieker.xyz');
SET @equipo = (SELECT id FROM usuarios WHERE email = 'equipo@openaula.cieker.xyz');
SET @categoria = (SELECT id FROM categorias WHERE nombre = 'Programación');
SET @ya = (SELECT COUNT(*) FROM cursos WHERE titulo = 'Programación desde cero con Java');

INSERT INTO cursos (titulo, descripcion, objetivos, requisitos, publico_objetivo, nivel, duracion_min,
                    estado, destacado, etiquetas, categoria_id, instructor_id, publicado_en)
SELECT 'Programación desde cero con Java', 'Un recorrido práctico para quien nunca ha programado. Instalarás las herramientas, escribirás tu primer programa y, paso a paso, aprenderás variables, decisiones, ciclos, métodos, listas y clases. El curso termina con un pequeño proyecto que junta todo lo aprendido y una evaluación final.', 'Instalar el JDK y NetBeans, y ejecutar un programa en Java.\nGuardar y transformar datos con variables, tipos y operadores.\nControlar el flujo de un programa con if, switch, while y for.\nOrganizar el código en métodos, listas y clases.\nConstruir un proyecto de consola completo.',
       'Una computadora con Windows, macOS o Linux y conexión a Internet. No necesitas saber programar.', 'Estudiantes y personas que quieren dar sus primeros pasos en la programación.', 'PRINCIPIANTE', 355,
       'PUBLICADO', TRUE, 'java,programacion,netbeans,poo', @categoria, @equipo, NOW() FROM DUAL WHERE @ya = 0;
SET @curso = (SELECT id FROM cursos WHERE titulo = 'Programación desde cero con Java');

-- Sección 1: Primeros pasos
INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, 'Primeros pasos', 1 FROM DUAL WHERE @ya = 0;
SET @seccion = LAST_INSERT_ID();
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Qué es programar y por qué Java', 'LECTURA', 15, 'Qué hace un programa y cómo Java llega a ejecutarse en cualquier computadora.',
       '## Un programa es una receta\nProgramar es escribir **instrucciones ordenadas** que la computadora sigue al pie de la letra. Como una receta: si cambias el orden de los pasos, el resultado cambia.\n\n## Cómo se ejecuta un programa en Java\n1. Escribes el código en un archivo `.java`.\n2. El compilador (`javac`) lo traduce a *bytecode*, un archivo `.class`.\n3. La máquina virtual de Java (JVM) ejecuta ese bytecode.\n\nGracias a la JVM, el mismo programa funciona en Windows, macOS y Linux.\n\n> Java distingue mayúsculas de minúsculas: `Hola` y `hola` son nombres distintos.\n\n## Por qué empezar con Java\n- Es uno de los lenguajes más usados en empresas y universidades.\n- Sus errores se detectan al compilar, antes de ejecutar.\n- Lo que aprendas (variables, ciclos, clases) sirve en casi cualquier otro lenguaje.', NULL, 1 FROM DUAL WHERE @ya = 0;
SET @leccion = LAST_INSERT_ID();
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Aprende Java en dev.java', 'Tutoriales oficiales del lenguaje', 'ENLACE', 'https://dev.java/learn/', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Prepara tu entorno: JDK y NetBeans', 'PRACTICA', 25, 'Instala las herramientas con las que trabajarás todo el curso.',
       '## Lo que vas a instalar\n- **JDK** (Java Development Kit): trae el compilador y la máquina virtual.\n- **NetBeans**: el editor donde escribirás y ejecutarás tus programas.\n\n## Pasos\n1. Descarga un JDK 21 o superior (por ejemplo, Eclipse Temurin) e instálalo con las opciones por defecto.\n2. Abre una terminal y escribe `java -version`. Debe mostrar la versión instalada.\n3. Descarga e instala Apache NetBeans.\n4. En NetBeans: *File > New Project > Java with Maven > Java Application*.\n5. Ponle de nombre `PrimerosPasos` y pulsa *Finish*.\n\n> Si `java -version` dice que el comando no existe, cierra y vuelve a abrir la terminal: el instalador actualiza las variables del sistema.', 'https://adoptium.net/', 2 FROM DUAL WHERE @ya = 0;
SET @leccion = LAST_INSERT_ID();
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Eclipse Temurin (JDK gratuito)', 'Descarga del JDK de código abierto', 'ENLACE', 'https://adoptium.net/', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Apache NetBeans', 'Sitio oficial del entorno de desarrollo', 'ENLACE', 'https://netbeans.apache.org/', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Tu primer programa', 'PRACTICA', 20, 'Escribe, ejecuta y entiende un Hola mundo línea por línea.',
       '## El código\n`public class Hola {`\n`    public static void main(String[] args) {`\n`        System.out.println("¡Hola, mundo!");`\n`    }`\n`}`\n\n## Qué significa cada parte\n- `public class Hola`: todo programa vive dentro de una clase. El archivo debe llamarse `Hola.java`.\n- `main`: es la puerta de entrada; la ejecución empieza aquí.\n- `System.out.println(...)`: muestra un texto en la consola y salta de línea.\n- Cada instrucción termina en punto y coma `;`.\n\n## Ejecútalo\nEn NetBeans pulsa **F6** (Run Project). Verás el mensaje en la ventana *Output*.\n\n## Reto\nCambia el mensaje por tu nombre y agrega una segunda línea con tu ciudad.', NULL, 3 FROM DUAL WHERE @ya = 0;

-- Sección 2: Datos y operaciones
INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, 'Datos y operaciones', 2 FROM DUAL WHERE @ya = 0;
SET @seccion = LAST_INSERT_ID();
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Variables y tipos de datos', 'LECTURA', 20, 'Cómo guardar información en la memoria y qué tipo elegir en cada caso.',
       '## Una variable es una caja con nombre\nPara crearla indicas el **tipo**, el **nombre** y, si quieres, un valor inicial:\n`int edad = 19;`\n`double precio = 12.50;`\n`boolean aprobado = true;`\n`String nombre = "Ana";`\n\n## Tipos más usados\n- `int`: números enteros (3, -10, 2024).\n- `double`: números con decimales (3.5, 0.25).\n- `boolean`: solo `true` o `false`.\n- `char`: un solo carácter.\n- `String`: texto. Empieza con mayúscula porque es una clase.\n\n## Reglas para los nombres\n- Empiezan con letra, sin espacios ni tildes.\n- Se escriben en *camelCase*: `notaFinal`, `totalAlumnos`.\n\n> Una variable `int` no puede guardar 3.5: el compilador marcará un error. Para decimales usa `double`.', NULL, 1 FROM DUAL WHERE @ya = 0;
SET @leccion = LAST_INSERT_ID();
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Aprende Java en dev.java', 'Tutoriales oficiales del lenguaje', 'ENLACE', 'https://dev.java/learn/', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Operadores: calcular y comparar', 'LECTURA', 20, 'Aritméticos, de comparación y lógicos, con ejemplos.',
       '## Aritméticos\n`+` suma, `-` resta, `*` multiplicación, `/` división y `%` resto.\n\n> Cuidado: entre enteros, `/` descarta los decimales. `7 / 2` da `3`, pero `7.0 / 2` da `3.5`.\n\nEl resto sirve para saber si un número es par: `numero % 2 == 0`.\n\n## De comparación\n`==` igual, `!=` distinto, `>` mayor, `<` menor, `>=` mayor o igual, `<=` menor o igual. Siempre devuelven un `boolean`.\n\n## Lógicos\n- `&&` (y): verdadero si **ambas** condiciones lo son.\n- `||` (o): verdadero si **al menos una** lo es.\n- `!` (no): invierte el valor.\n\n`boolean puedeRendir = asistencia >= 70 && entregoTrabajo;`\n\n## Comparar textos\nPara comparar `String` usa `equals`, no `==`:\n`nombre.equals("Ana")`', NULL, 2 FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Leer datos del teclado', 'PRACTICA', 25, 'Usa Scanner para que tu programa converse con quien lo usa.',
       '## La clase Scanner\n`import java.util.Scanner;`\n``\n`public class Saludo {`\n`    public static void main(String[] args) {`\n`        Scanner teclado = new Scanner(System.in);`\n`        System.out.print("¿Cómo te llamas? ");`\n`        String nombre = teclado.nextLine();`\n`        System.out.print("¿Cuántos años tienes? ");`\n`        int edad = teclado.nextInt();`\n`        System.out.println("Hola, " + nombre);`\n`        System.out.println("El próximo año tendrás " + (edad + 1));`\n`    }`\n`}`\n\n## Métodos útiles\n- `nextLine()`: lee una línea completa de texto.\n- `nextInt()`: lee un número entero.\n- `nextDouble()`: lee un número con decimales.\n\n## Reto\nPide dos notas, calcula el promedio con `double` y muéstralo.', NULL, 3 FROM DUAL WHERE @ya = 0;
SET @leccion = LAST_INSERT_ID();
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Documentación de la API de Java 21', 'Referencia oficial de las clases de Java', 'ENLACE', 'https://docs.oracle.com/en/java/javase/21/docs/api/', TRUE FROM DUAL WHERE @ya = 0;

-- Sección 3: Control del flujo
INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, 'Control del flujo', 3 FROM DUAL WHERE @ya = 0;
SET @seccion = LAST_INSERT_ID();
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Decisiones con if y switch', 'LECTURA', 25, 'Haz que el programa elija qué hacer según una condición.',
       '## if y else\n`if (nota >= 11) {`\n`    System.out.println("Aprobado");`\n`} else {`\n`    System.out.println("Desaprobado");`\n`}`\n\n## Varias condiciones\n`if (nota >= 18) {`\n`    System.out.println("Excelente");`\n`} else if (nota >= 11) {`\n`    System.out.println("Aprobado");`\n`} else {`\n`    System.out.println("Desaprobado");`\n`}`\n\nLas condiciones se revisan **en orden**: se ejecuta solo el primer bloque que se cumple.\n\n## switch\nÚtil cuando comparas una variable con varios valores fijos:\n`switch (dia) {`\n`    case 1 -> System.out.println("Lunes");`\n`    case 2 -> System.out.println("Martes");`\n`    default -> System.out.println("Otro día");`\n`}`', NULL, 1 FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Repetir con while y for', 'LECTURA', 25, 'Ciclos para repetir instrucciones sin copiarlas.',
       '## while: repite mientras se cumpla una condición\n`int contador = 1;`\n`while (contador <= 5) {`\n`    System.out.println(contador);`\n`    contador++;`\n`}`\n\n> Si la condición nunca deja de cumplirse, el ciclo no termina. Verifica que algo cambie en cada vuelta.\n\n## for: cuando sabes cuántas veces repetir\n`for (int i = 1; i <= 10; i++) {`\n`    System.out.println("7 x " + i + " = " + (7 * i));`\n`}`\n\nSus tres partes son: valor inicial, condición para seguir y cambio en cada vuelta.\n\n## Acumular\n`int suma = 0;`\n`for (int i = 1; i <= 100; i++) {`\n`    suma += i;`\n`}`\nAl final, `suma` vale 5050.', NULL, 2 FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Práctica: adivina el número', 'PRACTICA', 30, 'Un juego de consola que combina Scanner, if y while.',
       '## El reto\nEl programa elige un número del 1 al 100 y la persona intenta adivinarlo. Después de cada intento, el programa dice si el número secreto es mayor o menor.\n\n## Una solución posible\n`import java.util.Random;`\n`import java.util.Scanner;`\n``\n`public class Adivina {`\n`    public static void main(String[] args) {`\n`        int secreto = new Random().nextInt(100) + 1;`\n`        Scanner teclado = new Scanner(System.in);`\n`        int intento = 0;`\n`        int veces = 0;`\n`        while (intento != secreto) {`\n`            System.out.print("Tu número: ");`\n`            intento = teclado.nextInt();`\n`            veces++;`\n`            if (intento < secreto) System.out.println("Es mayor");`\n`            else if (intento > secreto) System.out.println("Es menor");`\n`        }`\n`        System.out.println("¡Acertaste en " + veces + " intentos!");`\n`    }`\n`}`\n\n## Mejóralo\n- Limita los intentos a 7.\n- Pregunta al final si quiere jugar otra vez.', NULL, 3 FROM DUAL WHERE @ya = 0;

-- Sección 4: Organizar el código
INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, 'Organizar el código', 4 FROM DUAL WHERE @ya = 0;
SET @seccion = LAST_INSERT_ID();
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Métodos: divide el problema', 'LECTURA', 25, 'Agrupa instrucciones con un nombre para reutilizarlas.',
       '## Qué es un método\nUn método es un bloque de código con nombre que puedes llamar cuantas veces quieras. Puede recibir datos (**parámetros**) y devolver un resultado.\n\n`static double promedio(double a, double b) {`\n`    return (a + b) / 2;`\n`}`\n\nY se usa así:\n`double p = promedio(14, 17);`\n\n## Partes de la firma\n- `static`: se puede llamar desde `main` sin crear un objeto.\n- `double`: el tipo del resultado. Si no devuelve nada, se escribe `void`.\n- `(double a, double b)`: los parámetros.\n\n## Por qué usarlos\n- Evitas repetir código.\n- Cada método resuelve una sola cosa y es más fácil de probar.\n- El programa se lee como una lista de pasos con nombre.', NULL, 1 FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Listas de datos: arreglos y ArrayList', 'LECTURA', 25, 'Guarda muchos valores bajo un mismo nombre y recórrelos.',
       '## Arreglos: tamaño fijo\n`int[] notas = {14, 18, 11, 16};`\n`System.out.println(notas[0]);      // 14`\n`System.out.println(notas.length);  // 4`\n\nLas posiciones empiezan en **0**: el último elemento está en `notas.length - 1`.\n\n## Recorrer con for-each\n`int suma = 0;`\n`for (int n : notas) {`\n`    suma += n;`\n`}`\n\n## ArrayList: crece según lo necesites\n`import java.util.ArrayList;`\n``\n`ArrayList<String> tareas = new ArrayList<>();`\n`tareas.add("Estudiar ciclos");`\n`tareas.add("Hacer la práctica");`\n`tareas.remove(0);`\n`System.out.println(tareas.size()); // 1`\n\n> Un `ArrayList` guarda objetos: para números enteros se escribe `ArrayList<Integer>`.', NULL, 2 FROM DUAL WHERE @ya = 0;
SET @leccion = LAST_INSERT_ID();
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Documentación de la API de Java 21', 'Referencia oficial de las clases de Java', 'ENLACE', 'https://docs.oracle.com/en/java/javase/21/docs/api/', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Clases y objetos', 'LECTURA', 30, 'Modela cosas del mundo real con atributos y métodos.',
       '## Molde y galletas\nUna **clase** es un molde; cada **objeto** es una galleta hecha con ese molde. Todas tienen la misma forma, pero cada una tiene sus propios datos.\n\n`public class Estudiante {`\n`    private String nombre;`\n`    private double nota;`\n``\n`    public Estudiante(String nombre, double nota) {`\n`        this.nombre = nombre;`\n`        this.nota = nota;`\n`    }`\n``\n`    public boolean aprobo() {`\n`        return nota >= 11;`\n`    }`\n``\n`    public String getNombre() {`\n`        return nombre;`\n`    }`\n`}`\n\n## Crear y usar objetos\n`Estudiante ana = new Estudiante("Ana", 17);`\n`System.out.println(ana.getNombre() + " aprobó: " + ana.aprobo());`\n\n## Encapsulamiento\nLos atributos son `private`: solo la propia clase los cambia. Desde fuera se usan métodos públicos, así los datos siempre quedan válidos.', NULL, 3 FROM DUAL WHERE @ya = 0;
SET @leccion = LAST_INSERT_ID();
INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) SELECT @leccion, 'Aprende Java en dev.java', 'Tutoriales oficiales del lenguaje', 'ENLACE', 'https://dev.java/learn/', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)
SELECT @seccion, 'Proyecto final: registro de notas', 'PRACTICA', 40, 'Junta todo lo aprendido en un programa de consola.',
       '## Qué debe hacer tu programa\n1. Mostrar un menú: registrar estudiante, ver lista, ver promedio del aula y salir.\n2. Registrar el nombre y la nota de cada estudiante en un `ArrayList<Estudiante>`.\n3. Listar a todos indicando si aprobaron.\n4. Calcular el promedio y la nota más alta.\n5. Repetir el menú hasta que se elija *salir*.\n\n## Pistas\n- Usa la clase `Estudiante` de la lección anterior.\n- El menú es un `while` con un `switch` dentro.\n- Escribe un método por opción: `registrar`, `listar`, `promedio`.\n\n## Antes de dar por terminado\n- Prueba con una lista vacía: el promedio no debe dividir entre cero.\n- Prueba notas en los límites: 0, 10, 11 y 20.\n\n> Si te atascas, pregúntale a Búho por la parte que no entiendes: te explicará la idea sin darte el código completo.', NULL, 4 FROM DUAL WHERE @ya = 0;

-- Evaluación final (sin ensayos: se califica sola y permite emitir el certificado al aprobar)
INSERT INTO evaluaciones (curso_id, titulo, instrucciones, minimo_aprobar, tiempo_limite_min, intentos_max, orden_aleatorio, estado)
SELECT @curso, 'Evaluación final: fundamentos de Java', 'Diez preguntas sobre todo el curso. Necesitas 70 % para aprobar. Tienes 30 minutos y hasta 3 intentos.', 70, 30, 3, TRUE, 'PUBLICADA' FROM DUAL WHERE @ya = 0;
SET @evaluacion = LAST_INSERT_ID();
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'OPCION_MULTIPLE', '¿Qué herramienta traduce un archivo .java a bytecode?', 1, 1, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'javac, el compilador del JDK', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'La máquina virtual (JVM)', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'NetBeans', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'El sistema operativo', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'VERDADERO_FALSO', 'Una variable de tipo int puede guardar el valor 3.5.', 1, 2, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Verdadero', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Falso', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'OPCION_MULTIPLE', '¿Cuánto vale la expresión 7 / 2 si ambos números son int?', 1, 3, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, '3', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, '3.5', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, '4', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Da error', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'RESPUESTA_CORTA', '¿Qué operador devuelve el resto de una división entera? Escribe solo el símbolo.', 1, 4, '%' FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'OPCION_MULTIPLE', '¿Cuál es la forma correcta de comparar si el texto de la variable nombre es "Ana"?', 1, 5, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'nombre.equals("Ana")', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'nombre == "Ana"', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'nombre = "Ana"', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'equals(nombre, Ana)', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'VERDADERO_FALSO', 'En una cadena if / else if / else se ejecuta solo el primer bloque cuya condición se cumple.', 1, 6, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Verdadero', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Falso', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'OPCION_MULTIPLE', '¿Cuántas veces se muestra un mensaje dentro de for (int i = 1; i <= 10; i++)?', 1, 7, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, '10', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, '9', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, '11', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Infinitas', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'RESPUESTA_CORTA', '¿Qué palabra se escribe como tipo de resultado de un método que no devuelve nada?', 1, 8, 'void' FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'VERDADERO_FALSO', 'En un arreglo, el primer elemento está en la posición 1.', 1, 9, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Verdadero', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Falso', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)
SELECT @evaluacion, 'OPCION_MULTIPLE', '¿Qué es un objeto?', 1, 10, NULL FROM DUAL WHERE @ya = 0;
SET @pregunta = LAST_INSERT_ID();
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Un ejemplar creado a partir de una clase, con sus propios datos', TRUE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Un archivo con extensión .class', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Otro nombre para un método', FALSE FROM DUAL WHERE @ya = 0;
INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, 'Un tipo de ciclo', FALSE FROM DUAL WHERE @ya = 0;

INSERT INTO anuncios (curso_id, autor_id, titulo, contenido)
SELECT @curso, @equipo, '¡Bienvenida y bienvenido!', 'Empieza por la sección «Primeros pasos» y deja listo tu entorno. Avanza a tu ritmo: tu progreso se guarda solo.' FROM DUAL WHERE @ya = 0;
