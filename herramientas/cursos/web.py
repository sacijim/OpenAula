"""Curso «Desarrollo web: HTML, CSS y JavaScript». Ejemplos en herramientas/curso_web/ (salidas y capturas reales)."""
from pathlib import Path

from .comun import L, P

CLAVE = 'web'
TITULO = 'Desarrollo web: HTML, CSS y JavaScript'
CATEGORIA = 'Desarrollo web'
NIVEL = 'PRINCIPIANTE'
PRECIO = '5.00'
DESTACADO = True
PROGRAMAS = Path(__file__).resolve().parent.parent / 'curso_web'
EXTENSION = '.html'
CARPETA_ZIP = 'desarrollo-web'
DESCRIPCION_ZIP = 'Los archivos de la lección: ábrelos en Visual Studio Code y en el navegador'
EXTRAS_ZIP = ['montana.svg', 'cursos.json']
ZIP_COMPLETO = ('Prepara tu entorno: Visual Studio Code y el navegador', 'Desarrollo-web-ejemplos.zip')

CURSO = dict(
    descripcion=(
        'Aprende a construir páginas web desde cero con las tres tecnologías del navegador: HTML para el '
        'contenido, CSS para el diseño y JavaScript para la interacción. Empiezas con tu primera página y '
        'terminas con una aplicación de tareas que guarda los datos en el navegador.\n\n'
        'Cada lección trae los archivos completos, una captura de cómo se ven en el navegador y, en las de '
        'JavaScript, lo que escriben en la consola. Todo se generó ejecutando los ejemplos de verdad. Cada '
        'módulo termina con un cuestionario y el curso con una evaluación final.'),
    objetivos=(
        'Entender cómo viaja una página desde el servidor hasta el navegador.\n'
        'Escribir HTML semántico y accesible: textos, enlaces, imágenes, tablas y formularios.\n'
        'Dar estilo con CSS: selectores, cascada, modelo de caja, Flexbox y Grid.\n'
        'Hacer diseños que se adaptan al celular con media queries.\n'
        'Programar en JavaScript: variables, funciones, arreglos, objetos y JSON.\n'
        'Manipular la página con el DOM, responder a eventos y pedir datos con fetch.\n'
        'Construir una aplicación completa que guarda datos con localStorage.'),
    requisitos=(
        'Una computadora con un navegador actualizado (Chrome, Edge o Firefox).\n'
        'Ganas de practicar. No hace falta saber programar.'),
    publico=(
        'Personas que quieren hacer su primera página web.\n'
        'Estudiantes que quieren entender el frontend antes de aprender frameworks como React.\n'
        'Emprendedores que quieren modificar su propio sitio.'),
    etiquetas='html,css,javascript,web,frontend',
)

M = 'https://developer.mozilla.org/es/docs/'
ENLACES = {
    'como_funciona': ('Cómo funciona la web (MDN)', 'Guía de Mozilla en español', M + 'Learn_web_development/Getting_started/Web_standards/How_the_web_works'),
    'vscode': ('Visual Studio Code', 'Descarga oficial del editor', 'https://code.visualstudio.com/'),
    'html': ('HTML (MDN)', 'Referencia y guías de HTML', M + 'Web/HTML'),
    'tablas': ('Elemento table (MDN)', 'Tablas de datos', M + 'Web/HTML/Element/table'),
    'form': ('Elemento form (MDN)', 'Formularios y sus atributos', M + 'Web/HTML/Element/form'),
    'elementos': ('Referencia de elementos HTML (MDN)', 'Todas las etiquetas, agrupadas por uso', M + 'Web/HTML/Element'),
    'css': ('CSS (MDN)', 'Referencia y guías de CSS', M + 'Web/CSS'),
    'selectores': ('Selectores CSS (MDN)', 'Todos los tipos de selectores', M + 'Web/CSS/CSS_selectors'),
    'caja': ('El modelo de caja (MDN)', 'Contenido, relleno, borde y margen', M + 'Learn_web_development/Core/Styling_basics/Box_model'),
    'flex': ('Conceptos básicos de Flexbox (MDN)', 'Guía de Flexbox', M + 'Web/CSS/CSS_flexible_box_layout/Basic_concepts_of_flexbox'),
    'grid': ('Conceptos básicos de Grid (MDN)', 'Guía de CSS Grid', M + 'Web/CSS/CSS_grid_layout/Basic_concepts_of_grid_layout'),
    'media': ('Usar media queries (MDN)', 'Diseño adaptable', M + 'Web/CSS/CSS_media_queries/Using_media_queries'),
    'js': ('JavaScript (MDN)', 'Referencia y guías de JavaScript', M + 'Web/JavaScript'),
    'tipos': ('Gramática y tipos (MDN)', 'Variables y tipos de datos', M + 'Web/JavaScript/Guide/Grammar_and_types'),
    'funciones': ('Funciones (MDN)', 'Guía de funciones', M + 'Web/JavaScript/Guide/Functions'),
    'array': ('Array (MDN)', 'Métodos de los arreglos', M + 'Web/JavaScript/Reference/Global_Objects/Array'),
    'dom': ('Modelo de Objetos del Documento (MDN)', 'El DOM', M + 'Web/API/Document_Object_Model'),
    'eventos': ('addEventListener (MDN)', 'Escuchar eventos', M + 'Web/API/EventTarget/addEventListener'),
    'fetch': ('Usar Fetch (MDN)', 'Pedir datos desde JavaScript', M + 'Web/API/Fetch_API/Using_Fetch'),
    'storage': ('localStorage (MDN)', 'Guardar datos en el navegador', M + 'Web/API/Window/localStorage'),
}

