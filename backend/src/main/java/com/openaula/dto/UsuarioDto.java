package com.openaula.dto;

import com.openaula.modelo.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

public final class UsuarioDto {

    private UsuarioDto() {
    }

    public record Respuesta(Long id, String email, String nombre, String avatarUrl, String proveedor,
                            String rol, boolean activo, LocalDateTime creadoEn, LocalDateTime ultimoAcceso) {
        public static Respuesta de(Usuario u) {
            return new Respuesta(u.getId(), u.getEmail(), u.getNombre(), u.getAvatarUrl(),
                    u.getProveedor() == null ? null : u.getProveedor().name(),
                    u.getRol().getNombre(), u.isActivo(), u.getCreadoEn(), u.getUltimoAcceso());
        }
    }

    /** Lo que el frontend necesita saber del usuario que inició sesión. */
    public record Perfil(Long id, String email, String nombre, String avatarUrl, String rol, Set<String> permisos) {
    }

    public record CambioRol(@NotBlank(message = "El rol es obligatorio") String rol) {
    }

    public record CambioEstado(boolean activo) {
    }

    /** Registro previo: el administrador agrega un correo con su rol antes de que la persona ingrese. */
    public record Nuevo(
            @NotBlank @Email(message = "Correo no válido") @Size(max = 150) String email,
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombre,
            @NotBlank(message = "El rol es obligatorio") String rol) {
    }
}
