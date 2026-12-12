package com.openaula.repositorio;

import com.openaula.modelo.Matricula;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    Optional<Matricula> findByCursoIdAndEstudianteId(Long cursoId, Long estudianteId);

    boolean existsByCursoIdAndEstudianteIdAndEstadoNot(Long cursoId, Long estudianteId, Matricula.Estado estado);

    @Query("""
           SELECT m FROM Matricula m JOIN FETCH m.curso c JOIN FETCH c.categoria JOIN FETCH c.instructor
           WHERE m.estudiante.id = :estudianteId AND m.estado <> com.openaula.modelo.Matricula.Estado.ANULADA
           ORDER BY m.fecha DESC
           """)
    List<Matricula> delEstudiante(@Param("estudianteId") Long estudianteId);

    @Query("""
           SELECT m FROM Matricula m JOIN FETCH m.estudiante
           WHERE m.curso.id = :cursoId ORDER BY m.estudiante.nombre
           """)
    List<Matricula> delCurso(@Param("cursoId") Long cursoId);

    @Query("""
           SELECT m FROM Matricula m JOIN FETCH m.estudiante JOIN FETCH m.curso c
           WHERE (:cursoId IS NULL OR c.id = :cursoId)
           ORDER BY m.fecha DESC
           """)
    List<Matricula> listar(@Param("cursoId") Long cursoId);

    long countByCursoIdAndEstadoNot(Long cursoId, Matricula.Estado estado);

    long countByEstadoNot(Matricula.Estado estado);

    @Query("""
           SELECT COUNT(m) FROM Matricula m
           WHERE (m.curso.instructor.id = :instructorId
                  OR EXISTS (SELECT x FROM m.curso.colaboradores x WHERE x.id = :instructorId))
             AND m.estado <> com.openaula.modelo.Matricula.Estado.ANULADA
           """)
    long contarPorInstructor(@Param("instructorId") Long instructorId);
}
