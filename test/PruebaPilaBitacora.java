import estructuras.Pila;
import ia.Bitacora;
import ia.Evento;
import ia.GeneradorFlujograma;

/** Comprueba los avisos de Pila y deja su flujograma reproducible. */
public class PruebaPilaBitacora {

    public static void main(String[] args) throws Exception {
        Bitacora bitacora = nuevaBitacora();
        Pila<String> pila = new Pila<>(bitacora);
        pila.apilar("error 10");
        pila.apilar("error 20");
        pila.desapilar();

        comprobar("Tres eventos de pila", bitacora.tamanio() == 3);
        comprobar("Acciones APILAR, APILAR, DESAPILAR",
                accion(bitacora, 0, "APILAR") && accion(bitacora, 1, "APILAR")
                        && accion(bitacora, 2, "DESAPILAR"));
        comprobar("El evento incluye dato y tamanio",
                bitacora.eventos().obtener(2).getDetalle().contains("dato=error 20")
                        && bitacora.eventos().obtener(2).getDetalle().contains("tamanio=1"));

        guardar("pila.md", "Flujograma de la pila", bitacora,
                "Ejecucion real de apilar dos errores y desapilar el ultimo.");
    }

    static Bitacora nuevaBitacora() {
        Bitacora bitacora = new Bitacora(100);
        bitacora.activar();
        return bitacora;
    }

    static void guardar(String archivo, String titulo, Bitacora bitacora, String explicacion)
            throws Exception {
        GeneradorFlujograma generador = new GeneradorFlujograma();
        generador.guardarMarkdown(archivo, titulo, "Prueba automatizada con bitacora activa",
                generador.generar(bitacora.tablaTransiciones()), explicacion);
        System.out.println("Generado output/diagramas/" + archivo);
    }

    private static boolean accion(Bitacora bitacora, int posicion, String esperada) {
        Evento evento = bitacora.eventos().obtener(posicion);
        return esperada.equals(evento.getAccion());
    }

    private static void comprobar(String nombre, boolean condicion) {
        if (!condicion) {
            throw new AssertionError(nombre);
        }
        System.out.println("OK - " + nombre);
    }
}
