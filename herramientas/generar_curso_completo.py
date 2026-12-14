"""
Genera database/05_curso_completo.sql: el curso «Programación desde cero con Java», completo y publicado.

- 8 secciones, 27 lecciones con explicación, ejemplos, errores comunes y ejercicios.
- El código de los ejemplos sale de herramientas/curso_java/*.java y sus salidas son REALES:
  primero se ejecuta curso_java/ejecutar.sh (compila y corre cada programa) y aquí se leen salidas/*.txt.
- Un cuestionario por sección y una evaluación final, todos de calificación automática.

El SQL se puede ejecutar más de una vez: reemplaza el curso solo si nadie se ha matriculado todavía.
Uso:  ./herramientas/curso_java/ejecutar.sh && python herramientas/generar_curso_completo.py
"""
import json
import re
import uuid
import zipfile
from pathlib import Path

RAIZ = Path(__file__).resolve().parent
PROGRAMAS = RAIZ / 'curso_java'
TITULO = 'Programación desde cero con Java'
CORREO_EQUIPO = 'equipo@openaula.cieker.xyz'

CURSO = dict(
    descripcion=(
        'Un curso completo para aprender a programar desde cero con Java, el lenguaje que se usa en miles de '
        'empresas, en Android y en la mayoría de universidades. Empiezas instalando las herramientas y terminas '
        'construyendo un programa de consola con menú, validación de datos, listas y clases.\n\n'
        'Cada lección explica una idea con ejemplos que puedes copiar y ejecutar (con la salida que verás en tu '
        'pantalla), señala los errores más comunes y cierra con un ejercicio. Cada sección termina con un '
        'cuestionario corto y el curso con una evaluación final. Al completar las lecciones y aprobar las '
        'evaluaciones obtienes tu certificado.'),
    objetivos=(
        'Instalar el JDK y NetBeans, y compilar y ejecutar programas en Java.\n'
        'Usar variables, tipos de datos, operadores y textos (String).\n'
        'Leer datos del teclado y validar lo que escribe el usuario.\n'
        'Controlar el flujo con if, switch, while, do-while y for.\n'
        'Dividir un programa en métodos reutilizables.\n'
        'Guardar colecciones de datos en arreglos, matrices y ArrayList.\n'
        'Modelar problemas con clases, objetos, herencia, polimorfismo e interfaces.\n'
        'Manejar errores con excepciones y depurar con NetBeans.\n'
        'Construir un proyecto final de consola de principio a fin.'),
    requisitos=(
        'Una computadora con Windows, macOS o Linux, con al menos 4 GB de RAM y conexión a Internet.\n'
        'Saber usar el teclado, crear carpetas y descargar programas.\n'
        'No necesitas saber programar ni matemática avanzada.'),
    publico=(
        'Estudiantes de los primeros ciclos de carreras de computación o afines.\n'
        'Personas de cualquier profesión que quieren aprender a programar.\n'
        'Quienes ya probaron otro lenguaje y quieren una base sólida en Java.'),
    etiquetas='java,programacion,netbeans,poo,principiantes',
)

ENLACES = {
    'adoptium': ('Eclipse Temurin (JDK gratuito)', 'Descarga del JDK de código abierto', 'https://adoptium.net/'),
    'netbeans': ('Apache NetBeans', 'Sitio oficial del entorno de desarrollo', 'https://netbeans.apache.org/'),
    'nb_inicio': ('Guía rápida de NetBeans para Java', 'Tutorial oficial: crear, compilar y ejecutar un proyecto',
                  'https://netbeans.apache.org/tutorial/main/kb/docs/java/quickstart/'),
    'empezar': ('Getting Started (dev.java)', 'Primeros pasos oficiales con Java', 'https://dev.java/learn/getting-started/'),
    'basicos': ('Language Basics (dev.java)', 'Variables, operadores y expresiones', 'https://dev.java/learn/language-basics/'),
    'variables': ('Variables (dev.java)', 'Tipos primitivos y declaración de variables', 'https://dev.java/learn/language-basics/variables/'),
    'flujo': ('Control Flow Statements (dev.java)', 'if, switch, while, do-while y for',
              'https://dev.java/learn/language-basics/controlling-flow/'),
    'arreglos': ('Arrays (dev.java)', 'Creación y uso de arreglos', 'https://dev.java/learn/language-basics/arrays/'),
    'colecciones': ('Collections Framework (dev.java)', 'Listas y otras colecciones de Java',
                    'https://dev.java/learn/api/collections-framework/'),
    'clases': ('Classes and Objects (dev.java)', 'Clases, objetos y constructores', 'https://dev.java/learn/classes-objects/'),
    'herencia': ('Inheritance (dev.java)', 'Herencia y sobrescritura de métodos', 'https://dev.java/learn/inheritance/'),
    'poo': ('Object-Oriented Programming Concepts (dev.java)', 'Conceptos de la programación orientada a objetos',
            'https://dev.java/learn/oop/'),
    'excepciones': ('Exceptions (dev.java)', 'Manejo de errores con excepciones', 'https://dev.java/learn/exceptions/'),
    'api_string': ('Clase String (API de Java 21)', 'Todos los métodos de String',
                   'https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html'),
    'api_scanner': ('Clase Scanner (API de Java 21)', 'Métodos para leer datos',
                    'https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Scanner.html'),
    'api_math': ('Clase Math (API de Java 21)', 'Funciones matemáticas de la biblioteca estándar',
                 'https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html'),
    'api_arraylist': ('Clase ArrayList (API de Java 21)', 'Métodos de las listas',
                      'https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayList.html'),
    'tutorial': ('The Java Tutorials (Oracle)', 'Tutorial clásico de Oracle, para profundizar',
                 'https://docs.oracle.com/javase/tutorial/'),
}


# Videos de YouTube insertados en la lección (no se generan): verificados con el oEmbed de YouTube,
# que responde 401 si el canal no permite insertarlos. Título y canal en curso_java/videos.json.
# lección: (video principal, [videos complementarios]). Las lecciones sin entrada son de lectura o práctica.
VIDEOS = {
    'Qué es programar': ('9nkwtij8evs', ['dQ-j0Noadac']),
    'Instala el JDK y NetBeans': ('_MoDtNIiZAQ', []),
    'Tu primer programa': ('6yx9Uc3VJlg', ['1ic2JSnQUTE']),
    'Variables y tipos de datos': ('OG7CNqAQ954', []),
    'Operadores y conversión de tipos': ('UM-3Thp8mM4', ['RIeaMwbPqDo', 'A6KVb3dXaOc']),
    'Trabajar con textos: String': ('WSQvaPHsm64', ['iK-aD0KEzpg']),
    'Leer datos del teclado con Scanner': ('a4wFXQvnOoQ', ['AR8pdANYmaY']),
    'if, else if y else': ('bhzx_d5neOc', []),
    'switch': ('AAdYBL2sJSk', []),
    'Repetir con while, do-while y for': ('J9yVa06oX7I', []),
    'break, continue y ciclos anidados': ('aPOdpupaAkc', ['48At4rAh1dY']),
    'Definir y usar métodos': ('KYl-cvxF_Dk', ['JDrbqltI1us', 'XnLRJb7Hv5c', 'dgv6TCkO5Lk']),
    'Arreglos': ('qSOIxeqrfdk', ['0Lkvp4Ru_f0']),
    'Listas con ArrayList': ('MT77xTj76xE', []),
    'Clases y objetos': ('voMOPqtnJto', ['DNppymy3W8s', '0G84qeKXd00', 'mvBX4-5-A4o', 'r9rxz63p4XQ']),
    'Herencia y polimorfismo': ('wVE9o9lnfzA', ['hcL0-LFYpIc', 'q11f-Yr_pC4', '14Bo_fNtLZY']),
    'Interfaces': ('aKf8ivfyxnI', ['Bj2ta9xv4cM']),
    'Excepciones': ('d_A95745GCA', ['njd0bZiQDm0', 'B6h6pIcj0WA']),
    'Depurar con NetBeans': ('SMzHetM_Uj8', []),
}
INFO_VIDEOS = json.loads((PROGRAMAS / 'videos.json').read_text(encoding='utf-8'))
# Archivos descargables (apuntes en PDF y código en ZIP): se generan aquí y el despliegue los copia
# a la carpeta de materiales del backend con estos mismos nombres internos.
DESCARGAS = RAIZ.parent / 'database' / 'materiales_curso'


def url_video(vid):
    return f'https://www.youtube.com/watch?v={vid}'


def L(titulo, tipo, minutos, descripcion, contenido, materiales=(), url=None):
    return dict(titulo=titulo, tipo=tipo, minutos=minutos, descripcion=descripcion,
                contenido=contenido.strip('\n'), materiales=list(materiales), url=url)


