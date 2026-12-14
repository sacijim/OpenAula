package com.openaula.servicio;

import com.openaula.dto.CursoDto;
import com.openaula.dto.Validaciones;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.ReglaNegocioException;
import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Matricula;
import com.openaula.modelo.Notificacion;
import com.openaula.modelo.Permiso;
import com.openaula.modelo.Rol;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.CursoRepository;
import com.openaula.repositorio.MatriculaRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de los cursos y de su ciclo de vida. */
@Service
@Transactional
public class CursoService {

    private final CursoRepository cursos;
    private final MatriculaRepository matriculas;
    private final CategoriaService categorias;
    private final UsuarioService usuarios;
    private final ControlAcceso acceso;
    private final NotificacionService avisos;
    private final ArchivoService archivos;

    public CursoService(CursoRepository cursos, MatriculaRepository matriculas, CategoriaService categorias,
                        UsuarioService usuarios, ControlAcceso acceso, NotificacionService avisos,
                        ArchivoService archivos) {
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.acceso = acceso;
        this.avisos = avisos;
        this.archivos = archivos;
    }

    /** Administración: todos los cursos para el administrador, solo los propios para el instructor. */
    @Transactional(readOnly = true)
    public List<CursoDto.Respuesta> listar(UsuarioAutenticado u, Curso.Estado estado, String texto) {
        Long instructorId = u.tiene(Permiso.CURSOS_PUBLICAR) ? null : u.id();
        return respuestas(cursos.buscar(instructorId, estado, Textos.limpio(texto)));
    }

    @Transactional(readOnly = true)
    public List<CursoDto.Respuesta> catalogo(Long categoriaId, String texto, String etiqueta) {
        String e = Textos.limpio(etiqueta);
        return respuestas(cursos.catalogo(categoriaId, Textos.limpio(texto), e == null ? null : e.replace(" ", ""),
                LocalDate.now()));
    }

    @Transactional(readOnly = true)
    public CursoDto.Respuesta detalle(Long id, UsuarioAutenticado u) {
        Curso c = obtener(id);
        if (c.getEstado() != Curso.Estado.PUBLICADO && !acceso.puedeGestionar(u, c)) {
            throw new SinPermisoException("Este curso aún no está publicado");
        }
        return respuesta(c);
    }

    public CursoDto.Respuesta crear(CursoDto.Solicitud s, UsuarioAutenticado u) {
        Curso c = new Curso();
        aplicar(c, s, u);
        if (c.getInstructor() == null) {
            c.setInstructor(usuarios.obtener(u.id()));
        }
        return respuesta(cursos.save(c));
    }

    public CursoDto.Respuesta actualizar(Long id, CursoDto.Solicitud s, UsuarioAutenticado u) {
        Curso c = obtener(id);
        acceso.exigirGestion(u, c);
        aplicar(c, s, u);
        return respuesta(c);
    }

    public void eliminar(Long id, UsuarioAutenticado u) {
        Curso c = obtener(id);
        acceso.exigirResponsable(u, c);
        if (matriculas.countByCursoIdAndEstadoNot(id, Matricula.Estado.ANULADA) > 0) {
            throw new ReglaNegocioException("El curso tiene estudiantes matriculados; archívalo en lugar de eliminarlo");
        }
        archivos.eliminar(c.getPortadaArchivo());
        c.getSecciones().stream().flatMap(s -> s.getLecciones().stream()).flatMap(l -> l.getMateriales().stream())
                .forEach(m -> archivos.eliminar(m.getArchivoRuta()));
        cursos.delete(c);
    }

    // ---------------- Portada subida desde el equipo ----------------

    public CursoDto.Respuesta subirPortada(Long id, MultipartFile archivo, UsuarioAutenticado u) {
        Curso c = obtener(id);
        acceso.exigirGestion(u, c);
        ArchivoService.Guardado g = archivos.guardarImagen(archivo);
        archivos.eliminar(c.getPortadaArchivo());
        c.setPortadaArchivo(g.nombreInterno());
        return respuesta(c);
    }

