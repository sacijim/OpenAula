package com.openaula.controlador;

import com.openaula.dto.NotificacionDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.NotificacionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** La campana: cada usuario solo ve y marca sus propias notificaciones. */
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificaciones;

    public NotificacionController(NotificacionService notificaciones) {
        this.notificaciones = notificaciones;
    }

    @GetMapping
    public NotificacionDto.Bandeja bandeja(@AuthenticationPrincipal UsuarioAutenticado u) {
        return notificaciones.bandeja(u);
    }

    @PutMapping("/{id}/leida")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leida(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado u) {
        notificaciones.marcarLeida(id, u);
    }

    @PutMapping("/leidas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void todasLeidas(@AuthenticationPrincipal UsuarioAutenticado u) {
        notificaciones.marcarTodasLeidas(u);
    }
}
