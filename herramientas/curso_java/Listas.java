import java.util.ArrayList;
import java.util.Collections;

public class Listas {
    public static void main(String[] args) {
        ArrayList<String> tareas = new ArrayList<>();
        tareas.add("Estudiar ciclos");
        tareas.add("Resolver la práctica");
        tareas.add("Repasar métodos");
        System.out.println(tareas);

        tareas.remove("Resolver la práctica");
        tareas.add(0, "Leer la lección");      // insertar al inicio
        System.out.println(tareas + " (" + tareas.size() + " tareas)");
        System.out.println("¿Falta repasar métodos? " + tareas.contains("Repasar métodos"));

        ArrayList<Integer> puntos = new ArrayList<>();   // Integer, no int
        puntos.add(40);
        puntos.add(15);
        puntos.add(32);
        Collections.sort(puntos);
        System.out.println("Ordenados: " + puntos);
        System.out.println("El mayor: " + puntos.get(puntos.size() - 1));

        int total = 0;
        for (int p : puntos) {
            total += p;
        }
        System.out.println("Total: " + total);
    }
}
