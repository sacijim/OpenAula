package com.openaula.controlador;

import com.openaula.dto.ContenidoDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.ContenidoService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Secciones, lecciones y materiales. */
@RestController
@RequestMapping("/api")
public class ContenidoController {

    private static final String GESTION = "hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR')";

    private final ContenidoService contenido;

    public ContenidoController(ContenidoService contenido) {
        this.contenido = contenido;
    }

    @GetMapping("/cursos/{cursoId}/contenido")
    @PreAuthorize("hasAuthority('CURSOS_VER')")
    public ContenidoDto.CursoContenido contenido(@PathVariable Long cursoId,
                                                 @AuthenticationPrincipal UsuarioAutenticado u) {
        return contenido.contenido(cursoId, u);
    }

    // ---------------- Secciones ----------------

    @PostMapping("/cursos/{cursoId}/secciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(GESTION)
    public void crearSeccion(@PathVariable Long cursoId, @Valid @RequestBody ContenidoDto.SeccionSolicitud datos,
                             @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.crearSeccion(cursoId, datos, u);
    }

    @PutMapping("/secciones/{id}")
    @PreAuthorize(GESTION)
    public void actualizarSeccion(@PathVariable Long id, @Valid @RequestBody ContenidoDto.SeccionSolicitud datos,
                                  @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.actualizarSeccion(id, datos, u);
    }

    @DeleteMapping("/secciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(GESTION)
    public void eliminarSeccion(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.eliminarSeccion(id, u);
    }

    @PostMapping("/secciones/{id}/mover")
    @PreAuthorize(GESTION)
    public void moverSeccion(@PathVariable Long id, @Valid @RequestBody ContenidoDto.Movimiento datos,
                             @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.moverSeccion(id, datos.direccion(), u);
    }

    // ---------------- Lecciones ----------------

    @PostMapping("/secciones/{seccionId}/lecciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(GESTION)
    public void crearLeccion(@PathVariable Long seccionId, @Valid @RequestBody ContenidoDto.LeccionSolicitud datos,
                             @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.crearLeccion(seccionId, datos, u);
    }

    @PutMapping("/lecciones/{id}")
    @PreAuthorize(GESTION)
    public void actualizarLeccion(@PathVariable Long id, @Valid @RequestBody ContenidoDto.LeccionSolicitud datos,
                                  @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.actualizarLeccion(id, datos, u);
    }

    @DeleteMapping("/lecciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(GESTION)
    public void eliminarLeccion(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.eliminarLeccion(id, u);
    }

    @PostMapping("/lecciones/{id}/mover")
    @PreAuthorize(GESTION)
    public void moverLeccion(@PathVariable Long id, @Valid @RequestBody ContenidoDto.Movimiento datos,
                             @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.moverLeccion(id, datos.direccion(), u);
    }

    // ---------------- Materiales ----------------

    @PostMapping("/lecciones/{leccionId}/materiales/enlace")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(GESTION)
    public ContenidoDto.MaterialRespuesta agregarEnlace(@PathVariable Long leccionId,
                                                        @Valid @RequestBody ContenidoDto.MaterialEnlace datos,
                                                        @AuthenticationPrincipal UsuarioAutenticado u) {
        return contenido.agregarEnlace(leccionId, datos, u);
    }

    @PostMapping(value = "/lecciones/{leccionId}/materiales/archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(GESTION)
    public ContenidoDto.MaterialRespuesta subirArchivo(@PathVariable Long leccionId,
                                                       @RequestParam String nombre,
                                                       @RequestParam(required = false) String descripcion,
                                                       @RequestParam(defaultValue = "true") boolean permitirDescarga,
                                                       @RequestParam MultipartFile archivo,
                                                       @AuthenticationPrincipal UsuarioAutenticado u) {
        return contenido.subirArchivo(leccionId, nombre, descripcion, permitirDescarga, archivo, u);
    }

    @DeleteMapping("/materiales/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(GESTION)
    public void eliminarMaterial(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        contenido.eliminarMaterial(id, u);
    }

    /** Se entrega siempre como descarga (attachment) para que el navegador no lo ejecute. */
    @GetMapping("/materiales/{id}/descarga")
    @PreAuthorize("hasAuthority('CURSOS_VER')")
    public ResponseEntity<Resource> descargar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        ContenidoService.Descarga d = contenido.descargar(id, u);
        ContentDisposition disposicion = ContentDisposition.attachment()
                .filename(d.nombre(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(d.tipo()))
                .body(d.recurso());
    }
}