VIDEOS = {
    'Cómo funciona la web': ('G21kuUwsfeA', []),
    'Prepara tu entorno: Visual Studio Code y el navegador': ('CxF3ykWP1H4', []),
    'Tu primera página': ('mNbnV3aN3KA', []),
    'Textos, enlaces, imágenes y listas': ('LgJCAt2332M', []),
    'Tablas y formularios': ('q46V0hsrzOk', ['tpCOfg1FgPw']),
    'HTML semántico y accesible': ('FeXpLU515AI', ['wx92etmlHtc']),
    'Selectores, cascada y especificidad': ('Qp8YQnSbt6k', ['KFuu5z-0XT4']),
    'El modelo de caja': ('CSqF3sCUYjI', ['Vx854s9YE78']),
    'Flexbox: alinear en una dirección': ('-nVJwYKx6H8', ['xJWNWLsfS8E']),
    'Grid y diseño adaptable': ('edEG0CoM5gw', ['yneuaVjotO8']),
    'Variables, tipos y operadores': ('kXMpu07zjN4', []),
    'Funciones, decisiones y ciclos': ('aYdvt6myUkc', ['e3EyqGnb6XM']),
    'Arreglos, objetos y JSON': ('5yPf74sCu2k', ['OW-0juVlq1o']),
    'El DOM: leer y cambiar la página': ('4ILE0y58J00', ['NDQeHF6nIq8']),
    'Eventos y formularios': ('TzhpyFmSioY', ['PRUiwhjkGbc']),
    'Pedir datos con fetch': ('q7XIjJp6DAc', ['FJ-w0tf3d_w']),
    'Proyecto final: lista de tareas': ('6YMDmZwfaSc', ['F6j_V6FUYTI']),
}

