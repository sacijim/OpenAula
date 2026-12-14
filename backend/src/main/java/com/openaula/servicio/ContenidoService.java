package com.openaula.servicio;

import com.openaula.dto.ContenidoDto;
import com.openaula.dto.ContenidoDto.Direccion;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Leccion;
import com.openaula.modelo.Material;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Seccion;
import com.openaula.repositorio.LeccionRepository;
import com.openaula.repositorio.MaterialRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.repositorio.SeccionRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.List;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** Secciones, lecciones y materiales de un curso. */
@Service
@Transactional
public class ContenidoService {

    private final CursoService cursos;
    private final SeccionRepository secciones;
    private final LeccionRepository lecciones;
    private final MaterialRepository materiales;
    private final MatriculaRepository matriculas;
    private final ArchivoService archivos;
    private final ControlAcceso acceso;

    public ContenidoService(CursoService cursos, SeccionRepository secciones, LeccionRepository lecciones,
                            MaterialRepository materiales, MatriculaRepository matriculas,
                            ArchivoService archivos, ControlAcceso acceso) {
        this.cursos = cursos;
        this.secciones = secciones;
        this.lecciones = lecciones;
        this.materiales = materiales;
        this.matriculas = matriculas;
        this.archivos = archivos;
        this.acceso = acceso;
    }

    @Transactional(readOnly = true)
    public ContenidoDto.CursoContenido contenido(Long cursoId, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        acceso.exigirLectura(u, curso);
        Matricula matricula = matriculas.findByCursoIdAndEstudianteId(cursoId, u.id())
                .filter(m -> m.getEstado() != Matricula.Estado.ANULADA).orElse(null);
        Set<Long> completadas = matricula == null ? Set.of() : matricula.getLeccionesCompletadas();
        List<ContenidoDto.SeccionRespuesta> lista = secciones.findByCursoIdOrderByOrdenAsc(cursoId).stream()
                .map(s -> ContenidoDto.SeccionRespuesta.de(s, completadas)).toList();
        int total = lista.stream().mapToInt(s -> s.lecciones().size()).sum();
        int progreso = total == 0 ? 0 : Math.round(completadas.size() * 100f / total);
        return new ContenidoDto.CursoContenido(curso.getId(), curso.getTitulo(), curso.getEstado().name(),
                curso.getInstructor().getNombre(), acceso.puedeGestionar(u, curso), matricula != null,
                Math.min(progreso, 100), lista, curso.getDisponibleHasta(), curso.finalizado(),
                curso.getCategoria().getId());
    }

    // ---------------- Secciones ----------------

    public void crearSeccion(Long cursoId, ContenidoDto.SeccionSolicitud s, UsuarioAutenticado u) {
        Curso curso = cursos.obtener(cursoId);
        acceso.exigirGestion(u, curso);
        Seccion seccion = new Seccion();
        seccion.setCurso(curso);
        seccion.setTitulo(s.titulo().strip());
        seccion.setOrden(secciones.countByCursoId(cursoId) + 1);
        secciones.save(seccion);
    }

    public void actualizarSeccion(Long id, ContenidoDto.SeccionSolicitud s, UsuarioAutenticado u) {
        Seccion seccion = seccion(id, u);
        seccion.setTitulo(s.titulo().strip());
    }

    public void eliminarSeccion(Long id, UsuarioAutenticado u) {
        Seccion seccion = seccion(id, u);
        Long cursoId = seccion.getCurso().getId();
        seccion.getLecciones().stream().flatMap(l -> l.getMateriales().stream())
                .forEach(m -> archivos.eliminar(m.getArchivoRuta()));
        secciones.delete(seccion);
        secciones.flush();
        renumerar(secciones.findByCursoIdOrderByOrdenAsc(cursoId));
    }

    public void moverSeccion(Long id, Direccion direccion, UsuarioAutenticado u) {
        Seccion seccion = seccion(id, u);
        List<Seccion> lista = secciones.findByCursoIdOrderByOrdenAsc(seccion.getCurso().getId());
        intercambiar(lista, lista.indexOf(seccion), direccion);
        renumerar(lista);
    }

    // ---------------- Lecciones ----------------

    public void crearLeccion(Long seccionId, ContenidoDto.LeccionSolicitud s, UsuarioAutenticado u) {
        Seccion seccion = seccion(seccionId, u);
        Leccion leccion = new Leccion();
        leccion.setSeccion(seccion);
        leccion.setOrden(lecciones.countBySeccionId(seccionId) + 1);
        aplicar(leccion, s);
        lecciones.save(leccion);
    }

    public void actualizarLeccion(Long id, ContenidoDto.LeccionSolicitud s, UsuarioAutenticado u) {
        aplicar(leccion(id, u), s);
    }

    public void eliminarLeccion(Long id, UsuarioAutenticado u) {
        Leccion leccion = leccion(id, u);
        Long seccionId = leccion.getSeccion().getId();
        leccion.getMateriales().forEach(m -> archivos.eliminar(m.getArchivoRuta()));
        lecciones.delete(leccion);
        lecciones.flush();
        renumerar(lecciones.findBySeccionIdOrderByOrdenAsc(seccionId));
    }

