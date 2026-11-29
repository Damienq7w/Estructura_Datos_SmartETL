package algoritmos;

import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.OyenteEventos;
import estructuras.Cola;
import estructuras.Pila;
import estructuras.Vertice;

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
        if (grafo == null) {
            throw new IllegalArgumentException("El grafo es obligatorio");
        }
        grafo.reiniciarRecorrido();
        return recorrerSinReiniciar(grafo, origen);
    }

    /** true si destino queda visitado al recorrer desde origen. */
    public boolean existeRuta(Grafo<T> grafo, T origen, T destino) {
        recorrer(grafo, origen);
        Vertice<T> verticeDestino = grafo.buscarVertice(destino);
        return verticeDestino != null && verticeDestino.isVisitado();
    }

    /** Ruta con menos saltos, de origen a destino (los dos incluidos). Sin ruta: lista vacia. */
    public ListaEnlazada<T> rutaMasCorta(Grafo<T> grafo, T origen, T destino) {
        recorrer(grafo, origen);
        ListaEnlazada<T> ruta = new ListaEnlazada<>();
        Vertice<T> actual = grafo.buscarVertice(destino);
        if (actual == null || !actual.isVisitado()) {
            return ruta;
        }

        Pila<T> invertida = new Pila<>();
        while (actual != null) {
            invertida.apilar(actual.getDato());
            actual = actual.getAnterior();
        }
        while (!invertida.estaVacia()) {
            ruta.insertar(invertida.desapilar());
        }
        return ruta;
    }

    /** Vertices a k saltos o menos de origen, sin contar el origen. */
    public ListaEnlazada<T> aKSaltos(Grafo<T> grafo, T origen, int k) {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        if (k < 0) {
            recorrer(grafo, origen);
            return resultado;
        }
        recorrer(grafo, origen);
        for (Vertice<T> vertice : grafo.getVertices()) {
            if (vertice.isVisitado() && vertice.getDistancia() > 0
                    && vertice.getDistancia() <= k) {
                resultado.insertar(vertice.getDato());
            }
        }
        return resultado;
    }

    /** Cantidad de grupos separados. Con la base real deben salir 17. */
    public int contarComponentes(Grafo<T> grafo) {
        if (grafo == null) {
            throw new IllegalArgumentException("El grafo es obligatorio");
        }
        grafo.reiniciarRecorrido();
        int componentes = 0;
        for (Vertice<T> vertice : grafo.getVertices()) {
            if (!vertice.isVisitado()) {
                componentes++;
                recorrerDesde(grafo, vertice);
            }
        }
        return componentes;
    }

    private ListaEnlazada<T> recorrerSinReiniciar(Grafo<T> grafo, T origen) {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        Vertice<T> inicio = grafo.buscarVertice(origen);
        if (inicio == null) {
            return resultado;
        }
        recorrerDesde(grafo, inicio, resultado);
        return resultado;
    }

    private void recorrerDesde(Grafo<T> grafo, Vertice<T> inicio) {
        recorrerDesde(grafo, inicio, new ListaEnlazada<T>());
    }

    private void recorrerDesde(Grafo<T> grafo, Vertice<T> inicio,
            ListaEnlazada<T> resultado) {
        Cola<Vertice<T>> cola = new Cola<>();
        if (inicio.isVisitado()) {
            return;
        }
        inicio.setVisitado(true);
        inicio.setDistancia(0);
        inicio.setAnterior(null);
        cola.encolar(inicio);
        avisar("ENCOLAR", detalle(inicio));

        while (!cola.estaVacia()) {
            Vertice<T> actual = cola.desencolar();
            avisar("VISITAR", detalle(actual));
            resultado.insertar(actual.getDato());

            for (Vertice<T> vecino : actual.getAdyacentes()) {
                if (vecino.isVisitado()) {
                    avisar("VECINO_YA_VISITADO", detalle(vecino));
                    continue;
                }
                vecino.setVisitado(true);
                vecino.setAnterior(actual);
                vecino.setDistancia(actual.getDistancia() + 1);
                cola.encolar(vecino);
                avisar("ENCOLAR_VECINO", detalle(vecino));
            }
        }
    }

    private String detalle(Vertice<T> vertice) {
        return String.valueOf(vertice.getDato());
    }

    private void avisar(String accion, String detalle) {
        if (oyente != null) {
            oyente.evento("BFS", accion, detalle);
        }
    }
}
