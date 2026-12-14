package com.ejemplo.biblioteca.servicio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ejemplo.biblioteca.dto.LibroDto;
import com.ejemplo.biblioteca.error.NoEncontradoException;
import com.ejemplo.biblioteca.error.ReglaNegocioException;
import com.ejemplo.biblioteca.modelo.Autor;
import com.ejemplo.biblioteca.modelo.Libro;
import com.ejemplo.biblioteca.repositorio.AutorRepository;
import com.ejemplo.biblioteca.repositorio.LibroRepository;

/** Las reglas del negocio. El controlador no habla con la base de datos: habla con el servicio. */
@Service
@Transactional(readOnly = true)
public class LibroService {

    private final LibroRepository libros;
    private final AutorRepository autores;

    // Inyección por constructor: Spring entrega los repositorios ya creados.
    public LibroService(LibroRepository libros, AutorRepository autores) {
        this.libros = libros;
        this.autores = autores;
    }

    public Page<LibroDto.Respuesta> buscar(String texto, Pageable pagina) {
        return libros.buscar(texto == null ? "" : texto.trim(), pagina).map(LibroDto.Respuesta::de);
    }

    public LibroDto.Respuesta obtener(Long id) {
        return LibroDto.Respuesta.de(buscarLibro(id));
    }

    @Transactional
    public LibroDto.Respuesta crear(LibroDto.Solicitud s) {
        if (libros.existsByIsbn(s.isbn())) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + s.isbn());
        }
        Libro libro = new Libro(s.titulo().trim(), s.isbn(), s.anio(), s.ejemplares(), buscarAutor(s.autorId()));
        return LibroDto.Respuesta.de(libros.save(libro));
    }

    @Transactional
    public LibroDto.Respuesta actualizar(Long id, LibroDto.Solicitud s) {
        Libro libro = buscarLibro(id);
        if (libros.existsByIsbnAndIdNot(s.isbn(), id)) {
            throw new ReglaNegocioException("Ya existe otro libro con el ISBN " + s.isbn());
        }
        libro.actualizar(s.titulo().trim(), s.isbn(), s.anio(), s.ejemplares(), buscarAutor(s.autorId()));
        return LibroDto.Respuesta.de(libro);   // al terminar la transacción, JPA guarda los cambios solo
    }

    @Transactional
    public void eliminar(Long id) {
        libros.delete(buscarLibro(id));
    }

    private Libro buscarLibro(Long id) {
        return libros.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el libro con id " + id));
    }

    private Autor buscarAutor(Long id) {
        return autores.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el autor con id " + id));
    }
}
