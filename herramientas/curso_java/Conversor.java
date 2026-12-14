import java.util.Scanner;

public class Conversor {

    static double celsiusAFahrenheit(double celsius) {
        return celsius * 9 / 5 + 32;
    }

    static double kilometrosAMillas(double km) {
        return km / 1.609344;
    }

    static double redondear(double x) {
        return Math.round(x * 100) / 100.0;
    }

    static void mostrarMenu() {
        System.out.println("1. °C a °F   2. km a millas   0. Salir");
        System.out.print("Opción: ");
    }

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        int opcion;
        do {
            mostrarMenu();
            opcion = teclado.nextInt();
            switch (opcion) {
                case 1 -> {
                    System.out.print("Grados Celsius: ");
                    double c = teclado.nextDouble();
                    System.out.println(c + " °C = " + redondear(celsiusAFahrenheit(c)) + " °F");
                }
                case 2 -> {
                    System.out.print("Kilómetros: ");
                    double km = teclado.nextDouble();
                    System.out.println(km + " km = " + redondear(kilometrosAMillas(km)) + " millas");
                }
                case 0 -> System.out.println("Fin.");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }
}
