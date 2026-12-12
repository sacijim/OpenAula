package com.openaula.servicio;

import com.openaula.dto.EstadisticaDto;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Evaluacion;
import com.openaula.modelo.Intento;
import com.openaula.modelo.Leccion;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Seccion;
import com.openaula.repositorio.CertificadoRepository;
import com.openaula.repositorio.EvaluacionRepository;
import com.openaula.repositorio.IntentoRepository;
import com.openaula.repositorio.LeccionRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tablero del curso: como el registro de asistencia y notas de un profesor,
 * resume cuánto avanzaron los estudiantes y cómo les fue en las evaluaciones.
 */
@Service
@Transactional(readOnly = true)
public class EstadisticaService {

    private final CursoService cursos;
    private final MatriculaRepository matriculas;
    private final EvaluacionRepository evaluaciones;
    private final IntentoRepository intentos;
    private final CertificadoRepository certificados;
    private final ControlAcceso acceso;
    private final LeccionRepository lecciones;

    public EstadisticaService(CursoService cursos, MatriculaRepository matriculas, EvaluacionRepository evaluaciones,
                              IntentoRepository intentos, CertificadoRepository certificados, ControlAcceso acceso,
                              LeccionRepository lecciones) {
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.evaluaciones = evaluaciones;
        this.intentos = intentos;
        this.certificados = certificados;
        this.acceso = acceso;
        this.lecciones = lecciones;
    }

    public EstadisticaDto.Curso delCurso(Long cursoId, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        acceso.exigirGestion(u, curso);

        List<Matricula> todas = matriculas.delCurso(cursoId);
        List<Matricula> vigentes = todas.stream().filter(m -> m.getEstado() != Matricula.Estado.ANULADA).toList();
        List<Long> idsLecciones = lecciones.idsPorCurso(cursoId);
        long completados = 0;
        long[] tramos = new long[5];
        int suma = 0;
        for (Matricula m : vigentes) {
            int p = MatriculaService.progreso(m, idsLecciones);
            suma += p;
            completados += p >= 100 ? 1 : 0;
            tramos[p >= 100 ? 4 : p / 25]++;
        }
        List<EstadisticaDto.Tramo> distribucion = List.of(
                new EstadisticaDto.Tramo("0–24 %", tramos[0]), new EstadisticaDto.Tramo("25–49 %", tramos[1]),
                new EstadisticaDto.Tramo("50–74 %", tramos[2]), new EstadisticaDto.Tramo("75–99 %", tramos[3]),
                new EstadisticaDto.Tramo("100 %", tramos[4]));

        List<EstadisticaDto.Leccion> porLeccion = new ArrayList<>();
        for (Seccion s : curso.getSecciones()) {
            for (Leccion l : s.getLecciones()) {
                long hechas = vigentes.stream().filter(m -> m.getLeccionesCompletadas().contains(l.getId())).count();
                porLeccion.add(new EstadisticaDto.Leccion(l.getId(), s.getTitulo(), l.getTitulo(), hechas,
                        vigentes.isEmpty() ? 0 : (int) Math.round(hechas * 100.0 / vigentes.size())));
            }
        }

        List<EstadisticaDto.Evaluacion> porEvaluacion = evaluaciones.findByCursoIdOrderByIdAsc(cursoId).stream()
                .map(this::resumen).toList();

        return new EstadisticaDto.Curso(curso.getId(), curso.getTitulo(), vigentes.size(),
                completados,
                todas.size() - vigentes.size(),
                vigentes.isEmpty() ? 0 : Math.round((float) suma / vigentes.size()),
                certificados.countByCursoIdAndRevocadoFalse(cursoId), distribucion, porLeccion, porEvaluacion);
    }

    private EstadisticaDto.Evaluacion resumen(Evaluacion e) {
        List<Intento> enviados = intentos.findByEvaluacionIdAndEstadoNot(e.getId(), Intento.Estado.EN_CURSO);
        List<BigDecimal> notas = enviados.stream().map(Intento::getPorcentaje).filter(Objects::nonNull).toList();
        BigDecimal promedio = notas.isEmpty() ? null
                : notas.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(notas.size()), 1, RoundingMode.HALF_UP);
        return new EstadisticaDto.Evaluacion(e.getId(), e.getTitulo(),
                enviados.stream().map(i -> i.getEstudiante().getId()).distinct().count(), enviados.size(), promedio,
                enviados.stream().filter(i -> Boolean.TRUE.equals(i.getAprobado())).count(),
                enviados.stream().filter(i -> Boolean.FALSE.equals(i.getAprobado())).count(),
                enviados.stream().filter(i -> i.getEstado() == Intento.Estado.POR_CALIFICAR).count());
    }
}
