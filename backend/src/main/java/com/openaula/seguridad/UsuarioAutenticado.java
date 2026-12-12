package com.openaula.seguridad;

import com.openaula.modelo.Rol;
import java.util.Set;

/**
 * Datos del usuario que hizo la petición, disponibles en los controladores con
 * {@code @AuthenticationPrincipal}. Los permisos se leen de la base de datos en
 * cada petición, así un cambio de rol se aplica de inmediato.
 */
public record UsuarioAutenticado(Long id, String email, String nombre, String rol, Set<String> permisos) {

    public boolean tiene(String permiso) {
        return permisos.contains(permiso);
    }

    public boolean esAdministrador() {
        return Rol.ADMINISTRADOR.equals(rol);
    }
}
