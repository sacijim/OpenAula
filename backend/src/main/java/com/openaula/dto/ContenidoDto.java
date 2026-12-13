package com.openaula.dto;

import com.openaula.modelo.Leccion;
import com.openaula.modelo.Material;
import com.openaula.modelo.Seccion;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;

public final class ContenidoDto {

    private ContenidoDto() {
    }

    public enum Direccion { ARRIBA, ABAJO }

    public record SeccionSolicitud(@NotBlank(message = "El título es obligatorio") @Size(max = 150) String titulo) {
    }

    public record LeccionSolicitud(
            @NotBlank(message = "El título es obligatorio") @Size(max = 150) String titulo,
            @NotNull(message = "El tipo es obligatorio") Leccion.Tipo tipo,
            @Min(0) @Max(10000) int duracionMin,
            @Size(max = 500) String descripcion,
            @Size(max = 20000) String contenido,
            @Pattern(regexp = Validaciones.URL_SEGURA, message = Validaciones.MENSAJE_URL) String urlRecurso) {
    }

    public record Movimiento(@NotNull Direccion direccion) {
    }

    public record MaterialEnlace(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 150) String nombre,
            @Size(max = 255) String descripcion,
            @NotBlank @Pattern(regexp = Validaciones.URL_SEGURA, message = Validaciones.MENSAJE_URL) String url) {
    }

    public record MaterialRespuesta(Long id, String nombre, String descripcion, String tipo, String url,
                                    String archivoNombre, boolean permitirDescarga) {
        public static MaterialRespuesta de(Material m) {
            return new MaterialRespuesta(m.getId(), m.getNombre(), m.getDescripcion(), m.getTipo().name(),
                    m.getUrl(), m.getArchivoNombre(), m.isPermitirDescarga());
        }
    }

    public record LeccionRespuesta(Long id, String titulo, String tipo, int duracionMin, String descripcion,
                                   String contenido, String urlRecurso, int orden,
                                   List<MaterialRespuesta> materiales, boolean completada) {
        public static LeccionRespuesta de(Leccion l, Set<Long> completadas) {
            return new LeccionRespuesta(l.getId(), l.getTitulo(), l.getTipo().name(), l.getDuracionMin(),
                    l.getDescripcion(), l.getContenido(), l.getUrlRecurso(), l.getOrden(),
                    l.getMateriales().stream().map(MaterialRespuesta::de).toList(),
                    completadas.contains(l.getId()));
        }
    }

    public record SeccionRespuesta(Long id, String titulo, int orden, List<LeccionRespuesta> lecciones) {
        public static SeccionRespuesta de(Seccion s, Set<Long> completadas) {
            return new SeccionRespuesta(s.getId(), s.getTitulo(), s.getOrden(),
                    s.getLecciones().stream().map(l -> LeccionRespuesta.de(l, completadas)).toList());
        }
    }

    /** Contenido completo de un curso tal como lo ve el usuario actual. */
    public record CursoContenido(Long cursoId, String titulo, String estado, String instructor,
                                 boolean puedeEditar, boolean matriculado, int progreso,
                                 List<SeccionRespuesta> secciones, java.time.LocalDate disponibleHasta,
                                 boolean finalizado, Long categoriaId) {
    }
}
