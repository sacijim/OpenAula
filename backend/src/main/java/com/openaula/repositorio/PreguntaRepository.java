package com.openaula.repositorio;

import com.openaula.modelo.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    int countByEvaluacionId(Long evaluacionId);
}
