package com.openaula.dto;

import com.openaula.modelo.Certificado;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class CertificadoDto {

    private CertificadoDto() {
    }

    public record Respuesta(Long id, String codigo, Long cursoId, String curso, String instructor,
                            Long estudianteId, String estudiante, String email, LocalDateTime emitidoEn,
                            int duracionMin, boolean manual, boolean revocado, LocalDateTime revocadoEn,
                            String motivo) {
        public static Respuesta de(Certificado c) {
            return new Respuesta(c.getId(), c.getCodigo(), c.getCurso().getId(), c.getCurso().getTitulo(),
                    c.getCurso().getInstructor().getNombre(), c.getEstudiante().getId(),
                    c.getEstudiante().getNombre(), c.getEstudiante().getEmail(), c.getEmitidoEn(),
                    c.getCurso().getDuracionMin(), c.isManual(), c.isRevocado(), c.getRevocadoEn(), c.getMotivo());
        }
    }

    /**
     * Lo que ve cualquier persona al verificar un código: sin correo ni datos
     * internos, solo lo que figura impreso en el certificado.
     */
    public record Verificacion(boolean valido, String codigo, String estudiante, String curso, String instructor,
                               LocalDateTime emitidoEn, int duracionMin, boolean revocado) {
        public static Verificacion de(Certificado c) {
            return new Verificacion(!c.isRevocado(), c.getCodigo(), c.getEstudiante().getNombre(),
                    c.getCurso().getTitulo(), c.getCurso().getInstructor().getNombre(), c.getEmitidoEn(),
                    c.getCurso().getDuracionMin(), c.isRevocado());
        }
    }

    public record Emision(@NotNull(message = "Elige el curso") Long cursoId,
                          @NotBlank @Email(message = "Correo no válido") @Size(max = 150) String email) {
    }

    public record Revocacion(@NotBlank(message = "Indica el motivo") @Size(max = 255) String motivo) {
    }
}
