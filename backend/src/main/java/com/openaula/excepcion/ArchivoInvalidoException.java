package com.openaula.excepcion;

import org.springframework.http.HttpStatus;

/** El archivo subido no se acepta: formato no permitido (HTTP 415) o demasiado grande (HTTP 413). */
public class ArchivoInvalidoException extends RuntimeException {

    private final HttpStatus estado;

    private ArchivoInvalidoException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public static ArchivoInvalidoException formato(String mensaje) {
        return new ArchivoInvalidoException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, mensaje);
    }

    public static ArchivoInvalidoException tamano(String mensaje) {
        return new ArchivoInvalidoException(HttpStatus.PAYLOAD_TOO_LARGE, mensaje);
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
