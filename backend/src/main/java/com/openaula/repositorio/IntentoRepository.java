package com.openaula.repositorio;

import com.openaula.modelo.Intento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IntentoRepository extends JpaRepository<Intento, Long> {

    long countByEvaluacionIdAndEstudianteId(Long evaluacionId, Long estudianteId);

    List<Intento> findByEvaluacionIdAndEstudianteIdOrderByInicioDesc(Long evaluacionId, Long estudianteId);

    @Query("""
           SELECT i FROM Intento i JOIN FETCH i.estudiante JOIN FETCH i.evaluacion e
           WHERE e.curso.id = :cursoId ORDER BY i.inicio DESC
           """)
    List<Intento> delCurso(@Param("cursoId") Long cursoId);

    long countByEvaluacionId(Long evaluacionId);

    boolean existsByEvaluacionIdAndEstudianteIdAndAprobadoTrue(Long evaluacionId, Long estudianteId);

    List<Intento> findByEvaluacionIdAndEstadoNot(Long evaluacionId, Intento.Estado estado);
}
