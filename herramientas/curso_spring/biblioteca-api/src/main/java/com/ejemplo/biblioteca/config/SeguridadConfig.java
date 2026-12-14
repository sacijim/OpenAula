package com.ejemplo.biblioteca.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/** Quién puede hacer qué: leer es público; crear, editar y borrar exige el rol ADMIN; el rol LECTOR solo lee. */
@Configuration
public class SeguridadConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())   // API sin sesión ni cookies: CSRF no aplica
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                .requestMatchers("/api/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .httpBasic(Customizer.withDefaults());   // usuario y clave en la cabecera Authorization
        return http.build();
    }

    @Bean
    PasswordEncoder codificador() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();   // BCrypt por omisión
    }

    @Bean
    UserDetailsService usuarios(PasswordEncoder codificador,
            @Value("${biblioteca.admin.usuario}") String usuario,
            @Value("${biblioteca.admin.clave}") String clave,
            @Value("${biblioteca.lector.clave}") String claveLector) {
        // Las claves se guardan cifradas con BCrypt, nunca en texto plano.
        return new InMemoryUserDetailsManager(
                User.withUsername(usuario).password(codificador.encode(clave)).roles("ADMIN").build(),
                User.withUsername("lector").password(codificador.encode(claveLector)).roles("LECTOR").build());
    }
}
