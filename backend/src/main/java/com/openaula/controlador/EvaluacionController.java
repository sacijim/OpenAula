package com.openaula.controlador;

import com.openaula.dto.AnuncioDto;
import com.openaula.dto.EvaluacionDto;
import com.openaula.modelo.Evaluacion;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.AnuncioService;
import com.openaula.servicio.EvaluacionService;
import com.openaula.servicio.IntentoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Evaluaciones, intentos, calificaciones y anuncios del curso. */
@RestController
@RequestMapping("/api")
public class EvaluacionController {

    private static final String GESTION = "hasAuthority('EVALUACIONES_GESTIONAR')";

    private final EvaluacionService evaluaciones;
    private final IntentoService intentos;
    private final AnuncioService anuncios;

    public EvaluacionController(EvaluacionService evaluaciones, IntentoService intentos, AnuncioService anuncios) {
        this.evaluaciones = evaluaciones;
        this.intentos = intentos;
        this.anuncios = anuncios;
    }

    public record CambioEstado(@NotNull Evaluacion.Estado estado) {
    }

    // ---------------- Evaluaciones ----------------

    @GetMapping("/cursos/{cursoId}/evaluaciones")
    @PreAuthorize("hasAuthority('CURSOS_VER')")
    public List<EvaluacionDto.Respuesta> delCurso(@PathVariable Long cursoId,
                                                  @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.delCurso(cursoId, u);
    }

    @PostMapping("/cursos/{cursoId}/evaluaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(GESTION)
    public EvaluacionDto.Respuesta crear(@PathVariable Long cursoId, @Valid @RequestBody EvaluacionDto.Solicitud datos,
                                         @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.crear(cursoId, datos, u);
    }

    @GetMapping("/evaluaciones/{id}")
    @PreAuthorize(GESTION)
    public EvaluacionDto.Respuesta detalle(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.detalle(id, u);
    }

    @PutMapping("/evaluaciones/{id}")
    @PreAuthorize(GESTION)
    public EvaluacionDto.Respuesta actualizar(@PathVariable Long id, @Valid @RequestBody EvaluacionDto.Solicitud datos,
                                              @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.actualizar(id, datos, u);
    }

    @DeleteMapping("/evaluaciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(GESTION)
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        evaluaciones.eliminar(id, u);
    }

    @PutMapping("/evaluaciones/{id}/estado")
    @PreAuthorize(GESTION)
    public EvaluacionDto.Respuesta cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstado datos,
                                                 @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.cambiarEstado(id, datos.estado(), u);
    }

    // ---------------- Preguntas ----------------

    @GetMapping("/evaluaciones/{id}/preguntas")
    @PreAuthorize(GESTION)
    public List<EvaluacionDto.PreguntaRespuesta> preguntas(@PathVariable Long id,
                                                           @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.preguntas(id, u);
    }

    @PostMapping("/evaluaciones/{id}/preguntas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(GESTION)
    public EvaluacionDto.PreguntaRespuesta crearPregunta(@PathVariable Long id,
                                                         @Valid @RequestBody EvaluacionDto.PreguntaSolicitud datos,
                                                         @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.crearPregunta(id, datos, u);
    }

    @PutMapping("/preguntas/{id}")
    @PreAuthorize(GESTION)
    public EvaluacionDto.PreguntaRespuesta actualizarPregunta(@PathVariable Long id,
                                                              @Valid @RequestBody EvaluacionDto.PreguntaSolicitud datos,
                                                              @AuthenticationPrincipal UsuarioAutenticado u) {
        return evaluaciones.actualizarPregunta(id, datos, u);
    }

    @DeleteMapping("/preguntas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(GESTION)
    public void eliminarPregunta(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        evaluaciones.eliminarPregunta(id, u);
    }

    // ---------------- Intentos (estudiante) ----------------

    @PostMapping("/evaluaciones/{id}/intentos")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public EvaluacionDto.IntentoIniciado iniciar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return intentos.iniciar(id, u);
    }

    @GetMapping("/evaluaciones/{id}/mis-intentos")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public List<EvaluacionDto.Resultado> misIntentos(@PathVariable Long id,
                                                     @AuthenticationPrincipal UsuarioAutenticado u) {
        return intentos.misIntentos(id, u);
    }

    @PostMapping("/intentos/{id}/envio")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public EvaluacionDto.Resultado enviar(@PathVariable Long id, @Valid @RequestBody EvaluacionDto.Envio datos,
                                          @AuthenticationPrincipal UsuarioAutenticado u) {
        return intentos.enviar(id, datos, u);
    }

    @GetMapping("/intentos/{id}")
    public EvaluacionDto.Resultado resultado(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return intentos.resultado(id, u);
    }

    // ---------------- Resultados (instructor) ----------------

    @GetMapping("/cursos/{cursoId}/resultados")
    @PreAuthorize(GESTION)
    public List<EvaluacionDto.Resultado> resultados(@PathVariable Long cursoId,
                                                    @AuthenticationPrincipal UsuarioAutenticado u) {
        return intentos.delCurso(cursoId, u);
    }

    @PutMapping("/respuestas/{id}/calificacion")
    @PreAuthorize(GESTION)
    public EvaluacionDto.Resultado calificar(@PathVariable Long id, @Valid @RequestBody EvaluacionDto.Calificacion datos,
                                             @AuthenticationPrincipal UsuarioAutenticado u) {
        return intentos.calificar(id, datos.puntaje(), u);
    }

    // ---------------- Anuncios ----------------

    @GetMapping("/cursos/{cursoId}/anuncios")
    @PreAuthorize("hasAuthority('CURSOS_VER')")
    public List<AnuncioDto.Respuesta> anuncios(@PathVariable Long cursoId,
                                               @AuthenticationPrincipal UsuarioAutenticado u) {
        return anuncios.delCurso(cursoId, u);
    }

    @PostMapping("/cursos/{cursoId}/anuncios")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public AnuncioDto.Respuesta publicarAnuncio(@PathVariable Long cursoId, @Valid @RequestBody AnuncioDto.Solicitud datos,
                                                @AuthenticationPrincipal UsuarioAutenticado u) {
        return anuncios.publicar(cursoId, datos, u);
    }

    @DeleteMapping("/anuncios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public void eliminarAnuncio(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        anuncios.eliminar(id, u);
    }
}
