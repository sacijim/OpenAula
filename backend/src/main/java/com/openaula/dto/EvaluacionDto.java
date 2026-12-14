package com.openaula.dto;

import com.openaula.modelo.Evaluacion;
import com.openaula.modelo.Opcion;
import com.openaula.modelo.Pregunta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class EvaluacionDto {

    private EvaluacionDto() {
    }

    public record Solicitud(
            @NotBlank(message = "El título es obligatorio") @Size(max = 150) String titulo,
            @Size(max = 5000) String instrucciones,
            Long leccionId,
            @Min(0) @Max(100) int minimoAprobar,
            @Min(1) @Max(600) Integer tiempoLimiteMin,
            @Min(1) @Max(50) Integer intentosMax,
            boolean ordenAleatorio) {
    }

    public record Respuesta(Long id, Long cursoId, String titulo, String instrucciones, Long leccionId,
                            String leccion, int minimoAprobar, Integer tiempoLimiteMin, Integer intentosMax,
                            boolean ordenAleatorio, String estado, int preguntas, BigDecimal puntajeTotal,
                            long intentosRealizados) {
        public static Respuesta de(Evaluacion e, long intentos) {
            BigDecimal total = e.getPreguntas().stream().map(Pregunta::getPuntaje)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new Respuesta(e.getId(), e.getCurso().getId(), e.getTitulo(), e.getInstrucciones(),
                    e.getLeccion() == null ? null : e.getLeccion().getId(),
                    e.getLeccion() == null ? null : e.getLeccion().getTitulo(),
                    e.getMinimoAprobar(), e.getTiempoLimiteMin(), e.getIntentosMax(), e.isOrdenAleatorio(),
                    e.getEstado().name(), e.getPreguntas().size(), total, intentos);
        }
    }

    public record OpcionSolicitud(@NotBlank @Size(max = 500) String texto, boolean correcta) {
    }

    public record PreguntaSolicitud(
            @NotNull(message = "El tipo es obligatorio") Pregunta.Tipo tipo,
            @NotBlank(message = "El enunciado es obligatorio") @Size(max = 5000) String enunciado,
            @NotNull @DecimalMin(value = "0.5") @DecimalMax(value = "100") BigDecimal puntaje,
            @Size(max = 255) String respuestaEsperada,
            @Size(max = 10) List<@Valid OpcionSolicitud> opciones) {
    }

    public record OpcionRespuesta(Long id, String texto, boolean correcta) {
        public static OpcionRespuesta de(Opcion o) {
            return new OpcionRespuesta(o.getId(), o.getTexto(), o.isCorrecta());
        }
    }

    /** Vista del instructor: incluye cuál es la respuesta correcta. */
    public record PreguntaRespuesta(Long id, String tipo, String enunciado, BigDecimal puntaje, int orden,
                                    String respuestaEsperada, List<OpcionRespuesta> opciones) {
        public static PreguntaRespuesta de(Pregunta p) {
            return new PreguntaRespuesta(p.getId(), p.getTipo().name(), p.getEnunciado(), p.getPuntaje(),
                    p.getOrden(), p.getRespuestaEsperada(), p.getOpciones().stream().map(OpcionRespuesta::de).toList());
        }
    }

    // ---------- Vista del estudiante (sin respuestas correctas) ----------

    public record OpcionExamen(Long id, String texto) {
    }

    public record PreguntaExamen(Long id, String tipo, String enunciado, BigDecimal puntaje,
                                 List<OpcionExamen> opciones) {
        public static PreguntaExamen de(Pregunta p) {
            return new PreguntaExamen(p.getId(), p.getTipo().name(), p.getEnunciado(), p.getPuntaje(),
                    p.getOpciones().stream().map(o -> new OpcionExamen(o.getId(), o.getTexto())).toList());
        }
    }

    public record IntentoIniciado(Long intentoId, Long evaluacionId, String titulo, String instrucciones,
                                  LocalDateTime inicio, LocalDateTime venceEn, List<PreguntaExamen> preguntas) {
    }

    public record RespuestaEnvio(@NotNull Long preguntaId, Long opcionId, @Size(max = 10000) String texto) {
    }

    public record Envio(@NotNull @Size(max = 200) List<@Valid RespuestaEnvio> respuestas) {
    }

    public record DetalleRespuesta(Long respuestaId, Long preguntaId, String enunciado, String tipo,
                                   String respuesta, Boolean correcta, BigDecimal puntajeObtenido,
                                   BigDecimal puntajeMaximo, boolean calificada) {
    }

    /** cursoId: para volver al curso desde la pantalla del resultado. */
    public record Resultado(Long intentoId, Long evaluacionId, Long cursoId, String evaluacion, Long estudianteId,
                            String estudiante, LocalDateTime inicio, LocalDateTime fin, BigDecimal puntaje,
                            BigDecimal puntajeMaximo, BigDecimal porcentaje, Boolean aprobado, String estado,
                            List<DetalleRespuesta> detalle) {
    }

    public record Calificacion(@NotNull @DecimalMin("0") BigDecimal puntaje) {
    }
}
