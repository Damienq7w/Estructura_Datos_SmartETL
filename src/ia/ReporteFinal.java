package ia;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import algoritmos.BFS;
import estructuras.ArbolBST;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import etl.EjecutorETL;
import gui.PanelFlujogramas;
import model.Condado;
import model.IndiceCondado;
import model.ResumenETL;
import model.TipoError;

/**
 * Reporte final del proyecto: HTML con plantilla fija (cifras del ETL, texto
 * de Gemini y los 7 flujogramas) y su conversion a PDF con Edge sin interfaz.
 *
 * Las cifras salen SIEMPRE del ResumenETL del programa, nunca de Gemini: el
 * texto de la IA va en su propia seccion y se controla contra esas cifras.
 *
 * Salida: output/reportes/reporte_final.html y reporte_final.pdf
 */
public class ReporteFinal {

    public static final String ARCHIVO_HTML = "reporte_final.html";
    public static final String ARCHIVO_PDF = "reporte_final.pdf";

    private static final String[] TITULOS_DIAGRAMAS = {
        "ETL completo", "Cola (Extract)", "Pila de errores", "Lista enlazada",
        "Arbol BST", "BFS", "DFS"
    };

    private final Path carpeta;
    private final Path carpetaDiagramas;

    public ReporteFinal() {
        this(Path.of("output", "reportes"), Path.of("output", "diagramas"));
    }

    public ReporteFinal(Path carpeta, Path carpetaDiagramas) {
        this.carpeta = carpeta;
        this.carpetaDiagramas = carpetaDiagramas;
    }

