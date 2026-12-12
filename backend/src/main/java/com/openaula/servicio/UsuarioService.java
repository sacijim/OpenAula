package com.openaula.servicio;

import com.openaula.dto.UsuarioDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Rol;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.RolRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles) {
        this.usuarios = usuarios;
        this.roles = roles;
    }

    @Transactional(readOnly = true)
    public UsuarioDto.Perfil perfil(UsuarioAutenticado actual) {
        Usuario u = obtener(actual.id());
        return new UsuarioDto.Perfil(u.getId(), u.getEmail(), u.getNombre(), u.getAvatarUrl(),
                actual.rol(), actual.permisos());
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto.Respuesta> buscar(String rol, String texto) {
        return usuarios.buscar(Textos.limpio(rol), Textos.limpio(texto)).stream()
                .map(UsuarioDto.Respuesta::de).toList();
    }

    public UsuarioDto.Respuesta registrar(UsuarioDto.Nuevo datos) {
        String email = datos.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.findByEmailIgnoreCase(email).isPresent()) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        Usuario u = new Usuario();
        u.setEmail(email);
        u.setNombre(datos.nombre().trim());
        u.setRol(rol(datos.rol()));
        return UsuarioDto.Respuesta.de(usuarios.save(u));
    }

    public UsuarioDto.Respuesta cambiarRol(Long id, String nombreRol, UsuarioAutenticado actual) {
        Usuario u = obtener(id);
        if (u.getId().equals(actual.id())) {
            throw new ReglaNegocioException("No puedes cambiar tu propio rol");
        }
        u.setRol(rol(nombreRol));
        return UsuarioDto.Respuesta.de(u);
    }

    public UsuarioDto.Respuesta cambiarEstado(Long id, boolean activo, UsuarioAutenticado actual) {
        Usuario u = obtener(id);
        if (u.getId().equals(actual.id())) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
        }
        u.setActivo(activo);
        return UsuarioDto.Respuesta.de(u);
    }

    Usuario obtener(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private Rol rol(String nombre) {
        return roles.findByNombre(nombre)
                .orElseThrow(() -> new ReglaNegocioException("El rol " + nombre + " no existe"));
    }
}