    public CursoDto.Respuesta quitarPortada(Long id, UsuarioAutenticado u) {
        Curso c = obtener(id);
        acceso.exigirGestion(u, c);
        archivos.eliminar(c.getPortadaArchivo());
        c.setPortadaArchivo(null);
        return respuesta(c);
    }

    /** La portada es pública (se ve en el catálogo); el nombre del archivo es un UUID imposible de adivinar. */
    @Transactional(readOnly = true)
    public ArchivoService.Archivo portada(Long id) {
        Curso c = obtener(id);
        if (c.getPortadaArchivo() == null) {
            throw new RecursoNoEncontradoException("El curso no tiene portada subida");
        }
        return archivos.leerImagen(c.getPortadaArchivo());
    }

    // ---------------- Instructores colaboradores ----------------

    /** El administrador define quiénes colaboran en el curso además del responsable. */
    public CursoDto.Respuesta asignarColaboradores(Long id, List<Long> ids) {
        Curso c = obtener(id);
        Set<Long> antes = new LinkedHashSet<>(c.getColaboradores().stream().map(Usuario::getId).toList());
        c.getColaboradores().clear();
        for (Long uid : new LinkedHashSet<>(ids)) {
            if (uid.equals(c.getInstructor().getId())) {
                continue;
            }
            Usuario x = usuarios.obtener(uid);
            String rol = x.getRol().getNombre();
            if (!Rol.INSTRUCTOR.equals(rol) && !Rol.ADMINISTRADOR.equals(rol)) {
                throw new ReglaNegocioException(x.getNombre() + " no es instructor");
            }
            c.getColaboradores().add(x);
            if (!antes.contains(uid)) {
                avisos.avisar(x, Notificacion.Tipo.ASIGNACION, "Te asignaron un curso",
                        "Ahora colaboras como instructor en " + c.getTitulo() + ".", "/cursos/" + c.getId());
            }
        }
        return respuesta(c);
    }

    // ---------------- Ciclo de vida ----------------

    public CursoDto.Respuesta enviarARevision(Long id, UsuarioAutenticado u) {
        Curso c = obtener(id);
        acceso.exigirGestion(u, c);
        if (c.getEstado() != Curso.Estado.BORRADOR) {
            throw new ReglaNegocioException("Solo un curso en borrador puede enviarse a revisión");
        }
        exigirLecciones(c);
        c.setEstado(Curso.Estado.EN_REVISION);
        avisos.avisar(avisos.publicadores(), Notificacion.Tipo.REVISION, "Curso enviado a revisión",
                c.getTitulo() + " espera tu revisión para publicarse.", "/cursos/" + c.getId());
        return respuesta(c);
    }

    public CursoDto.Respuesta publicar(Long id) {
        Curso c = obtener(id);
        if (c.getEstado() == Curso.Estado.PUBLICADO) {
            throw new ReglaNegocioException("El curso ya está publicado");
        }
        exigirLecciones(c);
        c.setEstado(Curso.Estado.PUBLICADO);
        if (c.getPublicadoEn() == null) {
            c.setPublicadoEn(LocalDateTime.now());
        }
        avisos.avisar(avisos.instructoresDe(c, null), Notificacion.Tipo.PUBLICACION, "Curso publicado",
                c.getTitulo() + " ya aparece en el catálogo.", "/cursos/" + c.getId());
        return respuesta(c);
    }

    public CursoDto.Respuesta devolverABorrador(Long id) {
        Curso c = obtener(id);
        c.setEstado(Curso.Estado.BORRADOR);
        c.setDestacado(false);
        return respuesta(c);
    }

    public CursoDto.Respuesta archivar(Long id) {
        Curso c = obtener(id);
        if (c.getEstado() != Curso.Estado.PUBLICADO) {
            throw new ReglaNegocioException("Solo se archivan cursos publicados");
        }
        c.setEstado(Curso.Estado.ARCHIVADO);
        c.setDestacado(false);
        return respuesta(c);
    }

    public CursoDto.Respuesta destacar(Long id, boolean destacado) {
        Curso c = obtener(id);
        if (destacado && c.getEstado() != Curso.Estado.PUBLICADO) {
            throw new ReglaNegocioException("Solo se destacan cursos publicados");
        }
        c.setDestacado(destacado);
        return respuesta(c);
    }

