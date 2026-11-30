package gui;

/**
 * Convierte el texto que devuelven los botones en una pagina HTML con diseno:
 * titulo en una franja, subtitulos, tablas con encabezado, listas y
 * etiquetas de color para si / NO. Asi todas las pestanas se ven bien sin
 * cambiar sus metodos (siguen devolviendo texto, y las pruebas no cambian).
 *
 * Reglas, en orden, para cada bloque de lineas separado por una linea vacia:
 *   - primera linea del texto en MAYUSCULAS          -> titulo
 *   - linea que termina en ':' o '== X ==', o una sin sangria seguida de
 *     lineas con sangria                             -> subtitulo
 *   - lineas que empiezan con "- "                   -> lista
 *   - varias lineas con el mismo numero de columnas  -> tabla
 *   - "Clave: valor"                                 -> fila clave / valor
 *   - lo demas                                       -> parrafo
 * shortcut: son reglas por forma del texto, no por significado; si un panel
 * imprime algo raro se ve como parrafo, que sigue siendo legible.
 */
public final class VistaResultado {

    private VistaResultado() {
    }

    private static final String ERROR = "No se pudo completar:";

    public static final String ESTILO =
            "body{font-family:'Segoe UI';font-size:13pt;color:#1F2937;margin:14px 18px;background:#FFFFFF}"
            + ".titulo{background:#1E3A5F;color:#FFFFFF;font-size:16pt;font-weight:bold;padding:10px 14px;margin-bottom:10px}"
            + ".titulo-ok{background:#1E7A4A;color:#FFFFFF;font-size:16pt;font-weight:bold;padding:10px 14px;margin-bottom:10px}"
            + ".titulo-mal{background:#B42318;color:#FFFFFF;font-size:16pt;font-weight:bold;padding:10px 14px;margin-bottom:10px}"
            + "h3{color:#1E3A5F;font-size:13.5pt;margin-top:12px;margin-bottom:4px;border-bottom:2px solid #2F80ED}"
            + "p{margin-top:4px;margin-bottom:4px}"
            + "table{margin-top:4px;margin-bottom:6px}"
            + "th{background:#E8F1FD;color:#1E3A5F;font-weight:bold;padding:5px 10px;text-align:left}"
            + "td{padding:4px 10px;border-bottom:1px solid #E5EAF1}"
            + "td.num{text-align:right;font-family:'Consolas'}"
            + "td.numpar{text-align:right;font-family:'Consolas';background:#F8FAFD}"
            + "td.clave{color:#475569;font-weight:bold}"
            + "td.par{background:#F8FAFD}"
            + "ul{margin-top:2px;margin-bottom:6px;margin-left:22px}"
            + "li{margin-bottom:2px}"
            + ".si{color:#1E7A4A;font-weight:bold}"
            + ".no{color:#B42318;font-weight:bold}"
            + ".nota{color:#64748B}";

    /** Texto plano de un boton -> HTML con el estilo de la aplicacion. */
    public static String aHtml(String texto) {
        StringBuilder h = new StringBuilder("<html><head><style>").append(ESTILO).append("</style></head><body>");
        if (texto == null || texto.isBlank()) {
            return h.append("</body></html>").toString();
        }
        String[] lineas = texto.replace("\r", "").split("\n", -1);
        int inicio = 0;
        while (inicio < lineas.length && lineas[inicio].isBlank()) {
            inicio++;
        }
        if (inicio < lineas.length && esTitulo(lineas[inicio])) {
            String t = lineas[inicio].trim();
            String clase = t.contains("FALLO") || t.contains("ERROR") ? "titulo-mal"
                    : t.contains("CORRECT") ? "titulo-ok" : "titulo";
            h.append("<div class='").append(clase).append("'>").append(esc(t)).append("</div>");
            inicio++;
        } else if (inicio < lineas.length && lineas[inicio].startsWith(ERROR)) {
            // mensaje de Componentes.enSegundoPlano cuando el boton falla
            h.append("<div class='titulo-mal'>No se pudo completar</div>");
            lineas[inicio] = lineas[inicio].substring(ERROR.length()).trim();
        }

        int i = inicio;
        while (i < lineas.length) {
            if (lineas[i].isBlank()) {
                i++;
                continue;
            }
            int fin = i;
            while (fin < lineas.length && !lineas[fin].isBlank()) {
                fin++;
            }
            bloque(h, lineas, i, fin);
            i = fin;
        }
        return h.append("</body></html>").toString();
    }

    private static void bloque(StringBuilder h, String[] l, int desde, int hasta) {
        int i = desde;
        while (i < hasta) {
            String linea = l[i];
            boolean siguienteConSangria = i + 1 < hasta && sangria(l[i + 1]) > sangria(linea);
            if (esSubtitulo(linea, siguienteConSangria)) {
                String t = linea.trim();
                if (t.startsWith("==") && t.endsWith("==")) {
                    t = t.substring(2, t.length() - 2).trim();
                }
                if (t.endsWith(":")) {
                    t = t.substring(0, t.length() - 1);
                }
                h.append("<h3>").append(esc(t)).append("</h3>");
                i++;
            } else if (esItem(linea)) {
                h.append("<ul>");
                while (i < hasta && esItem(l[i])) {
                    h.append("<li>").append(celda(l[i].trim().substring(2))).append("</li>");
                    i++;
                }
                h.append("</ul>");
            } else {
                int fin = i;
                while (fin < hasta && !esItem(l[fin])
                        && !esSubtitulo(l[fin], fin + 1 < hasta && sangria(l[fin + 1]) > sangria(l[fin]))) {
                    fin++;
                }
                tramo(h, l, i, fin);
                i = fin;
            }
        }
    }

