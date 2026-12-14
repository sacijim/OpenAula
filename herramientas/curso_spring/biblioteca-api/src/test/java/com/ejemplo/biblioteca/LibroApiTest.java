package com.ejemplo.biblioteca;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Prueba de integración: la aplicación completa contra MySQL. @Transactional deshace los cambios al final. */
@SpringBootTest(properties = {"biblioteca.admin.clave=clave-de-prueba", "biblioteca.lector.clave=lector-de-prueba"})
@Transactional
class LibroApiTest {

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void listarEsPublico() throws Exception {
        mvc.perform(get("/api/libros").param("texto", "amor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("El amor en los tiempos del cólera"));
    }

    @Test
    void crearSinCredencialesDa401() throws Exception {
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elLectorNoPuedeBorrarDa403() throws Exception {
        mvc.perform(delete("/api/libros/1").with(httpBasic("lector", "lector-de-prueba")))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearConDatosInvalidosDa400() throws Exception {
        mvc.perform(post("/api/libros").with(httpBasic("admin", "clave-de-prueba"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"isbn\":\"123\",\"anio\":2024,\"ejemplares\":1,\"autorId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.isbn").value("El ISBN debe tener 13 dígitos"));
    }

    @Test
    void crearComoAdminDa201() throws Exception {
        mvc.perform(post("/api/libros").with(httpBasic("admin", "clave-de-prueba"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Rayuela\",\"isbn\":\"9788437604572\",\"anio\":1963,\"ejemplares\":1,\"autorId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Rayuela"));
    }

    @Test
    void libroInexistenteDa404() throws Exception {
        mvc.perform(get("/api/libros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe el libro con id 999"));
    }
}