# ---------------------------------------------------------------------------------------------
# Contenido. {{codigo:Programa}} y {{salida:Programa}} se reemplazan por el archivo real.
# Formato de las lecciones: ## subtítulo, - viñeta, 1. lista, > nota, **negrita**, `código`.
# ---------------------------------------------------------------------------------------------
SECCIONES = [
    ('Primeros pasos', [
        L('Qué es programar', 'LECTURA', 15, 'Algoritmos, lenguajes de programación y cómo piensa una computadora.', """
## Una computadora solo sigue instrucciones
Una computadora es muy rápida, pero no adivina: hace **exactamente** lo que le indicas, en el orden en que lo indicas. Programar es escribir esas indicaciones.

## Algoritmos
Un **algoritmo** es una secuencia finita de pasos para resolver un problema. Ya usas algoritmos todos los días. Por ejemplo, para preparar una taza de té:
1. Hervir agua.
2. Poner la bolsa de té en la taza.
3. Servir el agua caliente.
4. Esperar tres minutos.
5. Retirar la bolsa.

Si cambias el orden (servir el agua antes de hervirla) el resultado es otro. En un programa pasa lo mismo.

## Del algoritmo al programa
Antes de escribir código conviene describir la solución en **pseudocódigo**, es decir, en palabras simples:
`leer nota1 y nota2`
`promedio = (nota1 + nota2) / 2`
`si promedio >= 11 mostrar "aprobado", si no mostrar "desaprobado"`

Después se traduce a un **lenguaje de programación**, que tiene reglas precisas (su *sintaxis*). En este curso usaremos Java.

## Tres ideas que verás todo el curso
- **Secuencia**: las instrucciones se ejecutan una tras otra.
- **Decisión**: según una condición, se hace una cosa u otra.
- **Repetición**: un grupo de instrucciones se repite mientras haga falta.

Con estas tres ideas se puede escribir cualquier programa.

## Ejercicio
Escribe en pseudocódigo el algoritmo para decidir si llevas paraguas: considera si llueve ahora y si el pronóstico dice que lloverá más tarde.
""", ['empezar']),
        L('Cómo funciona Java: JDK, JRE y JVM', 'LECTURA', 15, 'Qué pasa desde que escribes el código hasta que se ejecuta.', """
## Del código fuente al programa
1. Escribes el código en un archivo con extensión `.java` (el *código fuente*).
2. El compilador `javac` revisa que esté bien escrito y lo traduce a **bytecode**, un archivo `.class`.
3. La **máquina virtual de Java (JVM)** lee ese bytecode y lo ejecuta en tu computadora.

> El compilador es como un corrector muy estricto: si falta un punto y coma o escribes mal una palabra, no deja pasar el programa y te dice en qué línea está el problema.

## Escribe una vez, ejecuta en cualquier lugar
El bytecode no depende del sistema operativo. Cada sistema (Windows, macOS, Linux) tiene su propia JVM, y todas entienden el mismo `.class`. Por eso un programa Java compilado en Windows funciona igual en Linux.

## Las siglas
- **JVM** (Java Virtual Machine): ejecuta el bytecode.
- **JRE** (Java Runtime Environment): la JVM más las bibliotecas que necesita un programa para funcionar.
- **JDK** (Java Development Kit): todo lo anterior **más** las herramientas para desarrollar, como el compilador `javac`.

Para programar necesitas el **JDK**.

## Versiones
Java publica una versión nueva cada seis meses. Algunas son **LTS** (soporte a largo plazo), como Java 17, 21 y 25. Para aprender conviene una versión LTS reciente; en este curso usamos Java 21 o superior.

## Ejercicio
Explica con tus palabras por qué el mismo archivo `.class` puede ejecutarse en dos sistemas operativos distintos.
""", ['empezar', 'tutorial']),
        L('Instala el JDK y NetBeans', 'PRACTICA', 30, 'Deja lista tu computadora para programar.', """
## Lo que vas a instalar
- **JDK 21 o superior**: usaremos Eclipse Temurin, una distribución gratuita y de código abierto.
- **Apache NetBeans**: el entorno de desarrollo (IDE) donde escribirás, ejecutarás y depurarás tus programas.

## 1. Instalar el JDK
1. Entra a la página de Eclipse Temurin (enlace en los materiales) y descarga la versión LTS para tu sistema.
2. Ejecuta el instalador. En Windows, marca la opción para configurar la variable `JAVA_HOME` si aparece.
3. Abre una terminal nueva (en Windows, *Símbolo del sistema* o *PowerShell*) y escribe:
`java -version`
`javac -version`
Ambos comandos deben mostrar el número de versión.

> Si aparece «no se reconoce como un comando», cierra la terminal y abre otra: el instalador cambia la configuración del sistema y solo las terminales nuevas la ven. Si sigue fallando, reinstala marcando la opción de agregar Java al PATH.

## 2. Instalar NetBeans
1. Descarga Apache NetBeans desde su sitio oficial e instálalo.
2. La primera vez detectará el JDK. Si te pregunta, elige la carpeta donde se instaló.

## 3. Crear tu primer proyecto
1. *File > New Project > Java with Maven > Java Application* y pulsa *Next*.
2. Nombre del proyecto: `PrimerosPasos`. Pulsa *Finish*.
3. NetBeans crea una clase con un método `main`. Ahí escribirás tu código.
4. Pulsa **F6** (*Run Project*). La ventana *Output* muestra el resultado.

## Comprueba
Tu instalación está lista si `javac -version` responde en la terminal y NetBeans ejecuta el proyecto sin errores.
""", ['adoptium', 'netbeans', 'nb_inicio'], 'https://adoptium.net/'),
        L('Tu primer programa', 'PRACTICA', 25, 'Escribe, ejecuta y entiende un programa línea por línea.', """
## El código
Crea una clase llamada `Hola` y escribe:
{{codigo:Hola}}

**Salida:**
{{salida:Hola}}

## Qué significa cada parte
- `public class Hola`: todo programa Java vive dentro de una **clase**. El archivo debe llamarse exactamente `Hola.java`.
- `public static void main(String[] args)`: el método **main** es la puerta de entrada; la ejecución empieza en su primera línea.
- `System.out.println(...)`: muestra un texto y salta a la línea siguiente. `print` muestra el texto **sin** saltar de línea.
- Las llaves `{ }` agrupan instrucciones y cada instrucción termina en punto y coma `;`.

## Comentarios
El compilador ignora los comentarios. Sirven para explicar el código a otras personas (y a ti en el futuro):
`// comentario de una línea`
`/* comentario de`
`   varias líneas */`

## Errores comunes
- **Falta el punto y coma**: el compilador dice `';' expected` y señala la línea.
- **Mayúsculas**: `system.out.println` no existe; es `System`. Java distingue mayúsculas de minúsculas.
- **Comillas**: los textos van entre comillas dobles `"..."`.
- **Nombre del archivo**: si la clase es `public class Hola`, el archivo debe ser `Hola.java`.

> Lee el primer error que muestra el compilador: los demás suelen ser consecuencia de ese.

## Ejercicio
Escribe un programa que muestre tu nombre, tu carrera y tu ciudad, cada dato en una línea, y una última línea con los tres datos juntos usando `print`.
"""),
    ]),
    ('Datos y operaciones', [
        L('Variables y tipos de datos', 'LECTURA', 25, 'Cómo guardar información en la memoria y elegir el tipo correcto.', """
## Una variable es una caja con nombre
Una variable guarda un valor en la memoria. Para crearla indicas su **tipo**, su **nombre** y, normalmente, un valor inicial:
{{codigo:Tipos}}

**Salida:**
{{salida:Tipos}}

## Tipos primitivos
Java tiene ocho tipos básicos:
- `byte`, `short`, `int`, `long`: números enteros de distinto tamaño. El más usado es `int` (de -2 147 483 648 a 2 147 483 647). Para números más grandes, `long`.
- `float`, `double`: números con decimales. Usa `double`, que es más preciso.
- `char`: un solo carácter, entre comillas simples: `'A'`.
- `boolean`: solo `true` o `false`.

`String` no es un tipo primitivo sino una **clase** (por eso empieza con mayúscula), pero se usa tanto como los primitivos. Su valor va entre comillas dobles.

## Declarar, asignar, cambiar
- `int edad;` declara la variable.
- `edad = 19;` le asigna un valor.
- `edad = edad + 1;` usa su valor actual para calcular el nuevo.

## Constantes
Con `final` la variable ya no puede cambiar. Por convención se escriben en MAYÚSCULAS: `final double IMPUESTO = 0.18;`.

## Reglas para nombrar
- Empiezan con letra; pueden tener números y `_`, sin espacios.
- Evita tildes y la ñ en los nombres de variables.
- Usa *camelCase*: `notaFinal`, `totalDeAlumnos`.
- Elige nombres que expliquen el contenido: `precio` es mejor que `p`.

## Errores comunes
- Usar una variable sin asignarle valor: `variable might not have been initialized`.
- Guardar un decimal en un `int`: `int x = 3.5;` no compila.
- Declarar dos veces la misma variable en el mismo bloque.

## Ejercicio
Declara variables para el nombre de un producto, su precio, la cantidad comprada y si tiene descuento. Muestra el total a pagar.
""", ['variables']),
        L('Operadores y conversión de tipos', 'LECTURA', 25, 'Calcular, comparar y combinar condiciones.', """
## Ejemplo completo
{{codigo:Operadores}}

**Salida:**
{{salida:Operadores}}

## Aritméticos
`+` suma, `-` resta, `*` multiplicación, `/` división y `%` resto de la división.

> Entre enteros, `/` descarta los decimales: `7 / 2` da `3`. Si al menos uno de los dos es `double`, el resultado tiene decimales: `7.0 / 2` da `3.5`.

El resto `%` es muy útil: `n % 2 == 0` indica si un número es par.

## Precedencia
Como en matemática, `*`, `/` y `%` se calculan antes que `+` y `-`. Usa paréntesis cuando quieras otro orden o para que el código se lea mejor.

## Conversión de tipos (cast)
- De un tipo pequeño a uno grande la conversión es automática: un `int` cabe en un `double`.
- Al revés hay que pedirlo con un *cast*: `(int) 3.99` da `3` (se cortan los decimales, no se redondea).
- `(double) a / b` convierte `a` antes de dividir y así no se pierden los decimales.

## Asignación abreviada
`x += 5` equivale a `x = x + 5`. También existen `-=`, `*=`, `/=`. Y `x++` suma 1, `x--` resta 1.

## Comparación y lógicos
- Comparación: `==`, `!=`, `>`, `<`, `>=`, `<=`. Devuelven `true` o `false`.
- `&&` (y): verdadero si **ambas** condiciones son verdaderas.
- `||` (o): verdadero si **al menos una** lo es.
- `!` (no): invierte el valor.

## El signo + con textos
Si a la izquierda hay un texto, `+` une (concatena): `"Total: " + 1 + 2` da `Total: 12`. Para sumar primero, usa paréntesis: `"Total: " + (1 + 2)`.

## Ejercicio
Calcula mentalmente y escribe el resultado de: `10 / 4`, `10 % 4`, `10.0 / 4`, `(int) 9.9`, `2 + 3 * 2`. Después compruébalo en NetBeans.
""", ['basicos']),
        L('Trabajar con textos: String', 'LECTURA', 25, 'Los métodos más útiles para manipular textos.', """
## Ejemplo
{{codigo:Textos}}

**Salida:**
{{salida:Textos}}

## Métodos más usados
- `length()`: cantidad de caracteres.
- `charAt(i)`: el carácter en la posición `i`. La primera posición es **0**.
- `substring(inicio)` y `substring(inicio, fin)`: una parte del texto (el carácter en `fin` no se incluye).
- `indexOf(texto)`: posición donde aparece por primera vez, o `-1` si no está.
- `contains`, `startsWith`, `endsWith`: devuelven `true` o `false`.
- `toUpperCase()`, `toLowerCase()`, `trim()` (quita espacios al inicio y al final), `replace(a, b)`.

## Comparar textos
Para comparar el contenido de dos `String` usa `equals` (o `equalsIgnoreCase` si no importan las mayúsculas). **No uses `==`**: compara si son el mismo objeto en memoria, no si tienen las mismas letras, y puede fallar aunque el texto parezca igual.

## Los String no cambian
Un `String` es **inmutable**: sus métodos devuelven un texto nuevo y dejan el original igual. Por eso hay que guardar el resultado: `nombre = nombre.trim();`.

## Errores comunes
- `charAt(length())` provoca `StringIndexOutOfBoundsException`: la última posición es `length() - 1`.
- Comparar con `==` en lugar de `equals`.

## Ejercicio
Dado `String correo = "  Ana.Torres@Ejemplo.com ";`, muestra el correo sin espacios y en minúsculas, la parte antes de la arroba y si termina en `.com`.
""", ['api_string']),
        L('Leer datos del teclado con Scanner', 'PRACTICA', 25, 'Haz que tu programa converse con quien lo usa.', """
## Ejemplo
{{codigo:Saludo}}

**Así se ve en la consola** (lo que sigue a cada pregunta es lo que escribió la persona):
{{salida:Saludo}}

## Paso a paso
1. `import java.util.Scanner;` permite usar la clase `Scanner`, que está en el paquete `java.util`.
2. `new Scanner(System.in)` crea un lector conectado al teclado.
3. Cada `next...()` espera a que la persona escriba y pulse Enter.

## Métodos de lectura
- `nextLine()`: lee toda la línea (texto con espacios).
- `next()`: lee una sola palabra.
- `nextInt()`, `nextDouble()`, `nextBoolean()`: leen un número o un valor lógico.

## La trampa de nextInt seguido de nextLine
`nextInt()` lee el número pero deja en espera el Enter que se pulsó después. Si luego llamas a `nextLine()`, lee esa línea vacía y parece que «se salta» la pregunta. Dos soluciones:
- Llamar a `teclado.nextLine();` una vez más para descartar el Enter.
- Leer todo con `nextLine()` y convertir: `int edad = Integer.parseInt(teclado.nextLine());`.

> Los decimales se escriben con punto o con coma según la configuración regional de tu sistema. Si `nextDouble()` falla con `3.5`, prueba con `3,5`.

## Errores comunes
- Escribir letras cuando el programa espera un número: `InputMismatchException`. En la sección de errores aprenderás a controlarlo.
- Olvidar el `import`: `cannot find symbol: class Scanner`.

## Ejercicio
Pide el precio de un producto y la cantidad, y muestra el subtotal, el impuesto del 18 % y el total.
""", ['api_scanner']),
    ]),
    ('Decisiones', [
        L('if, else if y else', 'LECTURA', 25, 'Haz que el programa elija qué hacer según una condición.', """
## Ejemplo
{{codigo:Notas}}

**En la consola:**
{{salida:Notas}}

## Cómo se evalúa
- Las condiciones se revisan **de arriba hacia abajo**.
- Se ejecuta solo el **primer** bloque cuya condición es verdadera; los demás se saltan.
- `else` (opcional) se ejecuta si ninguna condición se cumplió.

Por eso el orden importa: si pusieras primero `nota >= 11`, una nota de 19 diría «Aprobado» y nunca llegaría a «Excelente».

## Condiciones compuestas
`nota < 0 || nota > 20` detecta valores fuera de rango. Validar los datos **antes** de usarlos evita resultados absurdos.

## Operador ternario
Para elegir entre dos valores en una sola línea: `condicion ? valorSiVerdadero : valorSiFalso`.

## Errores comunes
- Usar `=` (asignar) en lugar de `==` (comparar).
- Poner punto y coma después de la condición: `if (nota >= 11);` termina el `if` ahí y el bloque siguiente se ejecuta **siempre**.
- Omitir las llaves: sin ellas, solo la primera instrucción pertenece al `if`. Úsalas siempre.
- Comparar textos con `==`: usa `equals`.

## Ejercicio
Lee un número entero y muestra si es positivo, negativo o cero, y si es par o impar.
""", ['flujo']),
        L('switch', 'LECTURA', 20, 'Elegir entre muchos valores posibles de forma ordenada.', """
## Ejemplo
{{codigo:Dias}}

**Salida:**
{{salida:Dias}}

## Cuándo usar switch
Cuando comparas **una** variable con varios valores fijos (números, caracteres, textos o valores de una enumeración). Para rangos como «mayor que 14» sigue usando `if`.

## Switch con flechas
Desde Java 14, con `->`:
- Cada caso ejecuta solo su parte; no hace falta `break`.
- Un caso puede tener varios valores separados por comas: `case 6, 7 ->`.
- Un `switch` puede **devolver un valor** y guardarlo en una variable, como `tipo` y `nombre` en el ejemplo.
- `default` atiende cualquier otro valor.

## Switch clásico
Verás mucho código con la forma antigua, que usa dos puntos y `break`:
`switch (dia) {`
`    case 1:`
`        System.out.println("lunes");`
`        break;`
`    default:`
`        System.out.println("otro día");`
`}`
Si olvidas el `break`, la ejecución **continúa** en el caso siguiente. Es una fuente frecuente de errores; por eso preferimos la forma con flechas.

## Ejercicio
Lee el número de un mes (1 a 12) y muestra cuántos días tiene, agrupando los meses con la misma cantidad en un solo `case`. Considera febrero con 28 días.
""", ['flujo']),
        L('Práctica: calculadora de tarifas', 'PRACTICA', 30, 'Combina lectura de datos, validación y decisiones.', """
## Enunciado
Un cine cobra 20 por la entrada general. Las reglas son:
- Menores de 12 años y personas de 65 o más pagan la mitad.
- Los miércoles hay 30 % de descuento sobre el precio que corresponda.
- Sábados y domingos se suman 5.
- Si la edad es negativa o el día no está entre 1 y 7, se muestra «Datos no válidos.».

Intenta resolverlo antes de mirar la solución.

## Una solución
{{codigo:Tarifa}}

**Prueba con 70 años y miércoles:**
{{salida:Tarifa}}

## Qué observar
- `final double PRECIO_BASE`: el valor fijo tiene nombre y está en un solo lugar.
- La validación va **primero** y `return` termina el programa si los datos no sirven.
- Las reglas de edad y de día son independientes, por eso son dos bloques `if` separados.
- `detalle += ...` va armando la explicación del precio.

## Casos de prueba
Comprueba tu programa con estos datos:
- 30 años, lunes: 20.0
- 8 años, sábado: 15.0
- 65 años, miércoles: 7.0
- 30 años, día 9: Datos no válidos.

> Probar los casos límite (11 y 12 años, 64 y 65) es la mejor forma de encontrar errores en las condiciones.
"""),
    ]),
    ('Ciclos', [
        L('Repetir con while, do-while y for', 'LECTURA', 30, 'Tres formas de repetir instrucciones sin copiarlas.', """
## Ejemplo
{{codigo:Ciclos}}

**Salida:**
{{salida:Ciclos}}

## while
Repite **mientras** la condición sea verdadera. Revisa la condición antes de cada vuelta, así que puede no ejecutarse nunca. Úsalo cuando no sabes cuántas vueltas habrá (por ejemplo, «hasta que el ahorro llegue a 100»).

## do-while
Igual que `while`, pero revisa la condición **al final**: el bloque se ejecuta al menos una vez. Es ideal para menús, que siempre se muestran una primera vez.

## for
Junta en una línea las tres partes de un ciclo con contador:
- **Inicio**: `int i = 1` (se ejecuta una vez).
- **Condición**: `i <= 5` (se revisa antes de cada vuelta).
- **Actualización**: `i++` (se ejecuta al final de cada vuelta).

Úsalo cuando sabes cuántas veces repetir.

## Patrones que usarás siempre
- **Contador**: una variable que suma 1 en cada vuelta (`semanas++`).
- **Acumulador**: una variable que va sumando valores (`suma += i`). Debe empezar en 0 **antes** del ciclo.

## Errores comunes
- **Ciclo infinito**: la condición nunca deja de cumplirse porque olvidaste cambiar la variable. En NetBeans se detiene con el botón rojo de la ventana *Output*.
- **Una vuelta de más o de menos**: revisa si la condición es `<` o `<=`.
- Declarar el acumulador **dentro** del ciclo: se reinicia en cada vuelta.

## Ejercicio
Muestra la tabla de multiplicar de un número que escriba la persona, del 1 al 12, y al final la suma de todos los resultados.
""", ['flujo']),
        L('break, continue y ciclos anidados', 'LECTURA', 25, 'Controlar un ciclo desde adentro y poner un ciclo dentro de otro.', """
## Ejemplo
{{codigo:Primos}}

**Salida:**
{{salida:Primos}}

## Ciclos anidados
Un ciclo dentro de otro: por cada vuelta del ciclo de afuera, el de adentro hace todas las suyas. En el ejemplo, para cada número `n` se prueban los posibles divisores `d`.

> Basta probar divisores hasta la raíz cuadrada de `n` (por eso `d * d <= n`): si `n` tuviera un divisor mayor, tendría también uno menor que ya se habría encontrado.

## break
Termina el ciclo **inmediatamente**. Apenas encontramos un divisor sabemos que el número no es primo, así que no tiene sentido seguir probando.

## continue
Salta el resto de la vuelta actual y pasa a la **siguiente**. En el ejemplo, los múltiplos de 3 se saltan sin mostrarse.

`break` y `continue` afectan solo al ciclo más cercano que los contiene.

## Ejercicio
Dibuja con asteriscos un triángulo de 5 filas usando dos ciclos `for` anidados:
`*`
`**`
`***`
`****`
`*****`
""", ['flujo']),
        L('Práctica: adivina el número', 'PRACTICA', 30, 'Un juego completo con números al azar, ciclos y decisiones.', """
## Enunciado
El programa elige un número al azar del 1 al 100. La persona tiene 7 intentos para adivinarlo. Después de cada intento, el programa dice si el número secreto es mayor o menor. Al final indica si ganó y en cuántos intentos, o cuál era el número.

## Una solución
{{codigo:Adivina}}

Como el número es al azar, cada partida es distinta.

## Qué observar
- `new Random().nextInt(100)` da un número de 0 a 99; por eso se suma 1.
- El ciclo tiene **dos** razones para terminar: acertar o agotar los intentos. Ambas están en la condición con `&&`.
- La variable `acerto` (una *bandera*) recuerda lo que pasó dentro del ciclo para decidir el mensaje final.

## Estrategia
Con 7 intentos siempre se puede ganar si eliges el punto medio del rango posible (50, luego 25 o 75, etc.): cada intento descarta la mitad de los números. Esta idea se llama **búsqueda binaria** y es uno de los algoritmos más importantes de la computación.

## Mejóralo
- Al terminar, pregunta si quiere jugar otra vez (usa `do-while`).
- Avisa si la persona repite un número que ya había dicho.
- Cuenta cuántas partidas ganó en total.
"""),
    ]),
    ('Métodos', [
        L('Definir y usar métodos', 'LECTURA', 30, 'Divide un programa grande en piezas pequeñas con nombre.', """
## Ejemplo
{{codigo:Utilidades}}

**Salida:**
{{salida:Utilidades}}

## Partes de un método
`static double promedio(double a, double b)`
- `static`: se puede llamar desde `main` sin crear un objeto (en la sección de clases verás métodos sin `static`).
- `double`: el **tipo de retorno**, es decir, qué devuelve. Si no devuelve nada se escribe `void`.
- `promedio`: el nombre. Usa un verbo o lo que calcula: `calcularTotal`, `esPar`.
- `(double a, double b)`: los **parámetros**, los datos que recibe.

`return` devuelve el resultado y **termina** el método en ese momento.

## Parámetros por valor
Java pasa a los métodos una **copia** del valor. Por eso, después de `duplicar(numero)`, `numero` sigue valiendo 5: el método cambió solo su copia. Si quieres el valor nuevo, el método debe devolverlo con `return`.

## Sobrecarga
Dos métodos pueden llamarse igual si reciben parámetros distintos (en cantidad o en tipo), como los dos `promedio`. Java elige cuál usar según los argumentos.

## La clase Math
Java ya trae métodos listos: `Math.sqrt` (raíz cuadrada), `Math.pow` (potencia), `Math.round` (redondeo), `Math.max`, `Math.min`, `Math.abs` y `Math.random`.

## Por qué usar métodos
- Evitas copiar y pegar el mismo código.
- Cada método resuelve una sola cosa: es más fácil de entender y de probar.
- Si hay un error, se corrige en un solo lugar.

## Ejercicio
Escribe `esBisiesto(int anio)`: un año es bisiesto si es divisible entre 4, salvo que sea divisible entre 100 y no entre 400. Pruébalo con 1900 (no), 2000 (sí) y 2024 (sí).
""", ['api_math']),
        L('Práctica: conversor con menú', 'PRACTICA', 30, 'Un programa organizado en métodos, con menú repetitivo.', """
## Enunciado
Construye un conversor que muestre un menú y repita hasta que se elija salir:
- **1**: grados Celsius a Fahrenheit (F = C × 9 / 5 + 32).
- **2**: kilómetros a millas (1 milla = 1,609344 km).
- **0**: salir.

Cada conversión debe estar en su propio método y los resultados se redondean a dos decimales.

## Una solución
{{codigo:Conversor}}

**En la consola:**
{{salida:Conversor}}

## Qué observar
- `main` queda corto y se lee como una lista de pasos: mostrar el menú, leer la opción, convertir.
- `redondear` se reutiliza en las dos conversiones.
- El `do-while` garantiza que el menú aparezca al menos una vez.
- `default` atiende opciones que no existen.

## Mejóralo
- Agrega la conversión de Fahrenheit a Celsius y de millas a kilómetros.
- Al salir, muestra cuántas conversiones se hicieron.
"""),
    ]),
    ('Arreglos y listas', [
        L('Arreglos', 'LECTURA', 30, 'Guarda muchos valores del mismo tipo bajo un solo nombre.', """
## Ejemplo
{{codigo:Arreglos}}

**Salida:**
{{salida:Arreglos}}

## Crear un arreglo
- Con valores conocidos: `int[] notas = {14, 18, 9, 16, 11};`
- Vacío, indicando el tamaño: `double[] precios = new double[3];` (los números empiezan en 0, los `boolean` en `false` y los objetos en `null`).

El tamaño **no puede cambiar** después de crearlo. Se consulta con `notas.length` (sin paréntesis).

## Posiciones
Las posiciones (índices) van de **0** a `length - 1`. Intentar usar `notas[5]` en un arreglo de 5 elementos provoca `ArrayIndexOutOfBoundsException`.

## Recorrer
- `for (int n : notas)` (for-each): cuando solo necesitas cada valor.
- `for (int i = 0; i < notas.length; i++)`: cuando necesitas la posición o quieres modificar elementos.

## Algoritmos clásicos
En el ejemplo aparecen los más usados: **sumar** y promediar, encontrar el **máximo**, **contar** los que cumplen una condición y **buscar** un valor. La clase `Arrays` ofrece `sort` (ordenar) y `toString` (mostrar).

> Al buscar, `-1` es una forma común de decir «no encontrado», porque nunca es una posición válida.

## Ejercicio
Lee 6 temperaturas en un arreglo y muestra la mínima, la máxima, el promedio y cuántos días superaron el promedio.
""", ['arreglos']),
        L('Matrices', 'LECTURA', 20, 'Arreglos de dos dimensiones: filas y columnas.', """
## Ejemplo
{{codigo:Matriz}}

**Salida:**
{{salida:Matriz}}

## Qué es una matriz
Un arreglo cuyos elementos son, a su vez, arreglos. Piensa en una hoja de cálculo: `notas[fila][columna]`.
- `notas.length` es la cantidad de filas.
- `notas[fila].length` es la cantidad de columnas de esa fila.
- `new int[3][4]` crea 3 filas de 4 columnas: 12 elementos.

## Recorrer
Se usan dos ciclos anidados: el de afuera recorre las filas y el de adentro las columnas.

> Fíjate cómo el arreglo `nombres` y las filas de `notas` usan la misma posición: es una forma sencilla de relacionar datos. En la sección de clases verás una mejor: un objeto con nombre y notas juntos.

## Ejercicio
Con la matriz del ejemplo, calcula también el promedio de cada **evaluación** (cada columna) y muestra cuál fue la evaluación más difícil.
""", ['arreglos']),
        L('Listas con ArrayList', 'LECTURA', 30, 'Colecciones que crecen y se achican según lo necesites.', """
## Ejemplo
{{codigo:Listas}}

**Salida:**
{{salida:Listas}}

## Arreglo o lista
- **Arreglo**: tamaño fijo, muy eficiente, acepta tipos primitivos.
- **ArrayList**: crece y se achica sola, con métodos para agregar, quitar y buscar. Es la opción habitual cuando no sabes cuántos elementos habrá.

## Métodos principales
- `add(valor)` agrega al final; `add(posicion, valor)` inserta.
- `get(posicion)` devuelve un elemento; `set(posicion, valor)` lo reemplaza.
- `remove(posicion)` o `remove(valor)` quitan un elemento.
- `size()` es la cantidad de elementos; `isEmpty()` indica si está vacía.
- `contains(valor)` e `indexOf(valor)` buscan.
- `Collections.sort(lista)` ordena.

## Tipos envoltorio
Una lista guarda **objetos**, no primitivos. Por eso se escribe `ArrayList<Integer>` en lugar de `ArrayList<int>`. Java convierte automáticamente entre `int` e `Integer`. Lo mismo con `Double`, `Boolean` y `Character`.

> En una `ArrayList<Integer>`, `remove(2)` quita la posición 2, no el número 2. Para quitar el valor, usa `remove(Integer.valueOf(2))`.

## Ejercicio
Crea una lista de compras: agrega productos, elimina uno, muestra la lista ordenada alfabéticamente y cuántos productos quedan.
""", ['colecciones', 'api_arraylist']),
    ]),
    ('Programación orientada a objetos', [
        L('Clases y objetos', 'LECTURA', 35, 'Atributos, constructores, encapsulamiento y miembros static.', """
## Molde y galletas
Una **clase** es un molde: define qué datos (**atributos**) y qué acciones (**métodos**) tendrá algo. Cada **objeto** es una galleta hecha con ese molde: todos tienen la misma forma, pero cada uno guarda sus propios valores.

## Ejemplo
{{codigo:Clases}}

**Salida:**
{{salida:Clases}}

## Constructor
Es el método que se ejecuta al crear el objeto con `new`. Tiene el mismo nombre que la clase y no tiene tipo de retorno. Sirve para dejar el objeto en un estado válido desde el inicio.

`this.nombre = nombre;` distingue el **atributo** (`this.nombre`) del **parámetro** (`nombre`).

## Encapsulamiento
Los atributos son `private`: nadie fuera de la clase puede cambiarlos directamente. Para leerlos o cambiarlos se usan métodos públicos (*getters* y *setters*). Así la clase controla sus datos: `setNota` rechaza una nota de 25 y el objeto nunca queda con un valor imposible.

## static
Un atributo `static` pertenece a la **clase**, no a cada objeto: `total` es uno solo y lo comparten todos los estudiantes. Por eso cuenta cuántos se crearon.

## toString
Si una clase define `toString()`, `println(objeto)` muestra ese texto en lugar de algo como `Estudiante@1b6d3586`.

## Ejercicio
Crea la clase `CuentaBancaria` con titular y saldo privados, un método `depositar` que solo acepte montos positivos y un método `retirar` que no permita dejar el saldo negativo.
""", ['clases', 'poo']),
        L('Herencia y polimorfismo', 'LECTURA', 35, 'Reutiliza código y trata objetos distintos de la misma forma.', """
## Ejemplo
{{codigo:Figuras}}

**Salida:**
{{salida:Figuras}}

## Herencia
Con `extends`, una clase **hereda** los atributos y métodos de otra. `Cuadrado extends Rectangulo` significa que un cuadrado **es un** rectángulo: no hace falta volver a escribir el cálculo del área.
- `super(lado, lado)` llama al constructor de la clase padre.
- `protected` permite que las clases hijas usen el atributo.

## Clases abstractas
`abstract class Figura` no se puede instanciar: no existe «una figura» sin forma concreta. Su método `abstract double area()` no tiene cuerpo y **obliga** a cada clase hija a escribir el suyo.

## Sobrescritura
`@Override` indica que el método reemplaza al de la clase padre. Si te equivocas en el nombre o en los parámetros, el compilador te avisa.

## Polimorfismo
La lista es de tipo `Figura`, pero contiene rectángulos, círculos y cuadrados. Al llamar a `f.area()`, cada objeto responde **con su propia versión**. El ciclo no necesita saber qué figura es cada una: si mañana agregas `Triangulo`, el ciclo sigue funcionando sin cambios.

## Cuándo usar herencia
Solo cuando la relación «es un» es verdadera. Un auto **tiene un** motor (no **es un** motor): en ese caso el motor es un atributo, no una clase padre.

## Ejercicio
Agrega la clase `Triangulo` (base y altura) a la lista de figuras y comprueba que el área total cambia sin modificar el ciclo.
""", ['herencia']),
        L('Interfaces', 'LECTURA', 25, 'Contratos que distintas clases se comprometen a cumplir.', """
## Ejemplo
{{codigo:Interfaces}}

**Salida:**
{{salida:Interfaces}}

## Qué es una interfaz
Una interfaz define **qué** debe saber hacer una clase, sin decir **cómo**. Es un contrato: `Notificable` exige un método `notificar(String)`. Con `implements`, `Correo` y `Mensaje` se comprometen a cumplirlo, cada una a su manera.

## Interfaz o herencia
- Una clase hereda de **una sola** clase (`extends`), pero puede implementar **varias** interfaces.
- La herencia comparte código; la interfaz comparte un comportamiento esperado entre clases que pueden no tener nada más en común.

## Por qué importan
El código que usa la interfaz (el ciclo del ejemplo) no depende de las clases concretas. Para agregar notificaciones por otro medio basta con crear una nueva clase que implemente `Notificable`. Las bibliotecas de Java usan interfaces todo el tiempo: `List`, por ejemplo, es una interfaz y `ArrayList` una de sus implementaciones.

## Ejercicio
Crea la interfaz `Pagable` con el método `double montoAPagar()` e impleméntala en `Factura` y en `Planilla`. Suma en un ciclo el total a pagar de una lista mixta.
""", ['poo']),
    ]),
    ('Errores y proyecto final', [
        L('Excepciones', 'LECTURA', 30, 'Que un dato inesperado no detenga tu programa.', """
## Ejemplo
{{codigo:Excepciones}}

**En la consola** (se escribió «veinte» y luego «20»):
{{salida:Excepciones}}

## Qué es una excepción
Un error que ocurre **mientras** el programa se ejecuta: convertir «doce» a número, dividir entre cero, usar una posición que no existe. Si nadie la atiende, el programa se detiene y muestra un mensaje en inglés con la línea del problema.

## try, catch y finally
- `try`: el código que podría fallar.
- `catch (TipoDeExcepcion e)`: qué hacer si ocurre esa excepción. Puede haber varios `catch`, uno por tipo.
- `finally` (opcional): se ejecuta **siempre**, haya o no error. Se usa para cerrar recursos.

## Excepciones frecuentes
- `NumberFormatException`: el texto no es un número.
- `ArithmeticException`: división entera entre cero.
- `ArrayIndexOutOfBoundsException`: posición fuera del arreglo.
- `NullPointerException`: se usó una variable de objeto que vale `null`.
- `InputMismatchException`: `Scanner` esperaba un número y recibió otra cosa.

## Lanzar tus propias excepciones
`throw new IllegalArgumentException("mensaje")` avisa que un método recibió un dato inválido. Quien lo llama decide cómo atenderlo.

## Buenas prácticas
- Atrapa la excepción más específica que puedas, no `Exception` en general.
- No dejes un `catch` vacío sin explicar por qué: al menos informa qué pasó.
- Es mejor **prevenir** (validar antes) que atrapar: comprobar que el divisor no sea cero es más claro que esperar la excepción.

## Ejercicio
Modifica la práctica de la tarifa para que, si la persona escribe letras en lugar de la edad, el programa vuelva a preguntar en lugar de terminar con error.
""", ['excepciones']),
        L('Depurar con NetBeans', 'LECTURA', 20, 'Encuentra errores ejecutando el programa paso a paso.', """
## Por qué depurar
Cuando el programa compila pero hace algo distinto de lo esperado, el **depurador** permite detener la ejecución en una línea y ver el valor de cada variable en ese momento. Es mucho más rápido que llenar el código de `println`.

## Puntos de interrupción
Haz clic en el número de una línea (o pulsa **Ctrl + F8** con el cursor en ella). Aparece un cuadro rojo: el programa se detendrá **antes** de ejecutar esa línea.

## Ejecutar en modo depuración
Usa *Debug > Debug Project* (**Ctrl + F5**). Cuando la ejecución se detiene:
- **F8** (*Step Over*): ejecuta la línea actual y pasa a la siguiente.
- **F7** (*Step Into*): entra al método que se llama en la línea actual.
- **Ctrl + F7** (*Step Out*): termina el método actual y vuelve a quien lo llamó.
- **F5** (*Continue*): sigue hasta el próximo punto de interrupción.
- **Shift + F5**: termina la depuración.

## Ver los valores
La ventana *Variables* muestra cada variable y su valor actual. También puedes pasar el mouse sobre una variable en el código.

## Un método para encontrar errores
1. Reproduce el error con datos concretos (por ejemplo, la nota 11).
2. Pon un punto de interrupción antes de donde crees que falla.
3. Avanza línea por línea y compara cada valor con el que **esperabas**.
4. La primera diferencia te señala el error.

## Ejercicio
En el programa de los números primos, pon un punto de interrupción dentro del ciclo interno y observa cómo cambian `n`, `d` y `esPrimo` para `n = 9`.
""", ['nb_inicio']),
        L('Proyecto final: registro de notas', 'PRACTICA', 90, 'El enunciado del proyecto que integra todo el curso.', """
## Qué vas a construir
Un programa de consola para registrar las notas de un aula. Debe mostrar un menú que se repita hasta elegir salir:
- **1. Registrar alumno**: pide nombre y nota (0 a 20).
- **2. Ver lista**: muestra cada alumno, su nota y si aprobó (11 o más).
- **3. Resumen**: promedio del aula (dos decimales), mejor nota y cantidad de aprobados.
- **0. Salir**.

## Requisitos
- Los alumnos se guardan en un `ArrayList` de una clase propia con nombre y nota.
- Cada opción del menú es un método.
- Si se escribe algo que no es un número, o un número fuera de rango, el programa vuelve a preguntar sin detenerse.
- El nombre no puede quedar vacío.
- El resumen con la lista vacía no debe dividir entre cero.

## Plan sugerido
1. Crea la clase del alumno y prueba crear dos objetos.
2. Escribe el menú con `do-while` y `switch`, con métodos vacíos.
3. Completa `registrar` y `listar`.
4. Escribe un método `leerEntero(pregunta, minimo, maximo)` con validación y úsalo en todo el programa.
5. Completa el `resumen`.

## Autoevaluación
Antes de ver la solución, comprueba:
- ¿El resumen con la lista vacía muestra un mensaje en lugar de un error?
- ¿Qué pasa si la nota es «veinte», -1 o 21?
- ¿Las notas 10 y 11 se clasifican bien?
- ¿El código se entiende sin comentarios gracias a los nombres de los métodos?

> Si te atascas en una parte, pregúntale a Búho por esa idea concreta: te ayudará a razonarla sin darte el código completo.
"""),
        L('Proyecto final: solución comentada', 'LECTURA', 30, 'Una solución completa y cómo se probó.', """
## La solución
{{codigo:RegistroNotas}}

## Una ejecución de prueba
Se probó primero el resumen con la lista vacía, luego se registraron tres alumnos (uno con la nota escrita en letras) y al final se pidió la lista y el resumen:
{{salida:RegistroNotas}}

## Decisiones de diseño
- `leerEntero` concentra toda la validación: lee la línea completa con `nextLine` (así se evita la trampa de `nextInt`), atrapa `NumberFormatException` y repite hasta recibir un valor dentro del rango.
- `return` al inicio de `listar` y `resumen` atiende el caso de la lista vacía y deja el resto del método más limpio.
- `Alumno` es un **record**: una forma compacta (Java 16 o superior) de declarar una clase de datos que no cambian. Java crea automáticamente el constructor, los métodos `nombre()` y `nota()`, `equals` y `toString`.
- Los atributos de la clase principal son `static` porque todo el programa usa métodos `static`.

## Siguientes pasos
- Guardar los alumnos en un archivo para no perderlos al cerrar el programa.
- Agregar varias notas por alumno y calcular su promedio.
- Pasar de la consola a una aplicación web con Spring Boot o a una base de datos con MySQL.

¡Felicitaciones por llegar hasta aquí! Rinde la evaluación final para obtener tu certificado.
"""),
    ]),
]

