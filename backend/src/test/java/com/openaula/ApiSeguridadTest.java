package com.openaula;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Pruebas de integración de la API: usan la base de datos MySQL con los datos de
 * demostración (database/03_datos_demo.sql). Cada prueba se deshace al terminar.
 * Usuarios de demostración: 1 = administrador, 2 = instructora, 4 = estudiante.
 */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.frontend-url=http://localhost:5173"})
@Transactional
class ApiSeguridadTest {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwt;
    @Autowired
    private UsuarioRepository usuarios;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    private String token(long usuarioId) {
        return "Bearer " + jwt.emitir(usuarios.findById(usuarioId).orElseThrow());
    }

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/cursos")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenAlteradoResponde401() throws Exception {
        // Se cambia el rol dentro del token sin volver a firmarlo: la firma ya no coincide.
        String[] partes = token(4).substring(7).split("\\.");
        String datos = new String(java.util.Base64.getUrlDecoder().decode(partes[1]))
                .replace("ESTUDIANTE", "ADMINISTRADOR");
        partes[1] = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(datos.getBytes());
        String alterado = "Bearer " + String.join(".", partes);
        mvc.perform(get("/api/auth/yo").header("Authorization", alterado)).andExpect(status().isUnauthorized());
    }

    @Test
    void perfilDelUsuarioAutenticado() throws Exception {
        mvc.perform(get("/api/auth/yo").header("Authorization", token(2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("INSTRUCTOR"));
    }

    @Test
    void estudianteNoPuedeCrearCursos() throws Exception {
        mvc.perform(post("/api/cursos").header("Authorization", token(4))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Curso\",\"nivel\":\"PRINCIPIANTE\",\"categoriaId\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void instructorCreaCurso() throws Exception {
        mvc.perform(post("/api/cursos").header("Authorization", token(2))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Spring Boot básico\",\"nivel\":\"INTERMEDIO\",\"duracionMin\":120,\"categoriaId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("BORRADOR"))
                .andExpect(jsonPath("$.instructor").value("Carla Mendoza Ríos"));
    }

    @Test
    void tituloVacioDevuelveErrorDeValidacion() throws Exception {
        mvc.perform(post("/api/cursos").header("Authorization", token(2))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"nivel\":\"PRINCIPIANTE\",\"categoriaId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").exists());
    }

    @Test
    void enlaceJavascriptSeRechaza() throws Exception {
        mvc.perform(post("/api/cursos").header("Authorization", token(2))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"X\",\"nivel\":\"PRINCIPIANTE\",\"categoriaId\":1,"
                                + "\"imagenUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.imagenUrl").exists());
    }

    @Test
    void inyeccionSqlEnBusquedaNoDevuelveDatos() throws Exception {
        mvc.perform(get("/api/usuarios").param("texto", "' OR '1'='1").header("Authorization", token(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void instructorNoEditaCursoAjeno() throws Exception {
        // El curso 2 pertenece al instructor 3; la instructora 2 no puede modificarlo.
        mvc.perform(post("/api/cursos/2/secciones").header("Authorization", token(2))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Intruso\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void estudianteNoMatriculadoNoVeContenido() throws Exception {
        // La estudiante 6 no está matriculada en el curso 2.
        mvc.perform(get("/api/cursos/2/contenido").header("Authorization", token(6)))
                .andExpect(status().isForbidden());
    }
}
