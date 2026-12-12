package com.openaula.servicio;

import com.openaula.dto.CertificadoDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Certificado;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Evaluacion;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Notificacion;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.CertificadoRepository;
import com.openaula.repositorio.EvaluacionRepository;
import com.openaula.repositorio.IntentoRepository;
import com.openaula.repositorio.LeccionRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Certificados de finalización. Funcionan como un diploma con número de serie:
 * se entregan al cumplir los requisitos del curso y cualquiera puede comprobar
 * su autenticidad con el código, sin iniciar sesión.
 */
@Service
@Transactional
public class CertificadoService {

    /** Sin letras ni números que se confunden al leerlos (0/O, 1/I/L). */
    private static final String ALFABETO = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final SecureRandom AZAR = new SecureRandom();
    private static final String NO_EXISTE = "No existe un certificado con ese código";

    private final CertificadoRepository certificados;
    private final MatriculaRepository matriculas;
    private final LeccionRepository lecciones;
    private final EvaluacionRepository evaluaciones;
    private final IntentoRepository intentos;
    private final UsuarioRepository usuarios;
    private final CursoService cursos;
    private final NotificacionService avisos;

    public CertificadoService(CertificadoRepository certificados, MatriculaRepository matriculas,
                              LeccionRepository lecciones, EvaluacionRepository evaluaciones,
                              IntentoRepository intentos, UsuarioRepository usuarios, CursoService cursos,
                              NotificacionService avisos) {
        this.certificados = certificados;
        this.matriculas = matriculas;
        this.lecciones = lecciones;
        this.evaluaciones = evaluaciones;
        this.intentos = intentos;
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.avisos = avisos;
    }

    // ---------------- Emisión automática ----------------

    /**
     * Revisa si el estudiante ya cumple los requisitos del curso y, si es así, emite su
     * certificado. Requisitos: completar todas las lecciones y aprobar cada evaluación
     * publicada. Un certificado revocado no se vuelve a emitir solo.
     */
    public Optional<Certificado> revisar(Curso curso, Long estudianteId) {
        if (certificados.findByCursoIdAndEstudianteId(curso.getId(), estudianteId).isPresent()) {
            return Optional.empty();
        }
        Matricula m = matriculas.findByCursoIdAndEstudianteId(curso.getId(), estudianteId)
                .filter(x -> x.getEstado() != Matricula.Estado.ANULADA).orElse(null);
        if (m == null || !leccionesCompletas(m) || !evaluacionesAprobadas(curso, estudianteId)) {
            return Optional.empty();
        }
        return Optional.of(emitir(curso, m.getEstudiante(), false));
    }

    private boolean leccionesCompletas(Matricula m) {
        List<Long> ids = lecciones.idsPorCurso(m.getCurso().getId());
        return !ids.isEmpty() && m.getLeccionesCompletadas().containsAll(ids);
    }

    private boolean evaluacionesAprobadas(Curso curso, Long estudianteId) {
        return evaluaciones.findByCursoIdAndEstadoOrderByIdAsc(curso.getId(), Evaluacion.Estado.PUBLICADA).stream()
                .allMatch(e -> intentos.existsByEvaluacionIdAndEstudianteIdAndAprobadoTrue(e.getId(), estudianteId));
    }

    private Certificado emitir(Curso curso, Usuario estudiante, boolean manual) {
        Certificado c = new Certificado();
        c.setCodigo(nuevoCodigo());
        c.setCurso(curso);
        c.setEstudiante(estudiante);
        c.setManual(manual);
        c = certificados.save(c);
        avisos.avisar(estudiante, Notificacion.Tipo.CERTIFICADO, "¡Obtuviste tu certificado!",
                "Completaste el curso " + curso.getTitulo() + ". Ya puedes descargar tu certificado.",
                "/verificar/" + c.getCodigo());
        return c;
    }

    /** Código como OA-7KQ2-M9XT: 31^8 combinaciones, imposible de adivinar por tanteo. */
    private String nuevoCodigo() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder("OA-");
            for (int i = 0; i < 8; i++) {
                if (i == 4) {
                    sb.append('-');
                }
                sb.append(ALFABETO.charAt(AZAR.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (certificados.existsByCodigo(codigo));
        return codigo;
    }

    // ---------------- Gestión (permiso CERTIFICADOS_GESTIONAR) ----------------

    @Transactional(readOnly = true)
    public List<CertificadoDto.Respuesta> listar(Long cursoId, String texto) {
        return certificados.buscar(cursoId, Textos.limpio(texto)).stream().map(CertificadoDto.Respuesta::de).toList();
    }

    /** El administrador puede emitir un certificado aunque falten requisitos (por ejemplo, convalidación). */
    public CertificadoDto.Respuesta emitirManual(CertificadoDto.Emision datos) {
        Curso curso = cursos.obtener(datos.cursoId());
        Usuario estudiante = usuarios.findByEmailIgnoreCase(datos.email().strip())
                .orElseThrow(() -> new ReglaNegocioException("No existe un usuario con ese correo"));
        boolean matriculado = matriculas.existsByCursoIdAndEstudianteIdAndEstadoNot(curso.getId(),
                estudiante.getId(), Matricula.Estado.ANULADA);
        if (!matriculado) {
            throw new ReglaNegocioException("La persona no está matriculada en este curso");
        }
        if (certificados.findByCursoIdAndEstudianteId(curso.getId(), estudiante.getId()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un certificado para esta persona en este curso");
        }
        return CertificadoDto.Respuesta.de(emitir(curso, estudiante, true));
    }

    public CertificadoDto.Respuesta revocar(Long id, String motivo) {
        Certificado c = obtener(id);
        if (c.isRevocado()) {
            throw new ReglaNegocioException("El certificado ya está revocado");
        }
        c.setRevocado(true);
        c.setRevocadoEn(LocalDateTime.now());
        c.setMotivo(motivo.strip());
        return CertificadoDto.Respuesta.de(c);
    }

    public CertificadoDto.Respuesta restaurar(Long id) {
        Certificado c = obtener(id);
        c.setRevocado(false);
        c.setRevocadoEn(null);
        c.setMotivo(null);
        return CertificadoDto.Respuesta.de(c);
    }

    // ---------------- Estudiante y público ----------------

    @Transactional(readOnly = true)
    public List<CertificadoDto.Respuesta> mios(UsuarioAutenticado u) {
        return certificados.delEstudiante(u.id()).stream().map(CertificadoDto.Respuesta::de).toList();
    }

    /** Verificación pública por código. Un código inexistente responde 404 sin más detalle. */
    @Transactional(readOnly = true)
    public CertificadoDto.Verificacion verificar(String codigo) {
        String limpio = codigo == null ? "" : codigo.strip().toUpperCase(Locale.ROOT);
        if (!limpio.matches("^OA-[A-Z0-9]{4}-[A-Z0-9]{4}$")) {
            throw new RecursoNoEncontradoException(NO_EXISTE);
        }
        return certificados.findByCodigo(limpio).map(CertificadoDto.Verificacion::de)
                .orElseThrow(() -> new RecursoNoEncontradoException(NO_EXISTE));
    }

    private Certificado obtener(Long id) {
        return certificados.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Certificado", id));
    }
}
