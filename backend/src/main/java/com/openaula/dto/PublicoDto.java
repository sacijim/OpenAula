package com.openaula.dto;

import com.openaula.modelo.Leccion;
import com.openaula.modelo.Seccion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

/**
 * Lo que ve un visitante sin cuenta en la página de inicio: datos del curso publicado y su temario
 * (títulos y duración de las lecciones, nunca su contenido ni datos internos como identificadores de usuarios).
 */
public final class PublicoDto {

    private PublicoDto() {
    }

    public record LeccionPublica(String titulo, String tipo, int duracionMin) {
        static LeccionPublica de(Leccion l) {
            return new LeccionPublica(l.getTitulo(), l.getTipo().name(), l.getDuracionMin());
        }
    }

    public record SeccionPublica(String titulo, List<LeccionPublica> lecciones) {
        public static SeccionPublica de(Seccion s) {
            return new SeccionPublica(s.getTitulo(), s.getLecciones().stream().map(LeccionPublica::de).toList());
        }
    }

    public record CursoPublico(Long id, String titulo, String descripcion, String objetivos, String requisitos,
                               String publicoObjetivo, String nivel, int duracionMin, String imagenUrl,
                               String idioma, boolean destacado, Long categoriaId, String categoria,
                               List<String> instructores, long lecciones, long matriculas,
                               List<String> etiquetas, LocalDate disponibleHasta, boolean portadaSubida,
                               List<SeccionPublica> temario, BigDecimal precio) {

        public static CursoPublico de(CursoDto.Respuesta r, List<SeccionPublica> temario) {
            List<String> instructores = Stream.concat(Stream.of(r.instructor()),
                    r.colaboradores().stream().map(CursoDto.Instructor::nombre)).toList();
            return new CursoPublico(r.id(), r.titulo(), r.descripcion(), r.objetivos(), r.requisitos(),
                    r.publicoObjetivo(), r.nivel(), r.duracionMin(), r.imagenUrl(), r.idioma(), r.destacado(),
                    r.categoriaId(), r.categoria(), instructores, r.lecciones(), r.matriculas(), r.etiquetas(),
                    r.disponibleHasta(), r.portadaSubida(), temario, r.precio());
        }
    }
}
