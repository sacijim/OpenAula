package com.ejemplo.biblioteca.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ejemplo.biblioteca.modelo.Autor;

public interface AutorRepository extends JpaRepository<Autor, Long> {
}
