package com.openaula.controlador;

import com.openaula.dto.MatriculaDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class MatriculaController {

    private final MatriculaService matriculas;

    public MatriculaController(MatriculaService matriculas) {
        this.matriculas = matriculas;
    }

    public record CambioAvance(boolean completada) {
    }

    // ---------------- Estudiante ----------------

    @PostMapping("/cursos/{cursoId}/matricula")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public MatriculaDto.Respuesta matricularme(@PathVariable Long cursoId,
                                               @AuthenticationPrincipal UsuarioAutenticado u) {
        return matriculas.matricularme(cursoId, u);
    }

    @GetMapping("/matriculas/mias")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public List<MatriculaDto.MiCurso> misCursos(@AuthenticationPrincipal UsuarioAutenticado u) {
        return matriculas.misCursos(u);
    }

    @PutMapping("/lecciones/{leccionId}/completada")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public Map<String, Integer> marcar(@PathVariable Long leccionId, @RequestBody CambioAvance datos,
                                       @AuthenticationPrincipal UsuarioAutenticado u) {
        return Map.of("progreso", matriculas.marcarLeccion(leccionId, datos.completada(), u));
    }

    // ---------------- Instructor ----------------

    @GetMapping("/cursos/{cursoId}/estudiantes")
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public List<MatriculaDto.Respuesta> estudiantes(@PathVariable Long cursoId,
                                                    @AuthenticationPrincipal UsuarioAutenticado u) {
        return matriculas.estudiantesDelCurso(cursoId, u);
    }

    // ---------------- Administración ----------------

    @GetMapping("/matriculas")
    @PreAuthorize("hasAuthority('MATRICULAS_GESTIONAR')")
    public List<MatriculaDto.Respuesta> listar(@RequestParam(required = false) Long cursoId) {
        return matriculas.listar(cursoId);
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MATRICULAS_GESTIONAR')")
    public MatriculaDto.Respuesta matricular(@Valid @RequestBody MatriculaDto.Nueva datos) {
        return matriculas.matricular(datos);
    }

    @PostMapping("/matriculas/{id}/anular")
    @PreAuthorize("hasAuthority('MATRICULAS_GESTIONAR')")
    public MatriculaDto.Respuesta anular(@PathVariable Long id) {
        return matriculas.anular(id);
    }
}
