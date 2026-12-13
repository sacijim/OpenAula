package com.openaula;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Página de inicio sin sesión (datos de 03_datos_demo.sql): curso 1 publicado, curso 3 en borrador.
 */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.frontend-url=http://localhost:5173"})
@Transactional
class PublicoTest {

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void visitanteVeSoloCursosPublicados() throws Exception {
        mvc.perform(get("/api/publico/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 3)]").isEmpty())
                .andExpect(jsonPath("$[?(@.id == 1)].titulo").value("Java desde cero"));
    }

    @Test
    void temarioSinContenidoDeLasLecciones() throws Exception {
        mvc.perform(get("/api/publico/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temario[0].lecciones[0].titulo").isNotEmpty())
                .andExpect(jsonPath("$.temario[*].lecciones[*]", everyItem(not(hasKey("contenido")))))
                .andExpect(jsonPath("$", not(hasKey("instructorId"))));
    }

    @Test
    void borradorNoExisteParaElVisitante() throws Exception {
        mvc.perform(get("/api/publico/cursos/3")).andExpect(status().isNotFound());
    }

    @Test
    void elRestoDeLaApiSigueCerrado() throws Exception {
        mvc.perform(get("/api/cursos/catalogo")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/cursos/1/contenido")).andExpect(status().isUnauthorized());
    }
}
