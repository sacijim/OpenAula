package com.openaula.controlador;

import com.openaula.dto.PublicoDto;
import com.openaula.servicio.PagoService;
import com.openaula.servicio.PublicoService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Página de inicio: cualquiera puede ver qué cursos hay antes de crear su cuenta. */
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    private final PublicoService publico;
    private final PagoService pagosService;

    public PublicoController(PublicoService publico, PagoService pagosService) {
        this.publico = publico;
        this.pagosService = pagosService;
    }

    @GetMapping("/cursos")
    public List<PublicoDto.CursoPublico> cursos() {
        return publico.cursos();
    }

    /** La página de un curso de pago muestra el botón de compra solo si los pagos están configurados. */
    @GetMapping("/pagos")
    public Map<String, Object> pagos() {
        String modo = pagosService.modo();
        return Map.of("activos", !"NINGUNO".equals(modo), "modo", modo);
    }

    @GetMapping("/cursos/{id}")
    public PublicoDto.CursoPublico curso(@PathVariable Long id) {
        return publico.curso(id);
    }
}
