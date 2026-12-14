# -*- coding: utf-8 -*-
"""
Regenera todos los entregables dentro de OPENAULA/ENTREGABLES.

Requisitos:  pip install python-docx playwright pillow  &&  python -m playwright install chromium
Opcional:    LibreOffice (calcula los números de página del índice)

Uso (desde la carpeta herramientas):
    python generar_todo.py            -> infografías + 8 informes (semanas 09 a 16) + manual
    python generar_todo.py informes   -> solo los Word
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
os.chdir(os.path.dirname(os.path.abspath(__file__)))

import generar_informes as gi  # noqa: E402

TRABAJOS = [
    ("contenido_s1_2", 1), ("contenido_s1_2", 2), ("contenido_s3_4", 3), ("contenido_s3_4", 4),
    ("contenido_s5_6", 5), ("contenido_s5_6", 6), ("contenido_s7_8", 7), ("contenido_s7_8", 8),
]

if __name__ == "__main__":
    solo_informes = len(sys.argv) > 1 and sys.argv[1] == "informes"
    if not solo_informes:
        import generar_infografias
        generar_infografias.main()
    faltantes = set()
    for modulo, semana in TRABAJOS:
        print(gi.generar(modulo, semana, f"Informe Semana {gi.numero(semana):02d}.docx"))
        faltantes.update(gi.FALTANTES)
    print(gi.generar("contenido_manual", 0, "Manual de usuario OpenAula.docx"))
    faltantes.update(gi.FALTANTES)
    for f in sorted(faltantes):
        print("FALTA CAPTURA:", f)
