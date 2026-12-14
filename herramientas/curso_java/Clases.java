public class Clases {
    public static void main(String[] args) {
        Estudiante ana = new Estudiante("Ana", 17);
        Estudiante luis = new Estudiante("Luis", 9);

        System.out.println(ana.getNombre() + " aprobó: " + ana.aprobo());
        System.out.println(luis.getNombre() + " aprobó: " + luis.aprobo());

        luis.setNota(13);    // pasa por la validación del método
        System.out.println(luis.getNombre() + " ahora tiene " + luis.getNota());

        luis.setNota(25);    // valor inválido: se rechaza
        System.out.println(luis.getNombre() + " sigue con " + luis.getNota());

        System.out.println(ana);   // usa toString()
        System.out.println("Estudiantes creados: " + Estudiante.getTotal());
    }
}

class Estudiante {
    private String nombre;
    private int nota;
    private static int total = 0;   // static: compartido por todos los objetos

    public Estudiante(String nombre, int nota) {
        this.nombre = nombre;
        setNota(nota);
        total++;
    }

    public String getNombre() {
        return nombre;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        if (nota >= 0 && nota <= 20) {
            this.nota = nota;
        }
    }

    public boolean aprobo() {
        return nota >= 11;
    }

    public static int getTotal() {
        return total;
    }

    @Override
    public String toString() {
        return "Estudiante[" + nombre + ", nota " + nota + "]";
    }
}
