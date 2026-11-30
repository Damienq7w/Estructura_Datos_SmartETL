package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

// el tren completo: cabeza, cola y tamaño
public class ListaEnlazada<T> implements Iterable<T> {

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamanio;
    private OyenteEventos oyente;

    public ListaEnlazada() {
        this(null);
    }

    /** Crea una lista que avisa sus pasos al oyente, si se proporciona. */
    public ListaEnlazada(OyenteEventos oyente) {
        this.oyente = oyente;
    }

    public void setOyente(OyenteEventos oyente) {
        this.oyente = oyente;
    }

    // agrega al final usando la cola, sin recorrer nada
    public void insertar(T dato) {
        avisarInsercion(dato);
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamanio++;
        avisarEnlace("dato", dato);
    }

    // agrega antes de la cabeza
    public void insertarAlInicio(T dato) {
        avisarInsercion(dato);
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setSiguiente(cabeza);
            cabeza = nuevo;
        }
        tamanio++;
        avisarEnlace("dato", dato);
    }

    // camina desde la cabeza hasta la posicion pedida
    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < posicion; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    // busca el dato, lo desengancha y reconecta cabeza/cola si hace falta
    public boolean eliminar(T dato) {
        Nodo<T> actual = cabeza;
        Nodo<T> anterior = null;
        while (actual != null) {
            if (oyente != null) {
                oyente.evento("LISTA_ENLAZADA", "COMPARAR",
                        "buscado=" + dato + ", actual=" + actual.getDato());
            }
            if (actual.getDato().equals(dato)) {
                if (anterior == null) {
                    cabeza = actual.getSiguiente();
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                }
                if (actual == cola) {
                    cola = anterior;
                }
                tamanio--;
                avisarEnlace("eliminado", dato);
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    public int tamanio() { return tamanio; }
    
    /**
 * Devuelve el ultimo dato en O(1), gracias a la referencia cola.
 * Si la lista esta vacia, devuelve null.
 */
public T ultimo() {
    return cola == null ? null : cola.getDato();
}

    public boolean estaVacia() { return tamanio == 0; }

    private void avisarInsercion(T dato) {
        if (oyente != null) {
            oyente.evento("LISTA_ENLAZADA", "INSERTAR", "dato=" + dato);
        }
    }

    private void avisarEnlace(String campo, T dato) {
        if (oyente != null) {
            oyente.evento("LISTA_ENLAZADA", "ENLAZAR",
                    campo + "=" + dato + ", tamanio=" + tamanio);
        }
    }

    // imprime solo los primeros n, no toda la lista
    public void mostrar(int n) {
        int contador = 0;
        for (T dato : this) {
            if (contador >= n) break;
            System.out.println(dato);
            contador++;
        }
    }

    // permite recorrer la lista con for-each
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cabeza;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                T dato = actual.getDato();
                actual = actual.getSiguiente();
                return dato;
            }
        };
    }
}
