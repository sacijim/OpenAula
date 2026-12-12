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
 */
@ConfigurationProperties(prefix = "openaula")
public record OpenAulaProperties(
        String frontendUrl,
        String jwtSecreto,
        int jwtMinutos,
        List<String> adminEmails,
        String uploadsDir,
        int maxArchivoMb) {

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
    }
}
