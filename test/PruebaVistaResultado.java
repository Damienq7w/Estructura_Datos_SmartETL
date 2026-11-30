import gui.VistaResultado;

// Como se ve el texto de los botones convertido a HTML, sin abrir ventanas.
public class PruebaVistaResultado {

    private static int ok = 0;
    private static int falla = 0;

    public static void main(String[] args) {
        String etl = "PASO 2 - TRANSFORM\n\nLas colas se vaciaron.\n\n"
                + "Archivo              Leidos      Validos  Reparados Advertencias  Rechazados  Cuadra\n"
                + "Casos             1.185.373    1.174.570          0       28.470      10.803  si\n"
                + "Condados              3.195        3.143        316            0          52  si\n\n"
                + "Rechazos por motivo (casos / condados / vecindad):\n"
                + "  CONDADO_DESCONOCIDO           9.708 / 0 / 0\n"
                + "  AREA_SIN_FIPS                 1.095 / 0 / 0\n\n"
                + "Resultado limpio\n  Fechas: 2021-01-01 a 2021-12-31\n  Condados con mas casos:\n"
                + "    - Los Angeles, California: 1697286 casos\n\n"
                + "Cuadre: SI (leidos = validos + rechazados)   Tiempo: 9604 ms\n";
        String h = VistaResultado.aHtml(etl);
        reportar("Titulo en franja", h.contains("<div class='titulo'>PASO 2 - TRANSFORM</div>"), h);
        reportar("Tabla con encabezado", h.contains("<th>Leidos</th>") && h.contains("<th>Advertencias</th>"), h);
        reportar("Numeros alineados y si en verde", h.contains("class='num'>1.185.373")
                && h.contains("<span class='si'>si</span>"), h);
        reportar("Subtitulos", h.contains("<h3>Rechazos por motivo (casos / condados / vecindad)</h3>")
                && h.contains("<h3>Resultado limpio</h3>"), h);
        reportar("Lista y clave/valor", h.contains("<li>Los Angeles, California: 1697286 casos</li>")
                && h.contains("<td class='clave'>Fechas</td>"), h);
        reportar("Cuadre SI resaltado", h.contains("<span class='si'>SI (leidos"), h);

        reportar("Titulo con parentesis", VistaResultado.aHtml("ETL COMPLETO (base real)\n\nx")
                .contains("<div class='titulo'>ETL COMPLETO (base real)</div>"), "");
        reportar("Clave: valor no es tabla", !VistaResultado.aHtml("Fechas: 2021-01-01 a 2021-12-31\n"
                + "Condados con casos: 3.218").contains("<th>"), "");

        String fallo = VistaResultado.aHtml("No se pudo completar: Primero ejecute el ETL");
        reportar("Error en rojo", fallo.contains("titulo-mal") && fallo.contains("Primero ejecute el ETL"), fallo);
        reportar("Sin HTML inyectado", VistaResultado.aHtml("hola <b>x</b>").contains("&lt;b&gt;"), "");
        reportar("Prueba fallida en rojo", VistaResultado.aHtml("LA PRUEBA FALLO con x\nmotivo").contains("titulo-mal"), "");

        System.out.println();
        System.out.println("Pruebas OK: " + ok);
        System.out.println("Pruebas con FALLA: " + falla);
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
