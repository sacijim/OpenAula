package com.ejemplo.biblioteca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ejemplo.biblioteca.dto.LibroDto;
import com.ejemplo.biblioteca.error.NoEncontradoException;
import com.ejemplo.biblioteca.error.ReglaNegocioException;
import com.ejemplo.biblioteca.modelo.Autor;
import com.ejemplo.biblioteca.repositorio.AutorRepository;
import com.ejemplo.biblioteca.repositorio.LibroRepository;
import com.ejemplo.biblioteca.servicio.LibroService;

/** Prueba unitaria: el servicio solo, con repositorios simulados (Mockito). No necesita base de datos. */
class LibroServiceTest {

    private LibroRepository libros;
    private AutorRepository autores;
    private LibroService servicio;

    @BeforeEach
    void preparar() {
        libros = mock(LibroRepository.class);
        autores = mock(AutorRepository.class);
        servicio = new LibroService(libros, autores);
    }

    @Test
    void creaUnLibroConSuAutor() {
        when(libros.existsByIsbn("9780000000001")).thenReturn(false);
        when(autores.findById(1L)).thenReturn(Optional.of(new Autor("Ana Pérez", "Perú")));
        when(libros.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LibroDto.Respuesta r = servicio.crear(
                new LibroDto.Solicitud("  Mi libro  ", "9780000000001", 2024, 2, 1L));

        assertThat(r.titulo()).isEqualTo("Mi libro");
        assertThat(r.autor()).isEqualTo("Ana Pérez");
    }

    @Test
    void rechazaUnIsbnRepetido() {
        when(libros.existsByIsbn("9780307474728")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(
                new LibroDto.Solicitud("Copia", "9780307474728", 2000, 1, 1L)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("9780307474728");
        verify(libros, never()).save(any());
    }

    @Test
    void avisaSiElAutorNoExiste() {
        when(autores.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.crear(
                new LibroDto.Solicitud("Otro", "9780000000002", 2020, 1, 99L)))
                .isInstanceOf(NoEncontradoException.class);
    }
}