    /** Escribe reporte_final.html. textoIA puede ser null si aun no hay respuesta de Gemini. */
    public Path generarHtml(EjecutorETL etl, String textoIA, String origenIA) throws IOException {
        ResumenETL r = etl.getResumen();
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        StringBuilder h = new StringBuilder(64_000);
        h.append("<!doctype html><html lang=\"es\"><head><meta charset=\"UTF-8\">")
                .append("<title>Reporte final SmartETL</title><style>").append(ESTILO).append("</style></head><body>");

        // portada
        h.append("<section class=\"portada\"><p class=\"etiqueta\">Universidad Tecnica de Ambato · Estructuras de Datos</p>")
                .append("<h1>SmartETL-DS + IA</h1><p class=\"sub\">Reporte final del proceso ETL de casos COVID-19 por condado</p>")
                .append("<p>Grupo 04 · Damian Cunalata (lider), Joel, Josue, Kenneth, Luis, Sara</p>")
                .append("<p class=\"fecha\">Generado: ").append(fecha).append("</p></section>");

        // 1. cifras
        h.append("<h2>1. Resultado del proceso ETL</h2>")
                .append("<div class=\"tarjetas\">")
                .append(tarjeta("Registros leidos", r.getCasos().getLeidos() + r.getCondados().getLeidos() + r.getVecindad().getLeidos()))
                .append(tarjeta("Casos validos", r.getCasos().getValidos()))
                .append(tarjeta("Rechazados", r.getCasos().getRechazados() + r.getCondados().getRechazados() + r.getVecindad().getRechazados()))
                .append("<div class=\"tarjeta\"><span>Cuadre</span><b>").append(r.cuadra() ? "SI" : "NO").append("</b></div>")
                .append("</div>");
        h.append("<table><tr><th>Archivo</th><th>Leidos</th><th>Validos</th><th>Reparados</th>")
                .append("<th>Advertencias</th><th>Rechazados</th><th>Cuadra</th></tr>")
                .append(filaContadores("Casos diarios", r.getCasos()))
                .append(filaContadores("Condados", r.getCondados()))
                .append(filaContadores("Vecindad", r.getVecindad()))
                .append("</table><p class=\"nota\">Cuadre: leidos = validos + rechazados. Reparados y advertencias estan incluidos en validos. ")
                .append("Tiempo del proceso: ").append(r.getTiempoMs()).append(" ms.</p>");

        h.append("<h3>Rechazos por motivo</h3><table><tr><th>Motivo</th><th>Casos</th><th>Condados</th><th>Vecindad</th></tr>");
        for (TipoError tipo : TipoError.values()) {
            int a = r.getCasos().getRechazadosPorTipo(tipo);
            int b = r.getCondados().getRechazadosPorTipo(tipo);
            int c = r.getVecindad().getRechazadosPorTipo(tipo);
            if (a + b + c > 0) {
                h.append("<tr><td>").append(esc(tipo.toString())).append("</td><td>").append(num(a))
                        .append("</td><td>").append(num(b)).append("</td><td>").append(num(c)).append("</td></tr>");
            }
        }
        h.append("</table>");

        // 2. resultado limpio
        h.append("<h2>2. Datos limpios</h2><p>Rango de fechas: <b>").append(esc(r.getFechaMinima())).append("</b> a <b>")
                .append(esc(r.getFechaMaxima())).append("</b> · Condados con casos: <b>").append(num(r.getCondadosConCasos()))
                .append("</b></p><div class=\"dos\"><div><h3>Condados con mas casos</h3>")
                .append(barras(r.getCondadosConMasCasos())).append("</div><div><h3>Estados con mas casos</h3>")
                .append(barras(r.getEstadosConMasCasos())).append("</div></div>");

        // 3. estructuras
        ArbolBST<IndiceCondado> arbol = etl.getArbol();
        Grafo<Condado> grafo = etl.getGrafo();
        int componentes = new BFS<Condado>().contarComponentes(grafo);
        h.append("<h2>3. Estructuras de datos usadas</h2><table><tr><th>Estructura</th><th>Uso en el proyecto</th><th>Dato de esta corrida</th></tr>")
                .append(fila("Cola", "Extract encola cada fila cruda; Transform la vacia en orden (FIFO)",
                        num(r.getCasos().getLeidos()) + " filas de casos encoladas"))
                .append(fila("Lista enlazada", "Guarda los casos y condados validos",
                        num(r.getCasos().getValidos()) + " casos validos"))
                .append(fila("Pila", "Guarda los errores; el ultimo rechazado queda en la cima (LIFO)",
                        num(r.getCasos().getRechazados() + r.getCondados().getRechazados() + r.getVecindad().getRechazados()) + " errores"))
                .append(fila("Arbol BST", "Indice de condados por FIPS, construido por medios y rebalanceado",
                        num(arbol.tamanio()) + " nodos · altura " + etl.getAlturaAntesDeRebalancear() + " → " + arbol.altura()))
                .append(fila("Grafo", "Vecindad entre condados (no dirigido)",
                        num(grafo.numeroVertices()) + " vertices · " + num(grafo.numeroAristas()) + " aristas"))
                .append(fila("BFS / DFS", "Recorridos, ruta mas corta, componentes y ciclos",
                        componentes + " componentes conexos"))
                .append("</table>");

        // 4. IA
        h.append("<h2>4. Analisis redactado por la IA</h2>");
        if (textoIA == null || textoIA.isBlank()) {
            h.append("<p class=\"aviso\">Todavia no hay respuesta de Gemini. Genere el prompt en la pestana Reporte IA ")
                    .append("y envielo (modo automatico) o pegue la respuesta (modo manual).</p>");
        } else {
            h.append("<p class=\"nota\">Origen: ").append(esc(origenIA == null ? "Gemini" : origenIA))
                    .append(". El texto se copia sin cambios; las cifras oficiales son las de las secciones 1 a 3.</p>")
                    .append("<div class=\"ia\">").append(markdownAHtml(textoIA)).append("</div>");
            String faltan = cifrasQueFaltan(textoIA, r);
            h.append("<p class=\"").append(faltan.isEmpty() ? "ok" : "aviso").append("\">Control de cifras: ")
                    .append(faltan.isEmpty() ? "el texto de la IA menciona las cifras principales del ETL."
                            : "el texto de la IA no menciona " + esc(faltan) + ". Revise antes de entregar.")
                    .append("</p>");
        }

        // 5. flujogramas
        h.append("<h2>5. Flujogramas generados desde la bitacora</h2>");
        for (int i = 0; i < PanelFlujogramas.DIAGRAMAS.length; i++) {
            h.append("<div class=\"diagrama\"><h3>").append(esc(TITULOS_DIAGRAMAS[i])).append("</h3>");
            Path archivo = carpetaDiagramas.resolve(PanelFlujogramas.DIAGRAMAS[i]);
            if (!Files.isRegularFile(archivo)) {
                h.append("<p class=\"aviso\">Pendiente: falta ").append(esc(archivo.toString())).append("</p>");
            } else {
                try {
                    String mermaid = PanelFlujogramas.extraerMermaid(Files.readString(archivo, StandardCharsets.UTF_8));
                    h.append("<pre class=\"mermaid\">").append(esc(mermaid)).append("</pre>");
                } catch (IllegalArgumentException e) {
                    h.append("<p class=\"aviso\">").append(esc(e.getMessage())).append("</p>");
                }
            }
            h.append("</div>");
        }

        h.append("<footer>SmartETL-DS · Grupo 04 · Las cifras salen del programa; la IA solo redacta. ")
                .append("Los flujogramas necesitan internet para dibujarse (Mermaid).</footer>")
                .append("<script src=\"https://cdn.jsdelivr.net/npm/mermaid@10.9.1/dist/mermaid.min.js\"></script>")
                .append("<script>if(window.mermaid){mermaid.initialize({startOnLoad:true,securityLevel:'strict',theme:'neutral'});}</script>")
                .append("</body></html>");

        Files.createDirectories(carpeta);
        return Files.writeString(carpeta.resolve(ARCHIVO_HTML), h.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Convierte el HTML a PDF con Edge sin interfaz. Espera hasta 10 s de
     * "tiempo virtual" para que Mermaid dibuje antes de imprimir.
     * Si Edge no esta, lanza IOException: el HTML se puede imprimir a mano.
     */
    public Path convertirPdf(Path html) throws IOException, InterruptedException {
        String edge = buscarEdge();
        if (edge == null) {
            throw new IOException("No se encontro Microsoft Edge. Abra " + html.toAbsolutePath()
                    + " y use Imprimir > Guardar como PDF.");
        }
        Path pdf = html.toAbsolutePath().resolveSibling(ARCHIVO_PDF);
        Files.deleteIfExists(pdf);
        // perfil propio: si el usuario tiene Edge abierto, no se mezcla con su sesion
        Path perfil = Files.createTempDirectory("smartetl-edge");
        Process proceso = new ProcessBuilder(edge, "--headless=new", "--disable-gpu",
                "--no-pdf-header-footer", "--virtual-time-budget=10000",
                "--user-data-dir=" + perfil.toAbsolutePath(),
                "--print-to-pdf=" + pdf, html.toAbsolutePath().toUri().toString())
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .start();
        long limite = System.currentTimeMillis() + 90_000;
        while (proceso.isAlive()) {
            if (System.currentTimeMillis() > limite) {
                proceso.destroyForcibly();
                throw new IOException("Edge tardo demasiado en generar el PDF");
            }
            Thread.sleep(200);
        }
        if (!Files.isRegularFile(pdf) || Files.size(pdf) == 0) {
            throw new IOException("Edge no genero el PDF. Abra " + html.toAbsolutePath()
                    + " y use Imprimir > Guardar como PDF.");
        }
        return pdf;
    }

    private static String buscarEdge() {
        String[] rutas = {
            System.getenv("ProgramFiles(x86)") + "\\Microsoft\\Edge\\Application\\msedge.exe",
            System.getenv("ProgramFiles") + "\\Microsoft\\Edge\\Application\\msedge.exe",
            System.getenv("LOCALAPPDATA") + "\\Microsoft\\Edge\\Application\\msedge.exe"
        };
        for (String ruta : rutas) {
            if (new File(ruta).isFile()) {
                return ruta;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------
    // Control de cifras: que la IA no invente ni omita los numeros clave
    // ---------------------------------------------------------------

    /** Cifras principales del ETL que NO aparecen en el texto (vacio si estan todas). */
    public static String cifrasQueFaltan(String textoIA, ResumenETL r) {
        // "1.185.373" y "1,185,373" cuentan como 1185373
        String limpio = textoIA.replaceAll("(?<=\\d)[.,\\u00a0 ](?=\\d{3}(\\D|$))", "");
        int[] cifras = { r.getCasos().getLeidos(), r.getCasos().getValidos(), r.getCasos().getRechazados() };
        String[] nombres = { "casos leidos", "casos validos", "casos rechazados" };
        StringBuilder faltan = new StringBuilder();
        for (int i = 0; i < cifras.length; i++) {
            if (!limpio.matches("(?s).*(?<!\\d)" + cifras[i] + "(?!\\d).*")) {
                if (faltan.length() > 0) {
                    faltan.append(", ");
                }
                faltan.append(nombres[i]).append(" (").append(cifras[i]).append(')');
            }
        }
        return faltan.toString();
    }

    // ---------------------------------------------------------------
    // Markdown minimo: solo lo que permite prompts/ejemplos/reporte.md
    // (titulos, listas, tablas, negrita, bloques de codigo y mermaid)
    // ---------------------------------------------------------------

    public static String markdownAHtml(String md) {
        StringBuilder h = new StringBuilder();
        String[] lineas = md.replace("\r", "").split("\n");
        boolean enLista = false;
        boolean enTabla = false;
        String bloque = null; // "mermaid" o "codigo" mientras se esta dentro de ```
        for (String linea : lineas) {
            String t = linea.strip();
            if (t.startsWith("```")) {
                if (bloque == null) {
                    enLista = cerrar(h, enLista, "</ul>");
                    enTabla = cerrar(h, enTabla, "</table>");
                    bloque = t.equals("```mermaid") ? "mermaid" : "codigo";
                    h.append(bloque.equals("mermaid") ? "<pre class=\"mermaid\">" : "<pre>");
                } else {
                    h.append("</pre>");
                    bloque = null;
                }
                continue;
            }
            if (bloque != null) {
                h.append(esc(linea)).append('\n');
                continue;
            }
            if (t.startsWith("|")) {
                enLista = cerrar(h, enLista, "</ul>");
                if (t.matches("\\|[\\s:|-]+\\|?")) {
                    continue; // fila separadora | --- |
                }
                if (!enTabla) {
                    h.append("<table>");
                    enTabla = true;
                }
                h.append("<tr>");
                for (String celda : t.replaceAll("^\\||\\|$", "").split("\\|")) {
                    h.append("<td>").append(enLinea(celda.strip())).append("</td>");
                }
                h.append("</tr>");
                continue;
            }
            enTabla = cerrar(h, enTabla, "</table>");
            if (t.startsWith("- ") || t.startsWith("* ")) {
                if (!enLista) {
                    h.append("<ul>");
                    enLista = true;
                }
                h.append("<li>").append(enLinea(t.substring(2))).append("</li>");
                continue;
            }
            enLista = cerrar(h, enLista, "</ul>");
            if (t.isEmpty()) {
                continue;
            }
            int nivel = 0;
            while (nivel < t.length() && nivel < 4 && t.charAt(nivel) == '#') {
                nivel++;
            }
            if (nivel > 0 && t.length() > nivel && t.charAt(nivel) == ' ') {
                int etiqueta = Math.min(nivel + 2, 6); // # del texto de la IA queda debajo de las secciones
                h.append("<h").append(etiqueta).append('>').append(enLinea(t.substring(nivel + 1)))
                        .append("</h").append(etiqueta).append('>');
            } else {
                h.append("<p>").append(enLinea(t)).append("</p>");
            }
        }
        cerrar(h, enLista, "</ul>");
        cerrar(h, enTabla, "</table>");
        if (bloque != null) {
            h.append("</pre>");
        }
        return h.toString();
    }

    private static boolean cerrar(StringBuilder h, boolean abierto, String cierre) {
        if (abierto) {
            h.append(cierre);
        }
        return false;
    }

    private static String enLinea(String texto) {
        return esc(texto).replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>").replaceAll("`(.+?)`", "<code>$1</code>");
    }

    // ---------------------------------------------------------------
    // Piezas de HTML
    // ---------------------------------------------------------------

    static String esc(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String num(long n) {
        return String.format("%,d", n).replace(',', '.');
    }

    private static String tarjeta(String titulo, long valor) {
        return "<div class=\"tarjeta\"><span>" + titulo + "</span><b>" + num(valor) + "</b></div>";
    }

    private static String fila(String a, String b, String c) {
        return "<tr><td><b>" + esc(a) + "</b></td><td>" + esc(b) + "</td><td>" + esc(c) + "</td></tr>";
    }

    private static String filaContadores(String nombre, ResumenETL.Contadores c) {
        return "<tr><td>" + nombre + "</td><td>" + num(c.getLeidos()) + "</td><td>" + num(c.getValidos())
                + "</td><td>" + num(c.getReparados()) + "</td><td>" + num(c.getAdvertencias())
                + "</td><td>" + num(c.getRechazados()) + "</td><td>" + (c.cuadra() ? "si" : "NO") + "</td></tr>";
    }

    /** Lineas "Nombre: 123 casos" como barras horizontales proporcionales al primero. */
    private static String barras(ListaEnlazada<String> lineas) {
        if (lineas.estaVacia()) {
            return "<p class=\"nota\">Sin datos.</p>";
        }
        long maximo = 1;
        for (String linea : lineas) {
            maximo = Math.max(maximo, numeroFinal(linea));
        }
        StringBuilder h = new StringBuilder("<div class=\"barras\">");
        for (String linea : lineas) {
            int pos = linea.lastIndexOf(':');
            String nombre = pos > 0 ? linea.substring(0, pos) : linea;
            long valor = numeroFinal(linea);
            h.append("<div class=\"barra\"><span class=\"nombre\">").append(esc(nombre))
                    .append("</span><span class=\"pista\"><span style=\"width:")
                    .append(Math.max(2, valor * 100 / maximo)).append("%\"></span></span><span class=\"valor\">")
                    .append(num(valor)).append("</span></div>");
        }
        return h.append("</div>").toString();
    }

    private static long numeroFinal(String linea) {
        String digitos = linea.replaceAll(".*:\\s*([\\d.,]+).*", "$1").replaceAll("[.,]", "");
        try {
            return Long.parseLong(digitos);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static final String ESTILO = ""
            + "@page{size:A4;margin:16mm 14mm}"
            + "body{font-family:'Segoe UI',Arial,sans-serif;color:#1f2937;font-size:11pt;line-height:1.45;margin:0}"
            + ".portada{background:#1e3a5f;color:#fff;padding:28px 32px;border-radius:10px;margin-bottom:22px}"
            + ".portada h1{margin:6px 0 4px;font-size:28pt}.portada .sub{font-size:13pt;margin:0 0 14px;color:#cfe0f5}"
            + ".portada p{margin:3px 0}.etiqueta{text-transform:uppercase;letter-spacing:.08em;font-size:9pt;color:#9fc0e6}"
            + ".fecha{color:#9fc0e6;font-size:9pt}"
            + "h2{color:#1e3a5f;border-bottom:2px solid #2f80ed;padding-bottom:4px;margin-top:26px;page-break-after:avoid}"
            + "h3{color:#334155;margin:14px 0 6px;page-break-after:avoid}"
            + "table{border-collapse:collapse;width:100%;margin:8px 0;font-size:10pt;page-break-inside:avoid}"
            + "th{background:#e8f0fb;color:#1e3a5f;text-align:left}th,td{border:1px solid #d5dde8;padding:5px 8px}"
            + "tr:nth-child(even) td{background:#f8fafc}"
            + ".tarjetas{display:flex;gap:10px;margin:10px 0}.tarjeta{flex:1;border:1px solid #d5dde8;border-radius:8px;padding:10px 12px}"
            + ".tarjeta span{display:block;font-size:9pt;color:#64748b}.tarjeta b{font-size:17pt;color:#1e3a5f}"
            + ".nota{color:#64748b;font-size:9pt}.aviso{background:#fff7e6;border-left:4px solid #f2994a;padding:8px 10px}"
            + ".ok{background:#ecfdf3;border-left:4px solid #27ae60;padding:8px 10px}"
            + ".dos{display:flex;gap:18px}.dos>div{flex:1}"
            + ".barra{display:flex;align-items:center;gap:8px;margin:4px 0;font-size:9.5pt}"
            + ".barra .nombre{width:42%}.barra .pista{flex:1;background:#eef2f7;height:12px;border-radius:6px}"
            + ".barra .pista span{display:block;height:12px;background:#2f80ed;border-radius:6px}.barra .valor{width:78px;text-align:right}"
            + ".ia{border:1px solid #d5dde8;border-radius:8px;padding:6px 16px}"
            + ".diagrama{page-break-inside:avoid;border:1px solid #e2e8f0;border-radius:8px;padding:6px 14px;margin:10px 0}"
            + "pre{background:#f6f8fa;padding:8px;border-radius:6px;white-space:pre-wrap;font-size:9pt}"
            + "pre.mermaid{background:#fff;text-align:center}"
            + "code{background:#f1f5f9;padding:1px 4px;border-radius:4px}"
            + "footer{margin-top:28px;color:#94a3b8;font-size:8.5pt;border-top:1px solid #e2e8f0;padding-top:8px}";
}
