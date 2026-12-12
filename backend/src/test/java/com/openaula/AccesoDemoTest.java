package com.openaula;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openaula.config.AccesoDemo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Profiles;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** El acceso de demostración funciona en local y no existe en producción. */
@SpringBootTest(properties = {
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==",
        "openaula.frontend-url=http://localhost:5173",
        "openaula.uploads-dir=target/subidas-prueba"})
@ActiveProfiles("demo")
class AccesoDemoTest {

    @Autowired
    private WebApplicationContext contexto;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void entraDesdeLaPropiaComputadora() throws Exception {
        mvc.perform(get("/api/demo/entrar/4")).andExpect(status().isFound())
                .andExpect(header().string("Location", startsWith("http://localhost:5173/auth/callback#token=ey")));
        mvc.perform(get("/api/demo/entrar/9999")).andExpect(status().isNotFound());
    }

    @Test
    void rechazaOtrasComputadoras() throws Exception {
        mvc.perform(get("/api/demo/entrar/1").with(p -> {
            p.setRemoteAddr("192.168.1.50");
            return p;
        })).andExpect(status().isForbidden());
    }

    @Test
    void nuncaSeActivaConElPerfilDeProduccion() {
        StandardEnvironment entorno = new StandardEnvironment();
        Profiles condicion = Profiles.of(AccesoDemo.PERFIL);
        assertFalse(entorno.acceptsProfiles(condicion));
        entorno.setActiveProfiles("demo");
        assertTrue(entorno.acceptsProfiles(condicion));
        entorno.setActiveProfiles("demo", "prod");
        assertFalse(entorno.acceptsProfiles(condicion));
    }
}
