package com.openaula.repositorio;

import com.openaula.modelo.Intento;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Actividad de estudio para la racha y el ranking: lecciones completadas y evaluaciones empezadas.
 * Es SQL nativo porque la fecha de cada lección completada no está mapeada en la entidad.
 */
public interface ActividadRepository extends Repository<Intento, Long> {

    interface Actividad {
        Long getEstudianteId();

        String getNombre();

        LocalDateTime getFecha();

        Integer getLeccion();
    }

    @Query(value = """
            SELECT lc.fecha
            FROM lecciones_completadas lc JOIN matriculas m ON m.id = lc.matricula_id
            WHERE m.estudiante_id = :estudianteId
            UNION ALL
            SELECT i.inicio FROM intentos i WHERE i.estudiante_id = :estudianteId
            """, nativeQuery = true)
    List<LocalDateTime> fechasDe(@Param("estudianteId") Long estudianteId);

    @Query(value = """
            SELECT u.id AS estudianteId, u.nombre AS nombre, a.fecha AS fecha, a.leccion AS leccion
            FROM (SELECT m.estudiante_id, lc.fecha, 1 AS leccion
                  FROM lecciones_completadas lc JOIN matriculas m ON m.id = lc.matricula_id
                  WHERE lc.fecha >= :desde AND lc.fecha < :hasta
                  UNION ALL
                  SELECT i.estudiante_id, i.inicio, 0
                  FROM intentos i
                  WHERE i.inicio >= :desde AND i.inicio < :hasta) a
            JOIN usuarios u ON u.id = a.estudiante_id
            JOIN roles r ON r.id = u.rol_id
            WHERE u.activo = TRUE AND r.nombre = 'ESTUDIANTE'
            """, nativeQuery = true)
    List<Actividad> entre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
