package com.openaula.poo;

/** Instructor también hereda de Persona, pero describe su rol de otra forma. */
public class Instructor extends Persona {

    private final String especialidad;

    public Instructor(int id, String nombre, String email, String especialidad) {
        super(id, nombre, email);
        this.especialidad = especialidad;
    }

    @Override
    public String describirRol() {
        return "Instructor de " + especialidad;
    }

    public String getEspecialidad() {
        return especialidad;
    }
}
