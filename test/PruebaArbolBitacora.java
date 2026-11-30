import estructuras.ArbolBST;
import estructuras.Cola;
import estructuras.ListaSecuencial;
import ia.Bitacora;
import ia.Evento;
import ia.GeneradorFlujograma;
import etl.Extract;
import etl.Transform;
import model.Condado;
import model.RegistroCrudo;

import java.io.File;

public class PruebaArbolBitacora {

    private static int pruebasOk = 0;
    private static int pruebasFalla = 0;

    public static void main(String[] args) throws Exception {
        probarBuscarExistente();
        probarBuscarNoEncontrado();
        probarInsertarNuevo();
        probarInsertarRepetido();
        probarSinOyente();
        probarOyenteNullNoAvisa();
        probarFlujogramaReal();

        System.out.println();
        System.out.println("Pruebas OK: " + pruebasOk);
        System.out.println("Pruebas con FALLA: " + pruebasFalla);
    }

    private static void reportar(String nombrePrueba, boolean condicion, String motivoSiFalla) {
        if (condicion) {
            System.out.println(nombrePrueba + ": OK");
            pruebasOk++;
        } else {
            System.out.println(nombrePrueba + ": FALLA - " + motivoSiFalla);
            pruebasFalla++;
        }
    }

    // acciones de la bitacora separadas por coma
    private static String acciones(Bitacora bitacora) {
        StringBuilder sb = new StringBuilder();
        for (Evento e : bitacora.eventos()) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(e.getAccion());
        }
        return sb.toString();
    }

    private static ArbolBST<Integer> arbolDeEjemplo() {
        ArbolBST<Integer> arbol = new ArbolBST<>();
        int[] claves = { 50, 30, 70, 20, 40, 60, 80 };
        for (int clave : claves) {
            arbol.insertar(clave);
        }
        return arbol;
    }

    private static Bitacora bitacoraActiva() {
        Bitacora b = new Bitacora(100000);
        b.activar();
        return b;
    }

    private static void probarBuscarExistente() {
        ArbolBST<Integer> arbol = arbolDeEjemplo();
        Bitacora b = bitacoraActiva();
        arbol.setOyente(b);
        Integer r = arbol.buscar(40);
        String esperado = "COMPARAR,IR_IZQUIERDA,COMPARAR,IR_DERECHA,COMPARAR,ENCONTRADO";
        reportar("Buscar 40 avisa la secuencia exacta",
                r != null && r == 40 && esperado.equals(acciones(b)),
                "secuencia obtenida: " + acciones(b));
    }

    private static void probarBuscarNoEncontrado() {
        ArbolBST<Integer> arbol = arbolDeEjemplo();
        Bitacora b = bitacoraActiva();
        arbol.setOyente(b);
        Integer r = arbol.buscar(65);
        String esperado = "COMPARAR,IR_DERECHA,COMPARAR,IR_IZQUIERDA,COMPARAR,IR_DERECHA,NO_ENCONTRADO";
        reportar("Buscar 65 (no existe) termina en NO_ENCONTRADO",
                r == null && esperado.equals(acciones(b)),
                "secuencia obtenida: " + acciones(b));
    }

    private static void probarInsertarNuevo() {
        ArbolBST<Integer> arbol = arbolDeEjemplo();
        Bitacora b = bitacoraActiva();
        arbol.setOyente(b);
        boolean ok = arbol.insertar(65);
        String esperado = "COMPARAR,IR_DERECHA,COMPARAR,IR_IZQUIERDA,COMPARAR,IR_DERECHA,INSERTAR";
        reportar("Insertar 65 nuevo avisa INSERTAR",
                ok && arbol.tamanio() == 8 && esperado.equals(acciones(b)),
                "secuencia obtenida: " + acciones(b));

        ArbolBST<Integer> vacio = new ArbolBST<>();
        Bitacora b2 = bitacoraActiva();
        vacio.setOyente(b2);
        vacio.insertar(5);
        reportar("Insertar la raiz avisa solo INSERTAR",
                "INSERTAR".equals(acciones(b2)), "secuencia obtenida: " + acciones(b2));
    }

    private static void probarInsertarRepetido() {
        ArbolBST<Integer> arbol = arbolDeEjemplo();
        Bitacora b = bitacoraActiva();
        arbol.setOyente(b);
        boolean ok = arbol.insertar(60);
        String esperado = "COMPARAR,IR_DERECHA,COMPARAR,IR_IZQUIERDA,COMPARAR,REPETIDO";
        reportar("Insertar 60 repetido avisa REPETIDO",
                !ok && arbol.tamanio() == 7 && esperado.equals(acciones(b)),
                "secuencia obtenida: " + acciones(b));
    }

    private static void probarSinOyente() {
        ArbolBST<Integer> arbol = arbolDeEjemplo();
        reportar("Sin oyente todo funciona igual",
                arbol.buscar(40) != null && arbol.getComparaciones() == 3
                        && arbol.buscar(99) == null
                        && !arbol.insertar(40) && arbol.insertar(99)
                        && arbol.tamanio() == 8,
                "el arbol sin oyente cambio su comportamiento");
    }

    private static void probarOyenteNullNoAvisa() {
        ArbolBST<Integer> arbol = new ArbolBST<>(null);
        arbol.setOyente(null);
        arbol.insertar(1);
        reportar("Oyente null no avisa ni falla",
                arbol.buscar(1) != null && arbol.tamanio() == 1,
                "fallo con oyente null");
    }

    // arbol real de condados: genera output/diagramas/bst.md
    private static void probarFlujogramaReal() throws Exception {
        String ruta = "data/condados.csv";
        if (!new File(ruta).exists()) {
            System.out.println("Flujograma real: OMITIDA - no existe " + ruta);
            return;
        }

        Cola<RegistroCrudo> cola = new Cola<>();
        new Extract().encolarCondados(ruta, cola);
        Transform transform = new Transform();
        transform.transformarCondados(cola);

        ListaSecuencial<Condado> ordenados = new ListaSecuencial<>();
        boolean ordenado = true;
        Condado anterior = null;
        for (Condado c : transform.getCondadosValidos()) {
            if (anterior != null && anterior.compareTo(c) >= 0) {
                ordenado = false;
            }
            ordenados.insertar(c);
            anterior = c;
        }

        ArbolBST<Condado> arbol = new ArbolBST<>();
        arbol.construirPorMedios(ordenados);
        int nodos = arbol.tamanio();
        int altura = arbol.altura();

        Bitacora b = bitacoraActiva();
        arbol.setOyente(b);   // despues de construir: solo se ven las busquedas
        Condado c1 = arbol.buscar(new Condado("01001", null, null));
        Condado c2 = arbol.buscar(new Condado("56045", null, null));
        Condado c3 = arbol.buscar(new Condado("99999", null, null));

        reportar("Condados reales: validos ya en orden de FIPS", ordenado,
                "los condados validos no vienen ordenados por FIPS");
        reportar("Condados reales: busquedas 01001, 56045 y 99999",
                c1 != null && c2 != null && c3 == null && b.tamanio() > 0,
                "resultados inesperados: " + c1 + " / " + c2 + " / " + c3);

        GeneradorFlujograma gen = new GeneradorFlujograma();
        String mermaid = gen.generar(b.tablaTransiciones());
        String explicacion = "## Que muestra\n\n"
                + "Este diagrama sale de una ejecucion real: se construyo el arbol con los "
                + nodos + " condados de data/condados.csv (por medios, altura " + altura
                + ") y despues se encendio la bitacora para buscar tres FIPS: 01001 "
                + "(existe), 56045 (existe) y 99999 (no existe). Cada flecha indica cuantas "
                + "veces se paso de una accion a la siguiente en esas tres busquedas.\n\n"
                + "Los rombos son decisiones: despues de COMPARAR el arbol puede ir a la "
                + "izquierda o a la derecha, o terminar con ENCONTRADO o NO_ENCONTRADO, "
                + "segun la clave buscada sea menor, mayor o igual a la del nodo.";
        gen.guardarMarkdown("bst.md", "Flujograma de busqueda en el arbol BST de condados",
                "Ejecucion real de ArbolBST (3 busquedas sobre " + nodos + " condados)",
                mermaid, explicacion);

        System.out.println("Nodos=" + nodos + " altura=" + altura + " eventos=" + b.tamanio());
        reportar("Condados reales: arbol de 3143 nodos y altura 12",
                nodos == 3143 && altura == 12, "nodos=" + nodos + " altura=" + altura);
    }
}
