package algoritmos;

import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.OyenteEventos;

/**
 * Recorrido por niveles (anchura) del grafo de vecindad, con la Cola propia.
 *
 * Responsable: JOEL. Detalle en docs/equipo/cierre/Joel.md
 * Misma forma que algoritmos.DFS de Kenneth: generica, con oyente opcional.
 *
 * Antes de cada recorrido: grafo.reiniciarRecorrido(). Cada vertice guarda
 * visitado, distancia y anterior (Vertice ya los tiene).
 */
public class BFS<T> {

    private OyenteEventos oyente;

    public BFS() {
    }

    public BFS(OyenteEventos oyente) {
        this.oyente = oyente;
    }

    public void setOyente(OyenteEventos oyente) {
        this.oyente = oyente;
    }

    /** Vertices en el orden en que se visitan desde origen. Origen inexistente: lista vacia. */
    public ListaEnlazada<T> recorrer(Grafo<T> grafo, T origen) {
        throw new UnsupportedOperationException("Pendiente (Joel): BFS.recorrer");
    }

    /** true si destino queda visitado al recorrer desde origen. */
    public boolean existeRuta(Grafo<T> grafo, T origen, T destino) {
        throw new UnsupportedOperationException("Pendiente (Joel): BFS.existeRuta");
    }

    /** Ruta con menos saltos, de origen a destino (los dos incluidos). Sin ruta: lista vacia. */
    public ListaEnlazada<T> rutaMasCorta(Grafo<T> grafo, T origen, T destino) {
        throw new UnsupportedOperationException("Pendiente (Joel): BFS.rutaMasCorta");
    }

    /** Vertices a k saltos o menos de origen, sin contar el origen. */
    public ListaEnlazada<T> aKSaltos(Grafo<T> grafo, T origen, int k) {
        throw new UnsupportedOperationException("Pendiente (Joel): BFS.aKSaltos");
    }

    /** Cantidad de grupos separados. Con la base real deben salir 17. */
    public int contarComponentes(Grafo<T> grafo) {
        throw new UnsupportedOperationException("Pendiente (Joel): BFS.contarComponentes");
    }

    private void avisar(String accion, String detalle) {
        if (oyente != null) {
            oyente.evento("BFS", accion, detalle);
        }
    }
}
