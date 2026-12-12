package com.openaula.poo;

import java.util.ArrayList;
import java.util.List;

/** Estudiante "es una" Persona: hereda sus atributos y métodos con extends. */
public class Estudiante extends Persona {

    private final List<Curso> cursos = new ArrayList<>();

    public Estudiante(int id, String nombre, String email) {
        super(id, nombre, email);
    }

    @Override
    public String describirRol() {
        return "Estudiante matriculado en " + cursos.size() + " curso(s)";
    }

    void agregarCurso(Curso curso) {
        cursos.add(curso);
    }

    /** Se devuelve una copia de solo lectura para que nadie modifique la lista desde fuera. */
    public List<Curso> getCursos() {
        return List.copyOf(cursos);
    }
}
