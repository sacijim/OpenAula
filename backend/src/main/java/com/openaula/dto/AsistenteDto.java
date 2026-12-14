package com.openaula.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Mensajes entre Koda (el búho del frontend) y el backend. */
public final class AsistenteDto {

    private AsistenteDto() {
    }

    /** Un turno de la conversación; rol es "usuario" o "asistente". */
    public record Turno(String rol, @Size(max = 4000, message = "El mensaje es demasiado largo") String texto) {
    }

    /** La conversación la guarda el navegador; el servidor no la almacena. */
    public record Consulta(
            @NotNull(message = "Escribe una pregunta") @Size(max = 60, message = "La conversación es demasiado larga")
            List<@jakarta.validation.Valid @NotNull Turno> mensajes,
            Long leccionId) {
    }

    public record Respuesta(String respuesta) {
    }

    public record Estado(boolean activo) {
    }
}
