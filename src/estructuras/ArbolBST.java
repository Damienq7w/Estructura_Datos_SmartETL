package estructuras;

// arbol binario de busqueda: en cada nodo, los menores van a la izquierda
// y los mayores a la derecha. Solo se usa compareTo para decidir.
public class ArbolBST<T extends Comparable<T>> {

    private NodoArbol<T> raiz;
    private int cantidad;

    // comparaciones hechas en la ultima busqueda
    private int comparaciones;

    // opcional: si es null el arbol no avisa nada
    private OyenteEventos oyente;

    public ArbolBST() {
        this(null);
    }

    public ArbolBST(OyenteEventos oyente) {
        this.oyente = oyente;
    }

    public void setOyente(OyenteEventos oyente) {
        this.oyente = oyente;
    }

    private void avisar(String accion, String detalle) {
        if (oyente != null) {
            oyente.evento("BST", accion, detalle);
        }
    }

    // baja desde la raiz hasta encontrar un lugar vacio.
    // si la clave ya existe no la repite y devuelve false
    public boolean insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("No se puede insertar un dato nulo");
        }

        NodoArbol<T> nuevo = new NodoArbol<>(dato);
        if (raiz == null) {
            raiz = nuevo;
            cantidad++;
            avisar("INSERTAR", "clave=" + dato + " (raiz)");
            return true;
        }

        NodoArbol<T> actual = raiz;
        while (true) {
            int resultado = dato.compareTo(actual.getDato());
            avisar("COMPARAR", "clave=" + dato + ", nodo=" + actual.getDato());

            if (resultado == 0) {
                avisar("REPETIDO", "clave=" + dato);
                return false;
            }

            if (resultado < 0) {
                avisar("IR_IZQUIERDA", "clave=" + dato + " < nodo=" + actual.getDato());
                if (actual.getIzquierdo() == null) {
                    actual.setIzquierdo(nuevo);
                    cantidad++;
                    avisar("INSERTAR", "clave=" + dato + ", hijo izquierdo de " + actual.getDato());
                    return true;
                }
                actual = actual.getIzquierdo();
            } else {
                avisar("IR_DERECHA", "clave=" + dato + " > nodo=" + actual.getDato());
                if (actual.getDerecho() == null) {
                    actual.setDerecho(nuevo);
                    cantidad++;
                    avisar("INSERTAR", "clave=" + dato + ", hijo derecho de " + actual.getDato());
                    return true;
                }
                actual = actual.getDerecho();
            }
        }
    }

    // devuelve el dato guardado en el arbol, o null si no esta.
    // en cada nodo descarta una rama completa
    public T buscar(T dato) {
        comparaciones = 0;
        if (dato == null) {
            return null;
        }

        NodoArbol<T> actual = raiz;
        while (actual != null) {
            comparaciones++;
            int resultado = dato.compareTo(actual.getDato());
            avisar("COMPARAR", "clave=" + dato + ", nodo=" + actual.getDato());

            if (resultado == 0) {
                avisar("ENCONTRADO", "clave=" + dato + ", comparaciones=" + comparaciones);
                return actual.getDato();
            }
            if (resultado < 0) {
                avisar("IR_IZQUIERDA", "clave=" + dato + " < nodo=" + actual.getDato());
                actual = actual.getIzquierdo();
            } else {
                avisar("IR_DERECHA", "clave=" + dato + " > nodo=" + actual.getDato());
                actual = actual.getDerecho();
            }
        }
        avisar("NO_ENCONTRADO", "clave=" + dato + ", comparaciones=" + comparaciones);
        return null;
    }

    // cuenta recorriendo el arbol, para poder contrastarlo con tamanio().
    // usa una pila hecha con Nodo en lugar de recursion, porque un arbol
    // construido con datos ordenados puede tener miles de niveles
    public int contarNodos() {
        int total = 0;
        Nodo<NodoArbol<T>> pendientes = null;

        if (raiz != null) {
            pendientes = new Nodo<>(raiz);
        }

        while (pendientes != null) {
            NodoArbol<T> actual = pendientes.getDato();
            pendientes = pendientes.getSiguiente();
            total++;

            if (actual.getIzquierdo() != null) {
                Nodo<NodoArbol<T>> nuevo = new Nodo<>(actual.getIzquierdo());
                nuevo.setSiguiente(pendientes);
                pendientes = nuevo;
            }
            if (actual.getDerecho() != null) {
                Nodo<NodoArbol<T>> nuevo = new Nodo<>(actual.getDerecho());
                nuevo.setSiguiente(pendientes);
                pendientes = nuevo;
            }
        }
        return total;
    }

    // izquierda, nodo, derecha: en un arbol de busqueda sale ordenado de menor a mayor
    public ListaEnlazada<T> inOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        inOrden(raiz, resultado);
        return resultado;
    }

    private void inOrden(NodoArbol<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        inOrden(nodo.getIzquierdo(), resultado);
        resultado.insertar(nodo.getDato());
        inOrden(nodo.getDerecho(), resultado);
    }

    // nodo, izquierda, derecha: la raiz sale primero
    public ListaEnlazada<T> preOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        preOrden(raiz, resultado);
        return resultado;
    }

    private void preOrden(NodoArbol<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        resultado.insertar(nodo.getDato());
        preOrden(nodo.getIzquierdo(), resultado);
        preOrden(nodo.getDerecho(), resultado);
    }

    // izquierda, derecha, nodo: la raiz sale al final
    public ListaEnlazada<T> postOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        postOrden(raiz, resultado);
        return resultado;
    }

    private void postOrden(NodoArbol<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        postOrden(nodo.getIzquierdo(), resultado);
        postOrden(nodo.getDerecho(), resultado);
        resultado.insertar(nodo.getDato());
    }

    // cantidad de niveles: arbol vacio = 0, un solo nodo = 1
    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoArbol<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        int izquierda = altura(nodo.getIzquierdo());
        int derecha = altura(nodo.getDerecho());
        return 1 + Math.max(izquierda, derecha);
    }

    // reconstruye el arbol a partir de una lista YA ORDENADA de menor a mayor.
    // inserta primero el elemento del medio y repite con cada mitad, asi el
    // arbol queda balanceado en lugar de quedar como una lista
    public void construirPorMedios(ListaSecuencial<T> ordenados) {
        vaciar();
        insertarMedios(ordenados, 0, ordenados.tamanio() - 1);
    }

    private void insertarMedios(ListaSecuencial<T> ordenados, int desde, int hasta) {
        if (desde > hasta) {
            return;
        }
        int medio = desde + (hasta - desde) / 2;
        insertar(ordenados.obtener(medio));
        insertarMedios(ordenados, desde, medio - 1);
        insertarMedios(ordenados, medio + 1, hasta);
    }

    // quita el dato del arbol; devuelve false si no estaba.
    // tres casos: hoja, un solo hijo y dos hijos
    public boolean eliminar(T dato) {
        if (dato == null) {
            return false;
        }

        // buscar el nodo y recordar a su padre
        NodoArbol<T> padre = null;
        NodoArbol<T> actual = raiz;
        while (actual != null) {
            int resultado = dato.compareTo(actual.getDato());
            if (resultado == 0) {
                break;
            }
            padre = actual;
            if (resultado < 0) {
                actual = actual.getIzquierdo();
            } else {
                actual = actual.getDerecho();
            }
        }
        if (actual == null) {
            return false;
        }

        // caso 3, dos hijos: se copia el sucesor (el menor del subarbol
        // derecho) y el nodo que se quita pasa a ser el sucesor, que
        // nunca tiene hijo izquierdo: queda un caso 1 o 2
        if (actual.getIzquierdo() != null && actual.getDerecho() != null) {
            NodoArbol<T> padreSucesor = actual;
            NodoArbol<T> sucesor = actual.getDerecho();
            while (sucesor.getIzquierdo() != null) {
                padreSucesor = sucesor;
                sucesor = sucesor.getIzquierdo();
            }
            actual.setDato(sucesor.getDato());
            padre = padreSucesor;
            actual = sucesor;
        }

        // casos 1 y 2: el unico hijo (o null si es hoja) sube a su lugar
        NodoArbol<T> hijo = actual.getIzquierdo() != null
                ? actual.getIzquierdo() : actual.getDerecho();
        if (padre == null) {
            raiz = hijo;
        } else if (padre.getIzquierdo() == actual) {
            padre.setIzquierdo(hijo);
        } else {
            padre.setDerecho(hijo);
        }
        cantidad--;
        return true;
    }

    public void vaciar() {
        raiz = null;
        cantidad = 0;
        comparaciones = 0;
    }

    // contador interno: se actualiza al insertar, no recorre nada
    public int tamanio() { return cantidad; }

    public boolean estaVacio() { return raiz == null; }

    // solo para dibujar el arbol en la interfaz (LienzoArbol); no modificarlo desde fuera
    public NodoArbol<T> getRaiz() { return raiz; }

    public int getComparaciones() { return comparaciones; }
}
