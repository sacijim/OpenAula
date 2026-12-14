# -*- coding: utf-8 -*-
"""
Genera los informes semanales en Word a partir de la carátula de la UPLA.
Formato: APA 7 adaptado (interlineado sencillo), títulos solo en negrita y en negro,
sin tablas ni líneas bajo los títulos.
"""
import copy
import importlib
import os
import sys

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

sys.path.insert(0, os.path.dirname(__file__))
from infografias_datos import SEMANAS, numero  # noqa: E402

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # carpeta OPENAULA
PLANTILLA = os.path.join(BASE, "RECURSOS", "TARIKU FINAL RSU - con anexos - copia.docx")
ENTREGABLES = os.path.join(BASE, "ENTREGABLES")
CURSO = "TALLER VIII: DESARROLLO DE APLICACIONES II"
ESTUDIANTE = "CERRÓN VILLAR MARICIELO SARAI"
FUENTE = "Arial"
CODIGO = "Consolas"
ANCHO_TEXTO = Cm(15.2)
FALTANTES = []


# ---------------------------------------------------------------- estilos
def preparar_estilos(doc):
    normal = doc.styles["Normal"]
    normal.font.name = FUENTE
    normal.font.size = Pt(11)
    normal.element.rPr.rFonts.set(qn("w:eastAsia"), FUENTE)
    pf = normal.paragraph_format
    pf.line_spacing = 1.0
    pf.space_after = Pt(6)
    pf.space_before = Pt(0)
    for nombre, tam, alin, cursiva in (("Heading 1", 12, WD_ALIGN_PARAGRAPH.CENTER, False),
                                      ("Heading 2", 11, WD_ALIGN_PARAGRAPH.LEFT, False),
                                      ("Heading 3", 11, WD_ALIGN_PARAGRAPH.LEFT, True)):
        st = doc.styles[nombre]
        st.font.name = FUENTE
        st.font.size = Pt(tam)
        st.font.bold = True
        st.font.italic = cursiva
        st.font.color.rgb = RGBColor(0, 0, 0)
        rpr = st.element.get_or_add_rPr()
        fuentes = rpr.find(qn("w:rFonts"))
        for att in list(fuentes.attrib):
            del fuentes.attrib[att]
        for att in ("w:ascii", "w:hAnsi", "w:eastAsia", "w:cs"):
            fuentes.set(qn(att), FUENTE)
        color = rpr.find(qn("w:color"))
        for att in ("w:themeColor", "w:themeShade", "w:themeTint"):
            color.attrib.pop(qn(att), None)
        ppr = st.element.get_or_add_pPr()
        borde = ppr.find(qn("w:pBdr"))
        if borde is not None:
            ppr.remove(borde)
        st.paragraph_format.alignment = alin
        st.paragraph_format.space_before = Pt(12)
        st.paragraph_format.space_after = Pt(6)
        st.paragraph_format.keep_with_next = True
        st.paragraph_format.line_spacing = 1.0
        st.paragraph_format.first_line_indent = Cm(0)


def actualizar_campos_al_abrir(doc):
    ajustes = doc.settings.element
    nodo = OxmlElement("w:updateFields")
    nodo.set(qn("w:val"), "true")
    ajustes.append(nodo)


# ---------------------------------------------------------------- carátula y cabecera
def reemplazar_en_xml(elemento, viejo, nuevo):
    for t in elemento.iter(qn("w:t")):
        if t.text and viejo in t.text:
            t.text = t.text.replace(viejo, nuevo)


