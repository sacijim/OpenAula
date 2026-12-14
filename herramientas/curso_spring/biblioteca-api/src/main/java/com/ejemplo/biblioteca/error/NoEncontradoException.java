package com.ejemplo.biblioteca.error;

/** Se lanza cuando el recurso pedido no existe. El manejador global la convierte en 404. */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
