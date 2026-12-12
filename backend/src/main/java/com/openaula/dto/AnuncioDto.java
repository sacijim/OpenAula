package com.openaula.dto;

import com.openaula.modelo.Anuncio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class AnuncioDto {

    private AnuncioDto() {
    }

    public record Solicitud(
            @NotBlank(message = "El título es obligatorio") @Size(max = 150) String titulo,
            @NotBlank(message = "El contenido es obligatorio") @Size(max = 5000) String contenido) {
    }

    public record Respuesta(Long id, String titulo, String contenido, String autor, LocalDateTime fecha) {
        public static Respuesta de(Anuncio a) {
            return new Respuesta(a.getId(), a.getTitulo(), a.getContenido(), a.getAutor().getNombre(), a.getFecha());
        }
    }
}
