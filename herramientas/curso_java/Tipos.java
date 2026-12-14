public class Tipos {
    public static void main(String[] args) {
        int edad = 19;
        double estatura = 1.68;
        boolean matriculado = true;
        char inicial = 'A';
        String nombre = "Ana";

        System.out.println(nombre + " tiene " + edad + " años y mide " + estatura + " m.");
        System.out.println("¿Matriculada? " + matriculado + ". Inicial: " + inicial);

        edad = edad + 1;              // una variable puede cambiar de valor
        System.out.println("El próximo año tendrá " + edad);

        final double IMPUESTO = 0.18;      // final: una constante, no puede cambiar
        double precio = 50;
        System.out.println("Precio con impuesto: " + precio * (1 + IMPUESTO));

        System.out.println("Mayor int posible: " + Integer.MAX_VALUE);
    }
}
