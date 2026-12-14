package com.openaula.servicio;

import com.openaula.config.OpenAulaProperties;
import com.openaula.dto.PagoDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Notificacion;
import com.openaula.modelo.Pago;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.PagoRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Cursos de pago con Mercado Pago (Checkout Pro), por su API REST.
 *
 * <ol>
 *   <li>El estudiante pide comprar: se guarda un pago PENDIENTE y se crea una «preferencia» en Mercado Pago,
 *       que devuelve la página donde paga.</li>
 *   <li>Mercado Pago avisa al servidor (webhook) y el estudiante vuelve a OpenAula con el número del pago.</li>
 *   <li>En ambos casos el servidor no cree en lo que recibe: consulta el pago a Mercado Pago con su propio
 *       token y comprueba estado, monto, moneda y a qué compra pertenece. Solo entonces matricula.</li>
 * </ol>
 * Sin token configurado los pagos quedan desactivados y los cursos gratuitos funcionan igual.
 */
@Service
@Transactional
public class PagoService {

    private static final Logger log = LoggerFactory.getLogger(PagoService.class);
    private static final String MONEDA = "PEN";
    private static final String PREFIJO = "pago-";

    private final PagoRepository pagos;
    private final CursoService cursos;
    private final MatriculaService matriculas;
    private final MatriculaRepository matriculaRepo;
    private final UsuarioRepository usuarios;
    private final NotificacionService avisos;
    private final OpenAulaProperties props;
    private final RestClient mercadoPago;

    public PagoService(PagoRepository pagos, CursoService cursos, MatriculaService matriculas,
                       MatriculaRepository matriculaRepo, UsuarioRepository usuarios, NotificacionService avisos,
                       OpenAulaProperties props) {
        this.pagos = pagos;
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.matriculaRepo = matriculaRepo;
        this.usuarios = usuarios;
        this.avisos = avisos;
        this.props = props;
        var fabrica = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
        fabrica.setReadTimeout(Duration.ofSeconds(20));
        this.mercadoPago = RestClient.builder()
                .requestFactory(fabrica)
                .baseUrl(props.pagos().urlApi())
                .defaultHeader("Authorization", "Bearer " + props.pagos().token())
                .build();
    }

    // Respuestas de Mercado Pago: solo los campos que se usan.
    record Preferencia(String id, String init_point) {
    }

    record PagoMercadoPago(Long id, String status, String status_detail, String external_reference,
                           BigDecimal transaction_amount, String currency_id) {
    }

    @Transactional(readOnly = true)
    public boolean activos() {
        return props.pagos().activos();
    }

    /** MERCADO_PAGO, SIMULACION (pasarela de tarjeta de prueba) o NINGUNO. */
    @Transactional(readOnly = true)
    public String modo() {
        return props.pagos().activos() ? "MERCADO_PAGO" : props.pagos().simulados() ? "SIMULACION" : "NINGUNO";
    }

    /**
     * Tarjetas de la pasarela simulada: número -> {marca, resultado}. Son números de prueba de uso común en
     * pasarelas; no corresponden a ninguna cuenta y aquí no mueven dinero.
     */
    static final Map<String, String[]> TARJETAS_PRUEBA = Map.of(
            "4111111111111111", new String[] {"Visa", "aprobado"},
            "5555555555554444", new String[] {"Mastercard", "aprobado"},
            "4000000000000002", new String[] {"Visa", "tarjeta_rechazada"},
            "4000000000009995", new String[] {"Visa", "fondos_insuficientes"});

    private static final java.security.SecureRandom AZAR = new java.security.SecureRandom();

