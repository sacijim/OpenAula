package com.openaula;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import java.time.LocalDate;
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

/**
 * Pruebas de integración de certificados, estadísticas, notificaciones, etiquetas,
 * fecha de disponibilidad, portadas e instructores colaboradores. Usan la base demo
 * (database/03_datos_demo.sql) y cada prueba se deshace al terminar.
 */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.frontend-url=http://localhost:5173",
        "openaula.uploads-dir=target/subidas-prueba"})
@Transactional
class FuncionesAvanzadasTest {

    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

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

    // ---------------- Certificados ----------------

    @Test
    void verificarCodigoInexistenteSinTokenResponde404() throws Exception {
        mvc.perform(get("/api/certificados/verificar/OA-AAAA-BBBB")).andExpect(status().isNotFound());
        mvc.perform(get("/api/certificados/verificar/' OR 1=1 --")).andExpect(status().isNotFound());
    }

    @Test
    void estudianteNoGestionaCertificados() throws Exception {
        mvc.perform(get("/api/certificados").header("Authorization", token(4))).andExpect(status().isForbidden());
    }

    /**
     * Recorrido completo: Ana termina las lecciones que le faltan, rinde la evaluación,
     * la instructora califica el ensayo y el certificado se emite solo; luego se verifica
     * sin token y el administrador lo revoca.
     */
    @Test
    void certificadoSeEmiteAlCompletarElCurso() throws Exception {
        String ana = token(4);
        for (int leccion : new int[] {4, 5}) {
            mvc.perform(put("/api/lecciones/" + leccion + "/completada").header("Authorization", ana)
                    .contentType(JSON).content("{\"completada\":true}")).andExpect(status().isOk());
        }
        mvc.perform(get("/api/certificados/mios").header("Authorization", ana)).andExpect(jsonPath("$", hasSize(0)));

        String iniciado = mvc.perform(post("/api/evaluaciones/1/intentos").header("Authorization", ana))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        Integer intento = JsonPath.read(iniciado, "$.intentoId");
        String enviado = mvc.perform(post("/api/intentos/" + intento + "/envio").header("Authorization", ana)
                        .contentType(JSON).content("""
                                {"respuestas":[{"preguntaId":1,"opcionId":1},{"preguntaId":2,"opcionId":5},
                                 {"preguntaId":3,"texto":"string"},
                                 {"preguntaId":4,"texto":"Una lista de pasos que la computadora sigue."}]}"""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("POR_CALIFICAR"))
                .andReturn().getResponse().getContentAsString();
        Integer ensayo = JsonPath.read(enviado, "$.detalle[3].respuestaId");

        // La instructora recibió el aviso de que hay un ensayo por calificar.
        mvc.perform(get("/api/notificaciones").header("Authorization", token(2)))
                .andExpect(jsonPath("$.notificaciones[*].tipo", hasItem("POR_CALIFICAR")));

        mvc.perform(put("/api/respuestas/" + ensayo + "/calificacion").header("Authorization", token(2))
                        .contentType(JSON).content("{\"puntaje\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.aprobado").value(true));

        String mios = mvc.perform(get("/api/certificados/mios").header("Authorization", ana))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].curso").value("Java desde cero"))
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(mios, "$[0].codigo");
        Integer id = JsonPath.read(mios, "$[0].id");

        mvc.perform(get("/api/notificaciones").header("Authorization", ana))
                .andExpect(jsonPath("$.notificaciones[*].tipo", hasItem("CERTIFICADO")))
                .andExpect(jsonPath("$.notificaciones[*].tipo", hasItem("CALIFICACION")));

        // Verificación pública: sin token, y sin exponer el correo.
        mvc.perform(get("/api/certificados/verificar/" + codigo.toLowerCase()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.estudiante").value("Ana Torres Quispe"))
                .andExpect(jsonPath("$.email").doesNotExist());

        mvc.perform(post("/api/certificados/" + id + "/revocar").header("Authorization", token(1))
                .contentType(JSON).content("{\"motivo\":\"Prueba de revocación\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/certificados/verificar/" + codigo))
                .andExpect(jsonPath("$.valido").value(false)).andExpect(jsonPath("$.revocado").value(true));
    }

    @Test
    void emisionManualExigeMatricula() throws Exception {
        // Diego (7) no está matriculado en el curso 1.
        mvc.perform(post("/api/certificados").header("Authorization", token(1)).contentType(JSON)
                        .content("{\"cursoId\":1,\"email\":\"diego.paz@example.com\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/certificados").header("Authorization", token(1)).contentType(JSON)
                        .content("{\"cursoId\":1,\"email\":\"luis.campos@example.com\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.manual").value(true));
    }

    // ---------------- Estadísticas ----------------

    @Test
    void estadisticasSoloParaQuienGestionaElCurso() throws Exception {
        mvc.perform(get("/api/cursos/1/estadisticas").header("Authorization", token(4)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/cursos/1/estadisticas").header("Authorization", token(3)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/cursos/1/estadisticas").header("Authorization", token(2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matriculados").value(3))
                .andExpect(jsonPath("$.lecciones", hasSize(5)))
                .andExpect(jsonPath("$.avance", hasSize(5)));
    }

    // ---------------- Notificaciones ----------------

    @Test
    void anuncioNotificaALosMatriculados() throws Exception {
        mvc.perform(post("/api/cursos/1/anuncios").header("Authorization", token(2)).contentType(JSON)
                .content("{\"titulo\":\"Examen el lunes\",\"contenido\":\"Repasen la sección 2.\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/notificaciones").header("Authorization", token(5)))
                .andExpect(jsonPath("$.sinLeer").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.notificaciones[0].tipo").value("ANUNCIO"));
        // Diego no está en el curso 1: no recibe nada.
        mvc.perform(get("/api/notificaciones").header("Authorization", token(7)))
                .andExpect(jsonPath("$.sinLeer").value(0));
        mvc.perform(put("/api/notificaciones/leidas").header("Authorization", token(5)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/notificaciones").header("Authorization", token(5)))
                .andExpect(jsonPath("$.sinLeer").value(0));
    }

    // ---------------- Etiquetas y fecha de disponibilidad ----------------

    @Test
    void etiquetasConSimbolosSeRechazan() throws Exception {
        mvc.perform(post("/api/cursos").header("Authorization", token(2)).contentType(JSON)
                        .content("{\"titulo\":\"X\",\"nivel\":\"PRINCIPIANTE\",\"categoriaId\":1,"
                                + "\"etiquetas\":\"java, <script>\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.etiquetas").exists());
    }

    @Test
    void etiquetasConNumeralYComoMaximoTres() throws Exception {
        mvc.perform(post("/api/cursos").header("Authorization", token(2)).contentType(JSON)
                        .content("{\"titulo\":\"Con numeral\",\"nivel\":\"PRINCIPIANTE\",\"categoriaId\":1,"
                                + "\"etiquetas\":\"#Java #POO, #c#\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etiquetas", hasSize(3)))
                .andExpect(jsonPath("$.etiquetas[0]").value("java"))
                .andExpect(jsonPath("$.etiquetas[2]").value("c#"));
        mvc.perform(post("/api/cursos").header("Authorization", token(2)).contentType(JSON)
                        .content("{\"titulo\":\"Cuatro etiquetas\",\"nivel\":\"PRINCIPIANTE\",\"categoriaId\":1,"
                                + "\"etiquetas\":\"java, poo, netbeans, maven\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Puedes usar como máximo 3 etiquetas"));
    }

    @Test
    void cursoVencidoSaleDelCatalogoYNoAdmiteMatriculas() throws Exception {
        String ayer = LocalDate.now().minusDays(1).toString();
        mvc.perform(put("/api/cursos/2").header("Authorization", token(1)).contentType(JSON)
                        .content("{\"titulo\":\"Fundamentos de bases de datos con MySQL\",\"nivel\":\"PRINCIPIANTE\","
                                + "\"categoriaId\":2,\"etiquetas\":\"SQL , mysql,sql\",\"disponibleHasta\":\"" + ayer + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalizado").value(true))
                .andExpect(jsonPath("$.etiquetas", hasSize(2)));
        mvc.perform(get("/api/cursos/catalogo").header("Authorization", token(6)))
                .andExpect(jsonPath("$[*].id", not(hasItem(2))));
        mvc.perform(post("/api/cursos/2/matricula").header("Authorization", token(6)))
                .andExpect(status().isConflict());
    }

    @Test
    void catalogoFiltraPorEtiqueta() throws Exception {
        mvc.perform(get("/api/cursos/catalogo").param("etiqueta", "poo").header("Authorization", token(6)))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value(1));
    }

    // ---------------- Instructores colaboradores ----------------

    @Test
    void colaboradorEditaElCursoAsignado() throws Exception {
        // Jorge (3) colabora en el curso 3 según los datos demo.
        mvc.perform(post("/api/cursos/3/secciones").header("Authorization", token(3))
                .contentType(JSON).content("{\"titulo\":\"Sección de Jorge\"}")).andExpect(status().isCreated());
        mvc.perform(get("/api/cursos").header("Authorization", token(3)))
                .andExpect(jsonPath("$[*].id", hasItem(3)));
    }

    @Test
    void soloElAdministradorAsignaColaboradores() throws Exception {
        mvc.perform(put("/api/cursos/1/colaboradores").header("Authorization", token(2)).contentType(JSON)
                .content("{\"ids\":[3]}")).andExpect(status().isForbidden());
        mvc.perform(put("/api/cursos/1/colaboradores").header("Authorization", token(1)).contentType(JSON)
                        .content("{\"ids\":[4]}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/cursos/1/colaboradores").header("Authorization", token(1)).contentType(JSON)
                        .content("{\"ids\":[3]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.colaboradores[0].nombre").value("Jorge Salas Paredes"));
        mvc.perform(get("/api/notificaciones").header("Authorization", token(3)))
                .andExpect(jsonPath("$.notificaciones[0].tipo").value("ASIGNACION"));
    }

    // ---------------- Portada ----------------

    @Test
    void portadaSoloAceptaImagenesReales() throws Exception {
        MockMultipartFile disfrazado = new MockMultipartFile("archivo", "foto.png", "image/png",
                "<script>alert(1)</script>".getBytes());
        mvc.perform(multipart("/api/cursos/1/portada").file(disfrazado).header("Authorization", token(2)))
                .andExpect(status().isUnsupportedMediaType());

        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        MockMultipartFile imagen = new MockMultipartFile("archivo", "portada.png", "image/png", png);
        mvc.perform(multipart("/api/cursos/1/portada").file(imagen).header("Authorization", token(2)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.portadaSubida").value(true));
        // Pública: sin token.
        mvc.perform(get("/api/cursos/1/portada"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }
}
