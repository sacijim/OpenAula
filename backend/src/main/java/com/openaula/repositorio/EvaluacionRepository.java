package com.openaula.repositorio;

import com.openaula.modelo.Evaluacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findByCursoIdOrderByIdAsc(Long cursoId);

    List<Evaluacion> findByCursoIdAndEstadoOrderByIdAsc(Long cursoId, Evaluacion.Estado estado);
}
