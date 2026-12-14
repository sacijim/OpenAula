package com.openaula.servicio;

import com.openaula.dto.EvaluacionDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Evaluacion;
import com.openaula.modelo.Intento;
import com.openaula.modelo.Notificacion;
import com.openaula.modelo.Opcion;
import com.openaula.modelo.Pregunta;
import com.openaula.modelo.Respuesta;
import com.openaula.repositorio.IntentoRepository;
import com.openaula.repositorio.RespuestaRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Rendir evaluaciones, calificarlas y consultar resultados. */
@Service
@Transactional
public class IntentoService {

    /** Margen para compensar demoras de red al enviar justo al final del tiempo. */
    private static final int MINUTOS_TOLERANCIA = 2;

    private final IntentoRepository intentos;
    private final RespuestaRepository respuestas;
    private final UsuarioRepository usuarios;
    private final EvaluacionService evaluaciones;
    private final CursoService cursos;
    private final ControlAcceso acceso;
    private final CertificadoService certificados;
    private final NotificacionService avisos;

    public IntentoService(IntentoRepository intentos, RespuestaRepository respuestas, UsuarioRepository usuarios,
                          EvaluacionService evaluaciones, CursoService cursos, ControlAcceso acceso,
                          CertificadoService certificados, NotificacionService avisos) {
        this.intentos = intentos;
        this.respuestas = respuestas;
        this.usuarios = usuarios;
        this.evaluaciones = evaluaciones;
        this.cursos = cursos;
        this.acceso = acceso;
        this.certificados = certificados;
        this.avisos = avisos;
    }

    public EvaluacionDto.IntentoIniciado iniciar(Long evaluacionId, UsuarioAutenticado u) {
        Evaluacion e = evaluaciones.obtener(evaluacionId);
        Curso curso = e.getCurso();
        if (e.getEstado() != Evaluacion.Estado.PUBLICADA || curso.getEstado() != Curso.Estado.PUBLICADO) {
            throw new ReglaNegocioException("La evaluación no está disponible");
        }
        if (!acceso.estaMatriculado(u, curso)) {
            throw new SinPermisoException("Debes estar matriculado en el curso");
        }
        MatriculaService.exigirVigente(curso);
        List<Intento> previos = intentos.findByEvaluacionIdAndEstudianteIdOrderByInicioDesc(evaluacionId, u.id());
        Intento abierto = previos.stream().filter(i -> i.getEstado() == Intento.Estado.EN_CURSO
                && !vencido(i, LocalDateTime.now())).findFirst().orElse(null);
        if (abierto == null) {
            if (e.getIntentosMax() != null && previos.size() >= e.getIntentosMax()) {
                throw new ReglaNegocioException("Ya usaste los " + e.getIntentosMax() + " intentos permitidos");
            }
            abierto = new Intento();
            abierto.setEvaluacion(e);
            abierto.setEstudiante(usuarios.getReferenceById(u.id()));
            abierto = intentos.save(abierto);
        }
        List<EvaluacionDto.PreguntaExamen> lista = new ArrayList<>(
                e.getPreguntas().stream().map(EvaluacionDto.PreguntaExamen::de).toList());
        if (e.isOrdenAleatorio()) {
            Collections.shuffle(lista);
        }
        return new EvaluacionDto.IntentoIniciado(abierto.getId(), e.getId(), e.getTitulo(), e.getInstrucciones(),
                abierto.getInicio(), venceEn(abierto), lista);
    }

