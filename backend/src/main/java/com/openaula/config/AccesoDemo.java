package com.openaula.config;

import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Acceso con las cuentas de demostración, sin Google ni Microsoft, SOLO para desarrollo local.
 * Es la llave de práctica de una autoescuela: abre el auto de prueba y ningún otro.
 * No existe si falta el perfil "demo" o si está activo "prod"; además exige que la petición
 * salga de la misma computadora y que la cuenta sea de 03_datos_demo.sql (@example.com).
 */
@Configuration
@Profile(AccesoDemo.PERFIL)
public class AccesoDemo {

    public static final String PERFIL = "demo & !prod";

    @Bean
    @Order(0)
    SecurityFilterChain cadenaDemo(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/demo/**")
                .authorizeHttpRequests(a -> a.anyRequest().permitAll())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    @RestController
    @Profile(AccesoDemo.PERFIL)
    static class Controlador {

        private final UsuarioRepository usuarios;
        private final JwtService jwt;
        private final OpenAulaProperties props;

        Controlador(UsuarioRepository usuarios, JwtService jwt, OpenAulaProperties props) {
            this.usuarios = usuarios;
            this.jwt = jwt;
            this.props = props;
        }

        /** Emite el token y vuelve al frontend por el mismo camino que el acceso con Google o Microsoft. */
        @GetMapping("/api/demo/entrar/{id}")
        ResponseEntity<Void> entrar(@PathVariable Long id, HttpServletRequest pedido) throws UnknownHostException {
            if (!InetAddress.getByName(pedido.getRemoteAddr()).isLoopbackAddress()) {
                throw new SinPermisoException("El acceso de prueba solo funciona en la propia computadora");
            }
            Usuario u = usuarios.buscarConPermisos(id)
                    .filter(x -> x.isActivo() && x.getEmail().endsWith("@example.com"))
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe esa cuenta de demostración"));
            return ResponseEntity.status(HttpStatus.FOUND).header("Cache-Control", "no-store")
                    .location(URI.create(props.frontendUrl() + "/auth/callback#token=" + jwt.emitir(u))).build();
        }
    }
}