def preparar_caratula(doc, semana):
    seccion = doc.sections[0]
    reemplazar_en_xml(seccion.header._element, "Responsabilidad Social", "Desarrollo de Aplicaciones II")
    ps = doc.paragraphs
    ps[12].runs[0].text = CURSO
    titulo = ps[13]
    run = titulo.add_run(f"INFORME DE LA SEMANA {numero(semana):02d}" if semana else "MANUAL DE USUARIO")
    run.bold = True
    run.font.name = FUENTE
    sub = copy.deepcopy(titulo._element)
    titulo._element.addnext(sub)
    from docx.text.paragraph import Paragraph
    sub_p = Paragraph(sub, titulo._parent)
    sub_p.runs[0].text = (SEMANAS[semana].upper() if semana else "PLATAFORMA EDUCATIVA OPENAULA")
    sub_p.runs[0].bold = False
    proyecto = copy.deepcopy(sub)
    sub.addnext(proyecto)
    Paragraph(proyecto, titulo._parent).runs[0].text = "Proyecto: OpenAula" if semana else ""
    integrante = ps[15]
    integrante.runs[0].text = ESTUDIANTE
    for r in integrante.runs[1:]:
        r.text = ""
    # Pie con número de página a la derecha
    seccion.footer_distance = Cm(1.0)
    seccion.bottom_margin = Cm(2.0)
    pie = seccion.footer.paragraphs[0]
    pie.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    campo(pie, "PAGE")


def campo(parrafo, instruccion):
    run = parrafo.add_run()
    for tipo, texto in (("begin", None), (None, instruccion), ("separate", None), (None, "1"), ("end", None)):
        if tipo:
            f = OxmlElement("w:fldChar")
            f.set(qn("w:fldCharType"), tipo)
            run._r.append(f)
        elif texto == "1":
            t = OxmlElement("w:t")
            t.text = texto
            run._r.append(t)
        else:
            i = OxmlElement("w:instrText")
            i.set(qn("xml:space"), "preserve")
            i.text = f" {texto} "
            run._r.append(i)
    run.font.name = FUENTE
    run.font.size = Pt(10)


# ---------------------------------------------------------------- bloques de contenido
class Escritor:
    def __init__(self, doc):
        self.doc = doc
        self.figura = 0

    def salto(self):
        self.romper = True

    def h(self, texto, nivel):
        titulo = self.doc.add_heading(texto, level=nivel)
        if getattr(self, "romper", False):
            titulo.paragraph_format.page_break_before = True
            self.romper = False

    def p(self, texto, sangria=True):
        par = self.doc.add_paragraph(texto)
        if sangria:
            par.paragraph_format.first_line_indent = Cm(1.27)
        return par

    def lista(self, items, numerada):
        for i, item in enumerate(items, 1):
            par = self.doc.add_paragraph()
            par.paragraph_format.left_indent = Cm(1.27)
            par.paragraph_format.first_line_indent = Cm(-0.63)
            par.paragraph_format.space_after = Pt(3)
            par.add_run(f"{i}.\t" if numerada else "•\t")
            par.add_run(item)
            par.paragraph_format.tab_stops.add_tab_stop(Cm(1.27))

    def codigo(self, texto):
        lineas = texto.split("\n")
        for k, linea in enumerate(lineas):
            par = self.doc.add_paragraph()
            pf = par.paragraph_format
            pf.left_indent = Cm(0.6)
            pf.space_after = Pt(0) if k < len(lineas) - 1 else Pt(8)
            pf.space_before = Pt(4) if k == 0 else Pt(0)
            pf.keep_together = True
            if k < len(lineas) - 1:
                pf.keep_with_next = len(lineas) <= 25
            run = par.add_run(linea if linea else " ")
            run.font.name = CODIGO
            run.font.size = Pt(9)
            run._element.rPr.rFonts.set(qn("w:eastAsia"), CODIGO)
            sombra = OxmlElement("w:shd")
            sombra.set(qn("w:val"), "clear")
            sombra.set(qn("w:color"), "auto")
            sombra.set(qn("w:fill"), "F2F2F2")
            par._p.get_or_add_pPr().append(sombra)

    def figura_img(self, ruta, titulo, nota=None, ancho=None):
        if not os.path.exists(ruta):
            FALTANTES.append(ruta)
            return
        self.figura += 1
        e = self.doc.add_paragraph(f"Figura {self.figura}")
        e.paragraph_format.keep_with_next = True
        e.paragraph_format.space_before = Pt(8)
        t = self.doc.add_paragraph()
        t.add_run(titulo).italic = True
        t.paragraph_format.keep_with_next = True
        img = self.doc.add_paragraph()
        img.alignment = WD_ALIGN_PARAGRAPH.CENTER
        img.paragraph_format.keep_with_next = bool(nota)
        img.add_run().add_picture(ruta, width=ancho or ANCHO_TEXTO)
        if nota:
            n = self.doc.add_paragraph()
            n.add_run("Nota. ").italic = True
            n.add_run(nota)
            n.paragraph_format.space_after = Pt(10)

    def bloques(self, lista, semana, tema):
        for b in lista:
            tipo = b[0]
            if tipo == "p":
                self.p(b[1])
            elif tipo == "h2":
                self.h(b[1], 2)
            elif tipo == "h3":
                self.h(b[1], 3)
            elif tipo == "ol":
                self.lista(b[1], True)
            elif tipo == "ul":
                self.lista(b[1], False)
            elif tipo == "code":
                self.codigo(b[1])
            elif tipo == "fig":
                self.figura_img(b[1], b[2], b[3] if len(b) > 3 else None, b[4] if len(b) > 4 else None)
            elif tipo == "info":
                self.figura_img(os.path.join(ENTREGABLES, f"Semana{numero(semana):02d}", "Infografias", f"S{numero(semana):02d}_T{tema}.png"),
                                f"Infografía del tema {tema}", "Elaboración propia.", Cm(11.5))
            else:
                raise ValueError(tipo)


