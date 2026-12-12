package com.openaula.excepcion;

/** Se lanza cuando una operación incumple una regla del negocio (HTTP 409). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
