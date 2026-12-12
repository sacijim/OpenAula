package com.openaula.servicio;

import com.openaula.config.OpenAulaProperties;
import com.openaula.excepcion.ArchivoInvalidoException;
import com.openaula.excepcion.ReglaNegocioException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

/**
 * Guarda los materiales subidos en disco de forma segura:
 * solo extensiones permitidas, nombre interno aleatorio (el usuario no decide la
 * ruta) y comprobación de que el archivo queda dentro de la carpeta de subidas.
 */
@Service
public class ArchivoService {

    /** Extensiones aceptadas y el tipo MIME con el que se entregan. */
    private static final Map<String, String> PERMITIDOS = Map.ofEntries(
            Map.entry("pdf", "application/pdf"),
            Map.entry("doc", "application/msword"),
            Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry("xls", "application/vnd.ms-excel"),
            Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            Map.entry("ppt", "application/vnd.ms-powerpoint"),
            Map.entry("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation"),
            Map.entry("txt", "text/plain"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("zip", "application/zip"),
            Map.entry("mp4", "video/mp4"));

    /** Imágenes de portada: solo estos formatos y hasta 5 MB. */
    private static final Map<String, String> IMAGENES = Map.of(
            "png", "image/png", "jpg", "image/jpeg", "jpeg", "image/jpeg", "webp", "image/webp");
    private static final long MAX_IMAGEN = 5L * 1024 * 1024;

    private final Path carpeta;
    private final long maxBytes;

    public ArchivoService(OpenAulaProperties props) throws IOException {
        this.carpeta = Path.of(props.uploadsDir()).toAbsolutePath().normalize();
        this.maxBytes = props.maxArchivoMb() * 1024L * 1024L;
        Files.createDirectories(carpeta);
    }

    public record Guardado(String nombreInterno, String nombreOriginal, String tipo) {
    }

    public record Archivo(Resource recurso, String tipo) {
    }

    /**
     * Guarda una imagen de portada. Además de la extensión, revisa los primeros bytes
     * (la "firma" del formato): un HTML renombrado como .png se rechaza.
     */
    public Guardado guardarImagen(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Selecciona una imagen");
        }
        if (archivo.getSize() > MAX_IMAGEN) {
            throw ArchivoInvalidoException.tamano("La imagen supera los 5 MB");
        }
        String original = nombreSeguro(archivo.getOriginalFilename());
        String extension = extension(original);
        String tipo = IMAGENES.get(extension);
        byte[] cabecera;
        try (InputStream entrada = archivo.getInputStream()) {
            cabecera = entrada.readNBytes(12);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la imagen", e);
        }
        if (tipo == null || !firmaValida(tipo, cabecera)) {
            throw ArchivoInvalidoException.formato("La portada debe ser una imagen PNG, JPG o WEBP");
        }
        String interno = UUID.randomUUID() + "." + extension;
        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, resolver(interno), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen", e);
        }
        return new Guardado(interno, original, tipo);
    }

    public Archivo leerImagen(String nombreInterno) {
        return new Archivo(leer(nombreInterno), IMAGENES.getOrDefault(extension(nombreInterno), "application/octet-stream"));
    }

    private static boolean firmaValida(String tipo, byte[] b) {
        return switch (tipo) {
            case "image/png" -> b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
            case "image/jpeg" -> b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
            case "image/webp" -> b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
            default -> false;
        };
    }

    public Guardado guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Selecciona un archivo");
        }
        if (archivo.getSize() > maxBytes) {
            throw ArchivoInvalidoException.tamano("El archivo supera el tamaño permitido");
        }
        String original = nombreSeguro(archivo.getOriginalFilename());
        String extension = extension(original);
        String tipo = PERMITIDOS.get(extension);
        if (tipo == null) {
            throw ArchivoInvalidoException.formato("Tipo de archivo no permitido: ." + extension);
        }
        String interno = UUID.randomUUID() + "." + extension;
        Path destino = resolver(interno);
        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo", e);
        }
        return new Guardado(interno, original, tipo);
    }

    public Resource leer(String nombreInterno) {
        Path ruta = resolver(nombreInterno);
        if (!Files.isRegularFile(ruta)) {
            throw new ReglaNegocioException("El archivo ya no está disponible");
        }
        return new PathResource(ruta);
    }

    /** Borra el archivo cuando la base de datos confirma el cambio; si la operación falla, el archivo se conserva. */
    public void eliminar(String nombreInterno) {
        if (nombreInterno == null) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    borrar(nombreInterno);
                }
            });
        } else {
            borrar(nombreInterno);
        }
    }

    private void borrar(String nombreInterno) {
        try {
            Files.deleteIfExists(resolver(nombreInterno));
        } catch (IOException ignorado) {
            // Si no se puede borrar, el registro igual se elimina; el archivo queda huérfano.
        }
    }

    /** Impide rutas como "../../etc/passwd": el resultado debe quedar dentro de la carpeta. */
    private Path resolver(String nombre) {
        Path ruta = carpeta.resolve(nombre).normalize();
        if (!ruta.getParent().equals(carpeta)) {
            throw new ReglaNegocioException("Ruta de archivo no válida");
        }
        return ruta;
    }

    private static String nombreSeguro(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "archivo";
        }
        String base = Path.of(nombre.replace('\\', '/')).getFileName().toString();
        String limpio = base.replaceAll("[^\\p{L}\\p{N}._ -]", "_");
        return limpio.length() > 200 ? limpio.substring(limpio.length() - 200) : limpio;
    }

    private static String extension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto < 0 ? "" : nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
    }
}
