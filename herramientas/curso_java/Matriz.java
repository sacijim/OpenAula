public class Matriz {
    public static void main(String[] args) {
        // 3 estudiantes (filas) x 4 evaluaciones (columnas)
        int[][] notas = {
            {12, 15, 14, 18},
            {9, 11, 10, 13},
            {17, 19, 16, 20}
        };
        String[] nombres = {"Ana", "Luis", "Rosa"};

        for (int fila = 0; fila < notas.length; fila++) {
            int suma = 0;
            System.out.print(nombres[fila] + ":");
            for (int col = 0; col < notas[fila].length; col++) {
                System.out.print(" " + notas[fila][col]);
                suma += notas[fila][col];
            }
            System.out.println("  -> promedio " + (double) suma / notas[fila].length);
        }
    }
}
