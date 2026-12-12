package com.openaula.seguridad;

import com.openaula.config.OpenAulaProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Frena los intentos automáticos, como una puerta giratoria que deja pasar a cierto ritmo.
 * Limita por dirección IP y por minuto solo lo que se puede usar sin haber iniciado sesión:
 * el acceso con Google o Microsoft, la verificación de certificados y los tokens rechazados.
 * El uso normal con sesión no se limita, porque un aula entera puede compartir la misma IP.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class LimitePeticionesFilter extends OncePerRequestFilter {

    public static final int MAXIMO_POR_MINUTO = 60;
    private static final int MAXIMO_REGISTROS = 10_000;
    private static final long MINUTO_MS = 60_000;

    private record Ventana(long minuto, AtomicInteger cuenta) {
    }

    private final Map<String, Ventana> ventanas = new ConcurrentHashMap<>();
    private final String frontend;

    public LimitePeticionesFilter(OpenAulaProperties props) {
        this.frontend = props.frontendUrl();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        String ip = pedido.getRemoteAddr();
        String grupo = grupo(pedido.getRequestURI());
        boolean excedido = grupo != null && sumar(grupo + ip) > MAXIMO_POR_MINUTO
                || actual("rechazos" + ip) >= MAXIMO_POR_MINUTO;
        if (excedido) {
            rechazar(respuesta);
            return;
        }
        cadena.doFilter(pedido, respuesta);
        if (respuesta.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            sumar("rechazos" + ip);
        }
    }

    private static String grupo(String ruta) {
        if (ruta.startsWith("/oauth2/") || ruta.startsWith("/login/oauth2/")) {
            return "acceso";
        }
        return ruta.startsWith("/api/certificados/verificar/") ? "verificar" : null;
    }

    private int sumar(String clave) {
        long minuto = System.currentTimeMillis() / MINUTO_MS;
        if (ventanas.size() > MAXIMO_REGISTROS) {
            ventanas.values().removeIf(v -> v.minuto() != minuto);
        }
        return ventanas.compute(clave, (k, v) -> v == null || v.minuto() != minuto
                ? new Ventana(minuto, new AtomicInteger()) : v).cuenta().incrementAndGet();
    }

    private int actual(String clave) {
        Ventana v = ventanas.get(clave);
        return v == null || v.minuto() != System.currentTimeMillis() / MINUTO_MS ? 0 : v.cuenta().get();
    }

    private void rechazar(HttpServletResponse respuesta) throws IOException {
        respuesta.setStatus(429);
        respuesta.setHeader("Retry-After", "60");
        // Sin esta cabecera el navegador ocultaría la respuesta al frontend.
        respuesta.setHeader("Access-Control-Allow-Origin", frontend);
        respuesta.setHeader("X-Content-Type-Options", "nosniff");
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.getWriter().write("{\"estado\":429,\"mensaje\":\"Demasiados intentos. Espera un minuto y vuelve a probar.\"}");
    }
}
