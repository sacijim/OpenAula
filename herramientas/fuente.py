# -*- coding: utf-8 -*-
"""Extrae fragmentos reales del código del proyecto para citarlos en los informes."""
import os
import textwrap

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # raíz del repositorio
RAIZ = BASE  # el código está en la raíz del repositorio
CAPTURAS = os.path.join(BASE, "herramientas", "capturas")


def archivo(ruta):
    with open(os.path.join(RAIZ, ruta), encoding="utf-8") as f:
        return f.read()


def fragmento(ruta, inicio, fin=None, incluir_fin=True):
    """Devuelve las líneas desde la que contiene `inicio` hasta la que contiene `fin`."""
    lineas = archivo(ruta).split("\n")
    try:
        a = next(i for i, l in enumerate(lineas) if inicio in l)
        if fin is None or fin == inicio:
            b = a
        else:
            b = next(i for i in range(a + 1, len(lineas)) if fin in lineas[i])
    except StopIteration:
        raise ValueError(f"No se encontró el fragmento en {ruta}: {inicio!r} ... {fin!r}")
        if not incluir_fin:
            b -= 1
    return textwrap.dedent("\n".join(lineas[a:b + 1])).rstrip()


def salida(nombre):
    """Texto capturado al ejecutar el sistema (respuestas de la API, pruebas, etc.)."""
    ruta = os.path.join(CAPTURAS, nombre)
    if not os.path.exists(ruta):
        return f"[pendiente: {nombre}]"
    with open(ruta, encoding="utf-8") as f:
        return f.read().rstrip()


def captura(nombre):
    return os.path.join(CAPTURAS, nombre)
