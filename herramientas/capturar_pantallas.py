# -*- coding: utf-8 -*-
"""
Toma las capturas de la aplicación en ejecución que usan los informes y el manual.

Antes de ejecutar:
  1. MySQL con 01, 02 y 03_datos_demo.sql cargados.
  2. Backend corriendo en http://localhost:8080 con JWT_SECRETO definido.
  3. Frontend corriendo en http://localhost:5173 (npm run dev).
  4. Mismo JWT_SECRETO en esta terminal.

Uso:  python capturar_pantallas.py [portada.png]
Las imágenes quedan en herramientas/capturas/. Si se indica una imagen, primero se sube
como portada del curso 1 (como lo haría la instructora). Después se hace un recorrido
real: la estudiante 4 termina el curso y rinde la evaluación, la instructora 2 califica
el ensayo, se emite el certificado y se capturan certificados, avisos y estadísticas.
Necesita la base de datos demo recién cargada.
"""
import json
import os
import sys
import urllib.request

from playwright.sync_api import sync_playwright

from token_demo import token

FRONT = os.environ.get("FRONT_URL", "http://localhost:5173")
API = os.environ.get("API_URL", "http://localhost:8080")
SALIDA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "capturas")

# (archivo, usuario_id o None, ruta, acción opcional antes de capturar)
CAPTURAS = [
    ("login.png", None, "/login", None),
    ("admin_resumen.png", 1, "/resumen", None),
    ("usuarios_instructores.png", 1, "/personas/instructores", None),
    ("roles_permisos.png", 1, "/personas/roles", None),
    ("admin_cursos.png", 1, "/cursos", None),
    ("categorias.png", 1, "/categorias", None),
    ("matriculas.png", 1, "/matriculas", None),
    ("curso_general.png", 2, "/cursos/1", None),
    ("curso_contenido.png", 2, "/cursos/1", "text=Contenido"),
    ("modal_leccion.png", 2, "/cursos/1", ["text=Contenido", "button:has-text('Lección') >> nth=0"]),
    ("modal_materiales.png", 2, "/cursos/1", ["text=Contenido", "button:has-text('Materiales') >> nth=1"]),
    ("evaluacion_editor.png", 2, "/evaluaciones/1", None),
    ("catalogo.png", 4, "/catalogo", None),
    ("aula.png", 4, "/aula/1", None),
    ("mis_cursos.png", 4, "/mis-cursos", None),
    ("sin_permiso.png", 4, "/cursos", None),
]


def llamar(usuario, metodo, ruta, cuerpo=None):
    """Petición directa a la API con el token del usuario (para preparar datos reales)."""
    datos = None if cuerpo is None else json.dumps(cuerpo).encode("utf-8")
    pedido = urllib.request.Request(API + "/api" + ruta, data=datos, method=metodo,
                                    headers={"Authorization": "Bearer " + token(usuario),
                                             "Content-Type": "application/json; charset=utf-8"})
    with urllib.request.urlopen(pedido) as r:
        texto = r.read().decode("utf-8")
        return json.loads(texto) if texto else None


def subir_portada(ruta_imagen):
    """Sube la portada del curso 1 como la instructora (multipart/form-data)."""
    limite = "----openaula"
    with open(ruta_imagen, "rb") as f:
        contenido = f.read()
    cuerpo = (f"--{limite}\r\nContent-Disposition: form-data; name=\"archivo\"; filename=\"portada.png\"\r\n"
              "Content-Type: image/png\r\n\r\n").encode() + contenido + f"\r\n--{limite}--\r\n".encode()
    pedido = urllib.request.Request(API + "/api/cursos/1/portada", data=cuerpo, method="POST",
                                    headers={"Authorization": "Bearer " + token(2),
                                             "Content-Type": f"multipart/form-data; boundary={limite}"})
    urllib.request.urlopen(pedido).read()
    print("ok portada subida")


def esperar(pagina):
    """Espera a que cargue la página y a que React termine de pedir sus datos (sin depender de "networkidle")."""
    pagina.wait_for_load_state("load")
    pagina.wait_for_function("() => !document.querySelector('.cargando')", timeout=15000)
    pagina.wait_for_timeout(600)


def abrir(navegador, usuario, ruta):
    contexto = navegador.new_context(viewport={"width": 1440, "height": 900}, device_scale_factor=1, locale="es-PE", bypass_csp=True)
    pagina = contexto.new_page()
    pagina.goto(FRONT + "/login")
    pagina.evaluate("t => localStorage.setItem('openaula_token', t)", token(usuario))
    pagina.goto(FRONT + ruta)
    esperar(pagina)
    return contexto, pagina


