"""
Genera database/05_curso_completo.sql y database/materiales_curso/ con los cursos completos de OpenAula.

Cada curso está en herramientas/cursos/<curso>.py; sus ejemplos se ejecutan antes con su propio script
para que las salidas que muestran las lecciones sean reales:
  - Java:          ./herramientas/curso_java/ejecutar.sh
  - MySQL:         ./herramientas/curso_mysql/ejecutar.sh
  - Desarrollo web: ./herramientas/curso_web/ejecutar.sh
  - Spring Boot:   ./herramientas/curso_spring/ejecutar.sh
Uso:  python herramientas/generar_curso_completo.py
"""
from pathlib import Path

from cursos import java, mysql, spring, web
from cursos.motor import generar

CURSOS = [java, mysql, web, spring]

if __name__ == '__main__':
    destino = Path(__file__).resolve().parent.parent / 'database' / '05_curso_completo.sql'
    for r in generar(CURSOS, destino):
        print(r)
    print(destino)
