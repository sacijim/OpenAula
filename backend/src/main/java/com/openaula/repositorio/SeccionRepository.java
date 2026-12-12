package com.openaula.repositorio;

import com.openaula.modelo.Seccion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeccionRepository extends JpaRepository<Seccion, Long> {

    List<Seccion> findByCursoIdOrderByOrdenAsc(Long cursoId);

    int countByCursoId(Long cursoId);
}
