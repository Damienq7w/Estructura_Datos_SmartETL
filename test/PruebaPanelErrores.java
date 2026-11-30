import estructuras.Pila;
import gui.PanelErrores;
import model.ErrorETL;
import model.ResumenETL;
import model.TipoError;

/**
 * Prueba los textos de la pestana Errores sin abrir ventana.
 * Lo mas importante: despues de mostrar los errores la pila sigue completa
 * (no se desapilo), asi Load puede escribir errores_etl.txt.
 */
public class PruebaPanelErrores {

    private static int fallas = 0;

    private static void revisar(String nombre, boolean condicion) {
        System.out.println((condicion ? "OK    " : "FALLA ") + nombre);
        if (!condicion) fallas++;
    }

    public static void main(String[] args) {
        // Resumen con los numeros reales de casos
        ResumenETL resumen = new ResumenETL();
        resumen.getCasos().setRechazadosPorTipo(TipoError.CONDADO_DESCONOCIDO, 9708);
        resumen.getCasos().setRechazadosPorTipo(TipoError.AREA_SIN_FIPS, 1095);
        resumen.getCondados().setRechazadosPorTipo(TipoError.NO_ES_CONDADO, 52);

        String rechazos = PanelErrores.textoRechazos(resumen);
        revisar("muestra las 3 tablas", rechazos.contains("CASOS") && rechazos.contains("CONDADOS") && rechazos.contains("VECINDAD"));
        revisar("aparecen todos los tipos", rechazos.contains("AUTO_VECINDAD") && rechazos.contains("FECHA_INVALIDA"));
        revisar("total de casos = 10803", rechazos.matches("(?s)== CASOS.*?TOTAL\\s+10803\\n.*"));
        revisar("total de condados = 52", rechazos.matches("(?s).*== CONDADOS.*?TOTAL\\s+52\\n.*"));

        // Pila: 25 Unknown y encima 1 AREA_SIN_FIPS (la cima)
        Pila<ErrorETL> pila = new Pila<>();
        for (int i = 0; i < 25; i++) {
            pila.apilar(new ErrorETL("casos", i + 2, TipoError.CONDADO_DESCONOCIDO, "fips vacio, condado = Unknown"));
        }
        pila.apilar(new ErrorETL("casos", 27, TipoError.AREA_SIN_FIPS, "fips vacio, condado = New York City"));

        String ultimos = PanelErrores.textoUltimos(pila, null);
        revisar("muestra el tamano de la pila (26)", ultimos.contains("Errores en la pila: 26"));
        revisar("muestra 20 como maximo", ultimos.contains("20. ") && !ultimos.contains("21. "));
        revisar("el primero es la cima", ultimos.contains(" 1. casos | linea 27 | AREA_SIN_FIPS"));

        String filtrado = PanelErrores.textoFiltrado(pila, " area_sin_fips ");
        revisar("el filtro acepta minusculas y espacios", filtrado.contains("Total de errores AREA_SIN_FIPS: 1"));
        revisar("el filtro deja solo ese tipo", !filtrado.contains("| CONDADO_DESCONOCIDO |"));
        revisar("tipo inexistente lista los validos", PanelErrores.textoFiltrado(pila, "abc").contains("Tipos validos"));
        revisar("filtro vacio muestra todos", PanelErrores.textoFiltrado(pila, "").contains("Errores en la pila: 26"));

        revisar("la pila NO se vacio (sigue con 26)", pila.tamanio() == 26);
        int recorridos = 0;
        for (ErrorETL e : pila) recorridos++;
        revisar("se puede seguir recorriendo la pila", recorridos == 26);

        System.out.println(fallas == 0 ? "\nTodas las pruebas pasaron" : "\nFallaron " + fallas);
    }
}
