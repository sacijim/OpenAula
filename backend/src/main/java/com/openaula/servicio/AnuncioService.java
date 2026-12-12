package com.openaula.servicio;

import com.openaula.dto.AnuncioDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.modelo.Anuncio;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Notificacion;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.AnuncioRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AnuncioService {

    private final AnuncioRepository anuncios;
    private final UsuarioRepository usuarios;
    private final CursoService cursos;
    private final ControlAcceso acceso;
    private final MatriculaRepository matriculas;
    private final NotificacionService avisos;

    public AnuncioService(AnuncioRepository anuncios, UsuarioRepository usuarios, CursoService cursos,
                          ControlAcceso acceso, MatriculaRepository matriculas, NotificacionService avisos) {
        this.anuncios = anuncios;
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.acceso = acceso;
        this.matriculas = matriculas;
        this.avisos = avisos;
    }

    @Transactional(readOnly = true)
    public List<AnuncioDto.Respuesta> delCurso(Long cursoId, UsuarioAutenticado u) {
        acceso.exigirLectura(u, cursos.obtener(cursoId));
        return anuncios.delCurso(cursoId).stream().map(AnuncioDto.Respuesta::de).toList();
    }

    public AnuncioDto.Respuesta publicar(Long cursoId, AnuncioDto.Solicitud s, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        acceso.exigirGestion(u, curso);
        Anuncio a = new Anuncio();
        a.setCurso(curso);
        a.setAutor(usuarios.getReferenceById(u.id()));
        a.setTitulo(s.titulo().strip());
        a.setContenido(s.contenido().strip());
        a = anuncios.save(a);
        // Cada estudiante matriculado recibe el aviso en su campana.
        avisos.avisar(matriculas.delCurso(cursoId).stream()
                        .filter(m -> m.getEstado() != Matricula.Estado.ANULADA)
                        .map(Matricula::getEstudiante).toList(),
                Notificacion.Tipo.ANUNCIO, "Nuevo anuncio en " + curso.getTitulo(), a.getTitulo(),
                "/aula/" + cursoId + "?pestana=anuncios");
        return AnuncioDto.Respuesta.de(a);
    }

    public void eliminar(Long id, UsuarioAutenticado u) {
        Anuncio a = anuncios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Anuncio", id));
        acceso.exigirGestion(u, a.getCurso());
        anuncios.delete(a);
    }
}
