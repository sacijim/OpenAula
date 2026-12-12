package com.openaula.repositorio;

import com.openaula.modelo.Notificacion;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByUsuarioIdOrderByCreadaEnDesc(Long usuarioId, Pageable pagina);

    long countByUsuarioIdAndLeidaFalse(Long usuarioId);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leida = TRUE WHERE n.usuario.id = :usuarioId AND n.leida = FALSE")
    int marcarTodasLeidas(@Param("usuarioId") Long usuarioId);
}
