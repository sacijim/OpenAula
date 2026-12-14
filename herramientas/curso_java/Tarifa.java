import java.util.Scanner;

public class Tarifa {
    public static void main(String[] args) {
        final double PRECIO_BASE = 20.0;
        Scanner teclado = new Scanner(System.in);

        System.out.print("Edad: ");
        int edad = teclado.nextInt();
        System.out.print("Día (1 = lunes ... 7 = domingo): ");
        int dia = teclado.nextInt();

        if (edad < 0 || dia < 1 || dia > 7) {
            System.out.println("Datos no válidos.");
            return;   // termina el programa aquí
        }

        double precio = PRECIO_BASE;
        String detalle;
        if (edad < 12 || edad >= 65) {
            precio = precio * 0.5;
            detalle = "tarifa reducida por edad";
        } else {
            detalle = "tarifa general";
        }

        if (dia == 3) {
            precio = precio * 0.7;
            detalle += " + 30 % de descuento por miércoles";
        } else if (dia == 6 || dia == 7) {
            precio = precio + 5;
            detalle += " + recargo de fin de semana";
        }
        System.out.println("Precio: " + precio + " (" + detalle + ")");
    }
}
