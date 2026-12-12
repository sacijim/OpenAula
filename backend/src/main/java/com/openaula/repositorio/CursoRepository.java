package com.openaula.repositorio;

import com.openaula.modelo.Curso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    @Query("""
           SELECT c FROM Curso c JOIN FETCH c.categoria JOIN FETCH c.instructor
           WHERE (:instructorId IS NULL OR c.instructor.id = :instructorId
                  OR EXISTS (SELECT x FROM c.colaboradores x WHERE x.id = :instructorId))
             AND (:estado IS NULL OR c.estado = :estado)
             AND (:texto IS NULL OR LOWER(c.titulo) LIKE LOWER(CONCAT('%', :texto, '%')))
           ORDER BY c.creadoEn DESC
           """)
    List<Curso> buscar(@Param("instructorId") Long instructorId,
                       @Param("estado") Curso.Estado estado,
                       @Param("texto") String texto);

    @Query("""
           SELECT c FROM Curso c JOIN FETCH c.categoria JOIN FETCH c.instructor
           WHERE c.estado = com.openaula.modelo.Curso.Estado.PUBLICADO
             AND (c.disponibleHasta IS NULL OR c.disponibleHasta >= :hoy)
             AND (:categoriaId IS NULL OR c.categoria.id = :categoriaId)
             AND (:texto IS NULL OR LOWER(c.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                  OR LOWER(c.etiquetas) LIKE LOWER(CONCAT('%', :texto, '%')))
             AND (:etiqueta IS NULL OR LOWER(CONCAT(',', REPLACE(c.etiquetas, ' ', ''), ','))
                  LIKE LOWER(CONCAT('%,', :etiqueta, ',%')))
           ORDER BY c.destacado DESC, c.publicadoEn DESC
           """)
    List<Curso> catalogo(@Param("categoriaId") Long categoriaId, @Param("texto") String texto,
                         @Param("etiqueta") String etiqueta, @Param("hoy") java.time.LocalDate hoy);

    /** Lecciones y matrículas vigentes de varios cursos en una sola consulta: [cursoId, lecciones, matrículas]. */
    @Query("""
           SELECT c.id,
                  (SELECT COUNT(l) FROM Leccion l WHERE l.seccion.curso.id = c.id),
                  (SELECT COUNT(m) FROM Matricula m WHERE m.curso.id = c.id
                          AND m.estado <> com.openaula.modelo.Matricula.Estado.ANULADA)
           FROM Curso c WHERE c.id IN :ids
           """)
    List<Object[]> contarContenido(@Param("ids") List<Long> ids);

    boolean existsByCategoriaId(Long categoriaId);

    long countByEstado(Curso.Estado estado);

    @Query("SELECT COUNT(c) FROM Curso c WHERE c.instructor.id = :id OR EXISTS (SELECT x FROM c.colaboradores x WHERE x.id = :id)")
    long contarDeInstructor(@Param("id") Long instructorId);

    @Query("SELECT COUNT(l) FROM Leccion l WHERE l.seccion.curso.id = :cursoId")
    long contarLecciones(@Param("cursoId") Long cursoId);
}
