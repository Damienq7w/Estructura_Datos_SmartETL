import estructuras.Grafo;
import ia.PromptsGrafoErrores;
import model.Condado;
import model.ResumenETL;
import model.TipoError;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Prueba los prompts de Luis: llevan la plantilla y solo numeros.
 * Se ejecuta desde la carpeta principal (necesita prompts/).
 */
public class PruebaPromptsGrafoErrores {

    private static int fallas = 0;

    private static void revisar(String nombre, boolean condicion) {
        System.out.println((condicion ? "OK    " : "FALLA ") + nombre);
        if (!condicion) fallas++;
    }

    public static void main(String[] args) throws Exception {
        // Grafo pequeno: Autauga - Chilton - Bibb, y una isla (Hawaii)
        Grafo<Condado> g = new Grafo<>();
        Condado autauga = new Condado("01001", "Autauga County", "AL");
        Condado chilton = new Condado("01021", "Chilton County", "AL");
        Condado bibb = new Condado("01007", "Bibb County", "AL");
        Condado hawaii = new Condado("15001", "Hawaii County", "HI");
        g.agregarVertice(autauga);
        g.agregarVertice(chilton);
        g.agregarVertice(bibb);
        g.agregarVertice(hawaii);
        g.agregarArista(autauga, chilton);
        g.agregarArista(chilton, bibb);

        PromptsGrafoErrores p = new PromptsGrafoErrores();
        String grafo = p.generarExplicarGrafo(g, 2, " 01021 ");
        revisar("trae la plantilla", grafo.startsWith("Explica en español el grafo"));
        revisar("vertices = 4", grafo.contains("Vértices (condados): 4"));
        revisar("aristas = 2", grafo.contains("Aristas (pares de condados vecinos): 2"));
        revisar("componentes = 2", grafo.contains("Componentes conectados (grupos separados): 2"));
        revisar("maximo de vecinos = 2", grafo.contains("Máximo de vecinos de un condado: 2"));
        revisar("condado indicado Chilton", grafo.contains("01021 | Chilton County | AL"));
        revisar("2 vecinos", grafo.contains("Cantidad de vecinos: 2"));
        revisar("lista a Autauga y Bibb", grafo.contains("01001 | Autauga County | AL") && grafo.contains("01007 | Bibb County | AL"));
        revisar("no lista a Hawaii como vecino", !grafo.contains("15001 | Hawaii"));

        String faltante = p.generarExplicarGrafo(g, 2, "99999");
        revisar("FIPS inexistente se marca como dato faltante", faltante.contains("99999: no existe en el grafo (dato faltante)"));

        ResumenETL r = new ResumenETL();
        r.getCasos().setRechazadosPorTipo(TipoError.CONDADO_DESCONOCIDO, 9708);
        r.getCasos().setRechazadosPorTipo(TipoError.AREA_SIN_FIPS, 1095);
        r.getCondados().setRechazadosPorTipo(TipoError.NO_ES_CONDADO, 52);
        r.getVecindad().setRechazadosPorTipo(TipoError.AUTO_VECINDAD, 3234);
        r.getVecindad().setRechazadosPorTipo(TipoError.DUPLICADO, 9483);

        String errores = p.generarAnalizarErrores(r);
        revisar("trae la plantilla", errores.startsWith("Resume en español los errores"));
        revisar("casos CONDADO_DESCONOCIDO 9708", errores.contains("casos | CONDADO_DESCONOCIDO | 9708"));
        revisar("total de casos 10803", errores.contains("casos | TOTAL RECHAZADOS | 10803"));
        revisar("total de condados 52", errores.contains("condados | TOTAL RECHAZADOS | 52"));
        revisar("total de vecindad 12717", errores.contains("vecindad | TOTAL RECHAZADOS | 12717"));
        revisar("no incluye tipos en 0", !errores.contains("FECHA_INVALIDA"));

        Path ruta = p.guardar("prueba_prompt_luis", errores);
        revisar("se guarda en output/ia/prompts", ruta.toString().replace('\\', '/').endsWith("output/ia/prompts/prueba_prompt_luis.txt")
                && Files.readString(ruta).equals(errores));
        Files.deleteIfExists(ruta);

        System.out.println(fallas == 0 ? "\nTodas las pruebas pasaron" : "\nFallaron " + fallas);
    }
}
