package com.openaula.seguridad;

import com.openaula.modelo.Usuario;
import java.util.Locale;
import java.util.Map;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * Datos básicos que entrega Google o Microsoft al iniciar sesión.
 *
 * <p>Microsoft: se usa el userPrincipalName y no el campo "mail". El campo "mail"
 * lo puede escribir cualquier administrador de un directorio de Microsoft sin
 * verificarlo, mientras que el userPrincipalName solo puede usar dominios
 * verificados. Así nadie puede hacerse pasar por otro correo.</p>
 */
public record PerfilExterno(Usuario.Proveedor proveedor, String idExterno, String email,
                            String nombre, String avatarUrl, boolean emailVerificado) {

    public static PerfilExterno desde(String registro, OAuth2User usuario) {
        Map<String, Object> a = usuario.getAttributes();
        if ("google".equals(registro)) {
            boolean verificado = usuario instanceof OidcUser oidc
                    ? Boolean.TRUE.equals(oidc.getEmailVerified())
                    : Boolean.TRUE.equals(a.get("email_verified"));
            return new PerfilExterno(Usuario.Proveedor.GOOGLE, texto(a, "sub"),
                    minusculas(texto(a, "email")), texto(a, "name"), texto(a, "picture"), verificado);
        }
        if ("microsoft".equals(registro)) {
            String upn = minusculas(texto(a, "userPrincipalName"));
            boolean valido = upn != null && upn.contains("@") && !upn.contains("#ext#");
            return new PerfilExterno(Usuario.Proveedor.MICROSOFT, texto(a, "id"),
                    upn, texto(a, "displayName"), null, valido);
        }
        throw new IllegalArgumentException("Proveedor no soportado: " + registro);
    }

    private static String texto(Map<String, Object> a, String clave) {
        Object v = a.get(clave);
        return v == null ? null : v.toString();
    }

    private static String minusculas(String s) {
        return s == null ? null : s.trim().toLowerCase(Locale.ROOT);
    }
}
