import algoritmos.BFS;
import estructuras.Grafo;
import estructuras.ListaEnlazada;

public class PruebaBFS {
    private static int ok;
    private static int fallas;

    private static void comprobar(String nombre, boolean resultado) {
        System.out.println(nombre + (resultado ? ": OK" : ": FALLA"));
        if (resultado) ok++; else fallas++;
    }

    private static Grafo<String> grafoPrueba() {
        Grafo<String> grafo = new Grafo<>();
        grafo.agregarVertice("A");
        grafo.agregarVertice("B");
        grafo.agregarVertice("C");
        grafo.agregarVertice("D");
        grafo.agregarVertice("E");
        grafo.agregarVertice("F");
        grafo.agregarArista("A", "B");
        grafo.agregarArista("A", "C");
        grafo.agregarArista("B", "D");
        grafo.agregarArista("C", "E");
        return grafo;
    }

    public static void main(String[] args) {
        Grafo<String> grafo = grafoPrueba();
        BFS<String> bfs = new BFS<>();
        ListaEnlazada<String> recorrido = bfs.recorrer(grafo, "A");
        comprobar("Recorrido por niveles", recorrido.tamanio() == 5
                && recorrido.obtener(0).equals("A")
                && recorrido.obtener(1).equals("B")
                && recorrido.obtener(2).equals("C")
                && recorrido.obtener(3).equals("D")
                && recorrido.obtener(4).equals("E"));
        comprobar("Origen inexistente", bfs.recorrer(grafo, "Z").estaVacia());
        comprobar("Existe ruta", bfs.existeRuta(grafo, "A", "E")
                && !bfs.existeRuta(grafo, "A", "F"));
        ListaEnlazada<String> ruta = bfs.rutaMasCorta(grafo, "A", "E");
        comprobar("Ruta mas corta", ruta.tamanio() == 3
                && ruta.obtener(0).equals("A") && ruta.obtener(1).equals("C")
                && ruta.obtener(2).equals("E"));
        comprobar("K saltos excluye origen", bfs.aKSaltos(grafo, "A", 1).tamanio() == 2);
        comprobar("Componentes", bfs.contarComponentes(grafo) == 2);
        System.out.println("Pruebas OK: " + ok + "; pruebas con FALLA: " + fallas);
        if (fallas > 0) throw new AssertionError("Fallaron pruebas de BFS");
    }
}
