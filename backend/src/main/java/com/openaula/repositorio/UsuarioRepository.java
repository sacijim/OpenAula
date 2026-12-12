package com.openaula.repositorio;

import com.openaula.modelo.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    @Query("""
           SELECT u FROM Usuario u JOIN FETCH u.rol r LEFT JOIN FETCH r.permisos
           WHERE u.id = :id
           """)
    Optional<Usuario> buscarConPermisos(@Param("id") Long id);

    @Query("""
           SELECT u FROM Usuario u JOIN FETCH u.rol r
           WHERE (:rol IS NULL OR r.nombre = :rol)
             AND (:texto IS NULL
                  OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
                  OR LOWER(u.email)  LIKE LOWER(CONCAT('%', :texto, '%')))
           ORDER BY u.nombre
           """)
    List<Usuario> buscar(@Param("rol") String rol, @Param("texto") String texto);

    long countByRolNombre(String rol);

    /** Usuarios activos cuyo rol incluye el permiso indicado. */
    @Query("""
           SELECT DISTINCT u FROM Usuario u JOIN u.rol r JOIN r.permisos p
           WHERE p.codigo = :permiso AND u.activo = TRUE
           """)
    List<Usuario> conPermiso(@Param("permiso") String permiso);
}