SECCIONES = [
    ('Cómo funciona la web', [
        L('Cómo funciona la web', 'LECTURA', 15, 'Cliente, servidor, HTTP y el papel de HTML, CSS y JavaScript.', """
## Un pedido y una respuesta
Cuando escribes una dirección en el navegador ocurre una conversación:
1. El navegador (el **cliente**) busca la dirección IP del sitio con el **DNS**, como buscar un número en la guía telefónica.
2. Envía una **petición HTTP** al **servidor**: «dame la página /cursos».
3. El servidor responde con un código (200 = bien, 404 = no existe, 500 = error del servidor) y el contenido.
4. El navegador lee el HTML, pide los archivos que menciona (estilos, imágenes, scripts) y dibuja la página.

Con **HTTPS** la conversación va cifrada: nadie en el camino puede leerla ni cambiarla.

## Las tres capas del frontend
- **HTML**: el contenido y su estructura (títulos, párrafos, enlaces). Es el esqueleto.
- **CSS**: la presentación (colores, tamaños, posición). Es la ropa.
- **JavaScript**: el comportamiento (responder a clics, pedir datos, cambiar la página). Son los músculos.

Separarlas hace que cada una sea más fácil de mantener.

## Una URL por partes
`https://www.ejemplo.com:443/cursos/html?nivel=basico#temario`
- `https`: el protocolo.
- `www.ejemplo.com`: el dominio.
- `443`: el puerto (se omite cuando es el habitual).
- `/cursos/html`: la ruta.
- `?nivel=basico`: parámetros.
- `#temario`: una sección dentro de la página.

## Ejercicio
Abre cualquier sitio, pulsa F12 y entra a la pestaña *Red* (Network). Recarga la página: ¿cuántas peticiones hizo el navegador y cuál fue la primera?
""", ['como_funciona']),
        L('Prepara tu entorno: Visual Studio Code y el navegador', 'PRACTICA', 20, 'Editor, carpeta del proyecto y herramientas del navegador.', """
## Lo que necesitas
- **Visual Studio Code**: un editor de código gratuito (enlace en los materiales).
- **Un navegador actualizado**: Chrome, Edge o Firefox.

## Organiza tu proyecto
1. Crea una carpeta `mi-sitio` y ábrela en VS Code con *Archivo > Abrir carpeta*.
2. Crea un archivo `index.html`. Escribe `!` y pulsa Tab: VS Code completa la estructura básica de una página.
3. Guarda y ábrelo en el navegador arrastrando el archivo a una pestaña.

> Usa nombres de archivo en minúsculas, sin espacios ni tildes: `mi-pagina.html`, no `Mi Página.html`.

## Las herramientas del navegador (F12)
- **Elementos**: el HTML de la página; puedes cambiar textos y estilos en vivo para probar.
- **Consola**: los mensajes de JavaScript y los errores en rojo. La usarás mucho.
- **Red**: las peticiones al servidor.
- **Modo dispositivo** (Ctrl + Mayús + M): cómo se ve en un celular.

## Ejemplos del curso
En la pestaña **Descargas** de esta lección está el ZIP con todos los ejemplos. Descomprímelo y abre la carpeta en VS Code. Para los ejemplos que piden datos (lección de fetch) usa una extensión de servidor local como *Live Server*: el navegador no permite `fetch` desde archivos abiertos con doble clic.
""", ['vscode']),
        L('Tu primera página', 'PRACTICA', 20, 'La estructura mínima de un documento HTML.', """
## El código
{{codigo:01_primera.html}}

![Así se ve en el navegador](/img-cursos/web/01_primera.png)

## Línea por línea
- `<!DOCTYPE html>`: avisa al navegador que es HTML moderno.
- `<html lang="es">`: la raíz de la página; `lang` ayuda a los lectores de pantalla y a los buscadores.
- `<head>`: información que **no** se ve: la codificación (`UTF-8`, para tildes y ñ), el título de la pestaña y el `viewport`, que hace que en el celular la página use el ancho real de la pantalla.
- `<body>`: lo que **sí** se ve.
- `<h1>`: el título principal; `<p>`: un párrafo; `<strong>`: texto importante (se ve en negrita).

## Etiquetas y atributos
Una **etiqueta** se abre `<p>` y se cierra `</p>`; lo que va en medio es su contenido. Algunas no tienen contenido y no se cierran, como `<meta>` o `<img>`. Un **atributo** da información extra dentro de la etiqueta de apertura: `lang="es"`.

> Sin estilos, el navegador usa su tipografía por omisión (normalmente con serifas). En el módulo de CSS la cambiarás.

## Ejercicio
Crea una página con tu nombre como título, un párrafo sobre ti y otro con tu comida favorita en cursiva (`<em>`).
""", ['html']),
    ]),
    ('HTML: el contenido', [
        L('Textos, enlaces, imágenes y listas', 'PRACTICA', 25, 'Los elementos que usarás en casi todas las páginas.', """
## Ejemplo
{{codigo:02_contenido.html}}

![Resultado en el navegador](/img-cursos/web/02_contenido.png)

## Títulos
De `<h1>` a `<h6>`, por importancia. Usa **un solo** `<h1>` por página y no saltes niveles: después de un `<h2>` viene un `<h3>`, no un `<h4>`. Elígelos por la estructura, no por el tamaño de letra (eso lo decide CSS).

## Enlaces
`<a href="destino">texto</a>`. El destino puede ser otra página del sitio (`cursos.html`), una dirección externa (`https://…`) o una sección (`#temario`). `target="_blank"` abre otra pestaña; acompáñalo con `rel="noopener"` por seguridad.

## Imágenes
`<img src="montana.svg" alt="…">`. El **alt** describe la imagen para quien no la ve (lectores de pantalla, imagen que no cargó). Si la imagen es solo decorativa, usa `alt=""`.

## Listas
- `<ul>`: lista sin orden (viñetas).
- `<ol>`: lista numerada, cuando el orden importa.
- `<li>`: cada elemento de cualquiera de las dos.

## Ejercicio
Haz una página con tus tres películas favoritas en una lista numerada, cada una con un enlace a su ficha y una imagen con su `alt`.
""", ['html']),
        L('Tablas y formularios', 'PRACTICA', 30, 'Datos en filas y columnas, y campos para que el usuario escriba.', """
## Ejemplo
{{codigo:03_formulario.html}}

![Tabla y formulario sin estilos](/img-cursos/web/03_formulario.png)

## Tablas
- `<table>` contiene `<thead>` (encabezados) y `<tbody>` (datos).
- `<tr>` es una fila; `<th>` una celda de encabezado y `<td>` una celda de datos.
- Usa tablas solo para **datos tabulares**, nunca para acomodar el diseño de la página.

## Formularios
- `<label for="nombre">` se asocia con el campo de `id="nombre"`: al tocar la etiqueta se activa el campo y los lectores de pantalla leen su nombre.
- Tipos de `<input>`: `text`, `email`, `password`, `number`, `date`, `checkbox`, `radio`… En el celular, `email` muestra un teclado con @.
- `<select>` con `<option>` para elegir de una lista.
- **Validación del navegador**: `required` (obligatorio), `minlength`, `min`, `max`, `pattern`. Al pulsar Enviar, el navegador avisa si algo falta.

> La validación del navegador ayuda a la persona, pero no protege al servidor: él debe volver a validar todo lo que recibe.

## Ejercicio
Agrega al formulario un campo de fecha de nacimiento y un grupo de botones `radio` para elegir el turno (mañana o noche).
""", ['tablas', 'form']),
        L('HTML semántico y accesible', 'PRACTICA', 25, 'Etiquetas con significado: mejor para buscadores y para todas las personas.', """
## Ejemplo
{{codigo:04_semantico.html}}

![La estructura semántica](/img-cursos/web/04_semantico.png)

## Etiquetas con significado
En lugar de llenar la página de `<div>`, HTML ofrece etiquetas que dicen **qué es** cada parte:
- `<header>`: la cabecera; `<nav>`: la navegación principal.
- `<main>`: el contenido principal (uno por página).
- `<article>`: un contenido que tiene sentido por sí solo (una receta, una noticia).
- `<aside>`: contenido relacionado pero secundario.
- `<footer>`: el pie.
- `<figure>` y `<figcaption>`: una imagen con su descripción; `<time datetime="…">`: una fecha que las máquinas entienden.

## Por qué importa
- Los **lectores de pantalla** permiten saltar directamente al `<main>` o al `<nav>`.
- Los **buscadores** entienden mejor qué es importante.
- Tu código es más fácil de leer.

## Lista rápida de accesibilidad
- Todo `<img>` con `alt`.
- Cada campo con su `<label>`.
- Textos de enlace que se entienden solos («Ver el temario», no «clic aquí»).
- Buen contraste entre texto y fondo.
- Que todo se pueda usar con el teclado (Tab y Enter).

## Ejercicio
Toma la página de la lección anterior y reorganízala con `header`, `main` y `footer`. Recórrela solo con la tecla Tab.
""", ['elementos']),
    ]),
    ('CSS: el diseño', [
        L('Selectores, cascada y especificidad', 'PRACTICA', 30, 'A qué elementos se aplica cada regla y cuál gana.', """
## Ejemplo
{{codigo:05_estilos.html}}

![Cada regla aplicada a su selector](/img-cursos/web/05_estilos.png)

## Una regla de CSS
`selector { propiedad: valor; }`. El CSS puede ir dentro de `<style>` (como aquí, para tener todo en un archivo) o, lo más común, en un archivo aparte enlazado con `<link rel="stylesheet" href="estilos.css">`.

## Selectores
- **Etiqueta** `p`: todos los párrafos.
- **Clase** `.aviso`: los elementos con `class="aviso"`. Es el más usado: un elemento puede tener varias clases.
- **Id** `#titulo`: el único elemento con ese id. Úsalo poco para estilos.
- **Descendiente** `nav a`: enlaces dentro de un `nav`.
- **Pseudoclase** `a:hover`: cuando el puntero está encima. Otras: `:focus`, `:first-child`.

## La cascada y la especificidad
Cuando dos reglas chocan, gana:
1. La más **específica**: un id gana a una clase y una clase a una etiqueta.
2. Si tienen la misma especificidad, la que está **más abajo**. Por eso los párrafos del ejemplo quedan en 18 px.

Algunas propiedades, como el color y la fuente, se **heredan**: un `<strong>` dentro de un párrafo toma su color.

> Evita `!important`: rompe la cascada y obliga a escribir más `!important` para corregirlo.

## Ejercicio
Agrega la clase `exito` (fondo verde claro y borde verde) y aplícala a un párrafo nuevo.
""", ['selectores']),
        L('El modelo de caja', 'PRACTICA', 25, 'Contenido, relleno, borde y margen: cuánto mide de verdad un elemento.', """
## Ejemplo
{{codigo:06_caja.html}}

![Dos cajas con el mismo width](/img-cursos/web/06_caja.png)

**Lo que mide cada caja según JavaScript (consola):**
{{salida:06_caja.html}}

## Las cuatro capas
Todo elemento es una caja con:
1. **Contenido** (`width` y `height`).
2. **Relleno** (`padding`): espacio entre el contenido y el borde. Toma el color de fondo.
3. **Borde** (`border`).
4. **Margen** (`margin`): espacio exterior, transparente, que separa de los demás.

## box-sizing
Por omisión, `width` mide solo el contenido: la primera caja ocupa 260 + 20 + 20 de relleno + 6 + 6 de borde = **312 px**. Con `box-sizing: border-box` el ancho incluye relleno y borde: la segunda mide exactamente **260 px**. Por eso muchos proyectos empiezan con:
`* { box-sizing: border-box; }`

## Abreviaturas
`margin: 10px 20px;` = 10 arriba y abajo, 20 a los lados. Con cuatro valores van en sentido horario: arriba, derecha, abajo, izquierda.

## Ejercicio
Abre el ejemplo, pulsa F12 y selecciona una caja: la pestaña *Calculado* dibuja sus cuatro capas con sus medidas.
""", ['caja']),
        L('Flexbox: alinear en una dirección', 'PRACTICA', 30, 'Barras de navegación y filas de tarjetas que se acomodan solas.', """
## Ejemplo
{{codigo:07_flex.html}}

![Barra con Flexbox y tarjetas que se reparten el ancho](/img-cursos/web/07_flex.png)

## El contenedor flexible
Con `display: flex`, los hijos se colocan en fila (el **eje principal**) y el contenedor decide cómo repartirlos:
- `justify-content`: en el eje principal: `flex-start`, `center`, `space-between` (extremos y espacio en medio), `space-around`.
- `align-items`: en el eje cruzado (vertical en una fila): `center`, `flex-start`, `stretch`.
- `gap`: espacio entre los hijos, sin márgenes.
- `flex-direction: column`: cambia la fila por columna.
- `flex-wrap: wrap`: si no caben, pasan a la línea siguiente.

## Los hijos
`flex: 1 1 180px` significa: puede **crecer** (1), puede **encogerse** (1) y su tamaño base es **180 px**. Con `flex-wrap`, cuando la pantalla es angosta cada tarjeta baja a su propia línea.

## Centrar algo (por fin fácil)
`display: flex; justify-content: center; align-items: center;` centra el contenido en las dos direcciones.

## Ejercicio
Agrega una cuarta tarjeta y achica la ventana del navegador: observa cómo se reacomodan.
""", ['flex']),
        L('Grid y diseño adaptable', 'PRACTICA', 30, 'Diseños en dos dimensiones que cambian según el tamaño de la pantalla.', """
## Ejemplo
{{codigo:08_grid.html}}

![En una pantalla ancha: menú al costado](/img-cursos/web/08_grid.png)

![En el celular (380 px): una sola columna](/img-cursos/web/08_grid_movil.png)

## Grid
Flexbox ordena en **una** dirección; **Grid** ordena en filas y columnas a la vez:
- `grid-template-columns: 200px 1fr`: dos columnas, una fija de 200 px y otra que toma el espacio restante (`fr` = fracción).
- `grid-template-areas`: dibuja el diseño con nombres y cada parte se coloca con `grid-area`.
- `gap`: espacio entre celdas.

## Diseño adaptable (responsive)
Una **media query** aplica reglas solo cuando se cumple una condición:
`@media (max-width: 600px) { … }` = «si la pantalla mide 600 px o menos». Aquí cambia a una sola columna. Recuerda la etiqueta `viewport` del `<head>`: sin ella, el celular simula una pantalla ancha y la media query no se activa.

> Estrategia *mobile first*: escribe primero los estilos del celular y usa `min-width` para agregar columnas en pantallas grandes.

## ¿Flexbox o Grid?
- Flexbox: una fila o columna de elementos (menús, botones, tarjetas).
- Grid: la estructura general de la página o una cuadrícula.
Se combinan sin problema.

## Ejercicio
Agrega un `aside` a la derecha del contenido en pantallas anchas, que pase al final en el celular.
""", ['grid', 'media']),
    ]),
    ('JavaScript: lo esencial', [
        L('Variables, tipos y operadores', 'PRACTICA', 25, 'Guardar datos, conocer sus tipos y compararlos bien.', """
## Ejemplo (se ejecuta con Node.js o en la consola del navegador)
{{codigo:09_variables.js}}

**Salida:**
{{salida:09_variables.js}}

## Variables
- `const`: no se puede volver a asignar. Úsala por omisión.
- `let`: cuando el valor cambia.
- `var`: forma antigua, con reglas confusas; evítala.

## Tipos
`string` (texto), `number` (enteros y decimales son el mismo tipo), `boolean`, `undefined` (sin valor asignado), `null` (vacío a propósito), además de objetos y arreglos. `typeof null` devuelve `"object"`: es un error histórico del lenguaje que se mantiene por compatibilidad.

## Plantillas de texto
Un texto entre comillas invertidas puede insertar valores con `${…}`, como en la tercera línea del ejemplo. `toFixed(2)` deja dos decimales.

## Compara siempre con ===
`==` convierte los tipos antes de comparar: `'5' == 5` es `true`. `===` compara valor **y** tipo: `'5' === 5` es `false`. Usa `===` y `!==`.

## Conversiones
`Number('12')` convierte a número; `'12' + 1` da `'121'` porque `+` con un texto concatena. `Number('abc')` da `NaN` (*Not a Number*).

## Ejercicio
Declara el precio y la cantidad de un producto y muestra el total con dos decimales en una plantilla de texto.
""", ['tipos']),
        L('Funciones, decisiones y ciclos', 'PRACTICA', 25, 'Agrupar instrucciones y controlar el flujo.', """
## Ejemplo
{{codigo:10_funciones.js}}

**Salida:**
{{salida:10_funciones.js}}

## Funciones
- Declarada: `function promedio(a, b) { return (a + b) / 2; }`
- Flecha: `const esAprobado = (nota) => nota >= 11;` Con una sola expresión, el valor se devuelve sin escribir `return`.
Las funciones son valores: se guardan en variables y se pasan a otras funciones (lo verás con los arreglos y los eventos).

## Decisiones
`if`, `else if` y `else` funcionan como en Java. Un `return` temprano evita anidar condiciones, como en `calificar`.

## Ciclos
- `for (let i = 1; i <= 5; i++)`: con contador.
- `for (const nota of notas)`: recorre los valores de un arreglo.
- `while (condición)`: mientras se cumpla.

## Ejercicio
Escribe una función que reciba un año y devuelva si es bisiesto, y pruébala con 1900, 2000 y 2024.
""", ['funciones']),
        L('Arreglos, objetos y JSON', 'PRACTICA', 30, 'Colecciones de datos y el formato con que viajan por la web.', """
## Ejemplo
{{codigo:11_arreglos.js}}

**Salida:**
{{salida:11_arreglos.js}}

## Métodos de los arreglos
Reciben una función y la aplican a cada elemento:
- `filter`: los que cumplen una condición.
- `map`: un arreglo nuevo con cada elemento transformado.
- `reduce`: combina todos en un solo valor (una suma, el mayor…).
- `some` / `every`: ¿alguno o todos cumplen?
- `sort((a, b) => a - b)`: ordena números. Sin la función ordena como textos (10 antes que 9). `sort` modifica el arreglo; por eso se copia antes con `[...notas]`.

## Objetos
Agrupan datos con nombre: `{ nombre: 'Luis', nota: 15 }`. Se leen con `alumno.nombre`. La **desestructuración** `const { nombre, nota } = alumno;` saca varios datos de una vez.

## JSON
Es el formato de texto con que los programas intercambian datos (lo usan casi todas las API):
- `JSON.stringify(objeto)`: objeto a texto.
- `JSON.parse(texto)`: texto a objeto.
En JSON las claves van siempre entre comillas dobles.

## Ejercicio
Con el arreglo `alumnos`, obtén los nombres de los aprobados ordenados alfabéticamente.
""", ['array']),
    ]),
    ('JavaScript en el navegador', [
        L('El DOM: leer y cambiar la página', 'PRACTICA', 30, 'JavaScript ve la página como un árbol de objetos.', """
## Ejemplo
{{codigo:12_dom.html}}

**Consola:**
{{salida:12_dom.html}}

![La página después de ejecutar el script](/img-cursos/web/12_dom.png)

## Qué es el DOM
El navegador convierte el HTML en un árbol de objetos, el **DOM** (Document Object Model). JavaScript lo lee y lo modifica, y el navegador redibuja la página al instante.

## Buscar elementos
- `document.querySelector('#titulo')`: el primero que coincide con un selector de CSS.
- `document.querySelectorAll('.tarjeta')`: todos.
- `document.getElementById('lista')`: por id.

## Cambiarlos
- `textContent`: el texto. Úsalo para mostrar datos del usuario: nunca se interpreta como HTML.
- `classList.add / remove / toggle`: cambia clases (y así, estilos).
- `createElement` + `append`: crea y agrega elementos.

> Evita `innerHTML` con datos que escribe el usuario: si alguien escribe `<script>`, el navegador lo interpretaría. Es la puerta de los ataques XSS.

## ¿Dónde va el script?
Al final del `<body>` (como aquí) o en el `<head>` con `defer`: así el HTML ya existe cuando el script lo busca.

## Ejercicio
Agrega un botón que, al pulsarlo, ordene alfabéticamente los elementos de la lista.
""", ['dom']),
        L('Eventos y formularios', 'PRACTICA', 30, 'Responder a clics y validar antes de enviar.', """
## Ejemplo
{{codigo:13_eventos.html}}

**Consola** (se pulsó tres veces el botón, se envió el formulario vacío y luego con un correo):
{{salida:13_eventos.html}}

![El estado final de la página](/img-cursos/web/13_eventos.png)

## addEventListener
`elemento.addEventListener('click', funcion)` ejecuta la función cada vez que ocurre el evento. Eventos comunes: `click`, `input` (cada vez que cambia un campo), `change`, `submit`, `keydown`.

## El objeto evento
La función recibe un objeto con información del evento. En un formulario, `evento.preventDefault()` evita que el navegador envíe y recargue la página, para validar y responder con JavaScript.

## Validar con JavaScript
Lee el valor con `.value`, límpialo con `.trim()` y muestra el resultado en la página con `textContent`, cambiando una clase para el color. El atributo `novalidate` del formulario desactiva la validación del navegador para mostrar mensajes propios.

## Ejercicio
Agrega un botón «Restar 1» que no permita bajar de 0, y desactívalo (`disabled = true`) cuando el contador llegue a 0.
""", ['eventos']),
        L('Pedir datos con fetch', 'PRACTICA', 30, 'Traer datos de un servidor sin recargar la página.', """
## Los datos (cursos.json)
{{codigo:cursos.json}}

## Ejemplo
{{codigo:14_fetch.html}}

**Consola:**
{{salida:14_fetch.html}}

![La lista construida con los datos recibidos](/img-cursos/web/14_fetch.png)

## fetch, async y await
- `fetch(url)` pide un recurso y devuelve una **promesa**: un valor que llegará después.
- `await` espera esa promesa sin congelar la página; solo se usa dentro de una función `async`.
- `respuesta.json()` convierte el cuerpo de la respuesta (texto JSON) en objetos.

## Manejo de errores
- Si no hay conexión, `fetch` **lanza** un error: se atrapa con `try … catch`.
- Si el servidor responde 404 o 500, `fetch` **no** lanza error: hay que revisar `respuesta.ok`. La consola muestra que `no-existe.json` respondió 404 con `ok = false`; la línea «Failed to load resource» la escribe el propio navegador.

> Abre este ejemplo con un servidor local (por ejemplo, Live Server): con doble clic el navegador bloquea `fetch` a archivos locales.

## Ejercicio
Agrega a cursos.json un campo `nivel` y muestra solo los cursos de nivel básico usando `filter`.
""", ['fetch']),
    ]),
    ('Proyecto final', [
        L('Proyecto final: lista de tareas', 'PRACTICA', 60, 'Una aplicación completa con HTML, CSS y JavaScript que recuerda los datos.', """
## Qué construyes
Una lista de tareas en la que se puede agregar, marcar como hecha y borrar, que **recuerda** las tareas aunque se cierre el navegador.

## La solución
{{codigo:15_tareas.html}}

![Tres tareas agregadas, una marcada y otra borrada](/img-cursos/web/15_tareas.png)

## Cómo está hecha
- **Estado**: el arreglo `tareas` es la única fuente de verdad. Cada acción cambia el arreglo, lo guarda y llama a `dibujar()`, que reconstruye la lista desde cero. Es la misma idea que usa React.
- **localStorage**: guarda texto en el navegador, por sitio. Por eso las tareas se guardan con `JSON.stringify` y se leen con `JSON.parse`. El operador `??` da `'[]'` la primera vez, cuando todavía no hay nada guardado.
- **Seguridad**: el texto de la tarea se muestra con `textContent`, así que escribir `<b>hola</b>` muestra esas letras tal cual.
- **Accesibilidad**: el campo y cada casilla tienen su etiqueta (`aria-label`).
- **Diseño**: Flexbox en el formulario y en cada fila; `box-sizing: border-box` en todo.

## Mejóralo
- Un filtro con tres botones: todas, pendientes y hechas.
- Editar una tarea con doble clic.
- Un botón para borrar todas las hechas.

¡Felicitaciones por llegar al final! Rinde la evaluación final para obtener tu certificado.
""", ['storage']),
    ]),
]