    // ---------------- Apoyo ----------------

    public Curso obtener(Long id) {
        return cursos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Curso", id));
    }

    /** Listados: las cantidades de todos los cursos se piden juntas, en lugar de dos consultas por curso. */
    List<CursoDto.Respuesta> respuestas(List<Curso> lista) {
        if (lista.isEmpty()) {
            return List.of();
        }
        Map<Long, Object[]> cantidades = new HashMap<>();
        cursos.contarContenido(lista.stream().map(Curso::getId).toList()).forEach(f -> cantidades.put((Long) f[0], f));
        return lista.stream().map(c -> {
            Object[] f = cantidades.get(c.getId());
            return CursoDto.Respuesta.de(c, (Long) f[2], (Long) f[1]);
        }).toList();
    }

    CursoDto.Respuesta respuesta(Curso c) {
        return CursoDto.Respuesta.de(c,
                matriculas.countByCursoIdAndEstadoNot(c.getId(), Matricula.Estado.ANULADA),
                cursos.contarLecciones(c.getId()));
    }

    private void exigirLecciones(Curso c) {
        if (cursos.contarLecciones(c.getId()) == 0) {
            throw new ReglaNegocioException("El curso necesita al menos una lección");
        }
    }

    private void aplicar(Curso c, CursoDto.Solicitud s, UsuarioAutenticado u) {
        c.setTitulo(s.titulo().strip());
        c.setDescripcion(Textos.limpio(s.descripcion()));
        c.setObjetivos(Textos.limpio(s.objetivos()));
        c.setRequisitos(Textos.limpio(s.requisitos()));
        c.setPublicoObjetivo(Textos.limpio(s.publicoObjetivo()));
        c.setNivel(s.nivel());
        c.setDuracionMin(s.duracionMin());
        c.setImagenUrl(Textos.limpio(s.imagenUrl()));
        c.setVideoUrl(Textos.limpio(s.videoUrl()));
        c.setIdioma(s.idioma() == null || s.idioma().isBlank() ? "es" : s.idioma());
        c.setCategoria(categorias.obtener(s.categoriaId()));
        c.setEtiquetas(normalizarEtiquetas(s.etiquetas()));
        c.setDisponibleHasta(s.disponibleHasta());
        if (s.precio() != null && u.tiene(Permiso.CURSOS_PUBLICAR)) {
            c.setPrecio(s.precio().setScale(2, java.math.RoundingMode.HALF_UP));
        }
        if (s.instructorId() != null && u.tiene(Permiso.CURSOS_PUBLICAR)) {
            Usuario instructor = usuarios.obtener(s.instructorId());
            String rol = instructor.getRol().getNombre();
            if (!Rol.INSTRUCTOR.equals(rol) && !Rol.ADMINISTRADOR.equals(rol)) {
                throw new ReglaNegocioException("El responsable del curso debe ser instructor o administrador");
            }
            c.setInstructor(instructor);
            c.getColaboradores().removeIf(x -> x.getId().equals(instructor.getId()));
        }
    }

    /**
     * " Java , POO,java " o "#Java #POO" -> "java, poo": minúsculas, sin # inicial, sin espacios sobrantes ni
     * repetidas. Como máximo {@link Validaciones#MAX_ETIQUETAS}.
     */
    static String normalizarEtiquetas(String texto) {
        Set<String> unicas = new LinkedHashSet<>();
        // "#java #poo": un # después de un espacio también separa etiquetas.
        for (String e : CursoDto.lista(texto == null ? null : texto.replaceAll("\\s+#", ","))) {
            String limpia = e.replaceFirst("^#+", "").replaceAll("\\s+", " ").strip().toLowerCase(Locale.ROOT);
            if (!limpia.isEmpty()) {
                unicas.add(limpia);
            }
        }
        if (unicas.size() > Validaciones.MAX_ETIQUETAS) {
            throw new ReglaNegocioException("Puedes usar como máximo " + Validaciones.MAX_ETIQUETAS + " etiquetas");
        }
        return unicas.isEmpty() ? null : String.join(", ", unicas);
    }
}
