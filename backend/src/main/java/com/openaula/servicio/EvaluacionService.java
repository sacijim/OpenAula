package com.openaula.servicio;

import com.openaula.dto.EvaluacionDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Evaluacion;
import com.openaula.modelo.Leccion;
import com.openaula.modelo.Opcion;
import com.openaula.modelo.Pregunta;
import com.openaula.repositorio.EvaluacionRepository;
import com.openaula.repositorio.IntentoRepository;
import com.openaula.repositorio.LeccionRepository;
import com.openaula.repositorio.PreguntaRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creación y configuración de evaluaciones y sus preguntas (lado del instructor). */
@Service
@Transactional
public class EvaluacionService {

    private final EvaluacionRepository evaluaciones;
    private final PreguntaRepository preguntas;
    private final LeccionRepository lecciones;
    private final IntentoRepository intentos;
    private final CursoService cursos;
    private final ControlAcceso acceso;

    public EvaluacionService(EvaluacionRepository evaluaciones, PreguntaRepository preguntas,
                             LeccionRepository lecciones, IntentoRepository intentos, CursoService cursos,
                             ControlAcceso acceso) {
        this.evaluaciones = evaluaciones;
        this.preguntas = preguntas;
        this.lecciones = lecciones;
        this.intentos = intentos;
        this.cursos = cursos;
        this.acceso = acceso;
    }

    /** Quien gestiona el curso ve todas; un estudiante matriculado ve solo las publicadas. */
    @Transactional(readOnly = true)
    public List<EvaluacionDto.Respuesta> delCurso(Long cursoId, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        acceso.exigirLectura(u, curso);
        boolean gestiona = acceso.puedeGestionar(u, curso);
        List<Evaluacion> lista = gestiona ? evaluaciones.findByCursoIdOrderByIdAsc(cursoId)
                : evaluaciones.findByCursoIdAndEstadoOrderByIdAsc(cursoId, Evaluacion.Estado.PUBLICADA);
        return lista.stream().map(e -> EvaluacionDto.Respuesta.de(e, gestiona
                ? intentos.countByEvaluacionId(e.getId())
                : intentos.countByEvaluacionIdAndEstudianteId(e.getId(), u.id()))).toList();
    }

    public EvaluacionDto.Respuesta crear(Long cursoId, EvaluacionDto.Solicitud s, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        acceso.exigirGestion(u, curso);
        Evaluacion e = new Evaluacion();
        e.setCurso(curso);
        aplicar(e, s);
        return EvaluacionDto.Respuesta.de(evaluaciones.save(e), 0);
    }

    @Transactional(readOnly = true)
    public EvaluacionDto.Respuesta detalle(Long id, UsuarioAutenticado u) {
        Evaluacion e = gestionable(id, u);
        return EvaluacionDto.Respuesta.de(e, intentos.countByEvaluacionId(id));
    }

    public EvaluacionDto.Respuesta actualizar(Long id, EvaluacionDto.Solicitud s, UsuarioAutenticado u) {
        Evaluacion e = gestionable(id, u);
        aplicar(e, s);
        return EvaluacionDto.Respuesta.de(e, intentos.countByEvaluacionId(id));
    }

    public void eliminar(Long id, UsuarioAutenticado u) {
        Evaluacion e = gestionable(id, u);
        if (intentos.countByEvaluacionId(id) > 0) {
            throw new ReglaNegocioException("La evaluación ya tiene intentos; pásala a borrador en lugar de eliminarla");
        }
        evaluaciones.delete(e);
    }

    public EvaluacionDto.Respuesta cambiarEstado(Long id, Evaluacion.Estado estado, UsuarioAutenticado u) {
        Evaluacion e = gestionable(id, u);
        if (estado == Evaluacion.Estado.PUBLICADA && e.getPreguntas().isEmpty()) {
            throw new ReglaNegocioException("Agrega preguntas antes de publicar la evaluación");
        }
        e.setEstado(estado);
        return EvaluacionDto.Respuesta.de(e, intentos.countByEvaluacionId(id));
    }

    // ---------------- Preguntas ----------------

    @Transactional(readOnly = true)
    public List<EvaluacionDto.PreguntaRespuesta> preguntas(Long evaluacionId, UsuarioAutenticado u) {
        return gestionable(evaluacionId, u).getPreguntas().stream().map(EvaluacionDto.PreguntaRespuesta::de).toList();
    }

    public EvaluacionDto.PreguntaRespuesta crearPregunta(Long evaluacionId, EvaluacionDto.PreguntaSolicitud s,
                                                         UsuarioAutenticado u) {
        Evaluacion e = gestionable(evaluacionId, u);
        exigirSinIntentos(e);
        Pregunta p = new Pregunta();
        p.setEvaluacion(e);
        p.setOrden(preguntas.countByEvaluacionId(evaluacionId) + 1);
        aplicar(p, s);
        e.getPreguntas().add(p);
        return EvaluacionDto.PreguntaRespuesta.de(preguntas.save(p));
    }

