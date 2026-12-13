"""
Genera database/05_curso_completo.sql: un curso publicado y completo para la página de inicio
(secciones, lecciones con formato, materiales, anuncio y evaluación final que se califica sola).

El script SQL se puede ejecutar más de una vez: si el curso ya existe, no inserta nada.
Uso:  python herramientas/generar_curso_completo.py
"""
from pathlib import Path

TITULO = 'Programación desde cero con Java'
CORREO_EQUIPO = 'equipo@openaula.cieker.xyz'

CURSO = dict(
    descripcion=(
        'Un recorrido práctico para quien nunca ha programado. Instalarás las herramientas, escribirás tu primer '
        'programa y, paso a paso, aprenderás variables, decisiones, ciclos, métodos, listas y clases. '
        'El curso termina con un pequeño proyecto que junta todo lo aprendido y una evaluación final.'),
    objetivos=(
        'Instalar el JDK y NetBeans, y ejecutar un programa en Java.\n'
        'Guardar y transformar datos con variables, tipos y operadores.\n'
        'Controlar el flujo de un programa con if, switch, while y for.\n'
        'Organizar el código en métodos, listas y clases.\n'
        'Construir un proyecto de consola completo.'),
    requisitos='Una computadora con Windows, macOS o Linux y conexión a Internet. No necesitas saber programar.',
    publico='Estudiantes y personas que quieren dar sus primeros pasos en la programación.',
    etiquetas='java,programacion,netbeans,poo',
)

ENLACES = {
    'adoptium': ('Eclipse Temurin (JDK gratuito)', 'Descarga del JDK de código abierto', 'https://adoptium.net/'),
    'netbeans': ('Apache NetBeans', 'Sitio oficial del entorno de desarrollo', 'https://netbeans.apache.org/'),
    'devjava': ('Aprende Java en dev.java', 'Tutoriales oficiales del lenguaje', 'https://dev.java/learn/'),
    'api': ('Documentación de la API de Java 21', 'Referencia oficial de las clases de Java', 'https://docs.oracle.com/en/java/javase/21/docs/api/'),
}