# Cuestionario por sección (mismo orden que SECCIONES) y evaluación final.
# (tipo, enunciado, puntaje, opciones [(texto, correcta)] o respuesta esperada)
CUESTIONARIOS = [
    [('OPCION_MULTIPLE', '¿Qué trae el JDK que no tiene solo la JVM?', 1,
      [('El compilador javac y otras herramientas para desarrollar', True), ('Un navegador web', False),
       ('Un gestor de base de datos', False), ('Nada: son lo mismo', False)]),
     ('OPCION_MULTIPLE', '¿Qué hace la JVM?', 1,
      [('Ejecuta el bytecode de los archivos .class', True), ('Traduce los archivos .java a .class', False),
       ('Revisa la ortografía de los comentarios', False), ('Instala NetBeans', False)]),
     ('VERDADERO_FALSO', 'Si una clase se declara como public class Hola, el archivo debe llamarse Hola.java.', 1,
      [('Verdadero', True), ('Falso', False)]),
     ('RESPUESTA_CORTA', '¿Con qué símbolo termina cada instrucción en Java? Escribe solo el símbolo.', 1, ';'),
     ('VERDADERO_FALSO', 'System.out.print y System.out.println hacen exactamente lo mismo.', 1,
      [('Verdadero', False), ('Falso', True)])],
    [('OPCION_MULTIPLE', '¿Cuánto vale 7 / 2 si los dos números son int?', 1,
      [('3', True), ('3.5', False), ('4', False), ('Da error', False)]),
     ('OPCION_MULTIPLE', '¿Qué tipo es el más adecuado para guardar el precio 12.50?', 1,
      [('double', True), ('int', False), ('boolean', False), ('char', False)]),
     ('RESPUESTA_CORTA', '¿Cuánto vale 17 % 5? Escribe solo el número.', 1, '2'),
     ('VERDADERO_FALSO', 'Después de ejecutar nombre.toUpperCase(); sin asignar el resultado, la variable nombre queda en mayúsculas.', 1,
      [('Verdadero', False), ('Falso', True)]),
     ('OPCION_MULTIPLE', '¿Qué muestra System.out.println("Total: " + 1 + 2);?', 1,
      [('Total: 12', True), ('Total: 3', False), ('Total: 1 + 2', False), ('Da error', False)])],
    [('OPCION_MULTIPLE', 'Con las condiciones del ejemplo de notas (>= 18 Excelente, >= 14 Bueno, >= 11 Aprobado), ¿qué muestra una nota de 14?', 1,
      [('Bueno', True), ('Excelente', False), ('Aprobado', False), ('Bueno y Aprobado', False)]),
     ('VERDADERO_FALSO', 'En Java, el operador = compara dos valores y == asigna un valor.', 1,
      [('Verdadero', False), ('Falso', True)]),
     ('OPCION_MULTIPLE', '¿Qué valor guarda texto en String texto = 15 > 10 ? "alto" : "bajo";?', 1,
      [('"alto"', True), ('"bajo"', False), ('true', False), ('15', False)]),
     ('VERDADERO_FALSO', 'En un switch con flechas (->) no hace falta escribir break.', 1,
      [('Verdadero', True), ('Falso', False)]),
     ('OPCION_MULTIPLE', 'En la práctica del cine, ¿cuánto paga una persona de 70 años un miércoles?', 1,
      [('7.0', True), ('10.0', False), ('14.0', False), ('20.0', False)])],
    [('OPCION_MULTIPLE', '¿Cuántas veces se ejecuta el bloque de do { ... } while (false);?', 1,
      [('Una vez', True), ('Ninguna', False), ('Infinitas', False), ('Dos veces', False)]),
     ('OPCION_MULTIPLE', '¿Cuántas vueltas da for (int i = 0; i < 5; i++)?', 1,
      [('5', True), ('4', False), ('6', False), ('0', False)]),
     ('VERDADERO_FALSO', 'break termina solo la vuelta actual y el ciclo continúa con la siguiente.', 1,
      [('Verdadero', False), ('Falso', True)]),
     ('RESPUESTA_CORTA', '¿Qué palabra reservada salta a la siguiente vuelta de un ciclo sin terminarlo?', 1, 'continue'),
     ('OPCION_MULTIPLE', 'Si suma empieza en 0 y se ejecuta suma += i para i de 1 a 4, ¿cuánto vale suma al final?', 1,
      [('10', True), ('4', False), ('24', False), ('5', False)])],
    [('OPCION_MULTIPLE', '¿Qué tipo de retorno tiene un método que no devuelve nada?', 1,
      [('void', True), ('null', False), ('static', False), ('empty', False)]),
     ('VERDADERO_FALSO', 'Dos métodos de la misma clase pueden llamarse igual si reciben parámetros distintos.', 1,
      [('Verdadero', True), ('Falso', False)]),
     ('OPCION_MULTIPLE', 'Si numero vale 5 y se llama a duplicar(numero), que hace x = x * 2 con su parámetro, ¿cuánto vale numero después?', 1,
      [('5', True), ('10', False), ('0', False), ('Da error', False)]),
     ('RESPUESTA_CORTA', '¿Qué palabra reservada devuelve un valor desde un método?', 1, 'return'),
     ('OPCION_MULTIPLE', '¿Qué devuelve Math.round(3.6)?', 1,
      [('4', True), ('3', False), ('3.6', False), ('3.5', False)])],
    [('OPCION_MULTIPLE', 'Si int[] a = {4, 8, 15};, ¿qué es a[a.length - 1]?', 1,
      [('15', True), ('8', False), ('3', False), ('Da error', False)]),
     ('VERDADERO_FALSO', 'La primera posición de un arreglo es la 1.', 1, [('Verdadero', False), ('Falso', True)]),
     ('OPCION_MULTIPLE', '¿Cómo se declara una lista de números enteros?', 1,
      [('ArrayList<Integer>', True), ('ArrayList<int>', False), ('ArrayList[int]', False), ('int ArrayList', False)]),
     ('RESPUESTA_CORTA', '¿Qué método de ArrayList devuelve la cantidad de elementos? Escribe solo su nombre.', 1, 'size'),
     ('OPCION_MULTIPLE', '¿Cuántos elementos tiene new int[3][4]?', 1,
      [('12', True), ('7', False), ('3', False), ('4', False)])],
    [('OPCION_MULTIPLE', '¿Qué es un constructor?', 1,
      [('El método que inicializa un objeto cuando se crea con new', True), ('Un atributo privado', False),
       ('Una clase abstracta', False), ('Un tipo de ciclo', False)]),
     ('VERDADERO_FALSO', 'Un atributo private se puede leer directamente desde otra clase.', 1,
      [('Verdadero', False), ('Falso', True)]),
     ('OPCION_MULTIPLE', '¿Qué palabra se usa para que una clase herede de otra?', 1,
      [('extends', True), ('implements', False), ('inherits', False), ('super', False)]),
     ('OPCION_MULTIPLE', '¿Qué palabra se usa para que una clase cumpla una interfaz?', 1,
      [('implements', True), ('extends', False), ('interface', False), ('abstract', False)]),
     ('VERDADERO_FALSO', 'Un atributo static es compartido por todos los objetos de la clase.', 1,
      [('Verdadero', True), ('Falso', False)])],
    [('OPCION_MULTIPLE', '¿Qué excepción lanza Integer.parseInt("doce")?', 1,
      [('NumberFormatException', True), ('ArithmeticException', False), ('NullPointerException', False),
       ('ArrayIndexOutOfBoundsException', False)]),
     ('VERDADERO_FALSO', 'El bloque finally se ejecuta haya o no una excepción.', 1, [('Verdadero', True), ('Falso', False)]),
     ('OPCION_MULTIPLE', 'En NetBeans, ¿qué hace F8 durante la depuración?', 1,
      [('Ejecuta la línea actual y pasa a la siguiente', True), ('Entra al método que se llama', False),
       ('Termina la depuración', False), ('Compila el proyecto', False)]),
     ('RESPUESTA_CORTA', '¿Qué palabra reservada se usa para lanzar una excepción?', 1, 'throw')],
]

