package com.openaula.controlador;

import com.openaula.dto.ConstanciaDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.ConstanciaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/constancia")
@PreAuthorize("hasAuthority('CURSOS_VER')")
public class ConstanciaController {

    private final ConstanciaService constancia;

    public ConstanciaController(ConstanciaService constancia) {
        this.constancia = constancia;
    }

    @GetMapping("/mia")
    public ConstanciaDto.Mia mia(@AuthenticationPrincipal UsuarioAutenticado u) {
        return constancia.mia(u);
    }

    @GetMapping("/ranking")
    public ConstanciaDto.Ranking ranking(@AuthenticationPrincipal UsuarioAutenticado u) {
        return constancia.ranking(u);
    }
}
