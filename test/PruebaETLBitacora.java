import etl.EjecutorETL;
import etl.Load;
import ia.Bitacora;
import ia.Evento;
import ia.GeneradorFlujograma;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import model.ResumenETL;
import model.TipoError;

/** Corrida real con datos de prueba; no modifica EjecutorETL ni los datos originales. */
public class PruebaETLBitacora {
    public static void main(String[] args) throws Exception {
        Path datos = Path.of("data", "pruebas");
        Path salida = Path.of("output", "etl-prueba");
        EjecutorETL etl = new EjecutorETL(
                datos.resolve("casos_prueba.csv").toString(),
                datos.resolve("condados_prueba.csv").toString(),
                datos.resolve("vecindad_prueba.tsv").toString(), salida.toString());
        Bitacora bitacora = new Bitacora(20);
        bitacora.activar();
        etl.extraer();
        int extraidos = etl.getColaCasos().tamanio() + etl.getColaCondados().tamanio()
                + etl.getColaVecindad().tamanio();
        bitacora.registrar("ETL", "EXTRAER", "Filas encoladas: " + extraidos);
        etl.transformar();
        ResumenETL resumen = etl.getResumen();
        comprobar(resumen.cuadra(), "leidos = validos + rechazados");
        comprobar(resumen.getCasos().cuadraPorTipo() && resumen.getCondados().cuadraPorTipo()
                && resumen.getVecindad().cuadraPorTipo(), "rechazos por motivo");
        // Mismo criterio documentado en PruebaETLCompleto: la deteccion de duplicados
        // de casos depende de la entrega de Luis. Se informa la situacion real.
        boolean duplicadoDetectado = resumen.getCasos().getRechazadosPorTipo(TipoError.DUPLICADO) == 1;
        verificar(resumen.getCasos(), 42, duplicadoDetectado ? 35 : 36,
                duplicadoDetectado ? 7 : 6, "casos");
        verificar(resumen.getCondados(), 9, 8, 1, "condados");
        verificar(resumen.getVecindad(), 8, 6, 2, "vecindad");
        int validos = resumen.getCasos().getValidos() + resumen.getCondados().getValidos()
                + resumen.getVecindad().getValidos();
        int rechazados = resumen.getCasos().getRechazados() + resumen.getCondados().getRechazados()
                + resumen.getVecindad().getRechazados();
        comprobar(extraidos == validos + rechazados, "cuadre de todas las filas extraidas");
        bitacora.registrar("ETL", "TRANSFORMAR", "Filas procesadas: " + extraidos);
        bitacora.registrar("ETL", "VALIDO", "Total: " + validos);
        bitacora.registrar("ETL", "RECHAZADO", "Total: " + rechazados);
        etl.cargar();
        bitacora.registrar("ETL", "CARGAR", "Archivos limpios, errores y reporte escritos");
        bitacora.desactivar();

        String reporte = Files.readString(salida.resolve(Load.ARCHIVO_REPORTE), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        compararReporte(reporte, "Casos diarios (casos_diarios.csv)", resumen.getCasos());
        compararReporte(reporte, "Condados (condados.csv)", resumen.getCondados());
        compararReporte(reporte, "Vecindad (vecindad.tsv)", resumen.getVecindad());
        comprobar(Files.readAllLines(salida.resolve(Load.ARCHIVO_CASOS)).size() - 1 == resumen.getCasos().getValidos(),
                "filas de casos escritas");
        comprobar(Files.readAllLines(salida.resolve(Load.ARCHIVO_CONDADOS)).size() - 1 == 8,
                "filas de condados escritas");
        comprobar(Files.readAllLines(salida.resolve(Load.ARCHIVO_VECINDAD)).size() - 1 == 6,
                "aristas escritas");
        comprobar(Files.readAllLines(salida.resolve(Load.ARCHIVO_ERRORES)).size() == rechazados,
                "errores escritos");

        StringBuilder evidencia = new StringBuilder(
                "Los eventos resumen etapas completadas; no representan una bifurcacion por fila.\n"
                + "Cada etiqueta de arista cuenta transiciones entre eventos de la bitacora, "
                + "no filas procesadas. Los conteos de filas se muestran abajo.\n\n"
                + "| Archivo | Leidos | Validos | Reparados | Advertencias | Rechazados |\n"
                + "| --- | --- | --- | --- | --- | --- |\n");
        if (!duplicadoDetectado) {
            System.out.println("AVISO: Transform de main aun no rechaza el caso duplicado; "
                    + "se documentan 36 validos y 6 rechazados, como PruebaETLCompleto.");
        }
        fila(evidencia, "Casos", resumen.getCasos());
        fila(evidencia, "Condados", resumen.getCondados());
        fila(evidencia, "Vecindad", resumen.getVecindad());
        evidencia.append("\nReparados y advertencias estan incluidos en validos.\n\n")
                .append("Cuadre: ").append(extraidos).append(" = ").append(validos)
                .append(" + ").append(rechazados).append(".\n\n")
                .append("Reporte contrastado automaticamente: `output/etl-prueba/reporte_etl.txt`.\n")
                .append("Regenerar: `java -cp bin PruebaETLBitacora`.\n\n")
                .append("| Evento registrado | Detalle de la corrida |\n| --- | --- |\n");
        for (Evento evento : bitacora.eventos()) {
            evidencia.append("| ").append(evento.getAccion()).append(" | ")
                    .append(evento.getDetalle()).append(" |\n");
        }
        if (!duplicadoDetectado) {
            evidencia.append("\n**Dependencia pendiente de Luis:** esta version de Transform "
                    + "aun acepta el caso duplicado. Por eso casos da 36 validos y 6 rechazados. "
                    + "Al integrar su correccion, volver a ejecutar esta prueba; "
                    + "el resultado esperado definitivo es 35 y 7.\n");
        }
        GeneradorFlujograma generador = new GeneradorFlujograma();
        Path diagrama = generador.guardarMarkdown("etl.md", "Flujograma ETL de una corrida real",
                "PruebaETLBitacora con data/pruebas (42 casos, 9 condados, 8 vecindades)",
                generador.generar(bitacora.tablaTransiciones()), evidencia.toString().stripTrailing());
        System.out.println("PruebaETLBitacora: OK. " + extraidos + " filas, " + validos
                + " validas, " + rechazados + " rechazadas. Diagrama: " + diagrama);
    }

    private static void verificar(ResumenETL.Contadores c, int leidos, int validos,
                                   int rechazados, String nombre) {
        comprobar(c.getLeidos() == leidos && c.getValidos() == validos
                && c.getRechazados() == rechazados, "cifras esperadas de " + nombre);
    }

    private static void compararReporte(String reporte, String titulo, ResumenETL.Contadores c) {
        int inicio = reporte.indexOf(titulo);
        comprobar(inicio >= 0, "bloque del reporte " + titulo);
        int fin = reporte.indexOf("\n\n", inicio);
        String bloque = reporte.substring(inicio, fin < 0 ? reporte.length() : fin);
        comprobar(bloque.contains("Leidos: " + c.getLeidos() + "\n")
                && bloque.contains("Validos: " + c.getValidos() + "\n")
                && bloque.contains("Reparados: " + c.getReparados() + "\n")
                && bloque.contains("Advertencias: " + c.getAdvertencias() + "\n")
                && bloque.contains("Rechazados: " + c.getRechazados() + "\n"),
                "coincidencia con reporte: " + titulo);
    }

    private static void fila(StringBuilder texto, String nombre, ResumenETL.Contadores c) {
        texto.append("| ").append(nombre).append(" | ").append(c.getLeidos())
                .append(" | ").append(c.getValidos()).append(" | ").append(c.getReparados())
                .append(" | ").append(c.getAdvertencias()).append(" | ")
                .append(c.getRechazados()).append(" |\n");
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
}