O, V, R = 'OPCION_MULTIPLE', 'VERDADERO_FALSO', 'RESPUESTA_CORTA'
VF = lambda verdad: [('Verdadero', verdad), ('Falso', not verdad)]  # noqa: E731

CUESTIONARIOS = [
    [P(O, '¿Qué capa se encarga del contenido y su estructura?', [('HTML', True), ('CSS', False), ('JavaScript', False), ('HTTP', False)]),
     P(O, '¿Qué significa el código de respuesta 404?', [('El recurso no existe', True), ('Todo salió bien', False), ('Error del servidor', False), ('Falta iniciar sesión', False)]),
     P(V, 'La etiqueta meta viewport hace que el celular use el ancho real de su pantalla.', VF(True)),
     P(R, '¿Qué tecla abre las herramientas del navegador? Escribe solo su nombre.', 'F12')],
    [P(O, '¿Para qué sirve el atributo alt de una imagen?', [('Describirla para quien no puede verla', True), ('Cambiar su tamaño', False), ('Hacerla un enlace', False), ('Darle un borde', False)]),
     P(O, '¿Qué etiqueta crea una lista numerada?', [('ol', True), ('ul', False), ('li', False), ('nl', False)]),
     P(V, 'Las tablas son una buena forma de acomodar el diseño de toda la página.', VF(False)),
     P(O, '¿Qué etiqueta indica el contenido principal de la página?', [('main', True), ('section', False), ('div', False), ('body', False)]),
     P(R, '¿Qué atributo de un input lo vuelve obligatorio? Escribe solo la palabra.', 'required')],
    [P(O, '¿Qué selector gana si chocan: #titulo o .titulo?', [('#titulo', True), ('.titulo', False), ('El que está más arriba', False), ('Ninguno', False)]),
     P(O, 'Con box-sizing: content-box, width 200px, padding 10px y border 5px, ¿cuánto mide de ancho?', [('230 px', True), ('200 px', False), ('215 px', False), ('210 px', False)]),
     P(O, '¿Qué propiedad de Flexbox reparte los elementos a lo largo del eje principal?', [('justify-content', True), ('align-items', False), ('flex-wrap', False), ('gap', False)]),
     P(V, 'Una media query con max-width: 600px se aplica en pantallas de 600 px o menos.', VF(True)),
     P(R, '¿Qué unidad de Grid representa una fracción del espacio disponible?', 'fr')],
    [P(O, '¿Qué devuelve \'5\' === 5?', [('false', True), ('true', False), ('5', False), ('Da error', False)]),
     P(O, '¿Qué palabra conviene usar por omisión para declarar una variable?', [('const', True), ('var', False), ('let', False), ('def', False)]),
     P(O, '¿Qué método devuelve solo los elementos que cumplen una condición?', [('filter', True), ('map', False), ('reduce', False), ('sort', False)]),
     P(V, 'JSON.parse convierte un texto JSON en un objeto.', VF(True))],
    [P(O, '¿Qué propiedad muestra texto del usuario sin interpretarlo como HTML?', [('textContent', True), ('innerHTML', False), ('outerHTML', False), ('value', False)]),
     P(O, '¿Qué evita que un formulario recargue la página al enviarse?', [('evento.preventDefault()', True), ('return false en el HTML', False), ('evento.stop()', False), ('form.cancel()', False)]),
     P(V, 'fetch lanza un error cuando el servidor responde 404.', VF(False)),
     P(R, '¿Qué palabra espera una promesa dentro de una función async?', 'await')],
    [P(O, '¿Dónde guarda la lista de tareas sus datos?', [('En localStorage, convertidos a JSON', True), ('En una base de datos MySQL', False), ('En una cookie del servidor', False), ('En el archivo HTML', False)]),
     P(V, 'localStorage solo guarda texto, por eso se usa JSON.stringify.', VF(True)),
     P(O, '¿Qué hace la función dibujar() del proyecto?', [('Reconstruye la lista a partir del arreglo tareas', True), ('Guarda en el servidor', False), ('Borra todas las tareas', False), ('Valida el correo', False)])],
]

