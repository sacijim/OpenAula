package com.openaula.dto;

import com.openaula.modelo.Curso;
import com.openaula.modelo.Usuario;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class CursoDto {

    private CursoDto() {
    }

    public record Solicitud(
            @NotBlank(message = "El título es obligatorio") @Size(max = 150) String titulo,
            @Size(max = 5000) String descripcion,
            @Size(max = 5000) String objetivos,
            @Size(max = 3000) String requisitos,
            @Size(max = 3000) String publicoObjetivo,
            @NotNull(message = "El nivel es obligatorio") Curso.Nivel nivel,
            @Min(0) @Max(100000) int duracionMin,
            @Pattern(regexp = Validaciones.URL_SEGURA, message = Validaciones.MENSAJE_URL) String imagenUrl,
            @Pattern(regexp = Validaciones.URL_SEGURA, message = Validaciones.MENSAJE_URL) String videoUrl,
            @Pattern(regexp = "^[a-z]{2}$", message = "Código de idioma de dos letras") String idioma,
            @NotNull(message = "La categoría es obligatoria") Long categoriaId,
            /* Solo el administrador puede asignar el curso a otro instructor. */
            Long instructorId,
            @Size(max = 255) @Pattern(regexp = Validaciones.ETIQUETAS, message = Validaciones.MENSAJE_ETIQUETAS)
            String etiquetas,
            LocalDate disponibleHasta,
            /* Solo quien puede publicar cursos fija el precio; null o 0 = gratuito. */
            @DecimalMin(value = "0", message = "El precio no puede ser negativo")
            @DecimalMax(value = "9999", message = "El precio máximo es 9999") BigDecimal precio) {
    }

    /** El administrador elige qué instructores colaboran en el curso. */
    public record Colaboradores(@NotNull @Size(max = 10) List<Long> ids) {
    }

    public record Instructor(Long id, String nombre) {
        static Instructor de(Usuario u) {
            return new Instructor(u.getId(), u.getNombre());
        }
    }

    public record Respuesta(Long id, String titulo, String descripcion, String objetivos, String requisitos,
                            String publicoObjetivo, String nivel, int duracionMin, String imagenUrl,
                            String videoUrl, String idioma, String estado, boolean destacado,
                            Long categoriaId, String categoria, Long instructorId, String instructor,
                            LocalDateTime creadoEn, LocalDateTime publicadoEn,
                            long matriculas, long lecciones,
                            List<String> etiquetas, LocalDate disponibleHasta, boolean finalizado,
                            boolean portadaSubida, List<Instructor> colaboradores, BigDecimal precio) {

        public static Respuesta de(Curso c, long matriculas, long lecciones) {
            return new Respuesta(c.getId(), c.getTitulo(), c.getDescripcion(), c.getObjetivos(),
                    c.getRequisitos(), c.getPublicoObjetivo(), c.getNivel().name(), c.getDuracionMin(),
                    c.getImagenUrl(), c.getVideoUrl(), c.getIdioma(), c.getEstado().name(), c.isDestacado(),
                    c.getCategoria().getId(), c.getCategoria().getNombre(),
                    c.getInstructor().getId(), c.getInstructor().getNombre(),
                    c.getCreadoEn(), c.getPublicadoEn(), matriculas, lecciones,
                    lista(c.getEtiquetas()), c.getDisponibleHasta(), c.finalizado(), c.getPortadaArchivo() != null,
                    c.getColaboradores().stream().sorted(Comparator.comparing(Usuario::getNombre))
                            .map(Instructor::de).toList(), c.getPrecio());
        }
    }

    /** "java, POO ,netbeans" -> ["java", "poo", "netbeans"] */
    public static List<String> lista(String etiquetas) {
        if (etiquetas == null || etiquetas.isBlank()) {
            return List.of();
        }
        return Arrays.stream(etiquetas.split(",")).map(String::strip).filter(e -> !e.isEmpty()).toList();
    }
}
