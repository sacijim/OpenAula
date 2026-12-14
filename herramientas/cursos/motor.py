"""
Motor que convierte la definición de un curso (java.py, mysql.py…) en SQL, apuntes en PDF y código en ZIP.

- {{codigo:Archivo}} inserta el archivo del curso línea por línea como bloque de código.
- {{salida:Archivo}} inserta su salida REAL, que el script del curso guardó en salidas/Archivo.txt.
- Los videos de YouTube se insertan en la lección (no se generan) y se verificaron con el oEmbed de YouTube.
"""
import base64
import json
import re
import uuid
import zipfile
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
INFO_VIDEOS = json.loads((Path(__file__).resolve().parent / 'videos.json').read_text(encoding='utf-8'))
DESCARGAS = RAIZ.parent / 'database' / 'materiales_curso'
# Imágenes de las lecciones: archivos estáticos del frontend, servidos en /img-cursos/.
PUBLICO = RAIZ.parent / 'frontend' / 'public'
CORREO_EQUIPO = 'equipo@openaula.cieker.xyz'


def url_video(vid):
    return f'https://www.youtube.com/watch?v={vid}'


def q(texto):
    """Literal de texto para MySQL: comillas dobladas y saltos de línea como \\n."""
    if texto is None:
        return 'NULL'
    return "'" + str(texto).replace('\\', '\\\\').replace("'", "''").replace('\n', '\\n') + "'"


def como_codigo(texto):
    """Bloque cercado con ```: el formato de las lecciones lo muestra tal cual (también comillas invertidas)."""
    lineas = texto.replace('\r', '').rstrip('\n').split('\n')
    if any(linea.strip() == '```' for linea in lineas):
        raise ValueError('Un archivo de ejemplo contiene una línea ```')
    return '```\n' + '\n'.join(lineas) + '\n```' 


def archivo_programa(curso, nombre):
    ruta = curso.PROGRAMAS / nombre
    return ruta if ruta.is_file() else curso.PROGRAMAS / (nombre + curso.EXTENSION)


def expandir(curso, contenido):
    def reemplazo(m):
        tipo, nombre = m.group(1), m.group(2)
        if tipo == 'codigo':
            return como_codigo(archivo_programa(curso, nombre).read_text(encoding='utf-8'))
        salida = curso.PROGRAMAS / 'salidas' / (Path(nombre).stem + '.txt')
        if not salida.exists():
            raise SystemExit(f'Falta {salida}: ejecuta primero el script del curso «{curso.TITULO}»')
        return como_codigo(salida.read_text(encoding='utf-8').strip('\n'))
    return re.sub(r'\{\{(codigo|salida):([\w.\-/]+)\}\}', reemplazo, contenido)


def titulos_de(contenido):
    """Posiciones (en caracteres) de las líneas «## …» que no están dentro de un bloque de código."""
    posiciones, dentro, pos = [], False, 0
    for linea in contenido.split('\n'):
        if linea.strip() == '```':
            dentro = not dentro
        elif not dentro and linea.startswith('## '):
            posiciones.append(pos)
        pos += len(linea) + 1
    return posiciones


def linea_video(vid, complementario=False):
    titulo, canal = INFO_VIDEOS[vid]
    return f"@video({url_video(vid)}) {'Video complementario' if complementario else 'Video'}: «{titulo}», de {canal}"


def intercalar(curso, leccion, contenido):
    """Pone los videos entre los párrafos: el principal después de la primera sección del texto y los
    complementarios antes de la última (el ejercicio o el cierre). Así la lección alterna lectura y video."""
    video = curso.VIDEOS.get(leccion['titulo'])
    if not video:
        return contenido
    principal, extras = video
    pos = titulos_de(contenido)
    if extras:
        # Cada complementario cierra una sección distinta (desde la tercera): va justo antes del título siguiente,
        # repartidos a lo largo del texto; si hay más videos que secciones, los que sobran se juntan antes de la última.
        huecos = pos[3:] or (pos[-1:] if len(pos) >= 3 else [])
        destino = {}
        for i, vid in enumerate(extras):
            if huecos:
                k = min(len(huecos) - 1, round((i + 1) * len(huecos) / len(extras)) - 1)
                destino.setdefault(huecos[max(k, 0)], []).append(vid)
            else:
                destino.setdefault(None, []).append(vid)
        if None in destino:
            contenido = contenido.rstrip('\n') + '\n\n' + '\n\n'.join(linea_video(v, True) for v in destino.pop(None))
        for p in sorted(destino, reverse=True):
            contenido = contenido[:p] + '\n\n'.join(linea_video(v, True) for v in destino[p]) + '\n\n' + contenido[p:]
    if len(pos) >= 2:
        contenido = contenido[:pos[1]] + linea_video(principal) + '\n\n' + contenido[pos[1]:]
    else:
        contenido = linea_video(principal) + '\n\n' + contenido
    return contenido


