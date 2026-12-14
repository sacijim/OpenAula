import java.util.Random;
import java.util.Scanner;

public class Adivina {
    public static void main(String[] args) {
        final int MAXIMO_INTENTOS = 7;
        int secreto = new Random().nextInt(100) + 1;   // de 1 a 100
        Scanner teclado = new Scanner(System.in);

        System.out.println("Pensé un número del 1 al 100. Tienes " + MAXIMO_INTENTOS + " intentos.");
        boolean acerto = false;
        int intentos = 0;
        while (!acerto && intentos < MAXIMO_INTENTOS) {
            System.out.print("Intento " + (intentos + 1) + ": ");
            int propuesta = teclado.nextInt();
            intentos++;
            if (propuesta == secreto) {
                acerto = true;
            } else if (propuesta < secreto) {
                System.out.println("  Es mayor.");
            } else {
                System.out.println("  Es menor.");
            }
        }
        if (acerto) {
            System.out.println("¡Acertaste en " + intentos + " intentos!");
        } else {
            System.out.println("Se acabaron los intentos. Era " + secreto + ".");
        }
    }
}
