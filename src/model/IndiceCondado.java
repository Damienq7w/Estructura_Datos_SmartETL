package model;

import algoritmos.Ordenamiento;
import estructuras.ArbolBST;
import estructuras.ListaEnlazada;
import estructuras.ListaSecuencial;

// un nodo del arbol de condados: el condado y la lista de sus casos.
// el arbol guarda un nodo por condado (unos 3.200), no el millon de registros
public class IndiceCondado implements Comparable<IndiceCondado> {

    private final String fips;
    private final String nombre;
    private final String estado;

    // casos de este condado, en orden de fecha (asi llegan del archivo)
    private final ListaEnlazada<CasoDiario> historial = new ListaEnlazada<>();

    public IndiceCondado(String fips, String nombre, String estado) {
        this.fips = fips;
        this.nombre = nombre;
        this.estado = estado;
    }

    public IndiceCondado(Condado condado) {
        this(condado.getFips(), condado.getNombre(), condado.getEstado());
    }

    // solo el FIPS decide el orden; es texto de 5 digitos, nunca numero
    @Override
    public int compareTo(IndiceCondado otro) {
        return fips.compareTo(otro.fips);
    }

    // arma el arbol balanceado con los condados limpios: se ordenan por
    // FIPS y se insertan por medios
    public static ArbolBST<IndiceCondado> construirArbol(ListaEnlazada<Condado> condados) {
        ListaSecuencial<IndiceCondado> ordenados = new ListaSecuencial<>();
        for (Condado condado : condados) {
            ordenados.insertar(new IndiceCondado(condado));
        }
        // el catalogo ya viene casi ordenado: insercion lo recorre casi una sola vez
        new Ordenamiento().insercion(ordenados, (a, b) -> a.compareTo(b));

        ArbolBST<IndiceCondado> arbol = new ArbolBST<>();
        arbol.construirPorMedios(ordenados);
        return arbol;
    }

    // busca un condado por su FIPS de 5 digitos; null si no esta.
    // las comparaciones quedan en arbol.getComparaciones()
    public static IndiceCondado buscar(ArbolBST<IndiceCondado> arbol, String fips) {
        if (fips == null) {
            return null;
        }
        return arbol.buscar(new IndiceCondado(fips, "", ""));
    }

    // agrega cada caso valido al historial de su condado. Los FIPS que no
    // estan en el catalogo se agregan como condados nuevos.
    // devuelve cuantos condados nuevos se agregaron
    public static int llenarHistoriales(ArbolBST<IndiceCondado> arbol, ListaEnlazada<CasoDiario> casos) {
        int nuevos = 0;
        for (CasoDiario caso : casos) {
            IndiceCondado indice = buscar(arbol, caso.getFips());
            if (indice == null) {
                indice = new IndiceCondado(caso.getFips(), caso.getCondado(), caso.getEstado());
                arbol.insertar(indice);
                nuevos++;
            }
            indice.historial.insertar(caso);
        }
        return nuevos;
    }

    // los condados nuevos son casi todos mayores que el ultimo del catalogo:
    // cuelgan a la derecha y desbalancean el arbol. Se rearma por medios
    // con su inOrden, que ya sale ordenado
    public static void rebalancear(ArbolBST<IndiceCondado> arbol) {
        ListaSecuencial<IndiceCondado> ordenados = new ListaSecuencial<>();
        for (IndiceCondado indice : arbol.inOrden()) {
            ordenados.insertar(indice);
        }
        arbol.construirPorMedios(ordenados);
    }

    private static final int TOP = 5;

    // datos del resultado limpio para el reporte de la IA: rango de fechas,
    // condados con casos, y los 5 condados y estados con mas casos.
    // los casos son acumulados: el ultimo del historial es el total del condado
    public static void llenarResumen(ArbolBST<IndiceCondado> arbol, ResumenETL resumen) {
        ListaSecuencial<IndiceCondado> conCasos = new ListaSecuencial<>();
        ListaSecuencial<TotalEstado> estados = new ListaSecuencial<>();
        String minima = null;
        String maxima = null;

        for (IndiceCondado indice : arbol.inOrden()) {
            if (indice.historial.estaVacia()) {
                continue;
            }
            conCasos.insertar(indice);
            CasoDiario ultimo = indice.historial.ultimo();
            sumarEstado(estados, ultimo.getEstado(), ultimo.getCasos());

            String primera = indice.historial.obtener(0).getFecha();
            if (minima == null || primera.compareTo(minima) < 0) minima = primera;
            if (maxima == null || ultimo.getFecha().compareTo(maxima) > 0) maxima = ultimo.getFecha();
        }

        resumen.setRangoFechas(minima, maxima);
        resumen.setCondadosConCasos(conCasos.tamanio());

        Ordenamiento ordenamiento = new Ordenamiento();
        ordenamiento.insercion(conCasos, (a, b) -> Integer.compare(
                b.historial.ultimo().getCasos(), a.historial.ultimo().getCasos()));
        for (int i = 0; i < conCasos.tamanio() && i < TOP; i++) {
            IndiceCondado indice = conCasos.obtener(i);
            CasoDiario ultimo = indice.historial.ultimo();
            resumen.getCondadosConMasCasos().insertar(ultimo.getCondado() + ", "
                    + ultimo.getEstado() + ": " + ultimo.getCasos() + " casos");
        }

        ordenamiento.insercion(estados, (a, b) -> Long.compare(b.casos, a.casos));
        for (int i = 0; i < estados.tamanio() && i < TOP; i++) {
            resumen.getEstadosConMasCasos().insertar(
                    estados.obtener(i).estado + ": " + estados.obtener(i).casos + " casos");
        }
    }

    // sin HashMap: los estados son pocos (unos 55), se busca en la lista
    private static void sumarEstado(ListaSecuencial<TotalEstado> estados, String estado, int casos) {
        for (TotalEstado total : estados) {
            if (total.estado.equals(estado)) {
                total.casos += casos;
                return;
            }
        }
        estados.insertar(new TotalEstado(estado, casos));
    }

    private static class TotalEstado {
        private final String estado;
        private long casos;

        private TotalEstado(String estado, long casos) {
            this.estado = estado;
            this.casos = casos;
        }
    }

    public String getFips() { return fips; }
    public String getNombre() { return nombre; }
    public String getEstado() { return estado; }
    public ListaEnlazada<CasoDiario> getHistorial() { return historial; }

    @Override
    public String toString() {
        return fips + " | " + nombre + " | " + estado + " | " + historial.tamanio() + " casos";
    }
}
