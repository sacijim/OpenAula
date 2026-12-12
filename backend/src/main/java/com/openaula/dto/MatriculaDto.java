package com.openaula.dto;

import com.openaula.modelo.Matricula;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public final class MatriculaDto {

    private MatriculaDto() {
    }

    public record Respuesta(Long id, Long cursoId, String curso, Long estudianteId, String estudiante,
                            String email, LocalDateTime fecha, String estado, int progreso) {
        public static Respuesta de(Matricula m, int progreso) {
            return new Respuesta(m.getId(), m.getCurso().getId(), m.getCurso().getTitulo(),
                    m.getEstudiante().getId(), m.getEstudiante().getNombre(), m.getEstudiante().getEmail(),
                    m.getFecha(), m.getEstado().name(), progreso);
        }
    }

    public record Nueva(@NotNull(message = "El curso es obligatorio") Long cursoId,
                        @NotBlank @Email(message = "Correo no válido") String email) {
    }

    public record MiCurso(Long matriculaId, CursoDto.Respuesta curso, int progreso, String estado,
                          LocalDateTime fecha) {
    }
}
