package com.openaula.dto;

import com.openaula.modelo.Pago;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class PagoDto {

    private PagoDto() {
    }

    /** Dirección de Mercado Pago a la que se envía al estudiante para pagar. */
    public record Inicio(Long pagoId, String urlPago) {
    }

    /** Al volver de Mercado Pago, el frontend pide confirmar el pago con su número. */
    public record Confirmacion(@NotBlank @Pattern(regexp = "^\\d{1,30}$", message = "Número de pago inválido") String pagoExternoId) {
    }

    public record Respuesta(Long id, Long cursoId, String curso, String estudiante, String email, BigDecimal monto,
                            String moneda, String estado, String detalle, String pagoExternoId,
                            LocalDateTime creadoEn, LocalDateTime actualizadoEn) {
        public static Respuesta de(Pago p) {
            return new Respuesta(p.getId(), p.getCurso().getId(), p.getCurso().getTitulo(),
                    p.getEstudiante().getNombre(), p.getEstudiante().getEmail(), p.getMonto(), p.getMoneda(),
                    p.getEstado().name(), p.getDetalle(), p.getPagoExternoId(), p.getCreadoEn(), p.getActualizadoEn());
        }
    }
}
