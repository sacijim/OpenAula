package com.openaula.dto;

/** Expresiones reutilizadas en las validaciones de los DTO. */
public final class Validaciones {

    /**
     * Solo direcciones http o https, sin espacios ni comillas. Bloquea enlaces
     * peligrosos como "javascript:..." que podrían ejecutar código en el navegador.
     * Se acepta el texto vacío para los campos opcionales.
     */
    public static final String URL_SEGURA = "^$|^https?://[^\\s<>\"'`]{1,490}$";

    public static final String MENSAJE_URL = "Debe ser una dirección http:// o https:// válida";

    /**
     * Etiquetas separadas por comas: solo letras, números, espacios, puntos, # y guiones,
     * de 1 a 30 caracteres cada una y como máximo 10. Así no se cuelan símbolos de código.
     */
    public static final String ETIQUETAS = "^$|^\\s*[\\p{L}\\p{N}][\\p{L}\\p{N} .#+-]{0,29}(\\s*,\\s*[\\p{L}\\p{N}][\\p{L}\\p{N} .#+-]{0,29}){0,9}\\s*$";

    public static final String MENSAJE_ETIQUETAS =
            "Hasta 10 etiquetas separadas por comas, con letras, números, espacios o guiones (máximo 30 caracteres cada una)";

    private Validaciones() {
    }
}
