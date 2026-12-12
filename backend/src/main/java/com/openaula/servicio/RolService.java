package com.openaula.servicio;

import com.openaula.dto.RolDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Permiso;
import com.openaula.modelo.Rol;
import com.openaula.repositorio.PermisoRepository;
import com.openaula.repositorio.RolRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RolService {

    /** El administrador nunca pierde estos permisos, para no bloquear la plataforma. */
    private static final Set<String> PERMISOS_FIJOS_ADMIN =
            Set.of(Permiso.USUARIOS_GESTIONAR, Permiso.CONFIGURACION_GESTIONAR);

    private final RolRepository roles;
    private final PermisoRepository permisos;

    public RolService(RolRepository roles, PermisoRepository permisos) {
        this.roles = roles;
        this.permisos = permisos;
    }

    @Transactional(readOnly = true)
    public List<RolDto.Respuesta> roles() {
        return roles.listarConPermisos().stream().map(RolDto.Respuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public List<RolDto.PermisoRespuesta> permisos() {
        return permisos.findAll().stream()
                .sorted(Comparator.comparing(Permiso::getId))
                .map(RolDto.PermisoRespuesta::de).toList();
    }

    public RolDto.Respuesta actualizarPermisos(Long rolId, Set<String> codigos) {
        Rol rol = roles.findById(rolId).orElseThrow(() -> new RecursoNoEncontradoException("Rol", rolId));
        if (Rol.ADMINISTRADOR.equals(rol.getNombre()) && !codigos.containsAll(PERMISOS_FIJOS_ADMIN)) {
            throw new ReglaNegocioException(
                    "El rol ADMINISTRADOR siempre conserva USUARIOS_GESTIONAR y CONFIGURACION_GESTIONAR");
        }
        List<Permiso> elegidos = permisos.findAll().stream().filter(p -> codigos.contains(p.getCodigo())).toList();
        if (elegidos.size() != codigos.size()) {
            throw new ReglaNegocioException("Hay permisos que no existen");
        }
        rol.getPermisos().clear();
        rol.getPermisos().addAll(elegidos);
        return RolDto.Respuesta.de(rol);
    }
}
