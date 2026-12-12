package com.openaula.seguridad;

import com.openaula.config.OpenAulaProperties;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Usuario;
import com.openaula.servicio.RegistroUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Se ejecuta cuando Google o Microsoft devuelven al usuario. Registra el ingreso,
 * emite el JWT de OpenAula y redirige al frontend. El token viaja en el fragmento
 * (#token=...) de la URL, que el navegador nunca envía a ningún servidor.
 */
@Component
public class ManejadorLoginOAuth implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorLoginOAuth.class);

    private final RegistroUsuarioService registro;
    private final JwtService jwt;
    private final OpenAulaProperties props;

    public ManejadorLoginOAuth(RegistroUsuarioService registro, JwtService jwt, OpenAulaProperties props) {
        this.registro = registro;
        this.jwt = jwt;
        this.props = props;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        cerrarSesionTemporal(request);
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        try {
            PerfilExterno perfil = PerfilExterno.desde(token.getAuthorizedClientRegistrationId(), token.getPrincipal());
            Usuario usuario = registro.registrarIngreso(perfil);
            response.sendRedirect(props.frontendUrl() + "/auth/callback#token=" + jwt.emitir(usuario));
        } catch (ReglaNegocioException ex) {
            response.sendRedirect(props.frontendUrl() + "/login?error=" + ex.getMessage());
        }
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        log.warn("Falló el inicio de sesión externo: {}", exception.getMessage());
        cerrarSesionTemporal(request);
        response.sendRedirect(props.frontendUrl() + "/login?error=proveedor");
    }

    /** La sesión solo se usó durante el intercambio con el proveedor; ya no se necesita. */
    private void cerrarSesionTemporal(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }
}
