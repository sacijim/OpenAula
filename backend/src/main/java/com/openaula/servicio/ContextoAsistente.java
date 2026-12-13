package com.openaula.servicio;

import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Leccion;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Rol;
import com.openaula.repositorio.CursoRepository;
import com.openaula.repositorio.LeccionRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reúne lo que el asistente puede saber: el catálogo publicado, el avance de quien pregunta
 * y la lección abierta (solo si tiene acceso). Nunca consulta evaluaciones, preguntas ni respuestas,
 * y no incluye nombres ni correos.
 */
@Service
@Transactional(readOnly = true)
public class ContextoAsistente {

    static final int MAXIMO_CURSOS = 40;
    private static final int MAXIMO_LECCION = 8000;

    private final CursoRepository cursos;
    private final MatriculaRepository matriculas;
    private final LeccionRepository lecciones;
    private final ControlAcceso acceso;

    public ContextoAsistente(CursoRepository cursos, MatriculaRepository matriculas,
                             LeccionRepository lecciones, ControlAcceso acceso) {
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.lecciones = lecciones;
        this.acceso = acceso;
    }

    /** Igual para todos los usuarios, por eso puede quedar en la caché del proveedor. */
    public String catalogo() {
        StringBuilder texto = new StringBuilder("<material tipo=\"catalogo\">\n");
        List<Curso> publicados = cursos.catalogo(null, null, null, LocalDate.now());
        publicados.stream().limit(MAXIMO_CURSOS).forEach(c -> texto
                .append("- ").append(limpio(c.getTitulo(), 150))
                .append(" | categoría: ").append(limpio(c.getCategoria().getNombre(), 80))
                .append(" | nivel: ").append(c.getNivel().name().toLowerCase())
                .append(" | ").append(limpio(c.getDescripcion(), 200))
                .append('\n'));
        if (publicados.isEmpty()) {
            texto.append("No hay cursos publicados.\n");
        }
        return texto.append("</material>").toString();
    }

    /** Lo propio de quien pregunta: cambia en cada consulta. */
    public String personal(UsuarioAutenticado u, Long leccionId) {
        boolean estudiante = Rol.ESTUDIANTE.equals(u.rol());
        StringBuilder texto = new StringBuilder("<material tipo=\"avance\">\n");
        texto.append("Rol de quien pregunta: ").append(u.rol().toLowerCase()).append('\n');
        List<Matricula> mias = estudiante ? matriculas.delEstudiante(u.id()) : List.of();
        for (Matricula m : mias) {
            long total = cursos.contarLecciones(m.getCurso().getId());
            long hechas = m.getLeccionesCompletadas().size();
            texto.append("- ").append(limpio(m.getCurso().getTitulo(), 150))
                    .append(": ").append(Math.min(hechas, total)).append(" de ").append(total)
                    .append(" lecciones completadas\n");
        }
        if (estudiante && mias.isEmpty()) {
            texto.append("Todavía no está matriculado en ningún curso.\n");
        }
        texto.append("</material>");
        if (leccionId != null) {
            lecciones.findById(leccionId).filter(l -> puedeLeer(u, l)).ifPresent(l -> texto
                    .append("\n<material tipo=\"leccion_abierta\">\n")
                    .append("Curso: ").append(limpio(l.getSeccion().getCurso().getTitulo(), 150)).append('\n')
                    .append("Lección: ").append(limpio(l.getTitulo(), 150)).append('\n')
                    .append(limpio(l.getDescripcion(), 500)).append('\n')
                    .append(limpio(l.getContenido(), MAXIMO_LECCION))
                    .append("\n</material>"));
        }
        return texto.toString();
    }

    private boolean puedeLeer(UsuarioAutenticado u, Leccion l) {
        try {
            acceso.exigirLectura(u, l.getSeccion().getCurso());
            return true;
        } catch (SinPermisoException e) {
            return false;
        }
    }

    /** Recorta y quita los signos con los que un texto del curso podría cerrar la etiqueta de material. */
    private static String limpio(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        String recortado = texto.length() > maximo ? texto.substring(0, maximo) + "…" : texto;
        return recortado.replace('<', '‹').replace('>', '›');
    }
}