FINAL = [
    ('OPCION_MULTIPLE', '¿Qué herramienta traduce un archivo .java a bytecode?', 1,
     [('javac', True), ('La JVM', False), ('NetBeans', False), ('El sistema operativo', False)]),
    ('VERDADERO_FALSO', 'Una variable de tipo int puede guardar el valor 3.5.', 1, [('Verdadero', False), ('Falso', True)]),
    ('OPCION_MULTIPLE', '¿Cuánto vale (int) 9.9?', 1, [('9', True), ('10', False), ('9.9', False), ('Da error', False)]),
    ('RESPUESTA_CORTA', '¿Qué operador devuelve el resto de una división entera? Escribe solo el símbolo.', 1, '%'),
    ('OPCION_MULTIPLE', '¿Cuál es la forma correcta de comparar si la variable nombre contiene el texto "Ana"?', 1,
     [('nombre.equals("Ana")', True), ('nombre == "Ana"', False), ('nombre = "Ana"', False), ('equals(nombre, Ana)', False)]),
    ('OPCION_MULTIPLE', 'Si n vale 8, ¿qué se muestra? if (n > 10) A; else if (n > 5) B; else C;', 1,
     [('B', True), ('A', False), ('C', False), ('B y C', False)]),
    ('OPCION_MULTIPLE', '¿Cuántas veces se repite for (int i = 1; i <= 10; i++)?', 1,
     [('10', True), ('9', False), ('11', False), ('Infinitas', False)]),
    ('RESPUESTA_CORTA', '¿Qué palabra se escribe como tipo de retorno de un método que no devuelve nada?', 1, 'void'),
    ('VERDADERO_FALSO', 'El tamaño de un arreglo puede crecer después de crearlo.', 1, [('Verdadero', False), ('Falso', True)]),
    ('OPCION_MULTIPLE', 'Tras lista.add("a"); lista.add("b"); lista.remove("a"); ¿cuánto vale lista.size()?', 1,
     [('1', True), ('2', False), ('0', False), ('3', False)]),
    ('OPCION_MULTIPLE', '¿Qué es un objeto?', 1,
     [('Un ejemplar creado a partir de una clase, con sus propios datos', True), ('Un archivo .class', False),
      ('Otro nombre para un método', False), ('Un tipo primitivo', False)]),
    ('OPCION_MULTIPLE', '¿Qué es el polimorfismo?', 1,
     [('Que una misma llamada se comporte distinto según el objeto que la recibe', True),
      ('Que una clase tenga muchos atributos', False), ('Que un método no devuelva nada', False),
      ('Que un programa use varios archivos', False)]),
    ('VERDADERO_FALSO', 'Una clase puede heredar de una sola clase, pero implementar varias interfaces.', 1,
     [('Verdadero', True), ('Falso', False)]),
    ('OPCION_MULTIPLE', '¿Qué excepción ocurre al usar la posición 5 de un arreglo de 5 elementos?', 1,
     [('ArrayIndexOutOfBoundsException', True), ('NumberFormatException', False), ('ArithmeticException', False),
      ('No ocurre ninguna', False)]),
    ('RESPUESTA_CORTA', '¿Qué palabra reservada crea un objeto nuevo?', 1, 'new'),
]

