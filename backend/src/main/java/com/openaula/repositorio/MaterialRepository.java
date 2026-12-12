package com.openaula.repositorio;

import com.openaula.modelo.Material;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByLeccionIdOrderByIdAsc(Long leccionId);
}
