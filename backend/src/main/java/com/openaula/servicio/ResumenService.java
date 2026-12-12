package com.openaula.servicio;

import com.openaula.dto.CursoDto;
import com.openaula.dto.ResumenDto;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Permiso;
import com.openaula.modelo.Rol;
import com.openaula.repositorio.CursoRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ResumenService {

    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final MatriculaRepository matriculas;
    private final CursoService cursoService;

    public ResumenService(UsuarioRepository usuarios, CursoRepository cursos, MatriculaRepository matriculas,
                          CursoService cursoService) {
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.cursoService = cursoService;
    }

    public ResumenDto resumen(UsuarioAutenticado u) {
        boolean global = u.tiene(Permiso.CURSOS_PUBLICAR);
        List<Curso> propios = cursos.buscar(global ? null : u.id(), null, null);
        long publicados = propios.stream().filter(c -> c.getEstado() == Curso.Estado.PUBLICADO).count();
        long borrador = propios.stream().filter(c -> c.getEstado() == Curso.Estado.BORRADOR).count();
        long revision = propios.stream().filter(c -> c.getEstado() == Curso.Estado.EN_REVISION).count();
        long totalMatriculas = global ? matriculas.countByEstadoNot(Matricula.Estado.ANULADA)
                : matriculas.contarPorInstructor(u.id());
        List<CursoDto.Respuesta> recientes = cursoService.respuestas(propios.stream().limit(5).toList());
        return new ResumenDto(usuarios.count(), usuarios.countByRolNombre(Rol.ESTUDIANTE),
                usuarios.countByRolNombre(Rol.INSTRUCTOR), publicados, borrador, revision, totalMatriculas,
                recientes);
    }
}
