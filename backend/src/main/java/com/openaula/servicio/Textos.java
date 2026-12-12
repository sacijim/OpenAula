package com.openaula.servicio;

/** Utilidades pequeñas para normalizar textos recibidos del usuario. */
final class Textos {

    private Textos() {
    }

    /** Quita espacios sobrantes y convierte el texto vacío en null. */
    static String limpio(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.strip();
        return t.isEmpty() ? null : t;
    }
}
