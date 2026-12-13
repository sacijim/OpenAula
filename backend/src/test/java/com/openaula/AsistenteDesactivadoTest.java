package com.openaula;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Sin clave de Anthropic la plataforma funciona y el búho avisa que no está activado. */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.asistente.clave="})
@Transactional
class AsistenteDesactivadoTest {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwt;
    @Autowired
    private UsuarioRepository usuarios;

    @Test
    void informaEstadoInactivoYResponde503() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        String token = "Bearer " + jwt.emitir(usuarios.findById(4L).orElseThrow());
        mvc.perform(get("/api/asistente/estado").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
        mvc.perform(post("/api/asistente").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensajes\":[{\"rol\":\"usuario\",\"texto\":\"Hola\"}]}"))
                .andExpect(status().isServiceUnavailable());
    }
}
