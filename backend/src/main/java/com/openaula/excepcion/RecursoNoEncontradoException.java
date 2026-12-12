package com.openaula.excepcion;

/** Se lanza cuando se busca un registro que no existe (HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, Object id) {
        // Redacción neutra: sirve igual para "Curso", "Evaluación", "Lección"...
        super(recurso + " (id " + id + ") no existe");
    }

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