    /**
     * Pasarela de tarjeta simulada: la misma compra que con Mercado Pago, pero el resultado lo decide la
     * tarjeta de prueba elegida. Cualquier otro número se rechaza sin crear la compra.
     */
    public PagoDto.Respuesta pagarSimulado(Long cursoId, PagoDto.TarjetaPrueba t, UsuarioAutenticado u) {
        if (!props.pagos().simulados()) {
            throw new ReglaNegocioException("La simulación de pagos no está activa");
        }
        String numero = t.numero().replace(" ", "");
        String[] tarjeta = TARJETAS_PRUEBA.get(numero);
        if (tarjeta == null) {
            throw new ReglaNegocioException("Modo de prueba: solo se aceptan las tarjetas de prueba que muestra la plataforma");
        }
        java.time.YearMonth vence;
        try {
            vence = java.time.YearMonth.parse("20" + t.vencimiento().substring(3) + "-" + t.vencimiento().substring(0, 2));
        } catch (java.time.format.DateTimeParseException e) {
            throw new ReglaNegocioException("Vencimiento inválido: usa MM/AA");
        }
        if (vence.isBefore(java.time.YearMonth.now())) {
            throw new ReglaNegocioException("La tarjeta está vencida");
        }
        Pago pago = nuevaCompra(cursoId, u);
        byte[] b = new byte[6];
        AZAR.nextBytes(b);
        pago.setPagoExternoId("SIM-" + java.util.HexFormat.of().formatHex(b).toUpperCase(java.util.Locale.ROOT));
        pago.setDetalle("simulacion " + tarjeta[1] + " " + tarjeta[0] + " ****" + numero.substring(numero.length() - 4));
        pago.setActualizadoEn(LocalDateTime.now());
        if ("aprobado".equals(tarjeta[1])) {
            pago.setEstado(Pago.Estado.APROBADO);
            matriculas.inscribirPorPago(pago.getCurso(), pago.getEstudiante());
            avisos.avisar(pago.getEstudiante(), Notificacion.Tipo.PAGO, "Compra confirmada",
                    "Ya tienes acceso a " + pago.getCurso().getTitulo() + ".", "/aula/" + pago.getCurso().getId());
        } else {
            pago.setEstado(Pago.Estado.RECHAZADO);
        }
        return PagoDto.Respuesta.de(pagos.save(pago));
    }

    /** Crea la compra y devuelve la dirección de Mercado Pago donde el estudiante paga. */
    public PagoDto.Inicio iniciar(Long cursoId, UsuarioAutenticado u) {
        if (!activos()) {
            throw new ReglaNegocioException("Los pagos todavía no están disponibles. Intenta más tarde.");
        }
        Pago pago = nuevaCompra(cursoId, u);
        Curso curso = pago.getCurso();
        return preferencia(pago, curso);
    }

    /** Compra PENDIENTE de un curso de pago publicado, si el estudiante aún no está matriculado. */
    private Pago nuevaCompra(Long cursoId, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        if (curso.getEstado() != Curso.Estado.PUBLICADO || curso.finalizado()) {
            throw new ReglaNegocioException("Este curso no está disponible");
        }
        if (!curso.esDePago()) {
            throw new ReglaNegocioException("Este curso es gratuito: matricúlate directamente");
        }
        if (matriculaRepo.findByCursoIdAndEstudianteId(cursoId, u.id())
                .filter(m -> m.getEstado() != Matricula.Estado.ANULADA).isPresent()) {
            throw new ReglaNegocioException("Ya estás matriculado en este curso");
        }
        Pago pago = new Pago();
        pago.setCurso(curso);
        pago.setEstudiante(usuarios.getReferenceById(u.id()));
        pago.setMonto(curso.getPrecio());
        return pagos.save(pago);
    }

    private PagoDto.Inicio preferencia(Pago pago, Curso curso) {
        String vuelta = props.frontendUrl() + "/pago/resultado";
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("items", List.of(Map.of(
                "id", "curso-" + curso.getId(),
                "title", curso.getTitulo(),
                "quantity", 1,
                "unit_price", curso.getPrecio(),
                "currency_id", MONEDA)));
        cuerpo.put("external_reference", PREFIJO + pago.getId());
        cuerpo.put("back_urls", Map.of("success", vuelta, "failure", vuelta, "pending", vuelta));
        // Mercado Pago solo acepta direcciones https para volver y para avisar (en desarrollo local se omiten).
        if (props.frontendUrl().startsWith("https://")) {
            cuerpo.put("auto_return", "approved");
            cuerpo.put("notification_url", props.frontendUrl() + "/api/pagos/aviso");
        }
        try {
            Preferencia p = mercadoPago.post().uri("/checkout/preferences")
                    .contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                    .retrieve().body(Preferencia.class);
            if (p == null || p.init_point() == null) {
                throw new RestClientException("Respuesta sin init_point");
            }
            pago.setPreferenciaId(p.id());
            return new PagoDto.Inicio(pago.getId(), p.init_point());
        } catch (RestClientException e) {
            log.warn("Mercado Pago no creó la preferencia del pago {}: {}", pago.getId(), e.getMessage());
            throw new ReglaNegocioException("No se pudo conectar con Mercado Pago. Intenta de nuevo en unos minutos.");
        }
    }

