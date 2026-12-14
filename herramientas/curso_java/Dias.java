public class Dias {
    public static void main(String[] args) {
        for (int dia = 1; dia <= 7; dia++) {
            String tipo = switch (dia) {
                case 1, 2, 3, 4, 5 -> "laborable";
                case 6, 7 -> "fin de semana";
                default -> "no existe";
            };
            String nombre = switch (dia) {
                case 1 -> "lunes";
                case 2 -> "martes";
                case 3 -> "miércoles";
                case 4 -> "jueves";
                case 5 -> "viernes";
                case 6 -> "sábado";
                default -> "domingo";
            };
            System.out.println(dia + ": " + nombre + " (" + tipo + ")");
        }
    }
}
