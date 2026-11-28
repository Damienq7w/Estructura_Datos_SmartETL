import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import ia.AnalizadorIA;

// todo se escribe en una carpeta temporal: no toca output/
public class PruebaAnalizadorIA {

    private static int pruebasOk = 0;
    private static int pruebasFalla = 0;

    public static void main(String[] args) throws Exception {
        Path temporal = Files.createTempDirectory("prueba-analizador");
        AnalizadorIA analizador = new AnalizadorIA(temporal.toString());
        String prompt = "Redacta el reporte.\nLeidos: 42, \"validos\": 35";

        String sinRespuesta = analizador.analizar("reporte_etl", prompt);
        Path archivoPrompt = analizador.rutaPrompt("reporte_etl");
        reportar("Sin respuesta devuelve null y guarda el prompt",
                sinRespuesta == null && Files.exists(archivoPrompt)
                        && Files.readString(archivoPrompt, StandardCharsets.UTF_8).equals(prompt),
                "el prompt deberia quedar guardado tal cual en " + archivoPrompt);

        String instrucciones = analizador.instrucciones("reporte_etl");
        reportar("Las instrucciones nombran los dos archivos",
                instrucciones.contains(archivoPrompt.toString())
                        && instrucciones.contains(analizador.rutaRespuesta("reporte_etl").toString()),
                "instrucciones obtenidas: " + instrucciones);

        Path archivoRespuesta = analizador.rutaRespuesta("reporte_etl");
        Files.writeString(archivoRespuesta, "   \n", StandardCharsets.UTF_8);
        reportar("Respuesta en blanco cuenta como sin respuesta",
                analizador.analizar("reporte_etl", prompt) == null,
                "un archivo de respuesta vacio no es una respuesta");

        Files.writeString(archivoRespuesta, "\n# Reporte\nTodo cuadra.\n\n", StandardCharsets.UTF_8);
        String respuesta = analizador.analizar("reporte_etl", prompt);
        reportar("Con respuesta la devuelve", "# Reporte\nTodo cuadra.".equals(respuesta),
                "respuesta obtenida: " + respuesta);

        Path reporte = analizador.guardarReporte("reporte_etl", "Reporte del ETL",
                AnalizadorIA.ORIGEN_MANUAL, respuesta);
        String contenido = Files.readString(reporte, StandardCharsets.UTF_8);
        reportar("El reporte lleva titulo, fecha, origen y texto",
                reporte.endsWith(Path.of("reportes", "reporte_etl_ia.md"))
                        && contenido.startsWith("# Reporte del ETL\n")
                        && contenido.contains("**Fecha y hora:** 20")
                        && contenido.contains("**Origen:** " + AnalizadorIA.ORIGEN_MANUAL)
                        && contenido.contains("Todo cuadra."),
                "contenido obtenido: " + contenido);

        boolean rechazo = false;
        try {
            analizador.analizar("../fuera", prompt);
        } catch (IllegalArgumentException e) {
            rechazo = true;
        }
        reportar("Un nombre con ruta se rechaza",
                rechazo && !Files.exists(temporal.resolve("ia").resolve("fuera.txt")),
                "el nombre no puede sacar el archivo de su carpeta");

        System.out.println();
        System.out.println("Pruebas OK: " + pruebasOk);
        System.out.println("Pruebas con FALLA: " + pruebasFalla);
    }

    private static void reportar(String nombrePrueba, boolean condicion, String motivoSiFalla) {
        if (condicion) {
            System.out.println(nombrePrueba + ": OK");
            pruebasOk++;
        } else {
            System.out.println(nombrePrueba + ": FALLA - " + motivoSiFalla);
            pruebasFalla++;
        }
    }
}
