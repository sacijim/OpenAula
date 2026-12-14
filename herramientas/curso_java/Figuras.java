import java.util.ArrayList;

public class Figuras {
    public static void main(String[] args) {
        ArrayList<Figura> figuras = new ArrayList<>();
        figuras.add(new Rectangulo(4, 3));
        figuras.add(new Circulo(5));
        figuras.add(new Cuadrado(6));

        double total = 0;
        for (Figura f : figuras) {
            // Polimorfismo: cada figura calcula su área a su manera
            System.out.println(f.nombre() + ": área " + redondear(f.area()));
            total += f.area();
        }
        System.out.println("Área total: " + redondear(total));
    }

    static double redondear(double x) {
        return Math.round(x * 100) / 100.0;
    }
}

abstract class Figura {
    abstract double area();

    String nombre() {
        return getClass().getSimpleName();
    }
}

class Rectangulo extends Figura {
    protected final double base;
    protected final double altura;

    Rectangulo(double base, double altura) {
        this.base = base;
        this.altura = altura;
    }

    @Override
    double area() {
        return base * altura;
    }
}

class Cuadrado extends Rectangulo {
    Cuadrado(double lado) {
        super(lado, lado);   // reutiliza el constructor de Rectangulo
    }
}

class Circulo extends Figura {
    private final double radio;

    Circulo(double radio) {
        this.radio = radio;
    }

    @Override
    double area() {
        return Math.PI * radio * radio;
    }
}