ANUNCIO = ('¡Bienvenida y bienvenido al curso!',
           'Empieza por «Primeros pasos» y deja listo tu entorno. Cada sección termina con un cuestionario corto: '
           'puedes rendirlo las veces que necesites. Para el certificado completa todas las lecciones y aprueba los '
           'cuestionarios y la evaluación final. Si una idea no queda clara, pregúntale a Búho desde la lección.')


# ---------------------------------------------------------------------------------------------
def q(texto):
    """Literal de texto para MySQL: comillas dobladas y saltos de línea como \\n."""
    if texto is None:
        return 'NULL'
    return "'" + texto.replace('\\', '\\\\').replace("'", "''").replace('\n', '\\n') + "'"


def como_codigo(texto):
    """Cada línea entre comillas invertidas: el formato de las lecciones lo muestra como bloque de código."""
    lineas = texto.replace('\r', '').rstrip('\n').split('\n')
    for linea in lineas:
        if '`' in linea:
            raise ValueError(f'Una línea de código contiene una comilla invertida: {linea}')
    return '\n'.join(f'`{linea}`' for linea in lineas)


def expandir(contenido):
    def reemplazo(m):
        tipo, nombre = m.group(1), m.group(2)
        if tipo == 'codigo':
            return como_codigo((PROGRAMAS / f'{nombre}.java').read_text(encoding='utf-8'))
        salida = PROGRAMAS / 'salidas' / f'{nombre}.txt'
        if not salida.exists():
            raise SystemExit(f'Falta {salida}: ejecuta primero herramientas/curso_java/ejecutar.sh')
        return como_codigo(salida.read_text(encoding='utf-8').strip('\n'))
    return re.sub(r'\{\{(codigo|salida):(\w+)\}\}', reemplazo, contenido)