    /** Al volver de Mercado Pago: confirma el pago consultándolo y solo lo muestra a quien lo hizo. */
    public PagoDto.Respuesta confirmar(String pagoExternoId, UsuarioAutenticado u) {
        Pago pago = verificar(pagoExternoId);
        if (pago == null || !pago.getEstudiante().getId().equals(u.id())) {
            throw new RecursoNoEncontradoException("No se encontró ese pago");
        }
        return PagoDto.Respuesta.de(pago);
    }

    /** Aviso (webhook) de Mercado Pago: solo dice «revisa este pago»; nunca se confía en su contenido. */
    public void aviso(String pagoExternoId) {
        if (pagoExternoId == null || !pagoExternoId.matches("\\d{1,30}")) {
            return;
        }
        verificar(pagoExternoId);
    }

    /** Consulta el pago en Mercado Pago y actualiza la compra. Devuelve null si no corresponde a ninguna. */
    Pago verificar(String pagoExternoId) {
        if (!activos()) {
            return null;
        }
        PagoMercadoPago mp;
        try {
            mp = mercadoPago.get().uri("/v1/payments/{id}", pagoExternoId).retrieve().body(PagoMercadoPago.class);
        } catch (RestClientResponseException e) {
            log.warn("Mercado Pago no devolvió el pago {}: HTTP {}", pagoExternoId, e.getStatusCode().value());
            return null;
        } catch (RestClientException e) {
            log.warn("No se pudo consultar el pago {} en Mercado Pago: {}", pagoExternoId, e.getMessage());
            throw new ReglaNegocioException("No se pudo confirmar el pago con Mercado Pago. Intenta de nuevo.");
        }
        if (mp == null || mp.external_reference() == null || !mp.external_reference().matches(PREFIJO + "\\d{1,18}")) {
            return null;
        }
        Pago pago = pagos.findById(Long.valueOf(mp.external_reference().substring(PREFIJO.length()))).orElse(null);
        if (pago == null || pago.getEstado() == Pago.Estado.APROBADO) {
            return pago;  // ya confirmado: los avisos repetidos no cambian nada
        }
        pago.setPagoExternoId(String.valueOf(mp.id()));
        pago.setDetalle(mp.status_detail() == null ? null : mp.status_detail().substring(0, Math.min(60, mp.status_detail().length())));
        pago.setActualizadoEn(LocalDateTime.now());
        String estado = mp.status() == null ? "" : mp.status();
        switch (estado) {
            case "approved" -> {
                boolean montoCorrecto = MONEDA.equals(mp.currency_id()) && mp.transaction_amount() != null
                        && mp.transaction_amount().compareTo(pago.getMonto()) == 0;
                if (!montoCorrecto) {
                    log.warn("Pago {} aprobado con monto o moneda distintos: {} {}", mp.id(), mp.transaction_amount(), mp.currency_id());
                    pago.setEstado(Pago.Estado.RECHAZADO);
                    pago.setDetalle("monto_no_coincide");
                    return pago;
                }
                pago.setEstado(Pago.Estado.APROBADO);
                matriculas.inscribirPorPago(pago.getCurso(), pago.getEstudiante());
                avisos.avisar(pago.getEstudiante(), Notificacion.Tipo.PAGO, "Compra confirmada",
                        "Ya tienes acceso a " + pago.getCurso().getTitulo() + ".", "/aula/" + pago.getCurso().getId());
            }
            case "rejected", "cancelled", "refunded", "charged_back" -> pago.setEstado(Pago.Estado.RECHAZADO);
            default -> pago.setEstado(Pago.Estado.PENDIENTE);
        }
        return pago;
    }

    @Transactional(readOnly = true)
    public List<PagoDto.Respuesta> listar() {
        return pagos.todos().stream().map(PagoDto.Respuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public List<PagoDto.Respuesta> mios(UsuarioAutenticado u) {
        return pagos.delEstudiante(u.id()).stream().map(PagoDto.Respuesta::de).toList();
    }
}
