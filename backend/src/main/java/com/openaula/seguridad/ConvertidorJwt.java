package com.openaula.seguridad;

import com.openaula.modelo.Permiso;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Convierte un JWT ya verificado (firma y expiración) en el usuario autenticado.
 * Consulta la base de datos para obtener el rol y los permisos vigentes y
 * rechaza a los usuarios desactivados aunque su token siga siendo válido.
 */
@Component
public class ConvertidorJwt implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository usuarios;

    public ConvertidorJwt(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Long id = Long.valueOf(jwt.getSubject());
        Usuario usuario = usuarios.buscarConPermisos(id)
                .orElseThrow(() -> new DisabledException("El usuario ya no existe"));
        if (!usuario.isActivo()) {
            throw new DisabledException("El usuario está desactivado");
        }
        Set<String> permisos = usuario.getRol().getPermisos().stream()
                .map(Permiso::getCodigo).collect(Collectors.toUnmodifiableSet());

        List<GrantedAuthority> autoridades = new ArrayList<>();
        autoridades.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre()));
        permisos.forEach(p -> autoridades.add(new SimpleGrantedAuthority(p)));

        UsuarioAutenticado principal = new UsuarioAutenticado(usuario.getId(), usuario.getEmail(),
                usuario.getNombre(), usuario.getRol().getNombre(), permisos);
        return new AutenticacionJwt(principal, jwt, autoridades);
    }
}