    public EvaluacionDto.Resultado enviar(Long intentoId, EvaluacionDto.Envio envio, UsuarioAutenticado u) {
        Intento intento = intento(intentoId);
        if (!intento.getEstudiante().getId().equals(u.id())) {
            throw new SinPermisoException("Este intento no te pertenece");
        }
        if (intento.getEstado() != Intento.Estado.EN_CURSO) {
            throw new ReglaNegocioException("Este intento ya fue enviado");
        }
        LocalDateTime ahora = LocalDateTime.now();
        // Si se pasó del tiempo, se califica como si no hubiera respondido.
        Map<Long, EvaluacionDto.RespuestaEnvio> enviadas = vencido(intento, ahora) ? Map.of()
                : envio.respuestas().stream().collect(Collectors.toMap(
                        EvaluacionDto.RespuestaEnvio::preguntaId, Function.identity(), (a, b) -> b));

        for (Pregunta p : intento.getEvaluacion().getPreguntas()) {
            Respuesta r = new Respuesta();
            r.setIntento(intento);
            r.setPregunta(p);
            EvaluacionDto.RespuestaEnvio dada = enviadas.get(p.getId());
            corregir(r, p, dada);
            intento.getRespuestas().add(r);
        }
        intento.setFin(ahora);
        recalcular(intento);
        // Se guardan ya las respuestas para que el resultado incluya sus identificadores.
        intentos.flush();
        Curso curso = intento.getEvaluacion().getCurso();
        if (intento.getEstado() == Intento.Estado.POR_CALIFICAR) {
            avisos.avisar(avisos.instructoresDe(curso, null), Notificacion.Tipo.POR_CALIFICAR,
                    "Ensayo por calificar", intento.getEstudiante().getNombre() + " envió "
                            + intento.getEvaluacion().getTitulo() + ".", "/intentos/" + intento.getId());
        } else {
            certificados.revisar(curso, u.id());
        }
        return resultado(intento, true);
    }

