package com.openaula.dto;

import com.openaula.modelo.Permiso;
import com.openaula.modelo.Rol;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

public final class RolDto {

    private RolDto() {
    }

    public record Respuesta(Long id, String nombre, String descripcion, List<String> permisos) {
        public static Respuesta de(Rol r) {
            return new Respuesta(r.getId(), r.getNombre(), r.getDescripcion(),
                    r.getPermisos().stream().map(Permiso::getCodigo).sorted().toList());
        }
    }

    public record PermisoRespuesta(Long id, String codigo, String descripcion) {
        public static PermisoRespuesta de(Permiso p) {
            return new PermisoRespuesta(p.getId(), p.getCodigo(), p.getDescripcion());
        }
    }

    public record ActualizarPermisos(@NotNull Set<String> permisos) {
    }
}
