package com.openaula.servicio;

import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Permiso;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import org.springframework.stereotype.Component;

/**
 * Reglas de acceso sobre un curso concreto. Los permisos generales (por ejemplo
 * CURSOS_CREAR) se revisan en los controladores; aquí se comprueba además que el
 * curso sea del instructor o que el estudiante esté matriculado.
 */
@Component
public class ControlAcceso {

    private final MatriculaRepository matriculas;

    public ControlAcceso(MatriculaRepository matriculas) {
        this.matriculas = matriculas;
    }

    /** Quien tiene CURSOS_PUBLICAR gestiona todos los cursos; un instructor, los suyos y en los que colabora. */
    public boolean puedeGestionar(UsuarioAutenticado u, Curso curso) {
        if (u.tiene(Permiso.CURSOS_PUBLICAR)) {
            return true;
        }
        return u.tiene(Permiso.CURSOS_CREAR) && curso.esInstructor(u.id());
    }

    public void exigirGestion(UsuarioAutenticado u, Curso curso) {
        if (!puedeGestionar(u, curso)) {
            throw new SinPermisoException("Solo el instructor del curso o un administrador puede modificarlo");
        }
    }

    /** Eliminar el curso es decisión de su responsable o de un administrador, no de un colaborador. */
    public void exigirResponsable(UsuarioAutenticado u, Curso curso) {
        exigirGestion(u, curso);
        if (!u.tiene(Permiso.CURSOS_PUBLICAR) && !curso.getInstructor().getId().equals(u.id())) {
            throw new SinPermisoException("Solo el instructor responsable o un administrador puede eliminar el curso");
        }
    }

    public boolean estaMatriculado(UsuarioAutenticado u, Curso curso) {
        return matriculas.existsByCursoIdAndEstudianteIdAndEstadoNot(curso.getId(), u.id(), Matricula.Estado.ANULADA);
    }

    /** El contenido lo ven quienes gestionan el curso y los estudiantes matriculados en un curso publicado. */
    public void exigirLectura(UsuarioAutenticado u, Curso curso) {
        if (puedeGestionar(u, curso)) {
            return;
        }
        if (curso.getEstado() == Curso.Estado.PUBLICADO && estaMatriculado(u, curso)) {
            return;
        }
        throw new SinPermisoException("Debes estar matriculado en el curso para ver su contenido");
    }
}
