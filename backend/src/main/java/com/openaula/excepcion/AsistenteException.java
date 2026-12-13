package com.openaula.excepcion;

import org.springframework.http.HttpStatus;

/** Falla del asistente con su código: 503 sin activar, 429 límite, 502 proveedor. */
public class AsistenteException extends RuntimeException {

    private final HttpStatus estado;

    public AsistenteException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
