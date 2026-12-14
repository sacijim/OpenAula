# -*- coding: utf-8 -*-
"""Genera una infografía PNG (A4 vertical, 1240 x 1754 px) por cada tema."""
import base64
import html
import os
import sys

from playwright.sync_api import sync_playwright

sys.path.insert(0, os.path.dirname(__file__))
from infografias_datos import SEMANAS, TEMAS, numero  # noqa: E402

AUTOR = "Maricielo Sarai Cerrón Villar"
CURSO = "Taller VIII: Desarrollo de Aplicaciones II"
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SALIDA_BASE = os.path.join(BASE, "ENTREGABLES")

# Color de la línea de cada semana, como en un mapa de metro.
COLORES = {1: "#1E5AA8", 2: "#13859B", 3: "#C2571A", 4: "#6A4FB3", 5: "#B5333F", 6: "#2E8B57", 7: "#8E3B7A", 8: "#9A6B0B"}

LOGO = ('<svg viewBox="0 0 64 64" width="48" height="48"><rect width="64" height="64" rx="6" fill="#0E2F59"/>'
        '<path d="M14 46 32 16l18 30" fill="none" stroke="#E4572E" stroke-width="6" stroke-linejoin="round"/>'
        '<circle cx="14" cy="46" r="6" fill="#fff"/><circle cx="50" cy="46" r="6" fill="#fff"/>'
        '<circle cx="32" cy="17" r="7.5" fill="#fff" stroke="#E4572E" stroke-width="4"/></svg>')


def fuentes():
    """Barlow, la misma fuente de la plataforma, incrustada desde las dependencias del frontend."""
    carpeta = os.path.join(BASE, "frontend", "node_modules", "@fontsource", "barlow", "files")
    reglas = []
    for peso in (400, 500, 600, 700):
        ruta = os.path.join(carpeta, f"barlow-latin-{peso}-normal.woff2")
        if not os.path.exists(ruta):
            raise SystemExit("Falta la fuente Barlow: ejecuta 'npm install' en frontend/")
        with open(ruta, "rb") as f:
            datos = base64.b64encode(f.read()).decode()
        reglas.append(f"@font-face {{ font-family: Barlow; font-weight: {peso}; src: url(data:font/woff2;base64,{datos}); }}")
    return "".join(reglas)


CSS = """
* { box-sizing: border-box; margin: 0; padding: 0; }
body { display: flex; flex-direction: column; width: 1240px; height: 1754px; font-family: Barlow, sans-serif; color: #2C4463; overflow: hidden;
  background-color: #F3F7FC; background-image: linear-gradient(#E1EAF6 1px, transparent 1px), linear-gradient(90deg, #E1EAF6 1px, transparent 1px); background-size: 31px 31px; }
.mono { font-family: 'Cascadia Mono', Consolas, monospace; }
.cab { padding: 48px 64px 0; }
.cab-fila { display: flex; justify-content: space-between; align-items: center; }
.marca { display: flex; align-items: center; gap: 14px; font-weight: 700; font-size: 32px; color: #0E2F59; }
.marca i { font-style: normal; color: #E4572E; margin-left: -14px; }
.ref { font-size: 22px; color: VAR_C; }
h1 { margin-top: 34px; font-size: 64px; line-height: 1.04; font-weight: 600; letter-spacing: -0.015em; color: #0E2F59; max-width: 1080px; text-wrap: balance; }
.idea { margin-top: 18px; font-size: 27px; line-height: 1.4; max-width: 1060px; }
.cuerpo { flex: 1; min-height: 0; display: flex; flex-direction: column; justify-content: space-evenly; padding: 18px 64px; }
.linea { position: relative; }
.estacion { position: relative; display: grid; grid-template-columns: 290px 1fr; gap: 28px; align-items: center; min-height: 108px; padding: 11px 0 11px 74px; }
.estacion::before { content: ''; position: absolute; left: 19px; top: 0; bottom: 0; width: 12px; background: VAR_C; }
.estacion:first-child::before { top: 50%; }
.estacion:last-child::before { bottom: 50%; }
.num { position: absolute; left: 0; top: 50%; width: 50px; height: 50px; margin-top: -25px; border-radius: 50%; background: #fff; border: 7px solid VAR_C; color: #0E2F59; font-weight: 700; font-size: 23px; display: grid; place-items: center; }
.estacion h2 { font-size: 29px; line-height: 1.15; font-weight: 600; color: #0E2F59; }
.estacion p { font-size: 25px; line-height: 1.36; }
.caja { position: relative; background: #fff; border: 2.5px solid #1E5AA8; padding: 30px 28px 24px; }
.rotulo { position: absolute; top: -16px; left: 20px; padding: 2px 10px; background: #F3F7FC; font-size: 20px; color: #1E5AA8; }
.analogia p { font-size: 25px; line-height: 1.4; }
.fondo { display: grid; grid-template-columns: 1.35fr 1fr; gap: 24px; }
pre { font-size: 20px; line-height: 1.5; white-space: pre-wrap; color: #0E2F59; }
.recuerda { border-style: dashed; }
.recuerda li { list-style: none; position: relative; padding-left: 34px; font-size: 23px; line-height: 1.35; }
.recuerda li + li { margin-top: 12px; }
.recuerda li::before { content: ''; position: absolute; left: 0; top: 6px; width: 17px; height: 17px; border-radius: 50%; background: #fff; border: 5px solid VAR_C; }
.pie { flex: none; display: grid; grid-template-columns: 1.25fr 1.5fr 1.2fr .5fr .4fr; border-top: 2.5px solid #0E2F59; background: #fff; }
.pie div { padding: 13px 18px 15px; border-left: 2px solid #0E2F59; }
.pie div:first-child { border-left: 0; padding-left: 64px; }
.pie span { display: block; font-size: 15px; color: #56708F; }
.pie strong { font-size: 19px; font-weight: 600; color: #0E2F59; }
"""


