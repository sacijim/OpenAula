package com.ejemplo.biblioteca.repositorio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ejemplo.biblioteca.modelo.Libro;

/** Spring Data escribe la implementación: basta con declarar los métodos. */
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Consulta derivada del nombre del método: ... WHERE isbn = ?
    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    // Consulta escrita en JPQL, con parámetros (nunca concatenando texto: así no hay inyección SQL).
    // EntityGraph trae el autor en la misma consulta.
    @EntityGraph(attributePaths = "autor")
    @Query("SELECT l FROM Libro l WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))")
    Page<Libro> buscar(@Param("texto") String texto, Pageable pagina);
}
