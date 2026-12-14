import java.util.ArrayList;

public class Interfaces {
    public static void main(String[] args) {
        ArrayList<Notificable> destinos = new ArrayList<>();
        destinos.add(new Correo("ana@ejemplo.com"));
        destinos.add(new Mensaje("999 111 222"));

        for (Notificable d : destinos) {
            d.notificar("Mañana es la evaluación");
        }
    }
}

interface Notificable {
    void notificar(String texto);
}

class Correo implements Notificable {
    private final String direccion;

    Correo(String direccion) {
        this.direccion = direccion;
    }

    @Override
    public void notificar(String texto) {
        System.out.println("Correo a " + direccion + ": " + texto);
    }
}

class Mensaje implements Notificable {
    private final String numero;

    Mensaje(String numero) {
        this.numero = numero;
    }

    @Override
    public void notificar(String texto) {
        System.out.println("SMS a " + numero + ": " + texto);
    }
}
