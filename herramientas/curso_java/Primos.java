public class Primos {
    public static void main(String[] args) {
        System.out.print("Primos hasta 30:");
        for (int n = 2; n <= 30; n++) {
            boolean esPrimo = true;
            for (int d = 2; d * d <= n; d++) {
                if (n % d == 0) {
                    esPrimo = false;
                    break;          // ya no hace falta seguir probando
                }
            }
            if (esPrimo) {
                System.out.print(" " + n);
            }
        }
        System.out.println();

        System.out.print("Impares hasta 15 salvo múltiplos de 3:");
        for (int i = 1; i <= 15; i += 2) {
            if (i % 3 == 0) {
                continue;           // salta al siguiente número
            }
            System.out.print(" " + i);
        }
        System.out.println();
    }
}
