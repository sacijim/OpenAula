package com.openaula.servicio;

import com.openaula.dto.NotificacionDto;
import com.openaula.excepcion.RecursoNoEncontradoException;
import com.openaula.excepcion.SinPermisoException;
import com.openaula.modelo.Curso;
import com.openaula.modelo.Notificacion;
import com.openaula.modelo.Permiso;
import com.openaula.modelo.Usuario;
import com.openaula.repositorio.NotificacionRepository;
import com.openaula.repositorio.UsuarioRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Avisos personales: como el buzón de un edificio, cada evento deja una nota
 * en el buzón de quien debe enterarse (estudiante, instructor o administrador).
 */
@Service
@Transactional
public class NotificacionService {

    private static final int MAXIMO_LISTA = 30;

    private final NotificacionRepository notificaciones;
    private final UsuarioRepository usuarios;

    public NotificacionService(NotificacionRepository notificaciones, UsuarioRepository usuarios) {
        this.notificaciones = notificaciones;
        this.usuarios = usuarios;
    }

    // ---------------- Consulta del propio usuario ----------------

    @Transactional(readOnly = true)
    public NotificacionDto.Bandeja bandeja(UsuarioAutenticado u) {
        var lista = notificaciones.findByUsuarioIdOrderByCreadaEnDesc(u.id(), PageRequest.of(0, MAXIMO_LISTA))
                .stream().map(NotificacionDto.Respuesta::de).toList();
        return new NotificacionDto.Bandeja(notificaciones.countByUsuarioIdAndLeidaFalse(u.id()), lista);
    }

    public void marcarLeida(Long id, UsuarioAutenticado u) {
        Notificacion n = notificaciones.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Notificación", id));
        if (!n.getUsuario().getId().equals(u.id())) {
            throw new SinPermisoException("Esta notificación no te pertenece");
        }
        n.setLeida(true);
    }

    public void marcarTodasLeidas(UsuarioAutenticado u) {
        notificaciones.marcarTodasLeidas(u.id());
    }

    // ---------------- Avisos que generan los demás servicios ----------------

    public void avisar(Usuario destino, Notificacion.Tipo tipo, String titulo, String mensaje, String enlace) {
        Notificacion n = new Notificacion();
        n.setUsuario(destino);
        n.setTipo(tipo);
        n.setTitulo(recortar(titulo, 150));
        n.setMensaje(recortar(mensaje, 255));
        n.setEnlace(enlace);
        notificaciones.save(n);
    }

    public void avisar(Collection<Usuario> destinos, Notificacion.Tipo tipo, String titulo, String mensaje,
                       String enlace) {
        destinos.forEach(d -> avisar(d, tipo, titulo, mensaje, enlace));
    }

    /** Responsable y colaboradores del curso, sin repetir a quien provocó el aviso. */
    public Set<Usuario> instructoresDe(Curso curso, Long excepto) {
        Set<Usuario> destinos = new LinkedHashSet<>();
        destinos.add(curso.getInstructor());
        destinos.addAll(curso.getColaboradores());
        destinos.removeIf(x -> x.getId().equals(excepto));
        return destinos;
    }

    /** Quienes pueden publicar cursos (administradores) y siguen activos. */
    public Set<Usuario> publicadores() {
        return new LinkedHashSet<>(usuarios.conPermiso(Permiso.CURSOS_PUBLICAR));
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + "…";
    }
}
