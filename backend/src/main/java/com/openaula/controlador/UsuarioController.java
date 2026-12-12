package com.openaula.controlador;

import com.openaula.dto.ResumenDto;
import com.openaula.dto.UsuarioDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.ResumenService;
import com.openaula.servicio.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UsuarioController {

    private final UsuarioService usuarios;
    private final ResumenService resumen;

    public UsuarioController(UsuarioService usuarios, ResumenService resumen) {
        this.usuarios = usuarios;
        this.resumen = resumen;
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyAuthority('CURSOS_CREAR', 'CURSOS_PUBLICAR', 'REPORTES_VER')")
    public ResumenDto resumen(@AuthenticationPrincipal UsuarioAutenticado u) {
        return resumen.resumen(u);
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasAuthority('USUARIOS_VER')")
    public List<UsuarioDto.Respuesta> listar(@RequestParam(required = false) String rol,
                                             @RequestParam(required = false) String texto) {
        return usuarios.buscar(rol, texto);
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('USUARIOS_GESTIONAR')")
    public UsuarioDto.Respuesta registrar(@Valid @RequestBody UsuarioDto.Nuevo datos) {
        return usuarios.registrar(datos);
    }

    @PutMapping("/usuarios/{id}/rol")
    @PreAuthorize("hasAuthority('USUARIOS_GESTIONAR')")
    public UsuarioDto.Respuesta cambiarRol(@PathVariable Long id, @Valid @RequestBody UsuarioDto.CambioRol datos,
                                           @AuthenticationPrincipal UsuarioAutenticado u) {
        return usuarios.cambiarRol(id, datos.rol(), u);
    }

    @PutMapping("/usuarios/{id}/estado")
    @PreAuthorize("hasAuthority('USUARIOS_GESTIONAR')")
    public UsuarioDto.Respuesta cambiarEstado(@PathVariable Long id, @RequestBody UsuarioDto.CambioEstado datos,
                                              @AuthenticationPrincipal UsuarioAutenticado u) {
        return usuarios.cambiarEstado(id, datos.activo(), u);
    }
}
