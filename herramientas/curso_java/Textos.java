public class Textos {
    public static void main(String[] args) {
        String curso = "Programación con Java";

        System.out.println("Longitud: " + curso.length());
        System.out.println("Mayúsculas: " + curso.toUpperCase());
        System.out.println("Primera letra: " + curso.charAt(0));
        System.out.println("Desde la posición 17: " + curso.substring(17));
        System.out.println("¿Contiene \"Java\"? " + curso.contains("Java"));
        System.out.println("Posición de \"con\": " + curso.indexOf("con"));
        System.out.println("Reemplazar: " + curso.replace("Java", "Python"));

        String respuesta = "  SI ";
        System.out.println("¿Dijo que sí? " + respuesta.trim().equalsIgnoreCase("si"));

        String original = "hola";
        original.toUpperCase();              // no cambia original: devuelve un texto nuevo
        System.out.println("Sigue igual: " + original);
        original = original.toUpperCase();   // hay que guardar el resultado
        System.out.println("Ahora sí: " + original);
    }
}