# ---------------------------------------------------------------------------------------------
# Descargas: apuntes en PDF (mismo texto de la lección) y código en ZIP.
# ---------------------------------------------------------------------------------------------
def html_escape(t):
    return t.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;').replace('"', '&quot;')


def en_linea(t):
    t = html_escape(t)
    t = re.sub(r'`([^`]+)`', r'<code>\1</code>', t)
    t = re.sub(r'\*\*([^*]+)\*\*', r'<strong>\1</strong>', t)
    t = re.sub(r'(?<![\w*])\*([^*\s][^*]*)\*', r'<em>\1</em>', t)
    t = re.sub(r'\[([^\]]+)\]\(([^)\s]+)\)', r'\1 (\2)', t)
    return t


def a_html(texto):
    """El mismo formato que muestra la plataforma (componentes/Formato.jsx), convertido a HTML para el PDF."""
    bloques, actual = [], None
    def cerrar():
        nonlocal actual
        if actual:
            bloques.append(actual)
        actual = None
    for linea in texto.split('\n'):
        t = linea.rstrip()
        if not t.strip():
            cerrar(); continue
        if m := re.match(r'^(#{1,2})\s+(.*)$', t):
            cerrar(); bloques.append(('h3' if len(m[1]) == 1 else 'h4', [m[2]])); continue
        for tipo, patron in (('ul', r'^\s*[-*]\s+(.*)$'), ('ol', r'^\s*\d+[.)]\s+(.*)$'), ('codigo', r'^`([^`]*)`$'), ('cita', r'^>\s?(.*)$')):
            if m := re.match(patron, t):
                if not actual or actual[0] != tipo:
                    cerrar(); actual = (tipo, [])
                actual[1].append(m[1]); break
        else:
            if not actual or actual[0] != 'p':
                cerrar(); actual = ('p', [])
            actual[1].append(t)
    cerrar()
    out = []
    for tipo, ls in bloques:
        if tipo in ('h3', 'h4'):
            out.append(f'<{tipo}>{en_linea(ls[0])}</{tipo}>')
        elif tipo in ('ul', 'ol'):
            out.append(f'<{tipo}>' + ''.join(f'<li>{en_linea(x)}</li>' for x in ls) + f'</{tipo}>')
        elif tipo == 'codigo':
            out.append('<pre>' + html_escape('\n'.join(ls)) + '</pre>' if len(ls) > 1 else f'<p><code>{html_escape(ls[0])}</code></p>')
        elif tipo == 'cita':
            out.append('<blockquote>' + '<br>'.join(en_linea(x) for x in ls) + '</blockquote>')
        else:
            out.append('<p>' + '<br>'.join(en_linea(x) for x in ls) + '</p>')
    return '\n'.join(out)