def capturar_evaluacion(navegador):
    """rendir.png, resultado.png y calificar.png: la estudiante 4 rinde de verdad la
    evaluación 1 (con un ensayo) y la instructora 2 abre el intento para calificarlo.
    Necesita la base de datos demo recién cargada (la estudiante aún no tiene intentos)."""
    for leccion in (4, 5):  # lo que le faltaba a la estudiante para terminar el curso
        llamar(4, "PUT", f"/lecciones/{leccion}/completada", {"completada": True})
    contexto, pagina = abrir(navegador, 4, "/evaluaciones/1/rendir")
    pagina.click("label:has-text('El JDK')")
    pagina.click("label:has-text('Falso')")
    pagina.fill("input[placeholder='Tu respuesta']", "String")
    pagina.fill("textarea[placeholder='Escribe tu respuesta']",
                "Un programa es una lista de instrucciones que la computadora sigue paso a paso "
                "para resolver un problema, como una receta de cocina.")
    pagina.wait_for_timeout(500)
    pagina.screenshot(path=os.path.join(SALIDA, "rendir.png"))
    print("ok rendir.png")
    pagina.click("button:has-text('Enviar respuestas')")
    pagina.click(".modal button:text-is('Enviar')")
    pagina.wait_for_url("**/intentos/*")
    esperar(pagina)
    pagina.wait_for_selector(".aviso", state="detached", timeout=15000)  # sin el aviso flotante
    pagina.screenshot(path=os.path.join(SALIDA, "resultado.png"))
    print("ok resultado.png")
    ruta_intento = pagina.url.replace(FRONT, "")
    contexto.close()

    # La instructora ve el aviso del ensayo en su campana.
    contexto, pagina = abrir(navegador, 2, "/cursos")
    pagina.click("button.campana-boton")
    pagina.wait_for_selector(".campana-panel")
    pagina.wait_for_timeout(400)
    pagina.screenshot(path=os.path.join(SALIDA, "notificaciones.png"))
    print("ok notificaciones.png")
    contexto.close()

    contexto, pagina = abrir(navegador, 2, ruta_intento)
    campo = pagina.locator("input[aria-label='Puntaje']")
    campo.scroll_into_view_if_needed()
    campo.fill("2")
    pagina.wait_for_timeout(500)
    pagina.screenshot(path=os.path.join(SALIDA, "calificar.png"))
    print("ok calificar.png")
    pagina.click("button:has-text('Guardar nota')")
    pagina.wait_for_selector("text=Aprobado")
    contexto.close()

    # Al aprobar, el certificado se emitió solo.
    codigo = llamar(4, "GET", "/certificados/mios")[0]["codigo"]
    contexto, pagina = abrir(navegador, 4, f"/verificar/{codigo}")
    pagina.wait_for_selector(".certificado")
    pagina.wait_for_timeout(500)
    pagina.screenshot(path=os.path.join(SALIDA, "certificado.png"), full_page=True)
    print("ok certificado.png", codigo)
    contexto.close()

    contexto, pagina = abrir(navegador, 1, "/certificados")
    pagina.wait_for_timeout(500)
    pagina.screenshot(path=os.path.join(SALIDA, "certificados_admin.png"))
    print("ok certificados_admin.png")
    contexto.close()

    contexto, pagina = abrir(navegador, 2, "/cursos/1")
    pagina.click("button[role='tab']:has-text('Estadísticas')")
    pagina.wait_for_selector("text=Distribución del avance")
    pagina.wait_for_timeout(500)
    pagina.screenshot(path=os.path.join(SALIDA, "estadisticas.png"), full_page=True)
    print("ok estadisticas.png")
    contexto.close()


def capturar_editor(navegador):
    """Editor de lecciones con formato, en vista previa."""
    contexto, pagina = abrir(navegador, 2, "/cursos/1")
    pagina.click("button[role='tab']:has-text('Contenido')")
    pagina.click("button[title='Editar'] >> nth=1")
    pagina.wait_for_selector(".editor-formato")
    pagina.click(".editor-boton:has-text('Vista previa')")
    pagina.locator(".editor-formato").scroll_into_view_if_needed()
    pagina.wait_for_timeout(500)
    pagina.screenshot(path=os.path.join(SALIDA, "editor_formato.png"))
    print("ok editor_formato.png")
    contexto.close()


def main():
    os.makedirs(SALIDA, exist_ok=True)
    with sync_playwright() as p:
        if len(sys.argv) > 1:
            subir_portada(sys.argv[1])
        navegador = p.chromium.launch(args=["--lang=es"])
        for archivo, usuario, ruta, accion in CAPTURAS:
            contexto = navegador.new_context(viewport={"width": 1440, "height": 900}, device_scale_factor=1, locale="es-PE", bypass_csp=True)
            pagina = contexto.new_page()
            pagina.goto(FRONT + "/login")
            if usuario:
                pagina.evaluate("t => localStorage.setItem('openaula_token', t)", token(usuario))
            pagina.goto(FRONT + ruta)
            # El panel de cuentas de prueba solo existe en desarrollo: se oculta para mostrar lo mismo que en producción.
            pagina.add_style_tag(content='.acceso-demo { display: none }')
            esperar(pagina)
            for paso in ([accion] if isinstance(accion, str) else accion or []):
                pagina.click(paso)
                pagina.wait_for_timeout(600)
            pagina.wait_for_timeout(500)
            pagina.screenshot(path=os.path.join(SALIDA, archivo))
            print("ok", archivo)
            contexto.close()
        capturar_editor(navegador)
        capturar_evaluacion(navegador)
        navegador.close()


if __name__ == "__main__":
    main()
