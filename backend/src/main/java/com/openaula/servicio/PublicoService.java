package com.openaula.servicio;

import com.openaula.dto.PublicoDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.modelo.Curso;
import com.openaula.repositorio.SeccionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Catálogo para visitantes sin sesión: solo cursos publicados y vigentes. */
@Service
@Transactional(readOnly = true)
public class PublicoService {

    private final CursoService cursos;
    private final SeccionRepository secciones;

    public PublicoService(CursoService cursos, SeccionRepository secciones) {
        this.cursos = cursos;
        this.secciones = secciones;
    }

    public List<PublicoDto.CursoPublico> cursos() {
        return cursos.catalogo(null, null, null).stream()
                .map(r -> PublicoDto.CursoPublico.de(r, List.of())).toList();
    }

    public PublicoDto.CursoPublico curso(Long id) {
        Curso c = cursos.obtener(id);
        // Un borrador, archivado o vencido no existe para quien no tiene cuenta: mismo 404 que un id inventado.
        if (c.getEstado() != Curso.Estado.PUBLICADO || c.finalizado()) {
            throw new RecursoNoEncontradoException("Curso", id);
        }
        List<PublicoDto.SeccionPublica> temario = secciones.findByCursoIdOrderByOrdenAsc(id).stream()
                .map(PublicoDto.SeccionPublica::de).toList();
        return PublicoDto.CursoPublico.de(cursos.respuestas(List.of(c)).getFirst(), temario);
    }
}
