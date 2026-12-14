package com.openaula;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Pago;
import com.openaula.repositorio.CursoRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.PagoRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Cursos de pago contra un servidor falso que imita la API de Mercado Pago: no usa claves reales ni mueve dinero.
 * Datos de 03_datos_demo.sql: el curso 2 se vuelve de pago (S/ 39); Rosa (6) no está matriculada en él y Luis (5)
 * es otro estudiante.
 */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.frontend-url=https://openaula.prueba",
        "openaula.pagos.token=TEST-token-de-prueba"})
@Transactional
class PagoTest {

    private static HttpServer mercadoPago;
    /** Pagos que «existen» en el Mercado Pago falso, por número. */
    private static final Map<String, String> PAGOS = new ConcurrentHashMap<>();
    private static final List<String> PREFERENCIAS = new CopyOnWriteArrayList<>();
    private static final List<String> CABECERAS = new CopyOnWriteArrayList<>();

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwt;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private CursoRepository cursos;
    @Autowired
    private MatriculaRepository matriculas;
    @Autowired
    private PagoRepository pagos;

    private MockMvc mvc;

    @BeforeAll
    static void encender() throws IOException {
        mercadoPago = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        mercadoPago.createContext("/checkout/preferences", x -> {
            PREFERENCIAS.add(new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            CABECERAS.add(x.getRequestHeaders().getFirst("Authorization"));
            responder(x, 201, "{\"id\":\"pref-1\",\"init_point\":\"https://mp.prueba/checkout?pref_id=pref-1\"}");
        });
        mercadoPago.createContext("/v1/payments/", x -> {
            String id = x.getRequestURI().getPath().substring("/v1/payments/".length());
            String pago = PAGOS.get(id);
            if (pago == null) {
                responder(x, 404, "{\"message\":\"Payment not found\",\"status\":404}");
            } else {
                responder(x, 200, pago);
            }
        });
        mercadoPago.start();
    }

    private static void responder(com.sun.net.httpserver.HttpExchange x, int estado, String cuerpo) throws IOException {
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().add("Content-Type", "application/json");
        x.sendResponseHeaders(estado, bytes.length);
        x.getResponseBody().write(bytes);
        x.close();
    }

    @AfterAll
    static void apagar() {
        mercadoPago.stop(0);
    }

    @DynamicPropertySource
    static void direccion(DynamicPropertyRegistry registro) {
        registro.add("openaula.pagos.url-api", () -> "http://127.0.0.1:" + mercadoPago.getAddress().getPort());
    }

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        PAGOS.clear();
        PREFERENCIAS.clear();
        CABECERAS.clear();
        Curso curso = cursos.findById(2L).orElseThrow();
        curso.setPrecio(new BigDecimal("39.00"));
    }

    private String token(long usuarioId) {
        return "Bearer " + jwt.emitir(usuarios.findById(usuarioId).orElseThrow());
    }

    private static String pagoMp(String id, String estado, String referencia, String monto, String moneda) {
        return "{\"id\":" + id + ",\"status\":\"" + estado + "\",\"status_detail\":\"accredited\",\"external_reference\":\""
                + referencia + "\",\"transaction_amount\":" + monto + ",\"currency_id\":\"" + moneda + "\"}";
    }

    /** Rosa pide comprar el curso 2; devuelve la referencia externa que se envió a Mercado Pago. */
    private String comprar() throws Exception {
        mvc.perform(post("/api/cursos/2/pago").header("Authorization", token(6)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.urlPago").value("https://mp.prueba/checkout?pref_id=pref-1"));
        String preferencia = PREFERENCIAS.getFirst();
        assertThat(new BigDecimal(JsonPath.read(preferencia, "$.items[0].unit_price").toString())).isEqualByComparingTo("39.00");
        assertThat((String) JsonPath.read(preferencia, "$.items[0].currency_id")).isEqualTo("PEN");
        assertThat((String) JsonPath.read(preferencia, "$.notification_url")).isEqualTo("https://openaula.prueba/api/pagos/aviso");
        assertThat(CABECERAS.getFirst()).isEqualTo("Bearer TEST-token-de-prueba");
        return JsonPath.read(preferencia, "$.external_reference");
    }

    @Test
    void sinPagoNoPuedeMatricularseEnUnCursoDePago() throws Exception {
        mvc.perform(post("/api/cursos/2/matricula").header("Authorization", token(6)))
                .andExpect(status().isConflict());
    }

    @Test
    void avisoDeMercadoPagoConPagoAprobadoMatricula() throws Exception {
        String referencia = comprar();
        PAGOS.put("111", pagoMp("111", "approved", referencia, "39", "PEN"));

        // El aviso no trae token ni se cree en su contenido: el servidor consulta el pago 111 por su cuenta.
        mvc.perform(post("/api/pagos/aviso").param("data.id", "111").param("type", "payment"))
                .andExpect(status().isOk());

        assertThat(matriculas.findByCursoIdAndEstudianteId(2L, 6L)).get()
                .extracting(Matricula::getEstado).isEqualTo(Matricula.Estado.ACTIVA);
        mvc.perform(post("/api/pagos/confirmar").header("Authorization", token(6))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pagoExternoId\":\"111\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.cursoId").value(2));
        // Otro estudiante no puede ver ese pago.
        mvc.perform(post("/api/pagos/confirmar").header("Authorization", token(5))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pagoExternoId\":\"111\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void montoDistintoNoDaAcceso() throws Exception {
        String referencia = comprar();
        PAGOS.put("222", pagoMp("222", "approved", referencia, "1", "PEN"));
        mvc.perform(post("/api/pagos/confirmar").header("Authorization", token(6))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pagoExternoId\":\"222\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"));
        assertThat(matriculas.findByCursoIdAndEstudianteId(2L, 6L)).isEmpty();
        assertThat(pagos.existsByCursoIdAndEstudianteIdAndEstado(2L, 6L, Pago.Estado.APROBADO)).isFalse();
    }

    @Test
    void pagoRechazadoNoMatricula() throws Exception {
        String referencia = comprar();
        PAGOS.put("333", pagoMp("333", "rejected", referencia, "39", "PEN"));
        mvc.perform(post("/api/pagos/aviso").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"payment\",\"data\":{\"id\":\"333\"}}"))
                .andExpect(status().isOk());
        assertThat(matriculas.findByCursoIdAndEstudianteId(2L, 6L)).isEmpty();
    }

    @Test
    void cursoGratuitoNoSeCompra() throws Exception {
        mvc.perform(post("/api/cursos/1/pago").header("Authorization", token(7)))
                .andExpect(status().isConflict());
    }

    @Test
    void avisoDeUnPagoQueNoExisteNoRompeNada() throws Exception {
        mvc.perform(post("/api/pagos/aviso").param("data.id", "999").param("type", "payment"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/pagos/aviso").param("data.id", "../../v1/otra").param("type", "payment"))
                .andExpect(status().isOk());
    }
}