# (sección, [(título, tipo, minutos, descripción, contenido, url_recurso, [materiales])])
SECCIONES = [
    ('Primeros pasos', [
        ('Qué es programar y por qué Java', 'LECTURA', 15,
         'Qué hace un programa y cómo Java llega a ejecutarse en cualquier computadora.',
         """## Un programa es una receta
Programar es escribir **instrucciones ordenadas** que la computadora sigue al pie de la letra. Como una receta: si cambias el orden de los pasos, el resultado cambia.

## Cómo se ejecuta un programa en Java
1. Escribes el código en un archivo `.java`.
2. El compilador (`javac`) lo traduce a *bytecode*, un archivo `.class`.
3. La máquina virtual de Java (JVM) ejecuta ese bytecode.

Gracias a la JVM, el mismo programa funciona en Windows, macOS y Linux.

> Java distingue mayúsculas de minúsculas: `Hola` y `hola` son nombres distintos.

## Por qué empezar con Java
- Es uno de los lenguajes más usados en empresas y universidades.
- Sus errores se detectan al compilar, antes de ejecutar.
- Lo que aprendas (variables, ciclos, clases) sirve en casi cualquier otro lenguaje.""",
         None, ['devjava']),
        ('Prepara tu entorno: JDK y NetBeans', 'PRACTICA', 25,
         'Instala las herramientas con las que trabajarás todo el curso.',
         """## Lo que vas a instalar
- **JDK** (Java Development Kit): trae el compilador y la máquina virtual.
- **NetBeans**: el editor donde escribirás y ejecutarás tus programas.

## Pasos
1. Descarga un JDK 21 o superior (por ejemplo, Eclipse Temurin) e instálalo con las opciones por defecto.
2. Abre una terminal y escribe `java -version`. Debe mostrar la versión instalada.
3. Descarga e instala Apache NetBeans.
4. En NetBeans: *File > New Project > Java with Maven > Java Application*.
5. Ponle de nombre `PrimerosPasos` y pulsa *Finish*.

> Si `java -version` dice que el comando no existe, cierra y vuelve a abrir la terminal: el instalador actualiza las variables del sistema.""",
         'https://adoptium.net/', ['adoptium', 'netbeans']),
        ('Tu primer programa', 'PRACTICA', 20,
         'Escribe, ejecuta y entiende un Hola mundo línea por línea.',
         """## El código
`public class Hola {`
`    public static void main(String[] args) {`
`        System.out.println("¡Hola, mundo!");`
`    }`
`}`

## Qué significa cada parte
- `public class Hola`: todo programa vive dentro de una clase. El archivo debe llamarse `Hola.java`.
- `main`: es la puerta de entrada; la ejecución empieza aquí.
- `System.out.println(...)`: muestra un texto en la consola y salta de línea.
- Cada instrucción termina en punto y coma `;`.

## Ejecútalo
En NetBeans pulsa **F6** (Run Project). Verás el mensaje en la ventana *Output*.

## Reto
Cambia el mensaje por tu nombre y agrega una segunda línea con tu ciudad.""",
         None, []),
    ]),
    ('Datos y operaciones', [
        ('Variables y tipos de datos', 'LECTURA', 20,
         'Cómo guardar información en la memoria y qué tipo elegir en cada caso.',
         """## Una variable es una caja con nombre
Para crearla indicas el **tipo**, el **nombre** y, si quieres, un valor inicial:
`int edad = 19;`
`double precio = 12.50;`
`boolean aprobado = true;`
`String nombre = "Ana";`

## Tipos más usados
- `int`: números enteros (3, -10, 2024).
- `double`: números con decimales (3.5, 0.25).
- `boolean`: solo `true` o `false`.
- `char`: un solo carácter.
- `String`: texto. Empieza con mayúscula porque es una clase.

## Reglas para los nombres
- Empiezan con letra, sin espacios ni tildes.
- Se escriben en *camelCase*: `notaFinal`, `totalAlumnos`.

> Una variable `int` no puede guardar 3.5: el compilador marcará un error. Para decimales usa `double`.""",
         None, ['devjava']),
        ('Operadores: calcular y comparar', 'LECTURA', 20,
         'Aritméticos, de comparación y lógicos, con ejemplos.',
         """## Aritméticos
`+` suma, `-` resta, `*` multiplicación, `/` división y `%` resto.

> Cuidado: entre enteros, `/` descarta los decimales. `7 / 2` da `3`, pero `7.0 / 2` da `3.5`.

El resto sirve para saber si un número es par: `numero % 2 == 0`.

## De comparación
`==` igual, `!=` distinto, `>` mayor, `<` menor, `>=` mayor o igual, `<=` menor o igual. Siempre devuelven un `boolean`.

## Lógicos
- `&&` (y): verdadero si **ambas** condiciones lo son.
- `||` (o): verdadero si **al menos una** lo es.
- `!` (no): invierte el valor.

`boolean puedeRendir = asistencia >= 70 && entregoTrabajo;`

## Comparar textos
Para comparar `String` usa `equals`, no `==`:
`nombre.equals("Ana")`""",
         None, []),
        ('Leer datos del teclado', 'PRACTICA', 25,
         'Usa Scanner para que tu programa converse con quien lo usa.',
         """## La clase Scanner
`import java.util.Scanner;`
``
`public class Saludo {`
`    public static void main(String[] args) {`
`        Scanner teclado = new Scanner(System.in);`
`        System.out.print("¿Cómo te llamas? ");`
`        String nombre = teclado.nextLine();`
`        System.out.print("¿Cuántos años tienes? ");`
`        int edad = teclado.nextInt();`
`        System.out.println("Hola, " + nombre);`
`        System.out.println("El próximo año tendrás " + (edad + 1));`
`    }`
`}`

## Métodos útiles
- `nextLine()`: lee una línea completa de texto.
- `nextInt()`: lee un número entero.
- `nextDouble()`: lee un número con decimales.

## Reto
Pide dos notas, calcula el promedio con `double` y muéstralo.""",
         None, ['api']),
    ]),
    ('Control del flujo', [
        ('Decisiones con if y switch', 'LECTURA', 25,
         'Haz que el programa elija qué hacer según una condición.',
         """## if y else
`if (nota >= 11) {`
`    System.out.println("Aprobado");`
`} else {`
`    System.out.println("Desaprobado");`
`}`

## Varias condiciones
`if (nota >= 18) {`
`    System.out.println("Excelente");`
`} else if (nota >= 11) {`
`    System.out.println("Aprobado");`
`} else {`
`    System.out.println("Desaprobado");`
`}`

Las condiciones se revisan **en orden**: se ejecuta solo el primer bloque que se cumple.

## switch
Útil cuando comparas una variable con varios valores fijos:
`switch (dia) {`
`    case 1 -> System.out.println("Lunes");`
`    case 2 -> System.out.println("Martes");`
`    default -> System.out.println("Otro día");`
`}`""",
         None, []),
        ('Repetir con while y for', 'LECTURA', 25,
         'Ciclos para repetir instrucciones sin copiarlas.',
         """## while: repite mientras se cumpla una condición
`int contador = 1;`
`while (contador <= 5) {`
`    System.out.println(contador);`
`    contador++;`
`}`

> Si la condición nunca deja de cumplirse, el ciclo no termina. Verifica que algo cambie en cada vuelta.

## for: cuando sabes cuántas veces repetir
`for (int i = 1; i <= 10; i++) {`
`    System.out.println("7 x " + i + " = " + (7 * i));`
`}`

Sus tres partes son: valor inicial, condición para seguir y cambio en cada vuelta.

## Acumular
`int suma = 0;`
`for (int i = 1; i <= 100; i++) {`
`    suma += i;`
`}`
Al final, `suma` vale 5050.""",
         None, []),
        ('Práctica: adivina el número', 'PRACTICA', 30,
         'Un juego de consola que combina Scanner, if y while.',
         """## El reto
El programa elige un número del 1 al 100 y la persona intenta adivinarlo. Después de cada intento, el programa dice si el número secreto es mayor o menor.

## Una solución posible
`import java.util.Random;`
`import java.util.Scanner;`
``
`public class Adivina {`
`    public static void main(String[] args) {`
`        int secreto = new Random().nextInt(100) + 1;`
`        Scanner teclado = new Scanner(System.in);`
`        int intento = 0;`
`        int veces = 0;`
`        while (intento != secreto) {`
`            System.out.print("Tu número: ");`
`            intento = teclado.nextInt();`
`            veces++;`
`            if (intento < secreto) System.out.println("Es mayor");`
`            else if (intento > secreto) System.out.println("Es menor");`
`        }`
`        System.out.println("¡Acertaste en " + veces + " intentos!");`
`    }`
`}`

## Mejóralo
- Limita los intentos a 7.
- Pregunta al final si quiere jugar otra vez.""",
         None, []),
    ]),
    ('Organizar el código', [
        ('Métodos: divide el problema', 'LECTURA', 25,
         'Agrupa instrucciones con un nombre para reutilizarlas.',
         """## Qué es un método
Un método es un bloque de código con nombre que puedes llamar cuantas veces quieras. Puede recibir datos (**parámetros**) y devolver un resultado.

`static double promedio(double a, double b) {`
`    return (a + b) / 2;`
`}`

Y se usa así:
`double p = promedio(14, 17);`

## Partes de la firma
- `static`: se puede llamar desde `main` sin crear un objeto.
- `double`: el tipo del resultado. Si no devuelve nada, se escribe `void`.
- `(double a, double b)`: los parámetros.

## Por qué usarlos
- Evitas repetir código.
- Cada método resuelve una sola cosa y es más fácil de probar.
- El programa se lee como una lista de pasos con nombre.""",
         None, []),
        ('Listas de datos: arreglos y ArrayList', 'LECTURA', 25,
         'Guarda muchos valores bajo un mismo nombre y recórrelos.',
         """## Arreglos: tamaño fijo
`int[] notas = {14, 18, 11, 16};`
`System.out.println(notas[0]);      // 14`
`System.out.println(notas.length);  // 4`

Las posiciones empiezan en **0**: el último elemento está en `notas.length - 1`.

## Recorrer con for-each
`int suma = 0;`
`for (int n : notas) {`
`    suma += n;`
`}`

## ArrayList: crece según lo necesites
`import java.util.ArrayList;`
``
`ArrayList<String> tareas = new ArrayList<>();`
`tareas.add("Estudiar ciclos");`
`tareas.add("Hacer la práctica");`
`tareas.remove(0);`
`System.out.println(tareas.size()); // 1`

> Un `ArrayList` guarda objetos: para números enteros se escribe `ArrayList<Integer>`.""",
         None, ['api']),
        ('Clases y objetos', 'LECTURA', 30,
         'Modela cosas del mundo real con atributos y métodos.',
         """## Molde y galletas
Una **clase** es un molde; cada **objeto** es una galleta hecha con ese molde. Todas tienen la misma forma, pero cada una tiene sus propios datos.

`public class Estudiante {`
`    private String nombre;`
`    private double nota;`
``
`    public Estudiante(String nombre, double nota) {`
`        this.nombre = nombre;`
`        this.nota = nota;`
`    }`
``
`    public boolean aprobo() {`
`        return nota >= 11;`
`    }`
``
`    public String getNombre() {`
`        return nombre;`
`    }`
`}`

## Crear y usar objetos
`Estudiante ana = new Estudiante("Ana", 17);`
`System.out.println(ana.getNombre() + " aprobó: " + ana.aprobo());`

## Encapsulamiento
Los atributos son `private`: solo la propia clase los cambia. Desde fuera se usan métodos públicos, así los datos siempre quedan válidos.""",
         None, ['devjava']),
        ('Proyecto final: registro de notas', 'PRACTICA', 40,
         'Junta todo lo aprendido en un programa de consola.',
         """## Qué debe hacer tu programa
1. Mostrar un menú: registrar estudiante, ver lista, ver promedio del aula y salir.
2. Registrar el nombre y la nota de cada estudiante en un `ArrayList<Estudiante>`.
3. Listar a todos indicando si aprobaron.
4. Calcular el promedio y la nota más alta.
5. Repetir el menú hasta que se elija *salir*.

## Pistas
- Usa la clase `Estudiante` de la lección anterior.
- El menú es un `while` con un `switch` dentro.
- Escribe un método por opción: `registrar`, `listar`, `promedio`.

## Antes de dar por terminado
- Prueba con una lista vacía: el promedio no debe dividir entre cero.
- Prueba notas en los límites: 0, 10, 11 y 20.

> Si te atascas, pregúntale a Búho por la parte que no entiendes: te explicará la idea sin darte el código completo.""",
         None, []),
    ]),
]