    public EvaluacionDto.PreguntaRespuesta actualizarPregunta(Long id, EvaluacionDto.PreguntaSolicitud s,
                                                              UsuarioAutenticado u) {
        Pregunta p = pregunta(id, u);
        exigirSinIntentos(p.getEvaluacion());
        aplicar(p, s);
        return EvaluacionDto.PreguntaRespuesta.de(p);
    }

    public void eliminarPregunta(Long id, UsuarioAutenticado u) {
        Pregunta p = pregunta(id, u);
        Evaluacion e = p.getEvaluacion();
        exigirSinIntentos(e);
        e.getPreguntas().remove(p);
        for (int i = 0; i < e.getPreguntas().size(); i++) {
            e.getPreguntas().get(i).setOrden(i + 1);
        }
        if (e.getPreguntas().isEmpty()) {
            e.setEstado(Evaluacion.Estado.BORRADOR);
        }
    }

    // ---------------- Apoyo ----------------

    Evaluacion obtener(Long id) {
        return evaluaciones.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Evaluación", id));
    }

    private Evaluacion gestionable(Long id, UsuarioAutenticado u) {
        Evaluacion e = obtener(id);
        acceso.exigirGestion(u, e.getCurso());
        return e;
    }

    private Pregunta pregunta(Long id, UsuarioAutenticado u) {
        Pregunta p = preguntas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Pregunta", id));
        acceso.exigirGestion(u, p.getEvaluacion().getCurso());
        return p;
    }

    /** Cambiar preguntas después de que alguien rindió el examen alteraría sus notas. */
    private void exigirSinIntentos(Evaluacion e) {
        if (intentos.countByEvaluacionId(e.getId()) > 0) {
            throw new ReglaNegocioException("No se pueden modificar preguntas de una evaluación que ya tiene intentos");
        }
    }

    private void aplicar(Evaluacion e, EvaluacionDto.Solicitud s) {
        e.setTitulo(s.titulo().strip());
        e.setInstrucciones(Textos.limpio(s.instrucciones()));
        e.setMinimoAprobar(s.minimoAprobar());
        e.setTiempoLimiteMin(s.tiempoLimiteMin());
        e.setIntentosMax(s.intentosMax());
        e.setOrdenAleatorio(s.ordenAleatorio());
        if (s.leccionId() == null) {
            e.setLeccion(null);
        } else {
            Leccion l = lecciones.findById(s.leccionId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Lección", s.leccionId()));
            if (!l.getSeccion().getCurso().getId().equals(e.getCurso().getId())) {
                throw new ReglaNegocioException("La lección no pertenece a este curso");
            }
            e.setLeccion(l);
        }
    }

    private void aplicar(Pregunta p, EvaluacionDto.PreguntaSolicitud s) {
        p.setTipo(s.tipo());
        p.setEnunciado(s.enunciado().strip());
        p.setPuntaje(s.puntaje());
        p.setRespuestaEsperada(null);
        p.getOpciones().clear();
        List<EvaluacionDto.OpcionSolicitud> ops = s.opciones() == null ? List.of() : s.opciones();
        switch (s.tipo()) {
            case OPCION_MULTIPLE -> {
                if (ops.size() < 2) {
                    throw new ReglaNegocioException("Una pregunta de opción múltiple necesita al menos dos opciones");
                }
                if (ops.stream().noneMatch(EvaluacionDto.OpcionSolicitud::correcta)) {
                    throw new ReglaNegocioException("Marca la opción correcta");
                }
                ops.forEach(o -> agregarOpcion(p, o.texto().strip(), o.correcta()));
            }
            case VERDADERO_FALSO -> {
                if (ops.stream().noneMatch(EvaluacionDto.OpcionSolicitud::correcta)) {
                    throw new ReglaNegocioException("Marca si la respuesta es verdadero o falso");
                }
                boolean esVerdadero = ops.stream().anyMatch(o -> o.correcta() && "Verdadero".equalsIgnoreCase(o.texto().strip()));
                agregarOpcion(p, "Verdadero", esVerdadero);
                agregarOpcion(p, "Falso", !esVerdadero);
            }
            case RESPUESTA_CORTA -> {
                String esperada = Textos.limpio(s.respuestaEsperada());
                if (esperada == null) {
                    throw new ReglaNegocioException("Escribe la respuesta esperada");
                }
                p.setRespuestaEsperada(esperada);
            }
            case ENSAYO -> {
                // Se califica manualmente; no lleva opciones.
            }
        }
    }

    private static void agregarOpcion(Pregunta p, String texto, boolean correcta) {
        Opcion o = new Opcion();
        o.setPregunta(p);
        o.setTexto(texto);
        o.setCorrecta(correcta);
        p.getOpciones().add(o);
    }
}
