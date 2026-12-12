package com.openaula.poo;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Un curso agrupa lecciones (List) y estudiantes sin repetir (Set). */
public class Curso {

    private final String titulo;
    private final Instructor instructor;
    private final int cupos;
    private final List<Leccion> lecciones = new ArrayList<>();
    private final Set<Estudiante> estudiantes = new LinkedHashSet<>();

    public Curso(String titulo, Instructor instructor, int cupos) {
        this.titulo = titulo;
        this.instructor = instructor;
        this.cupos = cupos;
    }

    public void agregarLeccion(Leccion leccion) {
        lecciones.add(leccion);
    }

    /** Lanza una excepción si no hay cupos: el error se comunica en lugar de ignorarse. */
    public void matricular(Estudiante estudiante) throws CupoAgotadoException {
        if (estudiantes.size() >= cupos) {
            throw new CupoAgotadoException(titulo, cupos);
        }
        if (estudiantes.add(estudiante)) {
            estudiante.agregarCurso(this);
        }
    }

    /** Recorre la lista con un stream y suma los minutos de cada lección. */
    public int duracionTotal() {
        return lecciones.stream().mapToInt(Leccion::minutos).sum();
    }

    public String getTitulo() {
        return titulo;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public List<Leccion> getLecciones() {
        return List.copyOf(lecciones);
    }

    public int cantidadEstudiantes() {
        return estudiantes.size();
    }
}