def contenido_final(curso, leccion):
    return intercalar(curso, leccion, expandir(curso, leccion['contenido']))


def programas_de(contenido):
    return list(dict.fromkeys(re.findall(r'\{\{codigo:([\w.\-/]+)\}\}', contenido)))


# ---------------------------------------------------------------------------------------------
# Apuntes en PDF: el mismo formato que muestra la plataforma (componentes/Formato.jsx) pasado a HTML.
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
    bloques, actual = [], None

    def cerrar():
        nonlocal actual
        if actual:
            bloques.append(actual)
        actual = None
    cerco = None
    for linea in texto.split('\n'):
        t = linea.rstrip()
        if t.strip() == '```':
            if cerco is not None:
                bloques.append(('cercado', cerco))
                cerco = None
            else:
                cerrar()
                cerco = []
            continue
        if cerco is not None:
            cerco.append(linea)
            continue
        if not t.strip():
            cerrar()
            continue
        if m := re.match(r'^!\[([^\]]*)\]\((/img-cursos/[\w\-./]+)\)$', t.strip()):
            cerrar()
            bloques.append(('imagen', [m[1], m[2]]))
            continue
        if m := re.match(r'^@video\((\S+)\)\s*(.*)$', t.strip()):
            cerrar()
            bloques.append(('video', [m[1], m[2]]))
            continue
        if m := re.match(r'^(#{1,2})\s+(.*)$', t):
            cerrar()
            bloques.append(('h3' if len(m[1]) == 1 else 'h4', [m[2]]))
            continue
        for tipo, patron in (('ul', r'^\s*[-*]\s+(.*)$'), ('ol', r'^\s*\d+[.)]\s+(.*)$'), ('codigo', r'^`([^`]*)`$'), ('cita', r'^>\s?(.*)$')):
            if m := re.match(patron, t):
                if not actual or actual[0] != tipo:
                    cerrar()
                    actual = (tipo, [])
                actual[1].append(m[1])
                break
        else:
            if not actual or actual[0] != 'p':
                cerrar()
                actual = ('p', [])
            actual[1].append(t)
    cerrar()
    out = []
    for tipo, ls in bloques:
        if tipo in ('h3', 'h4'):
            out.append(f'<{tipo}>{en_linea(ls[0])}</{tipo}>')
        elif tipo in ('ul', 'ol'):
            out.append(f'<{tipo}>' + ''.join(f'<li>{en_linea(x)}</li>' for x in ls) + f'</{tipo}>')
        elif tipo == 'imagen':
            datos = base64.b64encode((PUBLICO / ls[1].lstrip('/')).read_bytes()).decode()
            out.append(f'<figure><img src="data:image/png;base64,{datos}" style="max-width:100%;border:1px solid #ccc">'
                       f'<figcaption style="font-size:9pt;color:#566a5e">{html_escape(ls[0])}</figcaption></figure>')
        elif tipo == 'video':
            out.append(f'<p class="video">{html_escape(ls[1] or "Video de la lección")} (YouTube): {html_escape(ls[0])}</p>')
        elif tipo == 'cercado':
            out.append('<pre>' + html_escape('\n'.join(ls)) + '</pre>')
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


def nombre_interno(curso, archivo):
    """Nombre estable en el servidor: el mismo en cada ejecución, así se reemplaza el archivo anterior."""
    return f"{uuid.uuid5(uuid.NAMESPACE_URL, f'openaula/curso-{curso.CLAVE}/' + archivo)}{Path(archivo).suffix}"


