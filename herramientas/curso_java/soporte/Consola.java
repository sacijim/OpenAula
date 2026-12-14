import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Herramienta del generador (no forma parte del curso): ejecuta un programa con un archivo como teclado
 * y escribe cada línea leída en la salida en el momento en que el programa la lee, como en una consola.
 * Uso: java -cp clases:soporte Consola Programa archivo.entrada
 */
public class Consola {
    public static void main(String[] args) throws Exception {
        byte[] datos = Files.readAllBytes(Path.of(args[1]));
        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        System.setOut(salida);
        System.setIn(new InputStream() {
            int pos = 0;

            @Override
            public int read() {
                return pos < datos.length ? datos[pos++] & 0xff : -1;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                if (pos >= datos.length) {
                    return -1;
                }
                int fin = pos;
                while (fin < datos.length && datos[fin] != '\n') {
                    fin++;
                }
                int n = Math.min(len, Math.min(fin + 1, datos.length) - pos);
                System.arraycopy(datos, pos, b, off, n);
                salida.write(datos, pos, n);   // eco de lo «tecleado»
                salida.flush();
                pos += n;
                return n;
            }
        });
        Class.forName(args[0]).getMethod("main", String[].class).invoke(null, (Object) new String[0]);
    }
}
