package com.openaula;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.modelo.Rol;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.JwtService;
import com.openaula.seguridad.PerfilExterno;
import com.openaula.servicio.RegistroUsuarioService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Cada rol recibe 403 en lo que no le toca. Usuarios demo: 1 admin, 2 instructora, 4 estudiante. */
@SpringBootTest(properties =
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==")
@Transactional
class RolesTest {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private JwtService jwt;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private RegistroUsuarioService registro;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    private void esperar(int codigo, long usuarioId, MockHttpServletRequestBuilder peticion) throws Exception {
        String token = "Bearer " + jwt.emitir(usuarios.findById(usuarioId).orElseThrow());
        mvc.perform(peticion.header("Authorization", token).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(codigo));
    }

    @Test
    void loDelEstudianteNoEsDeInstructorNiDeAdministrador() throws Exception {
        for (long usuario : new long[] {1, 2}) {
            for (MockHttpServletRequestBuilder peticion : List.of(
                    get("/api/constancia/mia"), get("/api/constancia/ranking"), get("/api/matriculas/mias"),
                    get("/api/certificados/mios"), post("/api/cursos/2/matricula"),
                    put("/api/lecciones/1/completada").content("{\"completada\":true}"),
                    post("/api/evaluaciones/1/intentos"), get("/api/evaluaciones/1/mis-intentos"),
                    post("/api/intentos/1/envio").content("{\"respuestas\":[]}"))) {
                esperar(403, usuario, peticion);
            }
        }
    }

    @Test
    void elEstudianteNoEntraEnGestionNiAdministracion() throws Exception {
        for (MockHttpServletRequestBuilder peticion : List.of(
                get("/api/usuarios"), get("/api/roles"), get("/api/matriculas"), get("/api/resumen"),
                get("/api/cursos"), get("/api/cursos/1/estadisticas"), get("/api/cursos/1/resultados"),
                get("/api/cursos/1/estudiantes"), get("/api/certificados"))) {
            esperar(403, 4, peticion);
        }
    }

    @Test
    void elInstructorNoAdministra() throws Exception {
        for (MockHttpServletRequestBuilder peticion : List.of(
                get("/api/roles"), get("/api/permisos"), get("/api/matriculas"), get("/api/certificados"),
                post("/api/cursos/1/publicar"))) {
            esperar(403, 2, peticion);
        }
    }

    @Test
    void unaCuentaNuevaDeGoogleOMicrosoftEntraComoEstudiante() {
        for (Usuario.Proveedor proveedor : List.of(Usuario.Proveedor.GOOGLE, Usuario.Proveedor.MICROSOFT)) {
            Usuario nuevo = registro.registrarIngreso(new PerfilExterno(
                    proveedor, "id-" + proveedor, "nueva." + proveedor.name().toLowerCase() + "@example.com",
                    "Persona Nueva", null, true));
            assertThat(nuevo.getRol().getNombre()).isEqualTo(Rol.ESTUDIANTE);
        }
    }
}
