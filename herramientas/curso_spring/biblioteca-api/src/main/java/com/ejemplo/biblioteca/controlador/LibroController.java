package com.ejemplo.biblioteca.controlador;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ejemplo.biblioteca.dto.LibroDto;
import com.ejemplo.biblioteca.servicio.LibroService;

import jakarta.validation.Valid;

/** Los endpoints REST de /api/libros. Solo recibe, valida y delega en el servicio. */
@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService servicio;

    public LibroController(LibroService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public Page<LibroDto.Respuesta> listar(@RequestParam(required = false) String texto,
            @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC) Pageable pagina) {
        return servicio.buscar(texto, pagina);
    }

    @GetMapping("/{id}")
    public LibroDto.Respuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<LibroDto.Respuesta> crear(@Valid @RequestBody LibroDto.Solicitud solicitud) {
        LibroDto.Respuesta creado = servicio.crear(solicitud);
        return ResponseEntity.created(URI.create("/api/libros/" + creado.id())).body(creado);   // 201 + Location
    }

    @PutMapping("/{id}")
    public LibroDto.Respuesta actualizar(@PathVariable Long id, @Valid @RequestBody LibroDto.Solicitud solicitud) {
        return servicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();   // 204: borrado, sin cuerpo
    }
}