    public void moverLeccion(Long id, Direccion direccion, UsuarioAutenticado u) {
        Leccion leccion = leccion(id, u);
        List<Leccion> lista = lecciones.findBySeccionIdOrderByOrdenAsc(leccion.getSeccion().getId());
        intercambiar(lista, lista.indexOf(leccion), direccion);
        renumerar(lista);
    }

    // ---------------- Materiales ----------------

    public ContenidoDto.MaterialRespuesta agregarEnlace(Long leccionId, ContenidoDto.MaterialEnlace s,
                                                        UsuarioAutenticado u) {
        Material m = new Material();
        m.setLeccion(leccion(leccionId, u));
        m.setTipo(Material.Tipo.ENLACE);
        m.setNombre(s.nombre().strip());
        m.setDescripcion(Textos.limpio(s.descripcion()));
        m.setUrl(s.url().strip());
        return ContenidoDto.MaterialRespuesta.de(materiales.save(m));
    }

    public ContenidoDto.MaterialRespuesta subirArchivo(Long leccionId, String nombre, String descripcion,
                                                       boolean permitirDescarga, MultipartFile archivo,
                                                       UsuarioAutenticado u) {
        Leccion leccion = leccion(leccionId, u);
        String nombreLimpio = Textos.limpio(nombre);
        if (nombreLimpio == null || nombreLimpio.length() > 150) {
            throw new ReglaNegocioException("El nombre del material es obligatorio (máximo 150 caracteres)");
        }
        String desc = Textos.limpio(descripcion);
        if (desc != null && desc.length() > 255) {
            throw new ReglaNegocioException("La descripción admite máximo 255 caracteres");
        }
        ArchivoService.Guardado guardado = archivos.guardar(archivo);
        Material m = new Material();
        m.setLeccion(leccion);
        m.setTipo(Material.Tipo.ARCHIVO);
        m.setNombre(nombreLimpio);
        m.setDescripcion(desc);
        m.setArchivoRuta(guardado.nombreInterno());
        m.setArchivoNombre(guardado.nombreOriginal());
        m.setArchivoTipo(guardado.tipo());
        m.setPermitirDescarga(permitirDescarga);
        return ContenidoDto.MaterialRespuesta.de(materiales.save(m));
    }

    public void eliminarMaterial(Long id, UsuarioAutenticado u) {
        Material m = material(id);
        acceso.exigirGestion(u, m.getLeccion().getSeccion().getCurso());
        archivos.eliminar(m.getArchivoRuta());
        materiales.delete(m);
    }

    public record Descarga(Resource recurso, String nombre, String tipo) {
    }

    @Transactional(readOnly = true)
    public Descarga descargar(Long id, UsuarioAutenticado u) {
        Material m = material(id);
        Curso curso = m.getLeccion().getSeccion().getCurso();
        acceso.exigirLectura(u, curso);
        if (m.getTipo() != Material.Tipo.ARCHIVO) {
            throw new ReglaNegocioException("Este material es un enlace");
        }
        // Un video MP4 se reproduce dentro de la lección aunque no se permita descargarlo: el navegador
        // necesita leer el archivo para mostrarlo. «Permitir descarga» decide si aparece el botón Descargar.
        boolean esVideo = "video/mp4".equals(m.getArchivoTipo());
        if (!m.isPermitirDescarga() && !esVideo && !acceso.puedeGestionar(u, curso)) {
            throw new ReglaNegocioException("La descarga de este material no está permitida");
        }
        return new Descarga(archivos.leer(m.getArchivoRuta()), m.getArchivoNombre(), m.getArchivoTipo());
    }

    // ---------------- Apoyo ----------------

    private Seccion seccion(Long id, UsuarioAutenticado u) {
        Seccion s = secciones.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Sección", id));
        acceso.exigirGestion(u, s.getCurso());
        return s;
    }

    private Leccion leccion(Long id, UsuarioAutenticado u) {
        Leccion l = lecciones.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Lección", id));
        acceso.exigirGestion(u, l.getSeccion().getCurso());
        return l;
    }

    private Material material(Long id) {
        return materiales.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Material", id));
    }

    private void aplicar(Leccion l, ContenidoDto.LeccionSolicitud s) {
        l.setTitulo(s.titulo().strip());
        l.setTipo(s.tipo());
        l.setDuracionMin(s.duracionMin());
        l.setDescripcion(Textos.limpio(s.descripcion()));
        l.setContenido(Textos.limpio(s.contenido()));
        l.setUrlRecurso(Textos.limpio(s.urlRecurso()));
    }

    private static <T> void intercambiar(List<T> lista, int i, Direccion direccion) {
        int j = direccion == Direccion.ARRIBA ? i - 1 : i + 1;
        if (i < 0 || j < 0 || j >= lista.size()) {
            return;
        }
        T temporal = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, temporal);
    }

    private static void renumerar(List<?> lista) {
        for (int i = 0; i < lista.size(); i++) {
            Object o = lista.get(i);
            if (o instanceof Seccion s) {
                s.setOrden(i + 1);
            } else if (o instanceof Leccion l) {
                l.setOrden(i + 1);
            }
        }
    }
}
