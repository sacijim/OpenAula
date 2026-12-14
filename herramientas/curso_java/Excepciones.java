import java.util.Scanner;

public class Excepciones {
    public static void main(String[] args) {
        String[] entradas = {"42", "doce", "0"};
        for (String texto : entradas) {
            try {
                int numero = Integer.parseInt(texto);
                System.out.println("100 / " + numero + " = " + (100 / numero));
            } catch (NumberFormatException e) {
                System.out.println("\"" + texto + "\" no es un número entero");
            } catch (ArithmeticException e) {
                System.out.println("No se puede dividir entre cero");
            } finally {
                System.out.println("  (revisado: " + texto + ")");
            }
        }

        Scanner teclado = new Scanner(System.in);
        int edad = leerEntero(teclado, "Edad: ");
        System.out.println("Edad registrada: " + edad);

        try {
            validarNota(25);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Repite la pregunta hasta recibir un número válido
    static int leerEntero(Scanner teclado, String pregunta) {
        while (true) {
            System.out.print(pregunta);
            String linea = teclado.nextLine();
            try {
                return Integer.parseInt(linea.trim());
            } catch (NumberFormatException e) {
                System.out.println("Escribe solo números.");
            }
        }
    }

    static void validarNota(int nota) {
        if (nota < 0 || nota > 20) {
            throw new IllegalArgumentException("la nota " + nota + " está fuera del rango 0 a 20");
        }
    }
}
