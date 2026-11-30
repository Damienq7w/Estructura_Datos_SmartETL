import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import etl.EjecutorETL;
import gui.PanelArbol;
import gui.PanelETL;
import gui.PanelReporte;
import ia.ReporteFinal;
import menu.EstadoETL;
import model.ResumenETL;

// pestanas ETL, Arbol y Reporte IA, y el reporte final, sin abrir ventanas.
// Con data/pruebas: 59 leidos, 50 validos, 9 rechazados (ver data/pruebas/LEEME.md)
public class PruebaReporteFinal {

    private static int ok = 0;
    private static int falla = 0;

    public static void main(String[] args) throws Exception {
        EstadoETL estado = new EstadoETL();
        PanelETL etl = new PanelETL(estado);

        String extraido = etl.extraer(true);
        reportar("ETL paso 1: muestra las colas", extraido.contains("Cola de casos") && estado.getEtl().estaExtraido(),
                extraido);
        String transformado = etl.transformar();
        reportar("ETL paso 2: resumen y cuadre", transformado.contains("Cuadre: SI"), transformado);
        boolean fueraDeOrden = false;
        try {
            new PanelETL(new EstadoETL()).transformar();
        } catch (IllegalStateException e) {
            fueraDeOrden = true;
        }
        reportar("ETL: transformar sin extraer avisa", fueraDeOrden, "deberia lanzar IllegalStateException");

        PanelArbol arbol = new PanelArbol(estado);
        String encontrado = arbol.buscarCondado("15003");
        reportar("Arbol: encuentra Honolulu", encontrado.contains("Honolulu") && encontrado.contains("comparaciones"),
                encontrado);
        reportar("Arbol: FIPS de 4 digitos se completa", arbol.buscarCondado("1001").contains("01001"), "");
        reportar("Arbol: FIPS inexistente", arbol.buscarCondado("99999").contains("No hay ningun condado"), "");
        String comparado = arbol.compararBusquedas("15003", "2021-03-07");
        reportar("Arbol: lista vs arbol con el mismo registro",
                comparado.contains("277 casos") && comparado.contains("Lista enlazada"), comparado);
        String alturas = arbol.alturaYRecorridos();
        reportar("Arbol: alturas y tres recorridos",
                alturas.contains("InOrden") && alturas.contains("PreOrden") && alturas.contains("PostOrden"), alturas);
        boolean fipsMalo = false;
        try {
            arbol.buscarCondado("abc");
        } catch (IllegalArgumentException e) {
            fipsMalo = true;
        }
        reportar("Arbol: FIPS no valido avisa", fipsMalo, "");

        EjecutorETL ejecutor = estado.getEtl();
        ResumenETL r = ejecutor.getResumen();
        String prompt = new PanelReporte(estado).armarPrompt(ejecutor);
        reportar("Prompt: lleva cifras, ejemplos y ningun registro",
                prompt.contains("Leídos: 42") && prompt.contains("flowchart TD")
                        && prompt.contains("## Conclusiones") && !prompt.contains("2021-03-01,"),
                prompt.length() + " caracteres");
        reportar("Prompt: pide analisis, con porcentajes y motivos explicados",
                prompt.contains("## Recomendaciones") && prompt.contains("## Analisis de los rechazos")
                        && prompt.contains("Porcentaje rechazado por archivo") && prompt.contains("AUTO_VECINDAD:")
                        && !prompt.contains("## Respuesta a la pregunta"), "");
        String conPregunta = new PanelReporte(estado).armarPrompt(ejecutor, "por que Vecindad rechaza tanto");
        reportar("Prompt: la pregunta del equipo va al final",
                conPregunta.contains("## Respuesta a la pregunta") && conPregunta.strip().endsWith("por que Vecindad rechaza tanto"),
                "");

        // el PDF lo redacta Gemini: sin respuesta de Gemini en esta sesion no se genera,
        // aunque haya una respuesta vieja guardada en output/ia/respuestas/
        boolean sinGemini = false;
        try {
            new PanelReporte(estado).generarReporte(false);
        } catch (IllegalStateException e) {
            sinGemini = e.getMessage().contains("Gemini");
        }
        reportar("Sin respuesta de Gemini no hay reporte", sinGemini, "deberia negarse");
        String sinClave = new PanelReporte(estado).enviarAGemini("gemini-3.5-flash");
        reportar("Enviar sin clave lo avisa", sinClave.startsWith("FALTA LA CLAVE"), sinClave);

        String textoIA = "# Reporte\n\n## Resumen\nSe leyeron **42** casos; quedaron 36 validos y 6 rechazados.\n\n"
                + "| Archivo | Leidos |\n| --- | --- |\n| Casos | 42 |\n\n- uno <b>\n\n```mermaid\nflowchart TD\n    N1[\"A\"] -->|1 vez| N2[\"B\"]\n```\n";
        Path carpeta = Files.createTempDirectory("prueba-reporte");
        ReporteFinal reporte = new ReporteFinal(carpeta, Path.of("output", "diagramas"));
        Path html = reporte.generarHtml(ejecutor, textoIA, "prueba");
        String contenido = Files.readString(html, StandardCharsets.UTF_8);
        reportar("HTML: cifras, IA, flujogramas y sin HTML inyectado",
                contenido.contains("Resultado del proceso ETL") && contenido.contains("<table>")
                        && contenido.contains("<b>42</b>") && contenido.contains("&lt;b&gt;")
                        && contenido.contains("class=\"mermaid\"") && contenido.contains("Control de cifras"),
                html.toString());
        reportar("Control de cifras: completo", ReporteFinal.cifrasQueFaltan(textoIA, r).isEmpty(),
                ReporteFinal.cifrasQueFaltan(textoIA, r));
        reportar("Control de cifras: detecta lo que falta",
                ReporteFinal.cifrasQueFaltan("Se leyeron 42 casos", r).contains("casos validos"), "");
        reportar("Control de cifras: acepta 1.185.373",
                ReporteFinal.cifrasQueFaltan("1.185.373", conCasos(1185373, 0, 0)).equals(
                        "casos validos (0), casos rechazados (0)"), "");
        reportar("HTML sin respuesta de IA avisa",
                Files.readString(reporte.generarHtml(ejecutor, null, null), StandardCharsets.UTF_8)
                        .contains("Todavia no hay respuesta de Gemini"), "");

        System.out.println();
        System.out.println("Pruebas OK: " + ok);
        System.out.println("Pruebas con FALLA: " + falla);
    }

    private static ResumenETL conCasos(int leidos, int validos, int rechazados) {
        ResumenETL r = new ResumenETL();
        r.getCasos().setLeidos(leidos);
        r.getCasos().setValidos(validos);
        r.getCasos().setRechazados(rechazados);
        return r;
    }

    private static void reportar(String nombre, boolean condicion, String detalle) {
        if (condicion) {
            System.out.println(nombre + ": OK");
            ok++;
        } else {
            System.out.println(nombre + ": FALLA - " + detalle);
            falla++;
        }
    }
}
