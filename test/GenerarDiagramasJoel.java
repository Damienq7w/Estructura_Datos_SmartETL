import algoritmos.BFS;
import estructuras.Cola;
import estructuras.Grafo;
import etl.EjecutorETL;
import ia.Bitacora;
import ia.GeneradorFlujograma;
import java.nio.file.Path;
import menu.EstadoETL;
import model.Condado;

/** Genera las dos evidencias de bitacora que corresponden a Joel. */
public class GenerarDiagramasJoel {
    public static void main(String[] args) throws Exception {
        GeneradorFlujograma generador = new GeneradorFlujograma();

        Bitacora bitacoraCola = new Bitacora(100);
        bitacoraCola.activar();
        Cola<Integer> cola = new Cola<>();
        cola.setOyente(bitacoraCola);
        for (int i = 1; i <= 5; i++) cola.encolar(i);
        while (!cola.estaVacia()) cola.desencolar();
        Path colaArchivo = generador.guardarMarkdown(
                "cola.md", "Flujograma de la cola", "Cola propia de Joel",
                generador.generar(bitacoraCola.tablaTransiciones()),
                "Corrida de cinco elementos. Cada ENCOLAR y DESENCOLAR registra "
                        + "el dato y el tamanio resultante.");

        EstadoETL estado = new EstadoETL();
        EjecutorETL etl = estado.nuevoEtl(true);
        etl.extraer();
        etl.transformar();
        Grafo<Condado> grafo = etl.getGrafo();
        Bitacora bitacoraBfs = new Bitacora(1000);
        bitacoraBfs.activar();
        BFS<Condado> bfs = new BFS<>(bitacoraBfs);
        Condado origen = grafo.getVertices().obtener(0).getDato();
        bfs.recorrer(grafo, origen);
        Path bfsArchivo = generador.guardarMarkdown(
                "bfs.md", "Flujograma del BFS", "BFS propio de Joel sobre datos de prueba",
                generador.generar(bitacoraBfs.tablaTransiciones()),
                "Corrida BFS desde " + origen.getFips() + ". Se registran visitas, "
                        + "encolados de vecinos y vecinos ya visitados.");

        System.out.println("Generados: " + colaArchivo + " y " + bfsArchivo);
        System.out.println("Eventos cola: " + bitacoraCola.tamanio());
        System.out.println("Eventos BFS: " + bitacoraBfs.tamanio());
    }
}
