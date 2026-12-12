package com.openaula.repositorio;

import com.openaula.modelo.Certificado;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    Optional<Certificado> findByCodigo(String codigo);

    Optional<Certificado> findByCursoIdAndEstudianteId(Long cursoId, Long estudianteId);

    boolean existsByCodigo(String codigo);

    long countByCursoIdAndRevocadoFalse(Long cursoId);

    @Query("""
           SELECT c FROM Certificado c JOIN FETCH c.curso cu JOIN FETCH cu.instructor JOIN FETCH c.estudiante
           WHERE c.estudiante.id = :estudianteId ORDER BY c.emitidoEn DESC
           """)
    List<Certificado> delEstudiante(@Param("estudianteId") Long estudianteId);

    @Query("""
           SELECT c FROM Certificado c JOIN FETCH c.curso cu JOIN FETCH cu.instructor JOIN FETCH c.estudiante e
           WHERE (:cursoId IS NULL OR cu.id = :cursoId)
             AND (:texto IS NULL OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
                  OR LOWER(e.email) LIKE LOWER(CONCAT('%', :texto, '%'))
                  OR c.codigo = UPPER(:texto))
           ORDER BY c.emitidoEn DESC
           """)
    List<Certificado> buscar(@Param("cursoId") Long cursoId, @Param("texto") String texto);
}