def indice(esc, entradas):
    """Índice como campo TOC de Word con los números de página ya calculados."""
    esc.h("Índice", 1)
    from docx.enum.text import WD_TAB_ALIGNMENT, WD_TAB_LEADER
    for k, (nivel, texto, pagina) in enumerate(entradas):
        par = esc.doc.add_paragraph()
        pf = par.paragraph_format
        pf.space_after = Pt(3)
        pf.left_indent = Cm(0.6 * (nivel - 1))
        # Como en los índices de Word: un título largo baja de línea antes de llegar al
        # número de página, que sigue alineado al margen derecho con su línea de puntos.
        pf.right_indent = Cm(1)
        pf.tab_stops.add_tab_stop(ANCHO_TEXTO, WD_TAB_ALIGNMENT.RIGHT, WD_TAB_LEADER.DOTS)
        if k == 0:
            for tipo, instr in (("begin", None), (None, 'TOC \\o "1-2" \\h \\z \\u'), ("separate", None)):
                run = par.add_run()
                if tipo:
                    f = OxmlElement("w:fldChar"); f.set(qn("w:fldCharType"), tipo); run._r.append(f)
                else:
                    i = OxmlElement("w:instrText"); i.set(qn("xml:space"), "preserve"); i.text = f" {instr} "; run._r.append(i)
        par.add_run(f"{texto}\t{pagina}")
        if k == len(entradas) - 1:
            run = par.add_run()
            f = OxmlElement("w:fldChar"); f.set(qn("w:fldCharType"), "end"); run._r.append(f)


def titulos(datos, semana):
    lista = [(1, "Introducción")]
    for tema in datos["temas"]:
        lista.append((1, f"Tema {tema['n']}: {tema['titulo']}" if semana else tema["titulo"]))
        lista += [(2, b[1]) for b in tema["bloques"] if b[0] == "h2"]
    return lista + [(1, "Conclusiones"), (1, "Referencias")]


def exportar_con_word(ruta_docx, ruta_pdf):
    """Convierte a PDF con Microsoft Word (Windows). Devuelve False si no se pudo."""
    import subprocess
    orden = ("$w = New-Object -ComObject Word.Application; try { "
             "$d = $w.Documents.Open($env:OA_DOCX, $false, $true); "
             "$d.ExportAsFixedFormat($env:OA_PDF, 17); $d.Close($false) } finally { $w.Quit() }")
    entorno = dict(os.environ, OA_DOCX=os.path.abspath(ruta_docx), OA_PDF=ruta_pdf)
    try:
        subprocess.run(["powershell", "-NoProfile", "-Command", orden], env=entorno,
                       capture_output=True, timeout=300, check=True)
    except (OSError, subprocess.SubprocessError):
        return False
    return os.path.exists(ruta_pdf)


