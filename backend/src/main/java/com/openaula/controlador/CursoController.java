package com.openaula.controlador;

import com.openaula.dto.CursoDto;
import com.openaula.dto.EstadisticaDto;
import com.openaula.modelo.Curso;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.ArchivoService;
import com.openaula.servicio.CursoService;
import com.openaula.servicio.EstadisticaService;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** API REST de cursos: CRUD y cambios de estado. */
@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoService cursos;
    private final EstadisticaService estadisticas;

    public CursoController(CursoService cursos, EstadisticaService estadisticas) {
        this.cursos = cursos;
        this.estadisticas = estadisticas;
    }

    public record CambioDestacado(boolean destacado) {
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public List<CursoDto.Respuesta> listar(@RequestParam(required = false) Curso.Estado estado,
                                           @RequestParam(required = false) String texto,
                                           @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.listar(u, estado, texto);
    }

    @GetMapping("/catalogo")
    @PreAuthorize("hasAuthority('CURSOS_VER')")
    public List<CursoDto.Respuesta> catalogo(@RequestParam(required = false) Long categoriaId,
                                             @RequestParam(required = false) String texto,
                                             @RequestParam(required = false) String etiqueta) {
        return cursos.catalogo(categoriaId, texto, etiqueta);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CURSOS_VER')")
    public CursoDto.Respuesta detalle(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.detalle(id, u);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CURSOS_CREAR')")
    public CursoDto.Respuesta crear(@Valid @RequestBody CursoDto.Solicitud datos,
                                    @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.crear(datos, u);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public CursoDto.Respuesta actualizar(@PathVariable Long id, @Valid @RequestBody CursoDto.Solicitud datos,
                                         @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.actualizar(id, datos, u);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        cursos.eliminar(id, u);
    }

    @PostMapping("/{id}/enviar-revision")
    @PreAuthorize("hasAuthority('CURSOS_CREAR')")
    public CursoDto.Respuesta enviarARevision(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.enviarARevision(id, u);
    }

    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasAuthority('CURSOS_PUBLICAR')")
    public CursoDto.Respuesta publicar(@PathVariable Long id) {
        return cursos.publicar(id);
    }

    @PostMapping("/{id}/borrador")
    @PreAuthorize("hasAuthority('CURSOS_PUBLICAR')")
    public CursoDto.Respuesta devolverABorrador(@PathVariable Long id) {
        return cursos.devolverABorrador(id);
    }

    @PostMapping("/{id}/archivar")
    @PreAuthorize("hasAuthority('CURSOS_PUBLICAR')")
    public CursoDto.Respuesta archivar(@PathVariable Long id) {
        return cursos.archivar(id);
    }

    @PutMapping("/{id}/destacado")
    @PreAuthorize("hasAuthority('CURSOS_PUBLICAR')")
    public CursoDto.Respuesta destacar(@PathVariable Long id, @RequestBody CambioDestacado datos) {
        return cursos.destacar(id, datos.destacado());
    }

    // ---------------- Instructores colaboradores ----------------

    @PutMapping("/{id}/colaboradores")
    @PreAuthorize("hasAuthority('CURSOS_PUBLICAR')")
    public CursoDto.Respuesta colaboradores(@PathVariable Long id, @Valid @RequestBody CursoDto.Colaboradores datos) {
        return cursos.asignarColaboradores(id, datos.ids());
    }

    // ---------------- Estadísticas ----------------

    @GetMapping("/{id}/estadisticas")
    @PreAuthorize("hasAnyAuthority('REPORTES_VER', 'CURSOS_PUBLICAR')")
    public EstadisticaDto.Curso estadisticas(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return estadisticas.delCurso(id, u);
    }

    // ---------------- Portada ----------------

    @PostMapping(value = "/{id}/portada", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public CursoDto.Respuesta subirPortada(@PathVariable Long id, @RequestParam MultipartFile archivo,
                                           @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.subirPortada(id, archivo, u);
    }

    @DeleteMapping("/{id}/portada")
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')")
    public CursoDto.Respuesta quitarPortada(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        return cursos.quitarPortada(id, u);
    }

    /** Pública: la etiqueta <img> del catálogo no envía el token. Se sirve como imagen y con nosniff. */
    @GetMapping("/{id}/portada")
    public ResponseEntity<Resource> portada(@PathVariable Long id) {
        ArchivoService.Archivo a = cursos.portada(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(a.tipo()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .header("Cross-Origin-Resource-Policy", "cross-origin")
                .body(a.recurso());
    }
}
