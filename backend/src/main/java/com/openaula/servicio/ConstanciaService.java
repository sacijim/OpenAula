package com.openaula.servicio;

import com.openaula.dto.ConstanciaDto;
import com.openaula.repositorio.ActividadRepository;
import com.openaula.seguridad.UsuarioAutenticado;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Un día cuenta si el estudiante completó una lección o empezó una evaluación.
 * Las fechas se guardan en hora de Lima (la base y el servidor usan esa zona).
 */
@Service
@Transactional(readOnly = true)
public class ConstanciaService {

    static final ZoneId ZONA = ZoneId.of("America/Lima");
    private static final int PUESTOS = 5;

    private final ActividadRepository actividad;

    public ConstanciaService(ActividadRepository actividad) {
        this.actividad = actividad;
    }

    public ConstanciaDto.Mia mia(UsuarioAutenticado u) {
        LocalDate hoy = LocalDate.now(ZONA);
        LocalDate lunes = lunesDe(hoy);
        Set<LocalDate> dias = actividad.fechasDe(u.id()).stream()
                .map(LocalDateTime::toLocalDate).collect(Collectors.toSet());
        return new ConstanciaDto.Mia(racha(dias, hoy), dias.contains(hoy), lunes, hoy,
                dias.stream().filter(d -> !d.isBefore(lunes) && !d.isAfter(hoy)).sorted().toList());
    }

    /** Los cinco con más días de estudio esta semana; desempatan las lecciones y luego el nombre. */
    public ConstanciaDto.Ranking ranking(UsuarioAutenticado u) {
        LocalDate lunes = lunesDe(LocalDate.now(ZONA));
        Map<Long, Suma> sumas = new LinkedHashMap<>();
        for (ActividadRepository.Actividad a : actividad.entre(lunes.atStartOfDay(), lunes.plusWeeks(1).atStartOfDay())) {
            Suma suma = sumas.computeIfAbsent(a.getEstudianteId(), id -> new Suma(id, a.getNombre()));
            suma.dias.add(a.getFecha().toLocalDate());
            suma.lecciones += a.getLeccion();
        }
        List<Suma> orden = sumas.values().stream()
                .sorted(Comparator.<Suma>comparingInt(s -> s.dias.size()).reversed()
                        .thenComparing(Comparator.<Suma>comparingInt(s -> s.lecciones).reversed())
                        .thenComparing(s -> s.nombre))
                .limit(PUESTOS).toList();
        List<ConstanciaDto.Puesto> puestos = new ArrayList<>();
        for (Suma s : orden) {
            puestos.add(new ConstanciaDto.Puesto(puestos.size() + 1, nombrePublico(s.nombre),
                    s.dias.size(), s.lecciones, s.id.equals(u.id())));
        }
        return new ConstanciaDto.Ranking(lunes, lunes.plusDays(6), puestos);
    }

    private static final class Suma {
        private final Long id;
        private final String nombre;
        private final Set<LocalDate> dias = new HashSet<>();
        private int lecciones;

        private Suma(Long id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }
    }

    /** Días seguidos hasta hoy; si hoy aún no estudió, hasta ayer (la racha no se pierde todavía). */
    static int racha(Set<LocalDate> dias, LocalDate hoy) {
        LocalDate dia = dias.contains(hoy) ? hoy : hoy.minusDays(1);
        int seguidos = 0;
        while (dias.contains(dia)) {
            seguidos++;
            dia = dia.minusDays(1);
        }
        return seguidos;
    }

    /**
     * "Ana Torres Quispe" se muestra como "Ana T.": el ranking no publica apellidos completos.
     * Con nombres compuestos se toma la segunda palabra, que no siempre es el apellido.
     */
    static String nombrePublico(String nombre) {
        String[] partes = nombre.strip().split("\\s+");
        return partes.length < 2 ? partes[0] : partes[0] + " " + partes[1].charAt(0) + ".";
    }

    private static LocalDate lunesDe(LocalDate dia) {
        return dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
