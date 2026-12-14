public class Utilidades {

    static double promedio(double a, double b) {
        return (a + b) / 2;
    }

    // Sobrecarga: mismo nombre, distintos parámetros
    static double promedio(double a, double b, double c) {
        return (a + b + c) / 3;
    }

    static boolean esPar(int n) {
        return n % 2 == 0;
    }

    static int mayor(int a, int b) {
        if (a > b) {
            return a;
        }
        return b;
    }

    static void saludar(String nombre) {   // void: no devuelve nada
        System.out.println("Hola, " + nombre);
    }

    static void duplicar(int x) {
        x = x * 2;   // cambia solo la copia que recibió el método
    }

    public static void main(String[] args) {
        saludar("Luis");
        System.out.println("Promedio de 14 y 17: " + promedio(14, 17));
        System.out.println("Promedio de 12, 15 y 18: " + promedio(12, 15, 18));
        System.out.println("¿8 es par? " + esPar(8));
        System.out.println("Mayor entre 4 y 9: " + mayor(4, 9));

        int numero = 5;
        duplicar(numero);
        System.out.println("numero sigue valiendo " + numero);
        System.out.println("Raíz de 2: " + Math.sqrt(2));
        System.out.println("2 elevado a 10: " + Math.pow(2, 10));
        System.out.println("Redondear 3.6: " + Math.round(3.6));
    }
}
