package ia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// recibe un prompt y devuelve la respuesta de la IA.
// modo manual: funciona sin internet y sin clave. El prompt se guarda en un
// archivo, la persona lo pega en Gemini y guarda la respuesta en otro archivo
public class AnalizadorIA {

    public static final String ORIGEN_MANUAL = "Gemini (modo manual)";

    private final Path carpeta;

    public AnalizadorIA() {
        this("output");
    }

    // la carpeta de salida se puede cambiar para que las pruebas no toquen output/
    public AnalizadorIA(String carpetaSalida) {
        this.carpeta = Path.of(carpetaSalida);
    }

    // guarda el prompt y devuelve la respuesta si ya esta pegada en su archivo.
    // devuelve null si todavia no hay respuesta: el menu muestra instrucciones(nombre)
    public String analizar(String nombre, String prompt) throws IOException {
        Path archivoPrompt = rutaPrompt(nombre);
        Files.createDirectories(archivoPrompt.getParent());
        Files.writeString(archivoPrompt, prompt, StandardCharsets.UTF_8);

        Path archivoRespuesta = rutaRespuesta(nombre);
        Files.createDirectories(archivoRespuesta.getParent());
        if (!Files.exists(archivoRespuesta)) {
            return null;
        }
        String respuesta = Files.readString(archivoRespuesta, StandardCharsets.UTF_8).strip();
        return respuesta.isEmpty() ? null : respuesta;
    }

    // lo que hay que hacer cuando analizar devuelve null
    public String instrucciones(String nombre) {
        return "Copia el contenido de " + rutaPrompt(nombre) + " en Gemini"
                + " y pega la respuesta en " + rutaRespuesta(nombre);
    }

    // escribe el reporte final: titulo, fecha y hora, de donde salio y el texto
    public Path guardarReporte(String nombre, String titulo, String origen, String texto)
            throws IOException {
        Path archivo = carpeta.resolve("reportes").resolve(validar(nombre) + "_ia.md");
        Files.createDirectories(archivo.getParent());
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String contenido = "# " + titulo + "\n\n"
                + "**Fecha y hora:** " + fecha + "\n\n"
                + "**Origen:** " + origen + "\n\n"
                + texto.strip() + "\n";
        return Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
    }

    public Path rutaPrompt(String nombre) {
        return carpeta.resolve("ia").resolve("prompts").resolve(validar(nombre) + ".txt");
    }

    // .md porque Gemini responde en Markdown, con el diagrama Mermaid dentro
    public Path rutaRespuesta(String nombre) {
        return carpeta.resolve("ia").resolve("respuestas").resolve(validar(nombre) + ".md");
    }

    // el nombre se usa como nombre de archivo: no puede salirse de la carpeta
    private static String validar(String nombre) {
        if (nombre == null || !nombre.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException(
                    "Nombre no valido: use solo letras, numeros, guion y guion bajo");
        }
        return nombre;
    }
}
