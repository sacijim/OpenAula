public class Operadores {
    public static void main(String[] args) {
        System.out.println("7 / 2   = " + (7 / 2));
        System.out.println("7.0 / 2 = " + (7.0 / 2));
        System.out.println("7 % 2   = " + (7 % 2));
        System.out.println("2 + 3 * 4   = " + (2 + 3 * 4));
        System.out.println("(2 + 3) * 4 = " + ((2 + 3) * 4));

        int a = 7, b = 2;
        double promedio = (double) a / b;   // conversión explícita (cast)
        int truncado = (int) 3.99;          // al convertir a int se pierden los decimales
        System.out.println("promedio = " + promedio + ", truncado = " + truncado);

        int contador = 10;
        contador += 5;   // contador = contador + 5
        contador++;      // contador = contador + 1
        System.out.println("contador = " + contador);

        int asistencia = 85;
        boolean entrego = false;
        System.out.println("¿Puede rendir? " + (asistencia >= 70 && entrego));
        System.out.println("¿Tiene algún mérito? " + (asistencia >= 70 || entrego));

        System.out.println("Texto y números: " + 1 + 2);
        System.out.println("Primero suma: " + (1 + 2));
    }
}
