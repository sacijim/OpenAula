package com.openaula.seguridad;

import java.util.Collection;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/** Autenticación construida a partir de un JWT válido emitido por OpenAula. */
public class AutenticacionJwt extends AbstractAuthenticationToken {

    private final UsuarioAutenticado usuario;
    private final Jwt jwt;

    public AutenticacionJwt(UsuarioAutenticado usuario, Jwt jwt, Collection<? extends GrantedAuthority> permisos) {
        super(permisos);
        this.usuario = usuario;
        this.jwt = jwt;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return jwt;
    }

    @Override
    public UsuarioAutenticado getPrincipal() {
        return usuario;
    }

    @Override
    public String getName() {
        return usuario.email();
    }
}
