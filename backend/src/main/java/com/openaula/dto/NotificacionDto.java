package com.openaula.dto;

import com.openaula.modelo.Notificacion;
import java.time.LocalDateTime;
import java.util.List;

public final class NotificacionDto {

    private NotificacionDto() {
    }

    public record Respuesta(Long id, String tipo, String titulo, String mensaje, String enlace, boolean leida,
                            LocalDateTime fecha) {
        public static Respuesta de(Notificacion n) {
            return new Respuesta(n.getId(), n.getTipo().name(), n.getTitulo(), n.getMensaje(), n.getEnlace(),
                    n.isLeida(), n.getCreadaEn());
        }
    }

    /** Lo que muestra la campana: cuántas faltan leer y las más recientes. */
    public record Bandeja(long sinLeer, List<Respuesta> notificaciones) {
    }
}
