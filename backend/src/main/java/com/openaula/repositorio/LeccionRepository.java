package com.openaula.repositorio;

import com.openaula.modelo.Leccion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeccionRepository extends JpaRepository<Leccion, Long> {

    List<Leccion> findBySeccionIdOrderByOrdenAsc(Long seccionId);

    int countBySeccionId(Long seccionId);

    @Query("SELECT l.id FROM Leccion l WHERE l.seccion.curso.id = :cursoId")
    List<Long> idsPorCurso(@Param("cursoId") Long cursoId);
}
