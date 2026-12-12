package com.openaula.poo;

/**
 * Clase abstracta: describe lo que tienen en común todas las personas de la plataforma.
 * No se puede crear una "Persona" directamente; se crean sus hijas (Estudiante, Instructor).
 * Los atributos son privados (encapsulamiento) y se leen con métodos get.
 */
public abstract class Persona {

    private final int id;
    private String nombre;
    private String email;

    protected Persona(int id, String nombre, String email) {
        this.id = id;
        setNombre(nombre);
        setEmail(email);
    }

    /** Cada tipo de persona describe su rol a su manera (polimorfismo). */
    public abstract String describirRol();

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    /** El método set valida antes de cambiar el dato: así el objeto nunca queda en un estado inválido. */
    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Correo no válido: " + email);
        }
        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return nombre + " <" + email + "> - " + describirRol();
    }
}
