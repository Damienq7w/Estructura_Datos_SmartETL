import algoritmos.DFS;
import estructuras.Grafo;
import ia.Bitacora;
import ia.Evento;

/** Comprueba los avisos del DFS y deja su flujograma reproducible. */
public class PruebaDFSBitacora {

    public static void main(String[] args) throws Exception {
        Bitacora bitacora = PruebaPilaBitacora.nuevaBitacora();
        Grafo<String> grafo = new Grafo<>();
        for (String dato : new String[] {"A", "B", "C", "D"}) {
            grafo.agregarVertice(dato);
        }
        grafo.agregarArista("A", "B");
        grafo.agregarArista("A", "C");
        grafo.agregarArista("B", "D");
        grafo.agregarArista("C", "D");

        new DFS<String>(bitacora).recorrer(grafo, "A");
        comprobar("Registra APILAR_VECINO", existe(bitacora, "APILAR_VECINO"));
        comprobar("Registra DESAPILAR", existe(bitacora, "DESAPILAR"));
        comprobar("Registra VISITAR", existe(bitacora, "VISITAR"));
        comprobar("Registra YA_VISITADO", existe(bitacora, "YA_VISITADO"));
        String[] pilas = {
            "[A]", "[]", "[]", "[B]", "[C, B]", "[B]", "[B]", "[B]", "[D, B]",
            "[B]", "[B]", "[B, B]", "[B, B]", "[B]", "[B]", "[B]", "[B]", "[]", "[]"
        };
        comprobar("La traza contiene todos los pasos", bitacora.tamanio() == pilas.length);
        int paso = 0;
        for (Evento evento : bitacora.eventos()) {
            String esperado = " | pila (cima a fondo)=" + pilas[paso++];
            if (!evento.getDetalle().endsWith(esperado)) {
                throw new AssertionError("Pila incorrecta en el paso " + paso + ": " + evento.getDetalle());
            }
            System.out.println(paso + ". " + evento.getAccion() + " " + evento.getDetalle());
        }

        PruebaPilaBitacora.guardar("dfs.md", "Flujograma del DFS", bitacora,
                "Ejecucion real de DFS iterativo sobre un grafo con vecinos compartidos.");
    }

    private static boolean existe(Bitacora bitacora, String accion) {
        for (Evento evento : bitacora.eventos()) {
            if (accion.equals(evento.getAccion())) {
                return true;
            }
        }
        return false;
    }

    private static void comprobar(String nombre, boolean condicion) {
        if (!condicion) {
            throw new AssertionError(nombre);
        }
        System.out.println("OK - " + nombre);
    }
}
