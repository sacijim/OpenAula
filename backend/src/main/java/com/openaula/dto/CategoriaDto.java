package com.openaula.dto;

import com.openaula.modelo.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CategoriaDto {

    private CategoriaDto() {
    }

    public record Solicitud(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
            @Size(max = 255) String descripcion) {
    }

    public record Respuesta(Long id, String nombre, String descripcion) {
        public static Respuesta de(Categoria c) {
            return new Respuesta(c.getId(), c.getNombre(), c.getDescripcion());
        }
    }
}
