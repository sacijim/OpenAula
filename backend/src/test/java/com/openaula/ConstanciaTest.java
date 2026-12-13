package com.openaula;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Racha y ranking contra la base demo; cada prueba fija su propia actividad y se deshace al terminar. */
@SpringBootTest(properties =
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==")
@Transactional
class ConstanciaTest {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwt;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc mvc;
    private final LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Lima"));

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        jdbc.update("DELETE FROM lecciones_completadas");
        jdbc.update("DELETE FROM intentos");
    }

    private void leccion(int matricula, int leccion, LocalDateTime fecha) {
        jdbc.update("INSERT INTO lecciones_completadas (matricula_id, leccion_id, fecha) VALUES (?, ?, ?)",
                matricula, leccion, fecha);
    }

    private ResultActions consultar(String ruta, long usuarioId) throws Exception {
        String token = "Bearer " + jwt.emitir(usuarios.findById(usuarioId).orElseThrow());
        return mvc.perform(get(ruta).header("Authorization", token));
    }

    @Test
    void laRachaSeMantieneHastaQueTermineHoy() throws Exception {
        leccion(1, 1, ahora.minusDays(1));
        leccion(1, 2, ahora.minusDays(2));
        leccion(1, 3, ahora.minusDays(4));
        consultar("/api/constancia/mia", 4)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.racha").value(2))
                .andExpect(jsonPath("$.estudioHoy").value(false));
    }

    @Test
    void elRankingOrdenaPorDiasYLecciones() throws Exception {
        // Matrículas demo: 1 = estudiante 4, 2 = estudiante 5, 3 = estudiante 6, 5 = estudiante 7.
        leccion(1, 1, ahora);
        leccion(1, 2, ahora);
        leccion(2, 1, ahora);
        jdbc.update("INSERT INTO intentos (evaluacion_id, estudiante_id, inicio) VALUES (1, 6, ?)", ahora);
        leccion(5, 6, ahora.minusDays(8));
        consultar("/api/constancia/ranking", 5)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puestos", hasSize(3)))
                .andExpect(jsonPath("$.puestos[0].nombre").value("Ana T."))
                .andExpect(jsonPath("$.puestos[*].lecciones", contains(2, 1, 0)))
                .andExpect(jsonPath("$.puestos[1].yo").value(true));
    }

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/constancia/ranking")).andExpect(status().isUnauthorized());
    }
}