def escribir_zip(curso, destino, programas, carpeta):
    with zipfile.ZipFile(destino, 'w', zipfile.ZIP_DEFLATED) as z:
        for prog in programas:
            ruta = archivo_programa(curso, prog)
            # Un proyecto (Maven, por ejemplo) necesita sus carpetas; los ejemplos sueltos van planos.
            z.write(ruta, f'{carpeta}/{prog}' if getattr(curso, 'ZIP_RUTAS', False) else f'{carpeta}/{ruta.name}')
            entrada = ruta.with_suffix('.entrada')
            if entrada.exists():
                z.write(entrada, f'{carpeta}/{ruta.stem}.entrada.txt')
        for extra in getattr(curso, 'EXTRAS_ZIP', []):
            if f'{carpeta}/{extra}' not in z.namelist():
                z.write(curso.PROGRAMAS / extra, f'{carpeta}/{extra}')


def generar_descargas(curso, pagina):
    """PDF y ZIP de cada lección. Devuelve {título de lección: [(nombre, descripción, archivo, original, MIME)]}."""
    resultado, todos, n = {}, [], 0
    for s, (seccion, ls) in enumerate(curso.SECCIONES, 1):
        for leccion in ls:
            n += 1
            archivos = []
            # Los videos ya van entre los párrafos (intercalar): en el PDF aparecen como enlace en su lugar.
            html = (f'<html><head><meta charset="utf-8"><style>{ESTILO_PDF}</style></head><body>'
                    f'<header><small>{html_escape(curso.TITULO)} · Módulo {s}: {html_escape(seccion)}</small>'
                    f'<h1>{html_escape(leccion["titulo"])}</h1><small>{html_escape(leccion["descripcion"])}</small></header>'
                    f'{a_html(contenido_final(curso, leccion))}</body></html>')
            nombre_pdf = f'{n:02d}-apuntes.pdf'
            pagina.set_content(html)
            pagina.pdf(path=str(DESCARGAS / nombre_interno(curso, nombre_pdf)), format='A4', print_background=True,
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
                escribir_zip(curso, DESCARGAS / nombre_interno(curso, nombre_zip), programas, f'leccion-{n:02d}')
                archivos.append(('Código de la lección (ZIP)', curso.DESCRIPCION_ZIP if hasattr(curso, 'DESCRIPCION_ZIP')
                                 else 'Los archivos de los ejemplos, listos para abrir',
                                 nombre_zip, f'Leccion-{n:02d}-codigo.zip', 'application/zip'))
            resultado[leccion['titulo']] = archivos
    leccion_zip, original_zip = curso.ZIP_COMPLETO
    if hasattr(curso, 'PROYECTO'):
        # Todo el proyecto, tal como se abre en NetBeans (sin lo que genera la compilación)
        todos = [r.relative_to(curso.PROGRAMAS).as_posix() for r in sorted((curso.PROGRAMAS / curso.PROYECTO).rglob('*'))
                 if r.is_file() and 'target' not in r.relative_to(curso.PROGRAMAS).parts and r.name != '.env']
    escribir_zip(curso, DESCARGAS / nombre_interno(curso, 'curso-completo.zip'), list(dict.fromkeys(todos)), curso.CARPETA_ZIP)
    resultado[leccion_zip].append(('Código completo del curso (ZIP)', 'Todos los archivos de los ejemplos del curso, en una sola carpeta',
                                   'curso-completo.zip', original_zip, 'application/zip'))
    return resultado


# ---------------------------------------------------------------------------------------------
# SQL
# ---------------------------------------------------------------------------------------------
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


def sql_curso(curso, descargas):
    """SQL de un curso. Reemplaza una versión anterior solo si nadie se ha matriculado todavía."""
    assert len(curso.CUESTIONARIOS) == len(curso.SECCIONES), curso.TITULO
    titulos = {l['titulo'] for _, ls in curso.SECCIONES for l in ls}
    assert all(t in titulos for t in curso.VIDEOS), f'VIDEOS con un título que no existe en {curso.TITULO}'
    assert all(v in INFO_VIDEOS for p, extra in curso.VIDEOS.values() for v in [p, *extra]), 'Video sin verificar'
    lecciones = [leccion for _, ls in curso.SECCIONES for leccion in ls]
    minutos = sum(leccion['minutos'] for leccion in lecciones) + 10 * len(curso.CUESTIONARIOS) + 45
    c = curso.CURSO
    out = [
        f'-- ============ Curso «{curso.TITULO}» ============',
        f'SET @categoria = (SELECT id FROM categorias WHERE nombre = {q(curso.CATEGORIA)});',
        f'DELETE FROM cursos WHERE titulo = {q(curso.TITULO)} AND instructor_id = @equipo',
        '  AND NOT EXISTS (SELECT 1 FROM matriculas m WHERE m.curso_id = cursos.id);',
        f'SET @ya = (SELECT COUNT(*) FROM cursos WHERE titulo = {q(curso.TITULO)});',
        'INSERT INTO cursos (titulo, descripcion, objetivos, requisitos, publico_objetivo, nivel, duracion_min,',
        '                    estado, destacado, etiquetas, categoria_id, instructor_id, publicado_en, precio)',
        f"SELECT {q(curso.TITULO)}, {q(c['descripcion'])}, {q(c['objetivos'])},",
        f"       {q(c['requisitos'])}, {q(c['publico'])}, {q(curso.NIVEL)}, {minutos},",
        f"       'PUBLICADO', {'TRUE' if curso.DESTACADO else 'FALSE'}, {q(c['etiquetas'])}, @categoria, @equipo, NOW(), "
        f"{curso.PRECIO} FROM DUAL WHERE @ya = 0;",
        f'SET @curso = (SELECT id FROM cursos WHERE titulo = {q(curso.TITULO)});',
        # Curso con estudiantes (no se reemplaza): sus etiquetas se actualizan igual.
        f"UPDATE cursos SET etiquetas = {q(c['etiquetas'].replace(',', ', '))} WHERE id = @curso AND @ya = 1;",
        '',
    ]
    for n, ((titulo, ls), cuestionario) in enumerate(zip(curso.SECCIONES, curso.CUESTIONARIOS), 1):
        out += [f'-- ---------- Sección {n}: {titulo} ----------',
                f'INSERT INTO secciones (curso_id, titulo, orden) SELECT @curso, {q(titulo)}, {n} FROM DUAL WHERE @ya = 0;',
                'SET @seccion = LAST_INSERT_ID();']
        for o, leccion in enumerate(ls, 1):
            contenido = contenido_final(curso, leccion)
            if len(contenido) > 20000:
                raise SystemExit(f'La lección «{leccion["titulo"]}» supera los 20 000 caracteres del editor')
            video = curso.VIDEOS.get(leccion['titulo'])
            tipo = 'VIDEO' if video else leccion['tipo']
            url = url_video(video[0]) if video else leccion['url']
            out += ['INSERT INTO lecciones (seccion_id, titulo, tipo, duracion_min, descripcion, contenido, url_recurso, orden)',
                    f"SELECT @seccion, {q(leccion['titulo'])}, {q(tipo)}, {leccion['minutos']}, {q(leccion['descripcion'])},",
                    f"       {q(contenido)}, {q(url)}, {o} FROM DUAL WHERE @ya = 0;",
                    'SET @leccion = LAST_INSERT_ID();',
                    # Curso que ya tiene estudiantes: no se reemplaza (se perderían sus avances), pero el texto de
                    # cada lección se actualiza por su título, sin tocar ids, avances ni intentos.
                    'UPDATE lecciones l JOIN secciones s ON s.id = l.seccion_id',
                    f"SET l.contenido = {q(contenido)}, l.descripcion = {q(leccion['descripcion'])}",
                    f"WHERE s.curso_id = @curso AND l.titulo = {q(leccion['titulo'])} AND @ya = 1;"]
            # Los videos van como materiales de tipo enlace: la plataforma los inserta en la lección y muestra el crédito.
            for i, vid in enumerate([video[0], *video[1]] if video else []):
                titulo_v, canal = INFO_VIDEOS[vid]
                desc = f'Video de {canal} en YouTube' if i == 0 else f'Video complementario de {canal} en YouTube'
                out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) '
                           f"SELECT @leccion, {q(titulo_v[:150])}, {q(desc)}, 'ENLACE', {q(url_video(vid))}, FALSE FROM DUAL WHERE @ya = 0;")
            for nombre, desc, archivo, original, mime in descargas[leccion['titulo']]:
                out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, archivo_ruta, archivo_nombre, archivo_tipo, permitir_descarga) '
                           f"SELECT @leccion, {q(nombre)}, {q(desc)}, 'ARCHIVO', {q(nombre_interno(curso, archivo))}, {q(original)}, {q(mime)}, TRUE "
                           'FROM DUAL WHERE @ya = 0;')
            for m in leccion['materiales']:
                nombre, mdesc, murl = curso.ENLACES[m]
                out.append('INSERT INTO materiales (leccion_id, nombre, descripcion, tipo, url, permitir_descarga) '
                           f"SELECT @leccion, {q(nombre)}, {q(mdesc)}, 'ENLACE', {q(murl)}, TRUE FROM DUAL WHERE @ya = 0;")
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
            f"{q(f'{len(curso.FINAL)} preguntas sobre todo el curso. Necesitas 70 % para aprobar. Tienes 45 minutos y hasta 3 intentos.')}, "
            "70, 45, 3, TRUE, 'PUBLICADA' FROM DUAL WHERE @ya = 0;",
            'SET @evaluacion = LAST_INSERT_ID();']
    preguntas(curso.FINAL, out)
    out += ['',
            'INSERT INTO anuncios (curso_id, autor_id, titulo, contenido)',
            f'SELECT @curso, @equipo, {q(curso.ANUNCIO[0])}, {q(curso.ANUNCIO[1])} FROM DUAL WHERE @ya = 0;',
            '']
    resumen = (f'{curso.TITULO}: {len(curso.SECCIONES)} secciones, {len(lecciones)} lecciones, '
               f'{sum(len(x) for x in curso.CUESTIONARIOS) + len(curso.FINAL)} preguntas, {minutos} min, '
               f'{len(curso.VIDEOS)} lecciones con video, precio {curso.PRECIO}')
    return out, resumen


