public class Ciclos {
    public static void main(String[] args) {
        // while: mientras la condición se cumpla
        int ahorro = 0;
        int semanas = 0;
        while (ahorro < 100) {
            ahorro += 30;
            semanas++;
        }
        System.out.println("Ahorro de " + ahorro + " en " + semanas + " semanas");

        // for: cuando sabes cuántas veces
        for (int i = 1; i <= 5; i++) {
            System.out.println("7 x " + i + " = " + (7 * i));
        }

        // acumular
        int suma = 0;
        for (int i = 1; i <= 100; i++) {
            suma += i;
        }
        System.out.println("Suma del 1 al 100: " + suma);

        // do-while: se ejecuta al menos una vez
        int numero = 10;
        do {
            System.out.println("Cuenta regresiva: " + numero);
            numero -= 4;
        } while (numero > 0);
    }
}
