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
     * Etiquetas (opcionales) separadas por comas o escritas como #java #poo: solo letras, números, espacios,
     * puntos, # y guiones, de 1 a 30 caracteres cada una. Así no se cuelan símbolos de código. El máximo de
     * etiquetas (MAX_ETIQUETAS) se revisa después de separarlas.
     */
    public static final String ETIQUETAS = "^$|^\\s*#?[\\p{L}\\p{N}][\\p{L}\\p{N} .#+-]{0,29}(\\s*,\\s*#?[\\p{L}\\p{N}][\\p{L}\\p{N} .#+-]{0,29}){0,9}\\s*$";

    public static final int MAX_ETIQUETAS = 3;

    public static final String MENSAJE_ETIQUETAS =
            "Opcional: hasta 3 etiquetas separadas por comas (java, poo) o con # (#java #poo), con letras, números, espacios o guiones";

    private Validaciones() {
    }
}
