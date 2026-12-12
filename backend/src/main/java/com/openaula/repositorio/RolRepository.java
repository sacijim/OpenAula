package com.openaula.repositorio;

import com.openaula.modelo.Rol;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);

    @Query("SELECT DISTINCT r FROM Rol r LEFT JOIN FETCH r.permisos ORDER BY r.id")
    List<Rol> listarConPermisos();
}
