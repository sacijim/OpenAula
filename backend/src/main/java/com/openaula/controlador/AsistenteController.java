package com.openaula.controlador;

import com.openaula.dto.AsistenteDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.AsistenteService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/asistente")
@PreAuthorize("hasAuthority('CURSOS_VER')")
public class AsistenteController {

    private final AsistenteService asistente;

    public AsistenteController(AsistenteService asistente) {
        this.asistente = asistente;
    }

    @GetMapping("/estado")
    public AsistenteDto.Estado estado() {
        return new AsistenteDto.Estado(asistente.activo());
    }

    @PostMapping
    public AsistenteDto.Respuesta preguntar(@Valid @RequestBody AsistenteDto.Consulta consulta,
                                            @AuthenticationPrincipal UsuarioAutenticado u) {
        return new AsistenteDto.Respuesta(asistente.responder(consulta, u));
    }
}
