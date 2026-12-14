import java.util.Scanner;

public class Notas {
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        System.out.print("Nota (0 a 20): ");
        int nota = teclado.nextInt();

        if (nota < 0 || nota > 20) {
            System.out.println("Nota fuera de rango.");
        } else if (nota >= 18) {
            System.out.println("Excelente");
        } else if (nota >= 14) {
            System.out.println("Bueno");
        } else if (nota >= 11) {
            System.out.println("Aprobado");
        } else {
            System.out.println("Desaprobado: faltan " + (11 - nota) + " puntos");
        }

        String estado = nota >= 11 ? "aprobó" : "no aprobó";   // operador ternario
        System.out.println("El estudiante " + estado + ".");
    }
}