ESTILO_PDF = """
body { font-family: Arial, sans-serif; font-size: 11pt; color: #1d2b24; line-height: 1.5; }
header { border-bottom: 3px solid #1f5a44; padding-bottom: 8px; margin-bottom: 16px; }
header small { color: #566a5e; font-size: 9pt; }
h1 { font-size: 20pt; margin: 4px 0 0; color: #14291f; }
h3 { font-size: 13pt; margin: 16px 0 6px; color: #14291f; }
h4 { font-size: 11.5pt; margin: 14px 0 4px; color: #14291f; }
pre { background: #143428; color: #e8eee2; padding: 10px 12px; border-radius: 6px; font-size: 9pt;
      white-space: pre-wrap; }
h3, h4 { page-break-after: avoid; }
code { font-family: Consolas, monospace; background: #e4ebdc; padding: 0 3px; border-radius: 3px; }
pre code { background: none; }
blockquote { background: #f5ead0; margin: 8px 0; padding: 8px 12px; border-radius: 6px; }
.video { background: #f5f7f0; border: 1px solid #d8e0d0; padding: 8px 12px; border-radius: 6px; font-size: 9.5pt; }
"""


def nombre_interno(archivo):
    """Nombre estable en el servidor: el mismo en cada ejecución, así se reemplaza el archivo anterior."""
    return f"{uuid.uuid5(uuid.NAMESPACE_URL, 'openaula/curso-java/' + archivo)}{Path(archivo).suffix}"


def programas_de(contenido):
    return list(dict.fromkeys(re.findall(r'\{\{codigo:(\w+)\}\}', contenido)))


def escribir_zip(destino, programas, carpeta):
    with zipfile.ZipFile(destino, 'w', zipfile.ZIP_DEFLATED) as z:
        for prog in programas:
            z.write(PROGRAMAS / f'{prog}.java', f'{carpeta}/{prog}.java')
            if (PROGRAMAS / f'{prog}.entrada').exists():
                z.write(PROGRAMAS / f'{prog}.entrada', f'{carpeta}/{prog}.entrada.txt')