CATEGORIAS = {
    'Desarrollo web': 'Páginas, aplicaciones y servicios para la web',
}


def generar(cursos, destino):
    from playwright.sync_api import sync_playwright
    DESCARGAS.mkdir(parents=True, exist_ok=True)
    for viejo in DESCARGAS.iterdir():
        viejo.unlink()
    out = [
        '-- =============================================================',
        '-- OpenAula: cursos completos incluidos.',
        '-- Generado por herramientas/generar_curso_completo.py: no editar a mano.',
        '-- Requiere 01_schema.sql y 02_datos_iniciales.sql. Cada curso se reemplaza si ya existe y nadie se ha',
        '-- matriculado; si ya tiene estudiantes, no cambia nada.',
        '-- =============================================================',
        'SET NAMES utf8mb4;',
        '',
        '-- Autor de los cursos: una cuenta de instructor del equipo (no inicia sesión por sí misma).',
        f"INSERT INTO usuarios (email, nombre, rol_id) SELECT {q(CORREO_EQUIPO)}, 'Equipo OpenAula', id FROM roles",
        f"  WHERE nombre = 'INSTRUCTOR' AND NOT EXISTS (SELECT 1 FROM usuarios WHERE email = {q(CORREO_EQUIPO)});",
        f'SET @equipo = (SELECT id FROM usuarios WHERE email = {q(CORREO_EQUIPO)});',
    ]
    for nombre, desc in CATEGORIAS.items():
        out.append(f'INSERT INTO categorias (nombre, descripcion) SELECT {q(nombre)}, {q(desc)} FROM DUAL '
                   f'WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = {q(nombre)});')
    out.append('')
    resumenes = []
    with sync_playwright() as p:
        navegador = p.chromium.launch()
        pagina = navegador.new_page()
        for curso in cursos:
            lineas, resumen = sql_curso(curso, generar_descargas(curso, pagina))
            out += lineas
            resumenes.append(resumen)
        navegador.close()
    destino.write_text('\n'.join(out), encoding='utf-8', newline='\n')
    return resumenes
