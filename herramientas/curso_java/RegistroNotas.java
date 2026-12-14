import java.util.ArrayList;
import java.util.Scanner;

/** Proyecto final: registro de notas de un aula, por consola. */
public class RegistroNotas {

    private static final ArrayList<Alumno> alumnos = new ArrayList<>();
    private static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println();
            System.out.println("1. Registrar alumno  2. Ver lista  3. Resumen  0. Salir");
            opcion = leerEntero("Opción: ", 0, 3);
            switch (opcion) {
                case 1 -> registrar();
                case 2 -> listar();
                case 3 -> resumen();
                default -> System.out.println("¡Hasta luego!");
            }
        } while (opcion != 0);
    }

    static void registrar() {
        System.out.print("Nombre: ");
        String nombre = teclado.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("El nombre no puede quedar vacío.");
            return;
        }
        int nota = leerEntero("Nota (0 a 20): ", 0, 20);
        alumnos.add(new Alumno(nombre, nota));
        System.out.println("Registrado: " + nombre);
    }

    static void listar() {
        if (alumnos.isEmpty()) {
            System.out.println("Todavía no hay alumnos.");
            return;
        }
        for (int i = 0; i < alumnos.size(); i++) {
            Alumno a = alumnos.get(i);
            System.out.println((i + 1) + ". " + a.nombre() + " - " + a.nota() + (a.aprobo() ? " (aprobado)" : " (desaprobado)"));
        }
    }

    static void resumen() {
        if (alumnos.isEmpty()) {
            System.out.println("Sin datos para calcular.");   // evita dividir entre cero
            return;
        }
        int suma = 0;
        Alumno mejor = alumnos.get(0);
        int aprobados = 0;
        for (Alumno a : alumnos) {
            suma += a.nota();
            if (a.nota() > mejor.nota()) {
                mejor = a;
            }
            if (a.aprobo()) {
                aprobados++;
            }
        }
        double promedio = Math.round(suma * 100.0 / alumnos.size()) / 100.0;
        System.out.println("Promedio del aula: " + promedio);
        System.out.println("Mejor nota: " + mejor.nombre() + " con " + mejor.nota());
        System.out.println("Aprobados: " + aprobados + " de " + alumnos.size());
    }

    static int leerEntero(String pregunta, int minimo, int maximo) {
        while (true) {
            System.out.print(pregunta);
            try {
                int valor = Integer.parseInt(teclado.nextLine().trim());
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // cae al mensaje de abajo
            }
            System.out.println("Escribe un número entre " + minimo + " y " + maximo + ".");
        }
    }
}

/** record: una clase compacta para datos que no cambian (Java 16 o superior). */
record Alumno(String nombre, int nota) {
    boolean aprobo() {
        return nota >= 11;
    }
}
