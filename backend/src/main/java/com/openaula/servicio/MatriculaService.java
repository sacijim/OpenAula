package com.openaula.servicio;

import com.openaula.dto.CursoDto;
import com.openaula.dto.MatriculaDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Leccion;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Notificacion;
import com.openaula.modelo.Rol;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.LeccionRepository;
import com.openaula.modelo.Pago;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.PagoRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Matrículas y avance de los estudiantes. */
@Service
@Transactional
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final LeccionRepository lecciones;
    private final UsuarioRepository usuarios;
    private final CursoService cursos;
    private final ControlAcceso acceso;
    private final CertificadoService certificados;
    private final NotificacionService avisos;
    private final PagoRepository pagos;

    public MatriculaService(MatriculaRepository matriculas, LeccionRepository lecciones, UsuarioRepository usuarios,
                            CursoService cursos, ControlAcceso acceso, CertificadoService certificados,
                            NotificacionService avisos, PagoRepository pagos) {
        this.matriculas = matriculas;
        this.lecciones = lecciones;
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.acceso = acceso;
        this.certificados = certificados;
        this.avisos = avisos;
        this.pagos = pagos;
    }

    /** El propio estudiante se inscribe en un curso publicado. */
    public MatriculaDto.Respuesta matricularme(Long cursoId, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        if (curso.getEstado() != Curso.Estado.PUBLICADO) {
            throw new ReglaNegocioException("Solo puedes matricularte en cursos publicados");
        }
        if (curso.esInstructor(u.id())) {
            throw new ReglaNegocioException("Eres instructor de este curso");
        }
        exigirVigente(curso);
        if (curso.esDePago() && !pagos.existsByCursoIdAndEstudianteIdAndEstado(cursoId, u.id(), Pago.Estado.APROBADO)) {
            throw new ReglaNegocioException("Este curso es de pago: cómpralo para matricularte");
        }
        return respuesta(inscribir(curso, usuarios.getReferenceById(u.id())));
    }

    /** Un pago aprobado matricula al estudiante; si ya lo estaba, no cambia nada. */
    void inscribirPorPago(Curso curso, Usuario estudiante) {
        Matricula m = matriculas.findByCursoIdAndEstudianteId(curso.getId(), estudiante.getId()).orElse(null);
        if (m == null || m.getEstado() == Matricula.Estado.ANULADA) {
            inscribir(curso, estudiante);
        }
    }

    /** El administrador matricula a una persona por su correo. */
    public MatriculaDto.Respuesta matricular(MatriculaDto.Nueva datos) {
        Curso curso = cursos.obtener(datos.cursoId());
        Usuario estudiante = usuarios.findByEmailIgnoreCase(datos.email().trim())
                .orElseThrow(() -> new ReglaNegocioException("No existe un usuario con ese correo"));
        if (!Rol.ESTUDIANTE.equals(estudiante.getRol().getNombre())) {
            throw new ReglaNegocioException("Solo se matriculan usuarios con rol ESTUDIANTE");
        }
        Matricula m = inscribir(curso, estudiante);
        avisos.avisar(estudiante, Notificacion.Tipo.MATRICULA, "Te matricularon en un curso",
                "Ya tienes acceso a " + curso.getTitulo() + ".", "/aula/" + curso.getId());
        return respuesta(m);
    }

    private Matricula inscribir(Curso curso, Usuario estudiante) {
        Matricula m = matriculas.findByCursoIdAndEstudianteId(curso.getId(), estudiante.getId()).orElse(null);
        if (m != null && m.getEstado() != Matricula.Estado.ANULADA) {
            throw new ReglaNegocioException("La persona ya está matriculada en este curso");
        }
        if (m == null) {
            m = new Matricula();
            m.setCurso(curso);
            m.setEstudiante(estudiante);
        }
        m.setEstado(Matricula.Estado.ACTIVA);
        return matriculas.save(m);
    }

    public MatriculaDto.Respuesta anular(Long id) {
        Matricula m = matriculas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Matrícula", id));
        m.setEstado(Matricula.Estado.ANULADA);
        return respuesta(m);
    }

    @Transactional(readOnly = true)
    public List<MatriculaDto.Respuesta> listar(Long cursoId) {
        return respuestas(matriculas.listar(cursoId));
    }

    @Transactional(readOnly = true)
    public List<MatriculaDto.Respuesta> estudiantesDelCurso(Long cursoId, UsuarioAutenticado u) {
        acceso.exigirGestion(u, cursos.obtener(cursoId));
        return respuestas(matriculas.delCurso(cursoId));
    }

    @Transactional(readOnly = true)
    public List<MatriculaDto.MiCurso> misCursos(UsuarioAutenticado u) {
        List<Matricula> lista = matriculas.delEstudiante(u.id()).stream()
                .filter(m -> m.getCurso().getEstado() == Curso.Estado.PUBLICADO).toList();
        Map<Long, CursoDto.Respuesta> porCurso = cursos.respuestas(lista.stream().map(Matricula::getCurso).toList())
                .stream().collect(Collectors.toMap(CursoDto.Respuesta::id, Function.identity()));
        return lista.stream().map(m -> new MatriculaDto.MiCurso(m.getId(), porCurso.get(m.getCurso().getId()),
                progreso(m), m.getEstado().name(), m.getFecha())).toList();
    }

    /** Marca o desmarca una lección como completada por el estudiante. */
    public int marcarLeccion(Long leccionId, boolean completada, UsuarioAutenticado u) {
        Leccion leccion = lecciones.findById(leccionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Lección", leccionId));
        Curso curso = leccion.getSeccion().getCurso();
        Matricula m = matriculas.findByCursoIdAndEstudianteId(curso.getId(), u.id())
                .filter(x -> x.getEstado() != Matricula.Estado.ANULADA)
                .orElseThrow(() -> new SinPermisoException("No estás matriculado en este curso"));
        exigirVigente(curso);
        if (completada) {
            m.getLeccionesCompletadas().add(leccionId);
        } else {
            m.getLeccionesCompletadas().remove(leccionId);
        }
        int avance = progreso(m);
        m.setEstado(avance >= 100 ? Matricula.Estado.COMPLETADA : Matricula.Estado.ACTIVA);
        if (avance >= 100) {
            matriculas.flush();
            certificados.revisar(curso, u.id());
        }
        return avance;
    }

    /** Después de la fecha "disponible hasta" ya no se puede matricular ni avanzar. */
    static void exigirVigente(Curso curso) {
        if (curso.finalizado()) {
            throw new ReglaNegocioException("El curso finalizó el " + curso.getDisponibleHasta()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }

    int progreso(Matricula m) {
        return progreso(m, lecciones.idsPorCurso(m.getCurso().getId()));
    }

    static int progreso(Matricula m, List<Long> ids) {
        if (ids.isEmpty()) {
            return 0;
        }
        long hechas = ids.stream().filter(m.getLeccionesCompletadas()::contains).count();
        return (int) Math.round(hechas * 100.0 / ids.size());
    }

    /** Las lecciones de cada curso se consultan una sola vez, aunque tenga cientos de matrículas. */
    private List<MatriculaDto.Respuesta> respuestas(List<Matricula> lista) {
        Map<Long, List<Long>> leccionesPorCurso = new HashMap<>();
        return lista.stream().map(m -> MatriculaDto.Respuesta.de(m, progreso(m,
                leccionesPorCurso.computeIfAbsent(m.getCurso().getId(), lecciones::idsPorCurso)))).toList();
    }

    private MatriculaDto.Respuesta respuesta(Matricula m) {
        return MatriculaDto.Respuesta.de(m, progreso(m));
    }
}
