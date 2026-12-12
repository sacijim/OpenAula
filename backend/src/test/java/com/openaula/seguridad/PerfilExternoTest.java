package com.openaula.seguridad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.openaula.modelo.Usuario;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;

/** Pruebas unitarias: cómo se leen los datos que entregan Google y Microsoft. */
class PerfilExternoTest {

    private static DefaultOAuth2User usuario(Map<String, Object> atributos, String clave) {
        return new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("OAUTH2_USER")), atributos, clave);
    }

    @Test
    void googleConCorreoVerificado() {
        PerfilExterno p = PerfilExterno.desde("google", usuario(Map.of(
                "sub", "123", "email", "Ana.Torres@Gmail.com", "name", "Ana Torres",
                "picture", "https://lh3.googleusercontent.com/a", "email_verified", true), "sub"));
        assertEquals(Usuario.Proveedor.GOOGLE, p.proveedor());
        assertEquals("ana.torres@gmail.com", p.email());
        assertTrue(p.emailVerificado());
    }

    @Test
    void googleSinVerificarNoSeAcepta() {
        PerfilExterno p = PerfilExterno.desde("google", usuario(Map.of(
                "sub", "123", "email", "x@gmail.com", "email_verified", false), "sub"));
        assertFalse(p.emailVerificado());
    }

    @Test
    void microsoftUsaUserPrincipalNameYNoMail() {
        PerfilExterno p = PerfilExterno.desde("microsoft", usuario(Map.of(
                "id", "abc", "displayName", "Luis Campos", "userPrincipalName", "Luis@Upla.edu.pe",
                "mail", "otro@correo.com"), "id"));
        assertEquals(Usuario.Proveedor.MICROSOFT, p.proveedor());
        assertEquals("luis@upla.edu.pe", p.email());
        assertTrue(p.emailVerificado());
    }

    @Test
    void microsoftInvitadoExternoSeRechaza() {
        PerfilExterno p = PerfilExterno.desde("microsoft", usuario(Map.of(
                "id", "abc", "userPrincipalName", "luis_gmail.com#EXT#@empresa.onmicrosoft.com"), "id"));
        assertFalse(p.emailVerificado());
    }
}
