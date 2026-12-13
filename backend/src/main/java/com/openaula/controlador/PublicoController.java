package com.openaula.controlador;

import com.openaula.dto.PublicoDto;
import com.openaula.servicio.PublicoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Página de inicio: cualquiera puede ver qué cursos hay antes de crear su cuenta. */
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    private final PublicoService publico;

    public PublicoController(PublicoService publico) {
        this.publico = publico;
    }

    @GetMapping("/cursos")
    public List<PublicoDto.CursoPublico> cursos() {
        return publico.cursos();
    }

    @GetMapping("/cursos/{id}")
    public PublicoDto.CursoPublico curso(@PathVariable Long id) {
        return publico.curso(id);
    }
}
