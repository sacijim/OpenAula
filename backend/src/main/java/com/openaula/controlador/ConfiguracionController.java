package com.openaula.controlador;

import com.openaula.dto.CategoriaDto;
import com.openaula.dto.RolDto;
import com.openaula.servicio.CategoriaService;
import com.openaula.servicio.RolService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Categorías, roles y permisos. */
@RestController
@RequestMapping("/api")
public class ConfiguracionController {

    private final CategoriaService categorias;
    private final RolService roles;

    public ConfiguracionController(CategoriaService categorias, RolService roles) {
        this.categorias = categorias;
        this.roles = roles;
    }

    @GetMapping("/categorias")
    public List<CategoriaDto.Respuesta> categorias() {
        return categorias.listar();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CONFIGURACION_GESTIONAR')")
    public CategoriaDto.Respuesta crearCategoria(@Valid @RequestBody CategoriaDto.Solicitud datos) {
        return categorias.crear(datos);
    }

    @PutMapping("/categorias/{id}")
    @PreAuthorize("hasAuthority('CONFIGURACION_GESTIONAR')")
    public CategoriaDto.Respuesta actualizarCategoria(@PathVariable Long id,
                                                      @Valid @RequestBody CategoriaDto.Solicitud datos) {
        return categorias.actualizar(id, datos);
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('CONFIGURACION_GESTIONAR')")
    public void eliminarCategoria(@PathVariable Long id) {
        categorias.eliminar(id);
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('CONFIGURACION_GESTIONAR')")
    public List<RolDto.Respuesta> roles() {
        return roles.roles();
    }

    @GetMapping("/permisos")
    @PreAuthorize("hasAuthority('CONFIGURACION_GESTIONAR')")
    public List<RolDto.PermisoRespuesta> permisos() {
        return roles.permisos();
    }

    @PutMapping("/roles/{id}/permisos")
    @PreAuthorize("hasAuthority('CONFIGURACION_GESTIONAR')")
    public RolDto.Respuesta actualizarPermisos(@PathVariable Long id,
                                               @Valid @RequestBody RolDto.ActualizarPermisos datos) {
        return roles.actualizarPermisos(id, datos.permisos());
    }
}