FINAL = [
    P(O, '¿Qué protocolo cifra la comunicación entre navegador y servidor?', [('HTTPS', True), ('HTTP', False), ('DNS', False), ('HTML', False)]),
    P(O, '¿Cuántos h1 conviene usar por página?', [('Uno', True), ('Uno por sección', False), ('Todos los que se quiera', False), ('Ninguno', False)]),
    P(V, 'Un label con for="correo" se asocia al campo con id="correo".', VF(True)),
    P(O, '¿Qué selector aplica a los elementos con class="aviso"?', [('.aviso', True), ('#aviso', False), ('aviso', False), ('*aviso', False)]),
    P(O, '¿Qué hace box-sizing: border-box?', [('Incluye relleno y borde dentro del width', True), ('Agrega un borde', False), ('Quita el margen', False), ('Centra la caja', False)]),
    P(O, '¿Qué conviene usar para la estructura general de una página en filas y columnas?', [('Grid', True), ('Tablas', False), ('Solo márgenes', False), ('position absolute en todo', False)]),
    P(R, '¿Qué palabra de CSS define reglas que se aplican solo bajo una condición, como el ancho de pantalla? Escribe @ y la palabra.', '@media'),
    P(O, '¿Qué devuelve [3, 10, 2].map(n => n * 2)?', [('[6, 20, 4]', True), ('[3, 10, 2]', False), ('30', False), ('[2, 3, 10]', False)]),
    P(V, '\'12\' + 1 da 13 en JavaScript.', VF(False)),
    P(O, '¿Qué método busca el primer elemento que coincide con un selector de CSS?', [('document.querySelector', True), ('document.find', False), ('document.select', False), ('document.css', False)]),
    P(O, '¿Por qué es peligroso usar innerHTML con texto que escribe el usuario?', [('Porque el navegador podría ejecutar código inyectado', True), ('Porque es más lento', False), ('Porque no muestra tildes', False), ('No es peligroso', False)]),
    P(V, 'Para saber si fetch obtuvo un 404 hay que revisar respuesta.ok.', VF(True)),
]

ANUNCIO = ('¡Bienvenida y bienvenido al curso de desarrollo web!',
           'Descarga el ZIP con todos los ejemplos desde la lección «Prepara tu entorno» y ábrelo en Visual Studio '
           'Code. Cada lección muestra cómo se ve el ejemplo en el navegador: si el tuyo se ve distinto, compara el '
           'código línea por línea o pregúntale a Koda.')
