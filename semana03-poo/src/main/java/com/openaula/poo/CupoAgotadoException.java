package com.openaula.poo;

/**
 * Excepción propia. Al heredar de Exception (excepción "verificada"), Java obliga a
 * quien llame a matricular() a decidir qué hacer si el curso está lleno.
 */
public class CupoAgotadoException extends Exception {

    public CupoAgotadoException(String curso, int cupos) {
        super("El curso \"" + curso + "\" ya completó sus " + cupos + " cupos");
    }
}
