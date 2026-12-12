package com.openaula.dto;

import java.math.BigDecimal;
import java.util.List;

public final class EstadisticaDto {

    private EstadisticaDto() {
    }

    /** Cuántos estudiantes hay en cada tramo de avance: 0-24 %, 25-49 %, 50-74 %, 75-99 % y 100 %. */
    public record Tramo(String nombre, long estudiantes) {
    }

    public record Leccion(Long id, String seccion, String titulo, long completadas, int porcentaje) {
    }

    public record Evaluacion(Long id, String titulo, long estudiantes, long intentos, BigDecimal promedio,
                             long aprobados, long desaprobados, long porCalificar) {
    }

    public record Curso(Long cursoId, String titulo, long matriculados, long completados, long anulados,
                        int avancePromedio, long certificados, List<Tramo> avance, List<Leccion> lecciones,
                        List<Evaluacion> evaluaciones) {
    }
}
