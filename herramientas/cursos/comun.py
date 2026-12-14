"""Piezas compartidas por los cursos."""


def L(titulo, tipo, minutos, descripcion, contenido, materiales=(), url=None):
    """Una lección: {{codigo:Archivo}} y {{salida:Archivo}} se reemplazan por el archivo real y su salida."""
    return dict(titulo=titulo, tipo=tipo, minutos=minutos, descripcion=descripcion,
                contenido=contenido.strip('\n'), materiales=list(materiales), url=url)


def P(tipo, enunciado, extra, puntaje=1):
    """Una pregunta: opciones [(texto, correcta)] o la respuesta esperada si es RESPUESTA_CORTA."""
    return (tipo, enunciado, puntaje, extra)
