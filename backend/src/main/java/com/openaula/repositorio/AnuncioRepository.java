package com.openaula.repositorio;

import com.openaula.modelo.Anuncio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    @Query("SELECT a FROM Anuncio a JOIN FETCH a.autor WHERE a.curso.id = :cursoId ORDER BY a.fecha DESC")
    List<Anuncio> delCurso(@Param("cursoId") Long cursoId);
}
