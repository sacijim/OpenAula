package com.ejemplo.biblioteca.error;

/** Los datos son válidos, pero chocan con una regla (por ejemplo, un ISBN repetido). Se responde 409. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
