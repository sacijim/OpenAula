"""
Ejecuta los ejemplos del curso de desarrollo web y guarda su resultado REAL:
  - .js:   se ejecutan con Node.js; la salida de la consola va a salidas/<nombre>.txt
  - .html: se abren en Chromium (Playwright) desde un servidor local; lo que escriben en la consola va a
           salidas/<nombre>.txt y una captura de la página a frontend/public/img-cursos/web/<nombre>.png
Uso:  python herramientas/curso_web/ejecutar.py
"""
import functools
import http.server
import shutil
import subprocess
import threading
from pathlib import Path

from playwright.sync_api import sync_playwright

AQUI = Path(__file__).resolve().parent
SALIDAS = AQUI / 'salidas'
IMAGENES = AQUI.parent.parent / 'frontend' / 'public' / 'img-cursos' / 'web'


def acciones_eventos(p):
    for _ in range(3):
        p.click('#sumar')
    p.click('button[type=submit]')
    p.fill('#correo', 'ana@correo.test')
    p.click('button[type=submit]')


def acciones_tareas(p):
    for t in ['Repasar Flexbox', 'Practicar eventos', 'Subir el proyecto']:
        p.fill('#texto', t)
        p.click('button[type=submit]')
    p.check('li:nth-child(1) input[type=checkbox]')
    p.click('li:nth-child(3) button')


# página: (alto de la ventana, acciones, también en celular)
PAGINAS = {
    '01_primera.html': (300, None, False),
    '02_contenido.html': (720, None, False),
    '03_formulario.html': (620, None, False),
    '04_semantico.html': (640, None, False),
    '05_estilos.html': (320, None, False),
    '06_caja.html': (360, None, False),
    '07_flex.html': (260, None, False),
    '08_grid.html': (330, None, True),
    '12_dom.html': (280, None, False),
    '13_eventos.html': (320, acciones_eventos, False),
    '14_fetch.html': (280, None, False),
    '15_tareas.html': (420, acciones_tareas, False),
}


def main():
    shutil.rmtree(SALIDAS, ignore_errors=True)
    SALIDAS.mkdir()
    IMAGENES.mkdir(parents=True, exist_ok=True)
    for js in sorted(AQUI.glob('*.js')):
        r = subprocess.run(['node', js.name], cwd=AQUI, capture_output=True, text=True, encoding='utf-8', check=True)
        (SALIDAS / f'{js.stem}.txt').write_text(r.stdout, encoding='utf-8')
        print('ok', js.name)

    class Silencioso(http.server.SimpleHTTPRequestHandler):
        def log_message(self, *args):
            pass
    servidor = http.server.ThreadingHTTPServer(('127.0.0.1', 0), functools.partial(Silencioso, directory=str(AQUI)))
    threading.Thread(target=servidor.serve_forever, daemon=True).start()
    base = f'http://127.0.0.1:{servidor.server_address[1]}/'
    with sync_playwright() as pw:
        navegador = pw.chromium.launch()
        for nombre, (alto, acciones, movil) in PAGINAS.items():
            for celular in ([False, True] if movil else [False]):
                pagina = navegador.new_page(viewport={'width': 380 if celular else 760, 'height': alto}, locale='es-PE')
                consola = []
                pagina.on('console', lambda m, c=consola: c.append(m.text))
                pagina.goto(base + nombre)
                pagina.wait_for_load_state('networkidle')
                if acciones:
                    acciones(pagina)
                pagina.wait_for_timeout(300)
                stem = Path(nombre).stem + ('_movil' if celular else '')
                pagina.screenshot(path=str(IMAGENES / f'{stem}.png'), full_page=True)
                if consola and not celular:
                    (SALIDAS / f'{Path(nombre).stem}.txt').write_text('\n'.join(consola) + '\n', encoding='utf-8')
                pagina.close()
                print('ok', stem)
        navegador.close()
    servidor.shutdown()


if __name__ == '__main__':
    main()
