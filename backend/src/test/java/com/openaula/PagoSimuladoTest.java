package com.openaula;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Pago;
import com.openaula.repositorio.CursoRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.PagoRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Pasarela de tarjeta simulada (sin token de Mercado Pago): solo las tarjetas de prueba deciden el resultado.
 * Datos de 03_datos_demo.sql: el curso 2 se vuelve de pago (S/ 39) y Rosa (6) no está matriculada en él.
 */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.pagos.token=",
        "openaula.pagos.simulacion=true"})
@Transactional
class PagoSimuladoTest {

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
    private final String vence = YearMonth.now().plusYears(2).format(java.time.format.DateTimeFormatter.ofPattern("MM/yy"));

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        Curso curso = cursos.findById(2L).orElseThrow();
        curso.setPrecio(new BigDecimal("39.00"));
    }

    private ResultActions pagar(String numero, String vencimiento) throws Exception {
        String cuerpo = "{\"numero\":\"" + numero + "\",\"titular\":\"Rosa Vega\",\"vencimiento\":\"" + vencimiento + "\",\"cvv\":\"123\"}";
        return mvc.perform(post("/api/cursos/2/pago/simulado")
                .header("Authorization", "Bearer " + jwt.emitir(usuarios.findById(6L).orElseThrow()))
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private boolean matriculada() {
        return matriculas.findByCursoIdAndEstudianteId(2L, 6L).filter(m -> m.getEstado() != Matricula.Estado.ANULADA).isPresent();
    }

    @Test
    void modoPublicoEsSimulacion() throws Exception {
        mvc.perform(get("/api/publico/pagos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activos").value(true))
                .andExpect(jsonPath("$.modo").value("SIMULACION"));
    }

    @Test
    void tarjetaAprobadaMatricula() throws Exception {
        pagar("4111 1111 1111 1111", vence)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.pagoExternoId").value(org.hamcrest.Matchers.startsWith("SIM-")))
                .andExpect(jsonPath("$.detalle").value("simulacion aprobado Visa ****1111"));
        assertThat(matriculada()).isTrue();
    }

    @Test
    void tarjetaRechazadaNoMatricula() throws Exception {
        pagar("4000000000009995", vence)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"))
                .andExpect(jsonPath("$.detalle").value("simulacion fondos_insuficientes Visa ****9995"));
        assertThat(matriculada()).isFalse();
    }

    @Test
    void otroNumeroSeRechazaSinCrearCompra() throws Exception {
        long antes = pagos.count();
        pagar("4970100000000000", vence).andExpect(status().isConflict());
        assertThat(pagos.count()).isEqualTo(antes);
        assertThat(matriculada()).isFalse();
    }

    @Test
    void tarjetaVencidaSeRechaza() throws Exception {
        pagar("4111111111111111", "01/20").andExpect(status().isConflict());
        assertThat(matriculada()).isFalse();
    }

    @Test
    void noSeGuardaElNumeroCompleto() throws Exception {
        pagar("5555555555554444", vence).andExpect(status().isOk());
        Pago p = pagos.findAll().stream().filter(x -> x.getPagoExternoId() != null && x.getPagoExternoId().startsWith("SIM-"))
                .findFirst().orElseThrow();
        assertThat(p.getDetalle()).doesNotContain("5555555555554444").endsWith("****4444");
    }
}