    /** Lineas seguidas sin subtitulos ni listas: tabla si tienen columnas parejas, si no clave/valor o parrafo. */
    private static void tramo(StringBuilder h, String[] l, int desde, int hasta) {
        if (hasta - desde >= 2) {
            String[][] celdas = columnas(l, desde, hasta, "\\s{2,}");
            if (celdas == null) {
                celdas = columnas(l, desde, hasta, "\\s+");
            }
            if (celdas != null) {
                tabla(h, celdas, celdas[0].length >= 3 && !tieneNumero(celdas[0]));
                return;
            }
        }
        boolean abierta = false;
        for (int i = desde; i < hasta; i++) {
            String t = l[i].trim();
            int dos = t.indexOf(": ");
            if (dos > 0 && dos <= 40) {
                if (!abierta) {
                    h.append("<table cellspacing='0'>");
                    abierta = true;
                }
                h.append("<tr><td class='clave'>").append(esc(t.substring(0, dos))).append("</td><td>")
                        .append(celda(t.substring(dos + 2))).append("</td></tr>");
            } else {
                if (abierta) {
                    h.append("</table>");
                    abierta = false;
                }
                h.append("<p>").append(celda(t)).append("</p>");
            }
        }
        if (abierta) {
            h.append("</table>");
        }
    }

    /** Divide cada linea; devuelve null si no todas tienen el mismo numero (>= 2) de columnas. */
    private static String[][] columnas(String[] l, int desde, int hasta, String separador) {
        String[][] celdas = new String[hasta - desde][];
        for (int i = desde; i < hasta; i++) {
            if (l[i].contains(": ")) {
                return null; // "Clave: valor" no es una tabla
            }
            celdas[i - desde] = l[i].trim().split(separador);
            if (celdas[i - desde].length < 2 || celdas[i - desde].length != celdas[0].length) {
                return null;
            }
        }
        // con espacios simples solo cuentan tablas de al menos 3 columnas (si no, cualquier frase seria tabla)
        if (separador.equals("\\s+") && celdas[0].length < 3) {
            return null;
        }
        return celdas;
    }

    private static void tabla(StringBuilder h, String[][] celdas, boolean conEncabezado) {
        h.append("<table cellspacing='0'>");
        for (int f = 0; f < celdas.length; f++) {
            h.append("<tr>");
            for (String c : celdas[f]) {
                if (f == 0 && conEncabezado) {
                    h.append("<th>").append(esc(c)).append("</th>");
                } else {
                    // Swing no entiende dos clases juntas: una clase por combinacion
                    boolean par = f % 2 == 0;
                    String clase = esNumero(c) ? (par ? "numpar" : "num") : (par ? "par" : "");
                    h.append("<td class='").append(clase).append("'>").append(celda(c)).append("</td>");
                }
            }
            h.append("</tr>");
        }
        h.append("</table>");
    }

    // ------------------------------------------------------------------

    static boolean esTitulo(String linea) {
        String t = linea.trim();
        int parentesis = t.indexOf(" (");
        if (parentesis > 0 && t.endsWith(")")) {
            t = t.substring(0, parentesis); // "ETL COMPLETO (base real)": cuenta la parte de antes
        }
        return t.length() >= 4 && t.length() <= 90 && t.chars().anyMatch(Character::isLetter)
                && t.equals(t.toUpperCase()) && !t.startsWith("-") && !t.contains(":");
    }

    private static boolean esSubtitulo(String linea, boolean siguienteConSangria) {
        String t = linea.trim();
        if (t.startsWith("==") && t.endsWith("==") && t.length() > 4) {
            return true;
        }
        if (t.endsWith(":") && t.length() <= 80 && !esItem(linea)) {
            return true;
        }
        return siguienteConSangria && sangria(linea) == 0 && !t.contains(": ") && t.length() <= 80;
    }

    private static boolean esItem(String linea) {
        return linea.trim().startsWith("- ");
    }

    private static int sangria(String linea) {
        int n = 0;
        while (n < linea.length() && linea.charAt(n) == ' ') {
            n++;
        }
        return n;
    }

    private static boolean esNumero(String c) {
        return c.matches("[-+]?[\\d.,]+( ?%| ms)?") || c.matches("[\\d.,]+( / [\\d.,]+)+");
    }

    private static boolean tieneNumero(String[] fila) {
        for (String c : fila) {
            if (esNumero(c)) {
                return true;
            }
        }
        return false;
    }

    /** Texto de una celda, con si / NO resaltados. */
    private static String celda(String texto) {
        String t = esc(texto);
        if (t.equalsIgnoreCase("si") || t.startsWith("SI ") || t.equals("SI")) {
            return "<span class='si'>" + t + "</span>";
        }
        if (t.equals("NO") || t.startsWith("NO ")) {
            return "<span class='no'>" + t + "</span>";
        }
        return t;
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
