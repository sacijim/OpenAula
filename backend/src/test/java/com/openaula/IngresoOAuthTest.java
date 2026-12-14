package com.openaula;

import static org.assertj.core.api.Assertions.assertThat;

import com.openaula.modelo.Usuario;
import com.openaula.seguridad.JwtService;
import com.openaula.seguridad.PerfilExterno;
import com.openaula.servicio.RegistroUsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Lo que hace ManejadorLoginOAuth al volver de Google o Microsoft: registrar el ingreso y, ya fuera de la
 * transacción, emitir el token. Sin @Transactional a propósito: así falla si el rol quedó sin cargar.
 * Usa a Luis (5), estudiante de 03_datos_demo.sql que entra con Microsoft.
 */
@SpringBootTest(properties =
        "openaula.jwt-secreto=ZXN0YS1lcy1sYS1jbGF2ZS1kZS1wcnVlYmFzLWRlLW9wZW5hdWxhLTEyMzQ1Njc4OQ==")
class IngresoOAuthTest {

    @Autowired
    private RegistroUsuarioService registro;
    @Autowired
    private JwtService jwt;

    @Test
    void estudianteQueYaExisteVuelveAEntrarConMicrosoft() {
        PerfilExterno perfil = new PerfilExterno(Usuario.Proveedor.MICROSOFT, null, "luis.campos@example.com",
                "Luis Campos Huamán", null, true);
        Usuario usuario = registro.registrarIngreso(perfil);
        assertThat(jwt.emitir(usuario)).isNotBlank();
        assertThat(usuario.getRol().getNombre()).isEqualTo("ESTUDIANTE");
    }
}
