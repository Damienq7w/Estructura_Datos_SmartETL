import algoritmos.DFS;
import estructuras.Grafo;
import estructuras.ListaEnlazada;

/** Casos dirigidos y no dirigidos para la deteccion y reconstruccion de ciclos. */
public class PruebaCiclosDFS {

    public static void main(String[] args) {
        DFS<String> dfs = new DFS<>();

        Grafo<String> camino = grafo(false, "A", "B", "C");
        camino.agregarArista("A", "B");
        camino.agregarArista("B", "C");
        comprobar("A-B-C no tiene ciclo", !dfs.tieneCiclo(camino));

        Grafo<String> triangulo = grafo(false, "A", "B", "C");
        triangulo.agregarArista("A", "B");
        triangulo.agregarArista("B", "C");
        triangulo.agregarArista("C", "A");
        comprobar("Triangulo no dirigido tiene ciclo", dfs.tieneCiclo(triangulo));
        comprobar("El ejemplo no dirigido es cerrado",
                esCicloValido(triangulo, dfs.ejemploCiclo(triangulo)));

        Grafo<String> dirigidoSinCiclo = grafo(true, "A", "B", "C", "D");
        dirigidoSinCiclo.agregarArista("A", "B");
        dirigidoSinCiclo.agregarArista("A", "C");
        dirigidoSinCiclo.agregarArista("B", "D");
        dirigidoSinCiclo.agregarArista("C", "D");
        comprobar("Dos caminos al mismo vertice no son ciclo", !dfs.tieneCiclo(dirigidoSinCiclo));

        Grafo<String> dirigido = grafo(true, "A", "B", "C");
        dirigido.agregarArista("A", "B");
        dirigido.agregarArista("B", "C");
        dirigido.agregarArista("C", "A");
        comprobar("A -> B -> C -> A tiene ciclo", dfs.tieneCiclo(dirigido));
        comprobar("El ejemplo dirigido respeta las flechas",
                esCicloValido(dirigido, dfs.ejemploCiclo(dirigido)));

        System.out.println("Todas las pruebas de ciclos pasaron.");
    }

    private static Grafo<String> grafo(boolean dirigido, String... datos) {
        Grafo<String> grafo = new Grafo<>(dirigido);
        for (String dato : datos) {
            grafo.agregarVertice(dato);
        }
        return grafo;
    }

    private static boolean esCicloValido(Grafo<String> grafo, ListaEnlazada<String> ciclo) {
        if (ciclo.tamanio() < 4 || !ciclo.obtener(0).equals(ciclo.ultimo())) {
            return false;
        }
        for (int i = 0; i < ciclo.tamanio() - 1; i++) {
            if (!grafo.existeArista(ciclo.obtener(i), ciclo.obtener(i + 1))) {
                return false;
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
