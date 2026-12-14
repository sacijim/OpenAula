package com.openaula.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración propia de OpenAula (prefijo "openaula" en application.properties).
 * Los valores sensibles llegan por variables de entorno, nunca escritos en el código.
 *
 * @param frontendUrl   dirección pública del frontend React (para redirigir tras el login)
 * @param jwtSecreto    clave en Base64 de al menos 32 bytes para firmar los tokens JWT
 * @param jwtMinutos    minutos de validez del token
 * @param adminEmails   correos que reciben el rol ADMINISTRADOR al iniciar sesión
 * @param uploadsDir    carpeta donde se guardan los materiales subidos
 * @param maxArchivoMb  tamaño máximo de un material en MB
 * @param asistente     ajustes de Koda, el búho (asistente con IA)
 * @param pagos         Mercado Pago para los cursos de pago
 */
@ConfigurationProperties(prefix = "openaula")
public record OpenAulaProperties(
        String frontendUrl,
        String jwtSecreto,
        int jwtMinutos,
        List<String> adminEmails,
        String uploadsDir,
        int maxArchivoMb,
        Asistente asistente,
        Pagos pagos) {

    public OpenAulaProperties {
        adminEmails = adminEmails == null ? List.of()
                : adminEmails.stream().map(String::trim).map(String::toLowerCase)
                        .filter(e -> !e.isBlank()).toList();
        if (jwtMinutos <= 0) {
            jwtMinutos = 480;
        }
        if (maxArchivoMb <= 0) {
            maxArchivoMb = 25;
        }
        if (asistente == null) {
            asistente = new Asistente(null, null, null, 0);
        }
        if (pagos == null) {
            pagos = new Pagos(null, null, false);
        }
    }

    /**
     * @param clave      clave de la API de Gemini; vacía = asistente desactivado
     * @param modelo     identificador del modelo
     * @param urlBase    solo para pruebas con un servidor falso
     * @param limiteHora preguntas por usuario y por hora
     */
    /**
     * @param token  Access Token de Mercado Pago (de prueba o real); vacío = pagos desactivados
     * @param urlApi solo para pruebas con un servidor falso
     */
    /**
     * @param token      Access Token de Mercado Pago; vacío = sin Mercado Pago
     * @param urlApi     solo para pruebas con un servidor falso
     * @param simulacion pasarela de tarjeta simulada (solo tarjetas de prueba, sin dinero real); se usa
     *                   únicamente si no hay token de Mercado Pago
     */
    public record Pagos(String token, String urlApi, boolean simulacion) {
        public Pagos {
            token = token == null ? "" : token.strip();
            urlApi = urlApi == null || urlApi.isBlank() ? "https://api.mercadopago.com" : urlApi.strip();
        }

        public boolean activos() {
            return !token.isEmpty();
        }

        public boolean simulados() {
            return !activos() && simulacion;
        }
    }

    public record Asistente(String clave, String modelo, String urlBase, int limiteHora) {
        public Asistente {
            clave = clave == null ? "" : clave.strip();
            modelo = modelo == null || modelo.isBlank() ? "gemini-3.5-flash-lite" : modelo.strip();
            urlBase = urlBase == null ? "" : urlBase.strip();
            if (limiteHora <= 0) {
                limiteHora = 30;
            }
        }
    }
}