def pagina(t):
    css = fuentes() + CSS.replace("VAR_C", COLORES[t["semana"]])
    e = html.escape
    estaciones = "".join(
        f'<div class="estacion"><div class="num">{i}</div><h2>{e(ti)}</h2><p>{e(tx)}</p></div>'
        for i, (ti, tx) in enumerate(t["bloques"], 1))
    recuerda = "".join(f"<li>{e(r)}</li>" for r in t["recuerda"])
    etiqueta, codigo = t["codigo"]
    return f"""<!doctype html><html lang="es"><head><meta charset="utf-8"><style>{css}</style></head><body>
<header class="cab">
  <div class="cab-fila">
    <div class="marca">{LOGO}Open<i>Aula</i></div>
    <div class="ref mono">{e(SEMANAS[t['semana']])}</div>
  </div>
  <h1>{e(t['titulo'])}</h1>
  <p class="idea">{e(t['idea'])}</p>
</header>
<main class="cuerpo">
<div class="linea">{estaciones}</div>
<div class="caja analogia"><span class="rotulo mono">Analogía</span><p>{e(t['analogia'])}</p></div>
<div class="fondo">
  <div class="caja codigo"><span class="rotulo mono">{e(etiqueta)}</span><pre class="mono">{e(codigo)}</pre></div>
  <div class="caja recuerda"><span class="rotulo mono">Recuerda</span><ul>{recuerda}</ul></div>
</div>
</main>
<footer class="pie">
  <div><span class="mono">Autoría</span><strong>{AUTOR}</strong></div><div><span class="mono">Curso</span><strong>{CURSO}</strong></div>
  <div><span class="mono">Universidad</span><strong>Peruana Los Andes, 2026</strong></div>
  <div><span class="mono">Semana</span><strong>{numero(t['semana']):02d}</strong></div><div><span class="mono">Tema</span><strong>{t['n']}</strong></div>
</footer>
</body></html>"""


def nombre_archivo(t):
    return f"S{numero(t['semana']):02d}_T{t['n']}.png"


def main(solo=None):
    problemas = []
    with sync_playwright() as p:
        navegador = p.chromium.launch()
        hoja = navegador.new_page(viewport={"width": 1240, "height": 1754})
        for t in TEMAS:
            if solo and nombre_archivo(t) not in solo:
                continue
            hoja.set_content(pagina(t), wait_until="load")
            hoja.evaluate("() => document.fonts.ready")
            # Comprueba que nada se salga de la página ni choque con el pie.
            info = hoja.evaluate("""() => {
                const fondo = document.querySelector('.fondo').getBoundingClientRect();
                const cuerpo = document.querySelector('.cuerpo');
                const pie = document.querySelector('.pie').getBoundingClientRect();
                const desbordes = [...document.querySelectorAll('pre, .estacion, .recuerda, .codigo, .pie div')]
                    .filter(el => el.scrollWidth > el.clientWidth + 1).length;
                return { finContenido: fondo.bottom, inicioPie: pie.top, desbordes: desbordes + (cuerpo.scrollHeight > cuerpo.clientHeight + 1 ? 100 : 0) };
            }""")
            if info["finContenido"] > info["inicioPie"] - 16 or info["desbordes"]:
                problemas.append((nombre_archivo(t), info))
            carpeta = os.path.join(SALIDA_BASE, f"Semana{numero(t['semana']):02d}", "Infografias")
            os.makedirs(carpeta, exist_ok=True)
            hoja.screenshot(path=os.path.join(carpeta, nombre_archivo(t)), full_page=False)
        navegador.close()
    for pr in problemas:
        print("REVISAR", pr)
    print("Listo:", len(TEMAS) if not solo else len(solo), "infografías; con problemas:", len(problemas))


if __name__ == "__main__":
    main(sys.argv[1:] or None)
