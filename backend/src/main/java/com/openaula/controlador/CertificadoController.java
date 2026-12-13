package com.openaula.controlador;

import com.openaula.dto.CertificadoDto;
import com.openaula.seguridad.UsuarioAutenticado;
import com.openaula.servicio.CertificadoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Certificados: los del estudiante, la gestión del administrador y la verificación pública. */
@RestController
@RequestMapping("/api/certificados")
public class CertificadoController {

    private final CertificadoService certificados;

    public CertificadoController(CertificadoService certificados) {
        this.certificados = certificados;
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public List<CertificadoDto.Respuesta> mios(@AuthenticationPrincipal UsuarioAutenticado u) {
        return certificados.mios(u);
    }

    /** Pública (sin token): cualquiera comprueba un certificado con su código. */
    @GetMapping("/verificar/{codigo}")
    public CertificadoDto.Verificacion verificar(@PathVariable String codigo) {
        return certificados.verificar(codigo);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CERTIFICADOS_GESTIONAR')")
    public List<CertificadoDto.Respuesta> listar(@RequestParam(required = false) Long cursoId,
                                                 @RequestParam(required = false) String texto) {
        return certificados.listar(cursoId, texto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CERTIFICADOS_GESTIONAR')")
    public CertificadoDto.Respuesta emitir(@Valid @RequestBody CertificadoDto.Emision datos) {
        return certificados.emitirManual(datos);
    }

    @PostMapping("/{id}/revocar")
    @PreAuthorize("hasAuthority('CERTIFICADOS_GESTIONAR')")
    public CertificadoDto.Respuesta revocar(@PathVariable Long id, @Valid @RequestBody CertificadoDto.Revocacion datos) {
        return certificados.revocar(id, datos.motivo());
    }

    @PostMapping("/{id}/restaurar")
    @PreAuthorize("hasAuthority('CERTIFICADOS_GESTIONAR')")
    public CertificadoDto.Respuesta restaurar(@PathVariable Long id) {
        return certificados.restaurar(id);
    }
}
