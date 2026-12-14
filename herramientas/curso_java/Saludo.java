import java.util.Scanner;

public class Saludo {
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        System.out.print("¿Cómo te llamas? ");
        String nombre = teclado.nextLine();

        System.out.print("¿Cuántos años tienes? ");
        int edad = teclado.nextInt();

        System.out.print("Nota del primer examen: ");
        double nota1 = teclado.nextDouble();
        System.out.print("Nota del segundo examen: ");
        double nota2 = teclado.nextDouble();

        double promedio = (nota1 + nota2) / 2;
        System.out.println();
        System.out.println("Hola, " + nombre + ".");
        System.out.println("El próximo año tendrás " + (edad + 1) + " años.");
        System.out.println("Tu promedio es " + promedio);
    }
}
