package com.openaula.poo;

/**
 * Un record es una clase compacta para datos que no cambian:
 * Java genera automáticamente el constructor, los métodos de lectura, equals y toString.
 */
public record Leccion(String titulo, String tipo, int minutos) {

    public Leccion {
        if (minutos < 0) {
            throw new IllegalArgumentException("La duración no puede ser negativa");
        }
    }
}
