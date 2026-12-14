package com.openaula.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.openaula.seguridad.ConvertidorJwt;
import com.openaula.seguridad.JwtService;
import com.openaula.seguridad.ManejadorLoginOAuth;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Seguridad de OpenAula.
 *
 * <ul>
 *   <li>Cadena 1: inicio de sesión con Google y Microsoft (OAuth 2.0).</li>
 *   <li>Cadena 2: la API REST, sin sesiones, protegida con JWT.</li>
 *   <li>Cadena 3: cualquier otra ruta queda bloqueada.</li>
 * </ul>
 * Los permisos finos se revisan con {@code @PreAuthorize} en cada controlador.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final OpenAulaProperties props;

    public SecurityConfig(OpenAulaProperties props) {
        this.props = props;
    }

    @Bean
    @Order(1)
    SecurityFilterChain cadenaLogin(HttpSecurity http, ManejadorLoginOAuth manejador) throws Exception {
        http.securityMatcher("/oauth2/**", "/login/oauth2/**")
                .authorizeHttpRequests(a -> a.anyRequest().permitAll())
                .oauth2Login(o -> o.successHandler(manejador).failureHandler(manejador))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));
        cabeceras(http);
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain cadenaApi(HttpSecurity http, ConvertidorJwt convertidor) throws Exception {
        http.securityMatcher("/api/**")
                .cors(c -> c.configurationSource(cors()))
                // Sin cookies de sesión no hay riesgo CSRF: el token viaja en la cabecera Authorization.
                .csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/salud").permitAll()
                        // Públicos: verificar un certificado por su código y ver la portada de un curso.
                        .requestMatchers(HttpMethod.GET, "/api/certificados/verificar/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/cursos/*/portada").permitAll()
                        // Página de inicio: cursos publicados y su temario, sin contenido de las lecciones.
                        .requestMatchers(HttpMethod.GET, "/api/publico/**").permitAll()
                        // Aviso de Mercado Pago: no trae token; el servidor vuelve a consultar el pago por su cuenta.
                        .requestMatchers(HttpMethod.POST, "/api/pagos/aviso").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(convertidor)));
        cabeceras(http);
        return http.build();
    }

    @Bean
    @Order(3)
    SecurityFilterChain cadenaResto(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/error").permitAll()
                        .anyRequest().denyAll())
                .csrf(c -> c.disable());
        cabeceras(http);
        return http.build();
    }

    /** Cabeceras que protegen al navegador: sin incrustar en iframes, sin adivinar tipos, HTTPS estricto. */
    private void cabeceras(HttpSecurity http) throws Exception {
        http.headers(h -> h
                .contentSecurityPolicy(c -> c.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                .frameOptions(f -> f.deny())
                .referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                .httpStrictTransportSecurity(s -> s.includeSubDomains(true).maxAgeInSeconds(31536000)));
    }

    /** Solo el frontend de OpenAula puede llamar a la API desde el navegador. */
    @Bean
    CorsConfigurationSource cors() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of(props.frontendUrl()));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        c.setExposedHeaders(List.of("Content-Disposition"));
        c.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", c);
        return fuente;
    }

    private SecretKey clave() {
        // strip(): un .env guardado en Windows puede dejar un "\r" al final del valor.
        byte[] bytes = Base64.getDecoder().decode(props.jwtSecreto().strip());
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRETO debe tener al menos 32 bytes (en Base64)");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave()));
    }

    @Bean
    JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(clave()).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(JwtService.EMISOR)));
        return decoder;
    }
}
