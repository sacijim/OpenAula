package com.ejemplo.biblioteca.dto;

import com.ejemplo.biblioteca.modelo.Libro;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Lo que entra y lo que sale por la API. La entidad nunca se expone directamente. */
public final class LibroDto {

    private LibroDto() { }

    /** Datos que envía el cliente para crear o editar un libro. */
    public record Solicitud(
            @NotBlank(message = "El título es obligatorio")
            @Size(max = 200, message = "El título admite como máximo 200 caracteres")
            String titulo,

            @NotBlank(message = "El ISBN es obligatorio")
            @Pattern(regexp = "\\d{13}", message = "El ISBN debe tener 13 dígitos")
            String isbn,

            @NotNull(message = "El año es obligatorio")
            @Min(value = 1450, message = "El año no puede ser anterior a 1450")
            @Max(value = 2100, message = "El año no es válido")
            Integer anio,

            @NotNull(message = "Indica cuántos ejemplares hay")
            @Min(value = 0, message = "Los ejemplares no pueden ser negativos")
            Integer ejemplares,

            @NotNull(message = "El autor es obligatorio")
            Long autorId) {
    }

    /** Lo que devuelve la API. */
    public record Respuesta(Long id, String titulo, String isbn, int anio, int ejemplares, String autor) {

        public static Respuesta de(Libro l) {
            return new Respuesta(l.getId(), l.getTitulo(), l.getIsbn(), l.getAnio(), l.getEjemplares(),
                    l.getAutor().getNombre());
        }
    }
}
