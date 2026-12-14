import java.util.Arrays;

public class Arreglos {
    public static void main(String[] args) {
        int[] notas = {14, 18, 9, 16, 11};

        System.out.println("Primera nota: " + notas[0]);
        System.out.println("Última nota: " + notas[notas.length - 1]);
        System.out.println("Cantidad: " + notas.length);

        int suma = 0;
        int maxima = notas[0];
        int aprobados = 0;
        for (int n : notas) {
            suma += n;
            if (n > maxima) {
                maxima = n;
            }
            if (n >= 11) {
                aprobados++;
            }
        }
        System.out.println("Promedio: " + (double) suma / notas.length);
        System.out.println("Nota más alta: " + maxima);
        System.out.println("Aprobados: " + aprobados);

        int buscada = 16;
        int posicion = -1;
        for (int i = 0; i < notas.length; i++) {
            if (notas[i] == buscada) {
                posicion = i;
                break;
            }
        }
        System.out.println("La nota " + buscada + " está en la posición " + posicion);

        Arrays.sort(notas);
        System.out.println("Ordenadas: " + Arrays.toString(notas));

        double[] precios = new double[3];   // se crea con ceros
        precios[1] = 4.5;
        System.out.println("Precios: " + Arrays.toString(precios));
    }
}