EVALUACION = dict(
    titulo='Evaluación final: fundamentos de Java',
    instrucciones='Diez preguntas sobre todo el curso. Necesitas 70 % para aprobar. Tienes 30 minutos y hasta 3 intentos.',
    minimo=70, tiempo=30, intentos=3,
    preguntas=[
        ('OPCION_MULTIPLE', '¿Qué herramienta traduce un archivo .java a bytecode?', 1,
         [('javac, el compilador del JDK', True), ('La máquina virtual (JVM)', False), ('NetBeans', False), ('El sistema operativo', False)]),
        ('VERDADERO_FALSO', 'Una variable de tipo int puede guardar el valor 3.5.', 1,
         [('Verdadero', False), ('Falso', True)]),
        ('OPCION_MULTIPLE', '¿Cuánto vale la expresión 7 / 2 si ambos números son int?', 1,
         [('3', True), ('3.5', False), ('4', False), ('Da error', False)]),
        ('RESPUESTA_CORTA', '¿Qué operador devuelve el resto de una división entera? Escribe solo el símbolo.', 1, '%'),
        ('OPCION_MULTIPLE', '¿Cuál es la forma correcta de comparar si el texto de la variable nombre es "Ana"?', 1,
         [('nombre.equals("Ana")', True), ('nombre == "Ana"', False), ('nombre = "Ana"', False), ('equals(nombre, Ana)', False)]),
        ('VERDADERO_FALSO', 'En una cadena if / else if / else se ejecuta solo el primer bloque cuya condición se cumple.', 1,
         [('Verdadero', True), ('Falso', False)]),
        ('OPCION_MULTIPLE', '¿Cuántas veces se muestra un mensaje dentro de for (int i = 1; i <= 10; i++)?', 1,
         [('10', True), ('9', False), ('11', False), ('Infinitas', False)]),
        ('RESPUESTA_CORTA', '¿Qué palabra se escribe como tipo de resultado de un método que no devuelve nada?', 1, 'void'),
        ('VERDADERO_FALSO', 'En un arreglo, el primer elemento está en la posición 1.', 1,
         [('Verdadero', False), ('Falso', True)]),
        ('OPCION_MULTIPLE', '¿Qué es un objeto?', 1,
         [('Un ejemplar creado a partir de una clase, con sus propios datos', True),
          ('Un archivo con extensión .class', False), ('Otro nombre para un método', False), ('Un tipo de ciclo', False)]),
    ],
)

