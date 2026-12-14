package com.openaula.servicio;

import com.openaula.config.OpenAulaProperties;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Rol;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.RolRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.PerfilExterno;
import java.time.LocalDateTime;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra o actualiza al usuario cada vez que inicia sesión con Google o Microsoft.
 * Las personas nuevas entran como ESTUDIANTE; los correos listados en
 * OPENAULA_ADMIN_EMAILS entran como ADMINISTRADOR. Un administrador puede
 * cambiar después el rol de cualquier usuario.
 */
@Service
public class RegistroUsuarioService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final OpenAulaProperties props;

    public RegistroUsuarioService(UsuarioRepository usuarios, RolRepository roles, OpenAulaProperties props) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.props = props;
    }

    @Transactional
    public Usuario registrarIngreso(PerfilExterno perfil) {
        if (perfil.email() == null || !perfil.emailVerificado()) {
            throw new ReglaNegocioException("correo_no_verificado");
        }
        Usuario usuario = usuarios.findByEmailIgnoreCase(perfil.email()).orElseGet(() -> {
            Usuario nuevo = new Usuario();
            nuevo.setEmail(perfil.email());
            nuevo.setNombre(recortar(perfil.nombre() != null ? perfil.nombre() : perfil.email(), 120));
            nuevo.setRol(rol(Rol.ESTUDIANTE));
            return nuevo;
        });
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("cuenta_inactiva");
        }
        if (props.adminEmails().contains(perfil.email()) && !usuario.esAdministrador()) {
            usuario.setRol(rol(Rol.ADMINISTRADOR));
        }
        usuario.setProveedor(perfil.proveedor());
        usuario.setProveedorId(perfil.idExterno());
        if (perfil.avatarUrl() != null && perfil.avatarUrl().startsWith("https://")) {
            usuario.setAvatarUrl(recortar(perfil.avatarUrl(), 500));
        }
        usuario.setUltimoAcceso(LocalDateTime.now());
        Usuario guardado = usuarios.save(usuario);
        // El rol se carga aquí, dentro de la transacción: el token se emite después, cuando la sesión
        // de Hibernate ya se cerró, y un rol sin cargar fallaba con LazyInitializationException.
        Hibernate.initialize(guardado.getRol());
        return guardado;
    }

    private Rol rol(String nombre) {
        return roles.findByNombre(nombre)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + nombre + " en la base de datos"));
    }

    private static String recortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max);
    }
}
