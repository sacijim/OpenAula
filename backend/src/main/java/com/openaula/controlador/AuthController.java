package com.openaula.controlador;

import com.openaula.dto.UsuarioDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.UsuarioService;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * El inicio de sesión lo gestiona Spring Security en /oauth2/authorization/google
 * y /oauth2/authorization/microsoft. Aquí solo se consulta quién es el usuario.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final UsuarioService usuarios;

    public AuthController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/salud")
    public Map<String, String> salud() {
        return Map.of("estado", "ok");
    }

    @GetMapping("/auth/yo")
    public UsuarioDto.Perfil yo(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return usuarios.perfil(usuario);
    }
}
