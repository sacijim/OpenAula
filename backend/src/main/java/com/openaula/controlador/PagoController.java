package com.openaula.controlador;

import com.openaula.dto.PagoDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.PagoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Compra de cursos de pago con Mercado Pago (o con la pasarela de tarjeta simulada, en modo de prueba). */
@RestController
@RequestMapping("/api")
public class PagoController {

    private final PagoService pagos;

    public PagoController(PagoService pagos) {
        this.pagos = pagos;
    }

    @PostMapping("/cursos/{cursoId}/pago")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public PagoDto.Inicio comprar(@PathVariable Long cursoId, @AuthenticationPrincipal UsuarioAutenticado u) {
        return pagos.iniciar(cursoId, u);
    }

    /** Pasarela de tarjeta simulada (modo de prueba, sin dinero real). */
    @PostMapping("/cursos/{cursoId}/pago/simulado")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public PagoDto.Respuesta pagarSimulado(@PathVariable Long cursoId, @Valid @RequestBody PagoDto.TarjetaPrueba tarjeta,
                                           @AuthenticationPrincipal UsuarioAutenticado u) {
        return pagos.pagarSimulado(cursoId, tarjeta, u);
    }

    @PostMapping("/pagos/confirmar")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public PagoDto.Respuesta confirmar(@Valid @RequestBody PagoDto.Confirmacion datos,
                                       @AuthenticationPrincipal UsuarioAutenticado u) {
        return pagos.confirmar(datos.pagoExternoId(), u);
    }

    @GetMapping("/pagos/mios")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public List<PagoDto.Respuesta> mios(@AuthenticationPrincipal UsuarioAutenticado u) {
        return pagos.mios(u);
    }

    @GetMapping("/pagos")
    @PreAuthorize("hasAuthority('MATRICULAS_GESTIONAR')")
    public List<PagoDto.Respuesta> listar() {
        return pagos.listar();
    }

    /**
     * Aviso de Mercado Pago (público, sin token). El número del pago llega como data.id en la dirección
     * o en el cuerpo; se responde 200 siempre, porque el servidor vuelve a consultar el pago por su cuenta.
     */
    @PostMapping("/pagos/aviso")
    public ResponseEntity<Void> aviso(@RequestParam(name = "data.id", required = false) String dataId,
                                      @RequestParam(name = "type", required = false) String tipo,
                                      @RequestBody(required = false) Map<String, Object> cuerpo) {
        String id = dataId;
        if (id == null && cuerpo != null && cuerpo.get("data") instanceof Map<?, ?> data && data.get("id") != null) {
            id = String.valueOf(data.get("id"));
        }
        Object tipoCuerpo = cuerpo == null ? null : cuerpo.get("type");
        if ("payment".equals(tipo) || "payment".equals(tipoCuerpo)) {
            pagos.aviso(id);
        }
        return ResponseEntity.ok().build();
    }
}
