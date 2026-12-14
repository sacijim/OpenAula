package com.openaula.poo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Programa de consola que pone en práctica los conceptos de la Semana 11. */
public class App {

    public static void main(String[] args) {
        // 1. Objetos: se crean a partir de las clases con "new".
        Instructor carla = new Instructor(1, "Carla Mendoza", "carla@example.com", "Programación");
        Estudiante ana = new Estudiante(2, "Ana Torres", "ana@example.com");
        Estudiante luis = new Estudiante(3, "Luis Campos", "luis@example.com");
        Estudiante rosa = new Estudiante(4, "Rosa Vega", "rosa@example.com");

        // 2. Colecciones: un Map guarda los cursos por un código, como un diccionario.
        Map<String, Curso> catalogo = new HashMap<>();
        Curso java = new Curso("Java desde cero", carla, 2);
        java.agregarLeccion(new Leccion("¿Qué es la programación?", "LECTURA", 20));
        java.agregarLeccion(new Leccion("Instalación del JDK", "VIDEO", 15));
        java.agregarLeccion(new Leccion("Mi primer programa", "PRACTICA", 25));
        catalogo.put("JAVA-01", java);

        System.out.println("=== Catálogo ===");
        catalogo.forEach((codigo, curso) -> System.out.printf("%s: %s (%d lecciones, %d min) - %s%n",
                codigo, curso.getTitulo(), curso.getLecciones().size(), curso.duracionTotal(),
                curso.getInstructor().getNombre()));

        // 3. Excepciones: try/catch maneja el caso en que el curso se llena.
        System.out.println("\n=== Matrículas ===");
        for (Estudiante e : List.of(ana, luis, rosa)) {
            try {
                java.matricular(e);
                System.out.println("Matriculado: " + e.getNombre());
            } catch (CupoAgotadoException ex) {
                System.out.println("No se pudo matricular a " + e.getNombre() + ": " + ex.getMessage());
            }
        }

        // 4. Polimorfismo: la misma llamada describirRol() responde distinto según el objeto real.
        System.out.println("\n=== Personas ===");
        List<Persona> personas = List.of(carla, ana, luis, rosa);
        for (Persona p : personas) {
            System.out.println(p);
        }

        // 5. Encapsulamiento: el set valida y rechaza datos incorrectos.
        System.out.println("\n=== Validación ===");
        try {
            ana.setEmail("correo-sin-arroba");
        } catch (IllegalArgumentException ex) {
            System.out.println("Error controlado: " + ex.getMessage());
        }
    }
}
