package com.ejemplo.biblioteca.controlador;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** El controlador más simple: responde JSON a GET /api/hola. */
@RestController
public class HolaController {

    @GetMapping("/api/hola")
    public Map<String, String> hola(@RequestParam(defaultValue = "mundo") String nombre) {
        return Map.of("mensaje", "¡Hola, " + nombre + "!");
    }
}