def generar_descargas():
    """Crea los PDF y ZIP de cada lección. Devuelve {título de lección: [(nombre, descripción, archivo, tipo MIME)]}."""
    from playwright.sync_api import sync_playwright
    DESCARGAS.mkdir(parents=True, exist_ok=True)
    for viejo in DESCARGAS.iterdir():
        viejo.unlink()
    resultado, todos = {}, []
    with sync_playwright() as p:
        navegador = p.chromium.launch()
        pagina = navegador.new_page()
        n = 0
        for s, (seccion, ls) in enumerate(SECCIONES, 1):
            for leccion in ls:
                n += 1
                archivos = []
                video = VIDEOS.get(leccion['titulo'])
                nota_video = ''
                if video:
                    titulo_v, canal = INFO_VIDEOS[video[0]]
                    nota_video = (f'<p class="video">Video de la lección: «{html_escape(titulo_v)}», de {html_escape(canal)} '
                                  f'(YouTube): {url_video(video[0])}</p>')
                html = (f'<html><head><meta charset="utf-8"><style>{ESTILO_PDF}</style></head><body>'
                        f'<header><small>{html_escape(TITULO)} · Módulo {s}: {html_escape(seccion)}</small>'
                        f'<h1>{html_escape(leccion["titulo"])}</h1><small>{html_escape(leccion["descripcion"])}</small></header>'
                        f'{nota_video}{a_html(expandir(leccion["contenido"]))}</body></html>')
                nombre_pdf = f'{n:02d}-apuntes.pdf'
                pagina.set_content(html)
                pagina.pdf(path=str(DESCARGAS / nombre_interno(nombre_pdf)), format='A4', print_background=True,
                           margin={'top': '18mm', 'bottom': '18mm', 'left': '16mm', 'right': '16mm'},
                           display_header_footer=True, header_template='<span></span>',
                           footer_template='<div style="font-size:8pt;width:100%;text-align:center;color:#566a5e">'
                                           'OpenAula · página <span class="pageNumber"></span> de <span class="totalPages"></span></div>')
                archivos.append(('Apuntes de la lección (PDF)', 'El texto de la lección y sus ejemplos, para leer sin conexión',
                                 nombre_pdf, f'Leccion-{n:02d}-apuntes.pdf', 'application/pdf'))
                programas = programas_de(leccion['contenido'])
                todos += programas
                if programas:
                    nombre_zip = f'{n:02d}-codigo.zip'
                    escribir_zip(DESCARGAS / nombre_interno(nombre_zip), programas, f'leccion-{n:02d}')
                    archivos.append(('Código de la lección (ZIP)', 'Los programas de los ejemplos, listos para abrir en NetBeans',
                                     nombre_zip, f'Leccion-{n:02d}-codigo.zip', 'application/zip'))
                resultado[leccion['titulo']] = archivos
        navegador.close()
    escribir_zip(DESCARGAS / nombre_interno('curso-completo.zip'), list(dict.fromkeys(todos)), 'programacion-desde-cero-con-java')
    resultado['Instala el JDK y NetBeans'].append(
        ('Código completo del curso (ZIP)', 'Todos los programas de los ejemplos del curso, en una sola carpeta',
         'curso-completo.zip', 'Programacion-desde-cero-con-Java-codigo.zip', 'application/zip'))
    return resultado


def preguntas(lista, out):
    for o, (tipo, enunciado, puntaje, extra) in enumerate(lista, 1):
        esperada = extra if tipo == 'RESPUESTA_CORTA' else None
        out += ['INSERT INTO preguntas (evaluacion_id, tipo, enunciado, puntaje, orden, respuesta_esperada)',
                f'SELECT @evaluacion, {q(tipo)}, {q(enunciado)}, {puntaje}, {o}, {q(esperada)} FROM DUAL WHERE @ya = 0;']
        if tipo != 'RESPUESTA_CORTA':
            assert sum(c for _, c in extra) == 1, enunciado
            out.append('SET @pregunta = LAST_INSERT_ID();')
            for texto, correcta in extra:
                out.append(f"INSERT INTO opciones (pregunta_id, texto, correcta) SELECT @pregunta, {q(texto)}, "
                           f"{'TRUE' if correcta else 'FALSE'} FROM DUAL WHERE @ya = 0;")


def generar():
    assert len(CUESTIONARIOS) == len(SECCIONES)
    assert all(t in {l['titulo'] for _, ls in SECCIONES for l in ls} for t in VIDEOS), 'VIDEOS con un título que no existe'
    descargas = generar_descargas()
    lecciones = [leccion for _, ls in SECCIONES for leccion in ls]
    minutos = sum(leccion['minutos'] for leccion in lecciones) + 10 * len(CUESTIONARIOS) + 45
    out = [
        '-- =============================================================',
        f'-- OpenAula: curso completo «{TITULO}»',
        '-- Generado por herramientas/generar_curso_completo.py: no editar a mano.',
        '-- Requiere 01_schema.sql y 02_datos_iniciales.sql. Reemplaza el curso si ya existe y nadie se ha',
        '-- matriculado; si ya tiene estudiantes, no cambia nada.',
        '-- =============================================================',
        'SET NAMES utf8mb4;',
        '',
        '-- Autor del curso: una cuenta de instructor del equipo (no inicia sesión por sí misma).',
        f"INSERT INTO usuarios (email, nombre, rol_id) SELECT {q(CORREO_EQUIPO)}, 'Equipo OpenAula', id FROM roles",
        f"  WHERE nombre = 'INSTRUCTOR' AND NOT EXISTS (SELECT 1 FROM usuarios WHERE email = {q(CORREO_EQUIPO)});",
        f'SET @equipo = (SELECT id FROM usuarios WHERE email = {q(CORREO_EQUIPO)});',
        "SET @categoria = (SELECT id FROM categorias WHERE nombre = 'Programación');",
        '',
        '-- Una versión anterior sin estudiantes se borra (con sus secciones, lecciones y evaluaciones).',
        f'DELETE FROM cursos WHERE titulo = {q(TITULO)} AND instructor_id = @equipo',
        '  AND NOT EXISTS (SELECT 1 FROM matriculas m WHERE m.curso_id = cursos.id);',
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
    for n, ((titulo, ls), cuestionario) in enumerate(zip(SECCIONES, CUESTIONARIOS), 1):
        out += [f'-- ---------- Sección {n}: {titulo} ----------',
                f'INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, {q(titulo)}, {n} FROM DUAL WHERE @ya = 0;',
                'SET @seccion = LAST_INSERT_ID();']
        for o, leccion in enumerate(ls, 1):
            contenido = expandir(leccion['contenido'])
            if len(contenido) > 20000:
                raise SystemExit(f'La lección «{leccion["titulo"]}» supera los 20 000 caracteres del editor')
            video = VIDEOS.get(leccion['titulo'])
            tipo = 'VIDEO' if video else leccion['tipo']
            url = url_video(video[0]) if video else leccion['url']
            out += ['INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)',
                    f"SELECT @seccion, {q(leccion['titulo'])}, {q(tipo)}, {leccion['minutos']}, {q(leccion['descripcion'])},",
                    f"       {q(contenido)}, {q(url)}, {o} FROM DUAL WHERE @ya = 0;",
                    'SET @leccion = LAST_INSERT_ID();']
            # Los videos van como materiales de tipo enlace: la plataforma los inserta en la lección y muestra el crédito.
            for i, vid in enumerate([video[0], *video[1]] if video else []):
                titulo_v, canal = INFO_VIDEOS[vid]
                desc = f'Video de {canal} en YouTube' if i == 0 else f'Video complementario de {canal} en YouTube'
                out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) '
                           f"SELECT @leccion, {q(titulo_v[:150])}, {q(desc)}, 'ENLACE', {q(url_video(vid))}, FALSE FROM DUAL WHERE @ya = 0;")
            for nombre, desc, archivo, original, mime in descargas[leccion['titulo']]:
                out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, archivo_ruta, archivo_nombre, archivo_tipo, permitir_descarga) '
                           f"SELECT @leccion, {q(nombre)}, {q(desc)}, 'ARCHIVO', {q(nombre_interno(archivo))}, {q(original)}, {q(mime)}, TRUE "
                           'FROM DUAL WHERE @ya = 0;')
            for m in leccion['materiales']:
                nombre, mdesc, murl = ENLACES[m]
                out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) '
                           f"SELECT @leccion, {q(nombre)}, {q(mdesc)}, 'ENLACE', {q(murl)}, TRUE FROM DUAL WHERE @ya = 0;")
        # El cuestionario queda asociado a la última lección de su sección.
        out += [f'-- Cuestionario de la sección {n}',
                'INSERT INTO evaluaciones (curso_id, leccion_id, titulo, instrucciones, minimo_aprobar, tiempo_limite_min, intentos_max, orden_aleatorio, estado)',
                f"SELECT @curso, @leccion, {q(f'Cuestionario {n}: {titulo}')}, "
                f"{q('Repaso de la sección. Necesitas 60 % para aprobar y puedes intentarlo las veces que quieras.')}, "
                "60, 15, NULL, FALSE, 'PUBLICADA' FROM DUAL WHERE @ya = 0;",
                'SET @evaluacion = LAST_INSERT_ID();']
        preguntas(cuestionario, out)
        out.append('')
    out += ['-- ---------- Evaluación final ----------',
            'INSERT INTO evaluaciones (curso_id, titulo, instrucciones, minimo_aprobar, tiempo_limite_min, intentos_max, orden_aleatorio, estado)',
            f"SELECT @curso, {q('Evaluación final del curso')}, "
            f"{q(f'{len(FINAL)} preguntas sobre todo el curso. Necesitas 70 % para aprobar. Tienes 45 minutos y hasta 3 intentos.')}, "
            "70, 45, 3, TRUE, 'PUBLICADA' FROM DUAL WHERE @ya = 0;",
            'SET @evaluacion = LAST_INSERT_ID();']
    preguntas(FINAL, out)
    out += ['',
            'INSERT INTO anuncios (curso_id, autor_id, titulo, contenido)',
            f'SELECT @curso, @equipo, {q(ANUNCIO[0])}, {q(ANUNCIO[1])} FROM DUAL WHERE @ya = 0;',
            '']
    destino = RAIZ.parent / 'database' / '05_curso_completo.sql'
    destino.write_text('\n'.join(out), encoding='utf-8', newline='\n')
    print(destino, f'{len(SECCIONES)} secciones, {len(lecciones)} lecciones, '
          f'{sum(len(c) for c in CUESTIONARIOS) + len(FINAL)} preguntas, {minutos} min, '
          f'{len(VIDEOS)} lecciones con video, {len(list(DESCARGAS.iterdir()))} archivos en {DESCARGAS.name}')


if __name__ == '__main__':
    generar()