ANUNCIO = ('¡Bienvenida y bienvenido!',
           'Empieza por la sección «Primeros pasos» y deja listo tu entorno. Avanza a tu ritmo: tu progreso se guarda solo.')


def q(texto):
    """Literal de texto para MySQL: comillas dobladas y saltos de línea como \\n."""
    if texto is None:
        return 'NULL'
    return "'" + texto.replace('\\', '\\\\').replace("'", "''").replace('\n', '\\n') + "'"


def generar():
    minutos = sum(l[2] for _, ls in SECCIONES for l in ls) + EVALUACION['tiempo']
    out = [
        '-- =============================================================',
        f'-- OpenAula: curso completo «{TITULO}»',
        '-- Generado por herramientas/generar_curso_completo.py (no editar a mano).',
        '-- Requiere 01_schema.sql y 02_datos_iniciales.sql. Si el curso ya existe no inserta nada,',
        '-- así que se puede volver a ejecutar sin duplicarlo.',
        '-- =============================================================',
        'SET NAMES utf8mb4;',
        '',
        '-- Autor del curso: una cuenta de instructor del equipo (no inicia sesión por sí misma).',
        f'INSERT INTO usuarios (email, nombre, rol_id) SELECT {q(CORREO_EQUIPO)}, \'Equipo OpenAula\', id FROM roles',
        f"  WHERE nombre = 'INSTRUCTOR' AND NOT EXISTS (SELECT 1 FROM usuarios WHERE email = {q(CORREO_EQUIPO)});",
        f'SET @equipo = (SELECT id FROM usuarios WHERE email = {q(CORREO_EQUIPO)});',
        "SET @categoria = (SELECT id FROM categorias WHERE nombre = 'Programación');",
        f'SET @ya = (SELECT COUNT(*) FROM cursos WHERE titulo = {q(TITULO)});',
        '',
        'INSERT INTO cursos (titulo, descripcion, objetivos, requisitos, publico_objetivo, nivel, duracion_min,',
        '                    estado, destacado, etiquetas, categoria_id, instructor_id, publicado_en)',
        f"SELECT {q(TITULO)}, {q(CURSO['descripcion'])}, {q(CURSO['objetivos'])},",
        f"       {q(CURSO['requisitos'])}, {q(CURSO['publico'])}, 'PRINCIPIANTE', {minutos},",
        f"       'PUBLICADO', TRUE, {q(CURSO['etiquetas'])}, @categoria, @equipo, NOW() FROM DUAL WHERE @ya = 0;",
        f'SET @curso = (SELECT id FROM cursos WHERE titulo = {q(TITULO)});',
        '',
    ]
    for n, (titulo, lecciones) in enumerate(SECCIONES, 1):
        out += [f'-- Sección {n}: {titulo}',
                f'INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, {q(titulo)}, {n} FROM DUAL WHERE @ya = 0;',
                'SET @seccion = LAST_INSERT_ID();']
        for o, (lt, tipo, mins, desc, cont, url, mats) in enumerate(lecciones, 1):
            out += ['INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)',
                    f'SELECT @seccion, {q(lt)}, {q(tipo)}, {mins}, {q(desc)},',
                    f'       {q(cont)}, {q(url)}, {o} FROM DUAL WHERE @ya = 0;']
            if mats:
                out.append('SET @leccion = LAST_INSERT_ID();')
                for m in mats:
                    nombre, mdesc, murl = ENLACES[m]
                    out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) '
                               f"SELECT @leccion, {q(nombre)}, {q(mdesc)}, 'ENLACE', {q(murl)}, TRUE FROM DUAL WHERE @ya = 0;")
        out.append('')
    e = EVALUACION
    out += ['-- Evaluación final (sin ensayos: se califica sola y permite emitir el certificado al aprobar)',
            'INSERT INTO evaluaciones (curso_id, titulo, instrucciones, minimo_aprobar, tiempo_limite_min, intentos_max, orden_aleatorio, estado)',
            f"SELECT @curso, {q(e['titulo'])}, {q(e['instrucciones'])}, {e['minimo']}, {e['tiempo']}, {e['intentos']}, TRUE, 'PUBLICADA' FROM DUAL WHERE @ya = 0;",
            'SET @evaluacion = LAST_INSERT_ID();']
    for o, (tipo, enunciado, puntaje, extra) in enumerate(e['preguntas'], 1):
        esperada = extra if tipo == 'RESPUESTA_CORTA' else None
        out += ['INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)',
                f'SELECT @evaluacion, {q(tipo)}, {q(enunciado)}, {puntaje}, {o}, {q(esperada)} FROM DUAL WHERE @ya = 0;']
        if tipo != 'RESPUESTA_CORTA':
            out.append('SET @pregunta = LAST_INSERT_ID();')
            for texto, correcta in extra:
                out.append(f"INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, {q(texto)}, "
                           f"{'TRUE' if correcta else 'FALSE'} FROM DUAL WHERE @ya = 0;")
    out += ['',
            'INSERT INTO anuncios (curso_id, autor_id, titulo, contenido)',
            f'SELECT @curso, @equipo, {q(ANUNCIO[0])}, {q(ANUNCIO[1])} FROM DUAL WHERE @ya = 0;',
            '']
    destino = Path(__file__).resolve().parent.parent / 'database' / '05_curso_completo.sql'
    destino.write_text('\n'.join(out), encoding='utf-8', newline='\n')
    print(destino, f'{sum(len(ls) for _, ls in SECCIONES)} lecciones, {minutos} min')


if __name__ == '__main__':
    generar()
