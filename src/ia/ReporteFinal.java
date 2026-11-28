package ia;

import java.io.IOException;
import java.nio.file.Path;

import etl.EjecutorETL;

/**
 * Reporte final del proyecto: HTML con plantilla fija (cifras del ETL, texto
 * de Gemini y los 7 flujogramas) y su conversion a PDF con Edge sin interfaz.
 *
 * Responsable: DAMIAN. Detalle en docs/equipo/cierre/Damian.md
 * Salida: output/reportes/reporte_final.html y reporte_final.pdf
 */
public class ReporteFinal {

    public static final Path CARPETA = Path.of("output", "reportes");

    /** Escribe reporte_final.html. textoIA puede ser null si aun no hay respuesta de Gemini. */
    public Path generarHtml(EjecutorETL etl, String textoIA) throws IOException {
        throw new UnsupportedOperationException("Pendiente (Damian): ReporteFinal.generarHtml");
    }

    /** Convierte el HTML a PDF con msedge --headless --print-to-pdf. */
    public Path convertirPdf(Path html) throws IOException, InterruptedException {
        throw new UnsupportedOperationException("Pendiente (Damian): ReporteFinal.convertirPdf");
    }
}
