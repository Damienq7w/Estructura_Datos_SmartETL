import algoritmos.DFS;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.Vertice;
import etl.EjecutorETL;
import java.nio.file.Files;
import java.nio.file.Path;
import model.Condado;

/** Pruebas del recorrido DFS y de los casos limite del contrato publico. */
public class PruebaDFS {

    public static void main(String[] args) throws Exception {
        probarRecorridoYReinicio();
        probarCasosLimite();
        probarDatosDePrueba();
        System.out.println("Todas las pruebas de DFS pasaron.");
    }

    private static void probarRecorridoYReinicio() {
        Grafo<String> grafo = grafoDeEjemplo();
        DFS<String> dfs = new DFS<>();
        ListaEnlazada<String> recorrido = dfs.recorrer(grafo, "A");

        comprobar("Visita el componente completo", recorrido.tamanio() == 4
                && contiene(recorrido, "A") && contiene(recorrido, "B")
                && contiene(recorrido, "C") && contiene(recorrido, "D"));
        comprobar("No visita otro componente", !contiene(recorrido, "E"));
        comprobar("No repite vertices", sinRepetidos(recorrido));

        ListaEnlazada<String> segundo = dfs.recorrer(grafo, "E");
        comprobar("Reinicia marcas entre recorridos", segundo.tamanio() == 1
                && "E".equals(segundo.obtener(0))
                && !grafo.buscarVertice("A").isVisitado());
    }

    private static void probarCasosLimite() {
        DFS<String> dfs = new DFS<>();
        Grafo<String> vacio = new Grafo<>();
        comprobar("Grafo vacio devuelve lista vacia", dfs.recorrer(vacio, "A").estaVacia());
        vacio.agregarVertice("A");
        comprobar("Un vertice se visita una vez", dfs.recorrer(vacio, "A").tamanio() == 1);
        comprobar("Origen inexistente devuelve lista vacia", dfs.recorrer(vacio, "X").estaVacia());

        boolean rechazoNull = false;
        try {
            dfs.recorrer(null, "A");
        } catch (IllegalArgumentException e) {
            rechazoNull = true;
        }
        comprobar("Rechaza un grafo null", rechazoNull);
    }

    private static void probarDatosDePrueba() throws Exception {
        Path salida = Files.createTempDirectory("prueba-dfs-");
        EjecutorETL etl = new EjecutorETL(
                "data/pruebas/casos_prueba.csv",
                "data/pruebas/condados_prueba.csv",
                "data/pruebas/vecindad_prueba.tsv",
                salida.toString());
        etl.extraer();
        etl.transformar();

        Grafo<Condado> grafo = etl.getGrafo();
        Condado origen = null;
        for (Vertice<Condado> vertice : grafo.getVertices()) {
            if ("01001".equals(vertice.getDato().getFips())) {
                origen = vertice.getDato();
                break;
            }
        }
        comprobar("Autauga existe en el grafo de prueba", origen != null);
        ListaEnlazada<Condado> recorrido = new DFS<Condado>().recorrer(grafo, origen);
        // Desde Autauga se apilan Chilton y Elmore. Desde Elmore, Montgomery
        // queda encima de Chilton y por eso se visita primero.
        String[] esperado = {"01001", "01051", "01101", "01021"};
        comprobar("DFS visita exactamente cuatro condados", recorrido.tamanio() == esperado.length);
        int posicion = 0;
        for (Condado condado : recorrido) {
            String fipsEsperado = esperado[posicion++];
            comprobar("Posicion " + posicion + ": " + fipsEsperado,
                    fipsEsperado.equals(condado.getFips()));
        }
    }

    private static Grafo<String> grafoDeEjemplo() {
        Grafo<String> grafo = new Grafo<>();
        for (String dato : new String[] {"A", "B", "C", "D", "E"}) {
            grafo.agregarVertice(dato);
        }
        grafo.agregarArista("A", "B");
        grafo.agregarArista("A", "C");
        grafo.agregarArista("B", "D");
        grafo.agregarArista("C", "D");
        return grafo;
    }

    private static boolean contiene(ListaEnlazada<String> lista, String buscado) {
        for (String dato : lista) {
            if (buscado.equals(dato)) {
                return true;
            }
        }
        return false;
    }

    private static boolean sinRepetidos(ListaEnlazada<String> lista) {
        for (int i = 0; i < lista.tamanio(); i++) {
            for (int j = i + 1; j < lista.tamanio(); j++) {
                if (lista.obtener(i).equals(lista.obtener(j))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void comprobar(String nombre, boolean condicion) {
        if (!condicion) {
            throw new AssertionError(nombre);
        }
        System.out.println("OK - " + nombre);
    }
}