    public EvaluacionDto.Resultado calificar(Long respuestaId, BigDecimal puntaje, UsuarioAutenticado u) {
        Respuesta r = respuestas.findById(respuestaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Respuesta", respuestaId));
        Intento intento = r.getIntento();
        acceso.exigirGestion(u, intento.getEvaluacion().getCurso());
        if (!r.getPregunta().requiereCalificacionManual()) {
            throw new ReglaNegocioException("Esta pregunta se califica automáticamente");
        }
        if (puntaje.compareTo(r.getPregunta().getPuntaje()) > 0) {
            throw new ReglaNegocioException("El puntaje máximo de la pregunta es " + r.getPregunta().getPuntaje());
        }
        r.setPuntajeObtenido(puntaje);
        r.setCalificada(true);
        recalcular(intento);
        if (intento.getEstado() == Intento.Estado.CALIFICADO) {
            avisos.avisar(intento.getEstudiante(), Notificacion.Tipo.CALIFICACION, "Tu evaluación fue calificada",
                    intento.getEvaluacion().getTitulo() + ": " + intento.getPorcentaje().stripTrailingZeros()
                            .toPlainString() + " %.", "/intentos/" + intento.getId());
            intentos.flush();
            certificados.revisar(intento.getEvaluacion().getCurso(), intento.getEstudiante().getId());
        }
        return resultado(intento, true);
    }

    @Transactional(readOnly = true)
    public EvaluacionDto.Resultado resultado(Long intentoId, UsuarioAutenticado u) {
        Intento intento = intento(intentoId);
        boolean propio = intento.getEstudiante().getId().equals(u.id());
        if (!propio) {
            acceso.exigirGestion(u, intento.getEvaluacion().getCurso());
        }
        return resultado(intento, intento.getEstado() != Intento.Estado.EN_CURSO);
    }

    @Transactional(readOnly = true)
    public List<EvaluacionDto.Resultado> misIntentos(Long evaluacionId, UsuarioAutenticado u) {
        return intentos.findByEvaluacionIdAndEstudianteIdOrderByInicioDesc(evaluacionId, u.id()).stream()
                .map(i -> resultado(i, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<EvaluacionDto.Resultado> delCurso(Long cursoId, UsuarioAutenticado u) {
        acceso.exigirGestion(u, cursos.obtener(cursoId));
        return intentos.delCurso(cursoId).stream().map(i -> resultado(i, false)).toList();
    }

    // ---------------- Corrección ----------------

    private void corregir(Respuesta r, Pregunta p, EvaluacionDto.RespuestaEnvio dada) {
        BigDecimal cero = BigDecimal.ZERO;
        switch (p.getTipo()) {
            case OPCION_MULTIPLE, VERDADERO_FALSO -> {
                Opcion elegida = dada == null || dada.opcionId() == null ? null
                        : p.getOpciones().stream().filter(o -> o.getId().equals(dada.opcionId())).findFirst()
                                .orElse(null);
                r.setOpcion(elegida);
                r.setPuntajeObtenido(elegida != null && elegida.isCorrecta() ? p.getPuntaje() : cero);
                r.setCalificada(true);
            }
            case RESPUESTA_CORTA -> {
                String texto = dada == null ? null : Textos.limpio(dada.texto());
                r.setTexto(texto);
                boolean acierto = texto != null && normalizar(texto).equals(normalizar(p.getRespuestaEsperada()));
                r.setPuntajeObtenido(acierto ? p.getPuntaje() : cero);
                r.setCalificada(true);
            }
            case ENSAYO -> {
                String texto = dada == null ? null : Textos.limpio(dada.texto());
                r.setTexto(texto);
                // Un ensayo en blanco no necesita revisión: vale cero.
                r.setCalificada(texto == null);
                r.setPuntajeObtenido(texto == null ? cero : null);
            }
        }
    }

    /** Compara sin importar mayúsculas, tildes ni espacios extra. */
    private static String normalizar(String s) {
        String sinTildes = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private void recalcular(Intento intento) {
        BigDecimal maximo = puntajeMaximo(intento.getEvaluacion());
        BigDecimal obtenido = intento.getRespuestas().stream().map(Respuesta::getPuntajeObtenido)
                .filter(x -> x != null).reduce(BigDecimal.ZERO, BigDecimal::add);
        intento.setPuntaje(obtenido);
        boolean pendiente = intento.getRespuestas().stream().anyMatch(r -> !r.isCalificada());
        if (pendiente) {
            intento.setEstado(Intento.Estado.POR_CALIFICAR);
            intento.setPorcentaje(null);
            intento.setAprobado(null);
            return;
        }
        BigDecimal porcentaje = maximo.signum() == 0 ? BigDecimal.ZERO
                : obtenido.multiply(BigDecimal.valueOf(100)).divide(maximo, 2, RoundingMode.HALF_UP);
        intento.setPorcentaje(porcentaje);
        intento.setAprobado(porcentaje.compareTo(BigDecimal.valueOf(intento.getEvaluacion().getMinimoAprobar())) >= 0);
        intento.setEstado(Intento.Estado.CALIFICADO);
    }

    // ---------------- Apoyo ----------------

    private Intento intento(Long id) {
        return intentos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Intento", id));
    }

    private static LocalDateTime venceEn(Intento i) {
        Integer limite = i.getEvaluacion().getTiempoLimiteMin();
        return limite == null ? null : i.getInicio().plusMinutes(limite);
    }

    private static boolean vencido(Intento i, LocalDateTime ahora) {
        LocalDateTime vence = venceEn(i);
        return vence != null && ahora.isAfter(vence.plusMinutes(MINUTOS_TOLERANCIA));
    }

    private static BigDecimal puntajeMaximo(Evaluacion e) {
        return e.getPreguntas().stream().map(Pregunta::getPuntaje).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private EvaluacionDto.Resultado resultado(Intento i, boolean conDetalle) {
        List<EvaluacionDto.DetalleRespuesta> detalle = !conDetalle ? List.of()
                : i.getRespuestas().stream()
                        .sorted((a, b) -> Integer.compare(a.getPregunta().getOrden(), b.getPregunta().getOrden()))
                        .map(r -> new EvaluacionDto.DetalleRespuesta(r.getId(), r.getPregunta().getId(),
                                r.getPregunta().getEnunciado(), r.getPregunta().getTipo().name(),
                                r.getOpcion() != null ? r.getOpcion().getTexto() : r.getTexto(),
                                r.isCalificada() && r.getPuntajeObtenido() != null
                                        ? r.getPuntajeObtenido().compareTo(r.getPregunta().getPuntaje()) >= 0 : null,
                                r.getPuntajeObtenido(), r.getPregunta().getPuntaje(), r.isCalificada()))
                        .toList();
        return new EvaluacionDto.Resultado(i.getId(), i.getEvaluacion().getId(), i.getEvaluacion().getCurso().getId(),
                i.getEvaluacion().getTitulo(),
                i.getEstudiante().getId(), i.getEstudiante().getNombre(), i.getInicio(), i.getFin(), i.getPuntaje(),
                puntajeMaximo(i.getEvaluacion()), i.getPorcentaje(), i.getAprobado(), i.getEstado().name(), detalle);
    }
}
