import estructuras.ListaEnlazada;
import ia.Bitacora;
import ia.Evento;

/** Comprueba los avisos de ListaEnlazada y deja su flujograma reproducible. */
public class PruebaListaBitacora {

    public static void main(String[] args) throws Exception {
        probarSinOyente();
        Bitacora bitacora = PruebaPilaBitacora.nuevaBitacora();
        ListaEnlazada<String> lista = new ListaEnlazada<>(bitacora);
        lista.insertar("Autauga");
        lista.insertar("Chilton");
        lista.eliminar("Chilton");

        comprobar("La lista conserva su resultado", lista.tamanio() == 1
                && "Autauga".equals(lista.ultimo()));
        comprobar("Registra INSERTAR", existe(bitacora, "INSERTAR"));
        comprobar("Registra COMPARAR", existe(bitacora, "COMPARAR"));
        comprobar("Registra ENLAZAR", existe(bitacora, "ENLAZAR"));

        PruebaPilaBitacora.guardar("lista.md", "Flujograma de la lista enlazada", bitacora,
                "Ejecucion real de insertar, comparar, eliminar y enlazar nodos.");
    }

    private static void probarSinOyente() {
        Object dato = new Object() {
            @Override
            public String toString() {
                throw new AssertionError("La lista no debe formatear datos sin oyente");
            }
        };
        ListaEnlazada<Object> lista = new ListaEnlazada<>();
        lista.insertar(dato);
        lista.insertarAlInicio(dato);
        comprobar("Sin oyente, los datos se manipulan sin formatearlos",
                lista.eliminar(dato) && lista.ultimo() == dato && lista.tamanio() == 1);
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
