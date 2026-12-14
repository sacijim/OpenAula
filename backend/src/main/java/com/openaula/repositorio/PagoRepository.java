package com.openaula.repositorio;

import com.openaula.modelo.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    boolean existsByCursoIdAndEstudianteIdAndEstado(Long cursoId, Long estudianteId, Pago.Estado estado);

    @Query("SELECT p FROM Pago p JOIN FETCH p.curso JOIN FETCH p.estudiante ORDER BY p.creadoEn DESC")
    List<Pago> todos();

    @Query("SELECT p FROM Pago p JOIN FETCH p.curso WHERE p.estudiante.id = :estudianteId ORDER BY p.creadoEn DESC")
    List<Pago> delEstudiante(Long estudianteId);
}
