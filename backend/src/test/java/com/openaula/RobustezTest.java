package com.openaula;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.config.OpenAulaProperties;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import com.openaula.seguridad.LimitePeticionesFilter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Códigos de error precisos, límite de intentos, propiedad del curso y número de consultas. */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.frontend-url=http://localhost:5173",
        "openaula.uploads-dir=target/subidas-prueba",
        "spring.jpa.properties.hibernate.generate_statistics=true"})
@Transactional
class RobustezTest {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwt;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private OpenAulaProperties props;
    @Autowired
    private EntityManager em;
    @Autowired
    private EntityManagerFactory fabrica;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    private String token(long usuarioId) {
        return "Bearer " + jwt.emitir(usuarios.findById(usuarioId).orElseThrow());
    }

    @Test
    void metodoNoAdmitidoResponde405YNo500() throws Exception {
        mvc.perform(patch("/api/cursos").header("Authorization", token(1)))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void archivoConExtensionProhibidaResponde415() throws Exception {
        MockMultipartFile html = new MockMultipartFile("archivo", "pagina.html", "text/html", "<b>x</b>".getBytes());
        mvc.perform(multipart("/api/lecciones/1/materiales/archivo").file(html).param("nombre", "Prueba")
                .header("Authorization", token(2))).andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void colaboradorNoEliminaElCurso() throws Exception {
        // Jorge (3) colabora en el curso 3; la responsable es Carla (2).
        mvc.perform(delete("/api/cursos/3").header("Authorization", token(3))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/cursos/3").header("Authorization", token(2))).andExpect(status().isNoContent());
    }

    @Test
    void verdaderoFalsoExigeMarcarLaRespuesta() throws Exception {
        mvc.perform(post("/api/evaluaciones/1/preguntas").header("Authorization", token(2))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"VERDADERO_FALSO\",\"enunciado\":\"Java es un lenguaje\",\"puntaje\":1,\"opciones\":[]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Marca si la respuesta es verdadero o falso"));
    }

    @Test
    void verificarCertificadosTieneLimitePorMinuto() throws Exception {
        MockMvc conLimite = MockMvcBuilders.webAppContextSetup(contexto)
                .addFilters(new LimitePeticionesFilter(props)).apply(springSecurity()).build();
        // El doble del máximo: aunque el reloj cambie de minuto a mitad de la prueba, se alcanza el límite.
        int bloqueadas = 0;
        for (int i = 0; i < LimitePeticionesFilter.MAXIMO_POR_MINUTO * 2 + 2; i++) {
            int estado = conLimite.perform(get("/api/certificados/verificar/OA-AAAA-BBBB")).andReturn().getResponse().getStatus();
            bloqueadas += estado == 429 ? 1 : 0;
        }
        assertTrue(bloqueadas > 0, "Se esperaba al menos una respuesta 429");
    }

    @Test
    void elListadoDeCursosNoMultiplicaLasConsultas() throws Exception {
        String admin = token(1);
        em.flush();
        em.clear();
        Statistics estadisticas = fabrica.unwrap(SessionFactory.class).getStatistics();
        estadisticas.clear();
        mvc.perform(get("/api/cursos").header("Authorization", admin)).andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(jsonPath("$[?(@.id==1)].lecciones").value(5))
                .andExpect(jsonPath("$[?(@.id==1)].matriculas").value(3));
        long consultas = estadisticas.getPrepareStatementCount();
        // Usuario con permisos, cursos, cantidades y colaboradores: no depende del número de cursos.
        assertTrue(consultas <= 5, "Se hicieron " + consultas + " consultas");
    }
}
