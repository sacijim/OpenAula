package com.openaula.excepcion;

/** Se lanza cuando el usuario no puede operar sobre un recurso concreto (HTTP 403). */
public class SinPermisoException extends RuntimeException {

    public SinPermisoException(String mensaje) {
        super(mensaje);
    }
}