def paginas_de(ruta_docx, lista):
    """Calcula en qué página cae cada título convirtiendo a PDF con LibreOffice.
    Usa LibreOffice o, en Windows, Word; sin ninguno, deja el índice para actualizarlo a mano."""
    import re
    import shutil
    import subprocess
    import tempfile

    import pymupdf as fitz

    soffice = shutil.which("soffice") or shutil.which("soffice.exe")
    tmp = tempfile.mkdtemp()
    pdf = os.path.join(tmp, os.path.basename(ruta_docx).replace(".docx", ".pdf"))
    if soffice:
        subprocess.run([soffice, "--headless", "--convert-to", "pdf", "--outdir", tmp, ruta_docx],
                       capture_output=True, check=True)
    elif not exportar_con_word(ruta_docx, pdf):
        print("Aviso: sin LibreOffice ni Word; al abrir en Word, clic derecho en el índice > Actualizar campos")
        return [(n, t, "") for n, t in lista]
    with fitz.open(pdf) as documento:
        paginas = [re.sub(r"\s+", "", hoja.get_text()) for hoja in documento]
    indices = [i for i, t in enumerate(paginas) if "......" in t]
    resultado, desde = [], (max(indices) + 2 if indices else 3)
    for nivel, titulo in lista:
        clave = re.sub(r"\s+", "", titulo)
        pag = next((i + 1 for i in range(desde - 1, len(paginas)) if clave in paginas[i]), desde)
        desde = pag
        resultado.append((nivel, titulo, pag))
    return resultado


def referencias(esc, refs):
    esc.salto()
    esc.h("Referencias", 1)
    for r in sorted(refs, key=str.lower):
        par = esc.doc.add_paragraph(r)
        par.paragraph_format.left_indent = Cm(1.27)
        par.paragraph_format.first_line_indent = Cm(-1.27)


def generar(modulo, semana, archivo):
    carpeta = os.path.join(ENTREGABLES, f"Semana{numero(semana):02d}" if semana else f"Semana{numero(8):02d}")
    os.makedirs(carpeta, exist_ok=True)
    ruta = os.path.join(carpeta, archivo)
    datos = importlib.import_module(modulo).INFORMES[semana]
    lista = titulos(datos, semana)
    construir(datos, semana, ruta, [(n, t, 0) for n, t in lista])
    construir(datos, semana, ruta, paginas_de(ruta, lista))
    return ruta


def construir(datos, semana, ruta, entradas):
    FALTANTES.clear()
    doc = Document(PLANTILLA)
    preparar_estilos(doc)
    preparar_caratula(doc, semana)
    esc = Escritor(doc)
    esc.salto()
    indice(esc, entradas)
    esc.salto()
    esc.h("Introducción", 1)
    for parrafo in datos["introduccion"]:
        esc.p(parrafo)
    for tema in datos["temas"]:
        esc.salto()
        esc.h(f"Tema {tema['n']}: {tema['titulo']}" if semana else tema["titulo"], 1)
        esc.bloques(tema["bloques"], semana, tema["n"])
    esc.salto()
    esc.h("Conclusiones", 1)
    for parrafo in datos["conclusiones"]:
        esc.p(parrafo)
    referencias(esc, datos["referencias"])
    # Word no abre el documento si dos dibujos comparten identificador, y los del encabezado
    # de la carátula ya usan números bajos: los del cuerpo se renumeran aparte.
    for numero, propiedades in enumerate(doc.element.body.iter(qn("wp:docPr")), start=1000):
        propiedades.set("id", str(numero))
    doc.save(ruta)


if __name__ == "__main__":
    modulo, semana, archivo = sys.argv[1], int(sys.argv[2]), sys.argv[3]
    print(generar(modulo, semana, archivo))
    for f in FALTANTES:
        print("FALTA", f)
