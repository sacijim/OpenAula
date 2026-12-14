# -*- coding: utf-8 -*-
"""
Dibuja el modelo entidad-relación de OpenAula a partir de la base de datos REAL:
lee columnas, tipos y claves foráneas de information_schema y genera el diagrama
con Graphviz (dot). Así el diagrama del informe siempre coincide con 01_schema.sql.

Requisitos: MySQL con los scripts 01..03 cargados (por defecto, el contenedor
Docker "openaula-mysql-local") y Graphviz instalado (comando dot).

Uso:  python generar_er.py [nombre_del_contenedor]
Salida: capturas/er.dot, capturas/diagrama_er.png, capturas/diagrama_er_vertical.png\ny una copia en ENTREGABLES/Semana02/Diagrama entidad relacion.png
"""
import os
import shutil
import subprocess
import sys

from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
CAPTURAS = os.path.join(AQUI, "capturas")
CONTENEDOR = sys.argv[1] if len(sys.argv) > 1 else "openaula-mysql-local"

# Módulos del modelo: (nombre, color del borde y cabecera, color de fondo, tablas)
MODULOS = [
    ("Seguridad", "#2F5BEA", "#E8EEFF", ["usuarios", "roles", "permisos", "rol_permisos"]),
    ("Académico", "#0F9A80", "#DDF5EF",
     ["categorias", "cursos", "curso_instructores", "secciones", "lecciones", "materiales"]),
    ("Aprendizaje", "#D9661F", "#FDEBDD",
     ["matriculas", "lecciones_completadas", "certificados", "pagos", "anuncios", "notificaciones"]),
    ("Evaluaciones", "#6B4FD8", "#EEEAFD", ["evaluaciones", "preguntas", "opciones", "intentos", "respuestas"]),
]


def consultar(sql):
    """Ejecuta una consulta en el contenedor de MySQL y devuelve las filas (separadas por tabulador)."""
    salida = subprocess.run(
        ["docker", "exec", CONTENEDOR, "mysql", "-uopenaula", "-popenaula", "openaula", "-N", "-B", "-e", sql],
        capture_output=True, text=True, encoding="utf-8", check=True).stdout
    # Solo se quitan los saltos de línea: una columna sin clave termina en tabulador y debe conservarse.
    return [linea.split("\t") for linea in salida.splitlines() if linea.strip()]


def tabla_html(nombre, columnas, color, fondo):
    filas = [f'<tr><td colspan="2" bgcolor="{color}"><font color="white" point-size="13"><b>{nombre}</b></font></td></tr>']
    for col, tipo, clave, es_fk in columnas:
        marca = "<b>PK</b> " if clave == "PRI" else ""
        fk = "FK " if es_fk else ""
        filas.append(f'<tr><td align="left" port="{col}"><font point-size="11">{marca}{fk}{col}</font></td>'
                     f'<td align="left"><font point-size="10" color="#5b6478">{tipo}</font></td></tr>')
    return (f'{nombre} [label=<<table border="0" cellborder="1" cellspacing="0" cellpadding="4" '
            f'bgcolor="{fondo}">{"".join(filas)}</table>>];')


def main():
    columnas = consultar("""
        SELECT table_name, column_name, column_type, column_key FROM information_schema.columns
        WHERE table_schema = 'openaula' ORDER BY table_name, ordinal_position""")
    relaciones = consultar("""
        SELECT table_name, column_name, referenced_table_name FROM information_schema.key_column_usage
        WHERE table_schema = 'openaula' AND referenced_table_name IS NOT NULL ORDER BY table_name, column_name""")
    claves_foraneas = {(t, c) for t, c, _ in relaciones}
    por_tabla = {}
    for t, c, tipo, clave in columnas:
        por_tabla.setdefault(t, []).append((c, tipo, clave, (t, c) in claves_foraneas))

    en_modulos = {t for _, _, _, ts in MODULOS for t in ts}
    faltan = set(por_tabla) - en_modulos
    if faltan:
        raise SystemExit(f"Tablas sin módulo asignado en MODULOS: {sorted(faltan)}")

    lineas = [
        'digraph ER { graph [rankdir=LR, splines=ortho, nodesep=0.5, ranksep=1.0, fontname="Arial", bgcolor="white", pad=0.3];',
        'node [shape=plaintext, fontname="Arial"]; edge [color="#5b6478", arrowhead=crow, arrowtail=tee, dir=both, penwidth=1.2];',
    ]
    for modulo, color, fondo, tablas in MODULOS:
        lineas.append(f'subgraph "cluster_{modulo}" {{ label="{modulo}"; fontsize=20; fontname="Arial Bold"; '
                      f'style="rounded,dashed"; color="{color}"; fontcolor="{color}";')
        lineas += [tabla_html(t, por_tabla[t], color, fondo) for t in tablas if t in por_tabla]
        lineas.append("}")
    # Una flecha por par de tablas relacionadas (padre -> hija), como en el diagrama original.
    for hija, padre in sorted({(t, r) for t, _, r in relaciones}):
        lineas.append(f"{padre} -> {hija};")
    lineas.append("}")

    ruta_dot = os.path.join(CAPTURAS, "er.dot")
    with open(ruta_dot, "w", encoding="utf-8") as f:
        f.write("\n".join(lineas) + "\n")

    dot = shutil.which("dot") or r"C:\Program Files\Graphviz\bin\dot.exe"
    png = os.path.join(CAPTURAS, "diagrama_er.png")
    subprocess.run([dot, "-Tpng", "-Gdpi=200", ruta_dot, "-o", png], check=True)
    # Versión para la hoja A4 del informe: si el dibujo es apaisado se gira; si no, se deja derecho.
    imagen = Image.open(png)
    vertical = imagen.rotate(90, expand=True) if imagen.width > imagen.height * 1.2 else imagen
    vertical.save(os.path.join(CAPTURAS, "diagrama_er_vertical.png"))
    # El informe de la Semana 10 anuncia el diagrama "como imagen aparte": se copia a la entrega.
    entrega = os.path.join(AQUI, "..", "ENTREGABLES", "Semana10")
    if os.path.isdir(entrega):
        shutil.copyfile(png, os.path.join(entrega, "Diagrama entidad relacion.png"))
    print(f"{len(por_tabla)} tablas, {len({(t, r) for t, _, r in relaciones})} relaciones -> {png}")


if __name__ == "__main__":
    main()
