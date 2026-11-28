import java.nio.file.Files;

import algoritmos.Busqueda;
import estructuras.ArbolBST;
import estructuras.Cola;
import estructuras.ListaEnlazada;
import etl.EjecutorETL;
import etl.Extract;
import etl.Transform;
import model.CasoDiario;
import model.Condado;
import model.IndiceCondado;
import model.RegistroCrudo;
import model.ResumenETL;

// usa data/pruebas/condados_prueba.csv: 9 filas, 8 condados validos,
// dos de ellos con FIPS de 4 digitos (1001 y 1021)
public class PruebaIndiceCondado {

    private static int pruebasOk = 0;
    private static int pruebasFalla = 0;

    public static void main(String[] args) throws Exception {
        Cola<RegistroCrudo> cola = new Cola<>();
        new Extract().encolarCondados("data/pruebas/condados_prueba.csv", cola);
        Transform transform = new Transform();
        transform.transformarCondados(cola);
        ListaEnlazada<Condado> limpios = transform.getCondadosValidos();

        ArbolBST<IndiceCondado> arbol = IndiceCondado.construirArbol(limpios);

        reportar("Un nodo por condado valido",
                arbol.tamanio() == 8 && arbol.contarNodos() == 8,
                "se esperaban 8 nodos y hay " + arbol.tamanio());

        boolean todos = true;
        for (Condado condado : limpios) {
            IndiceCondado encontrado = IndiceCondado.buscar(arbol, condado.getFips());
            todos = todos && encontrado != null
                    && encontrado.getNombre().equals(condado.getNombre())
                    && encontrado.getEstado().equals(condado.getEstado());
        }
        reportar("Cada condado se encuentra", todos,
                "todos los condados limpios deberian estar en el arbol con su nombre y estado");

        IndiceCondado autauga = IndiceCondado.buscar(arbol, "01001");
        IndiceCondado chilton = IndiceCondado.buscar(arbol, "01021");
        reportar("FIPS de 4 digitos se encuentran con 5",
                autauga != null && autauga.getNombre().equals("Autauga County")
                        && chilton != null && chilton.getNombre().equals("Chilton County")
                        && IndiceCondado.buscar(arbol, "1001") == null,
                "01001 y 01021 deberian encontrarse, y 1001 (sin cero) no");

        reportar("Lo que no esta devuelve null",
                IndiceCondado.buscar(arbol, "01000") == null      // ALABAMA: no es condado
                        && IndiceCondado.buscar(arbol, "99999") == null
                        && IndiceCondado.buscar(arbol, null) == null,
                "el estado rechazado, un FIPS inexistente y null deberian dar null");

        // 8 nodos por medios caben en 4 niveles; insertados en orden serian 8
        reportar("Arbol balanceado", arbol.altura() == 4,
                "altura esperada 4, obtenida " + arbol.altura());

        String anterior = "";
        boolean ordenado = true;
        for (IndiceCondado indice : arbol.inOrden()) {
            ordenado = ordenado && indice.getFips().compareTo(anterior) > 0;
            anterior = indice.getFips();
        }
        reportar("InOrden sale ordenado por FIPS", ordenado,
                "el recorrido inOrden deberia dar los FIPS de menor a mayor");

        reportar("Historial vacio al crear", autauga != null && autauga.getHistorial().estaVacia(),
                "el historial se llena despues, al transformar los casos");

        ArbolBST<IndiceCondado> vacio = IndiceCondado.construirArbol(new ListaEnlazada<>());
        reportar("Lista vacia da arbol vacio",
                vacio.estaVacio() && IndiceCondado.buscar(vacio, "01001") == null,
                "sin condados el arbol deberia quedar vacio");

        probarHistorialesYResumen();

        System.out.println();
        System.out.println("Pruebas OK: " + pruebasOk);
        System.out.println("Pruebas con FALLA: " + pruebasFalla);
    }

    // ETL completo con data/pruebas: 35 casos validos de 5 condados, 7 dias cada uno
    // (2021-03-01 a 2021-03-07). Los numeros esperados salen de data/pruebas/LEEME.md
    private static void probarHistorialesYResumen() throws Exception {
        EjecutorETL etl = new EjecutorETL("data/pruebas/casos_prueba.csv",
                "data/pruebas/condados_prueba.csv", "data/pruebas/vecindad_prueba.tsv",
                Files.createTempDirectory("prueba-indice").toString());
        etl.extraer();
        etl.transformar();
        ArbolBST<IndiceCondado> arbol = etl.getArbol();

        IndiceCondado autauga = IndiceCondado.buscar(arbol, "01001");
        IndiceCondado montgomery = IndiceCondado.buscar(arbol, "01101");
        reportar("Historiales llenos y en orden de fecha",
                etl.getCondadosFueraDeCatalogo() == 0 && arbol.tamanio() == 8
                        && autauga.getHistorial().tamanio() == 7
                        && autauga.getHistorial().obtener(0).getFecha().equals("2021-03-01")
                        && autauga.getHistorial().ultimo().getFecha().equals("2021-03-07")
                        && montgomery.getHistorial().estaVacia(),
                "Autauga deberia tener 7 casos del 01 al 07 y Montgomery ninguno (todos rechazados)");

        // un FIPS que no esta en el catalogo entra como condado nuevo
        ListaEnlazada<CasoDiario> extra = new ListaEnlazada<>();
        extra.insertar(new CasoDiario("2021-03-07", "Sin catalogo", "Texas", "99001", 5, 0));
        int nuevos = IndiceCondado.llenarHistoriales(arbol, extra);
        IndiceCondado.rebalancear(arbol);
        IndiceCondado nuevo = IndiceCondado.buscar(arbol, "99001");
        reportar("FIPS fuera de catalogo se agrega y se rebalancea",
                nuevos == 1 && nuevo != null && nuevo.getHistorial().tamanio() == 1
                        && arbol.tamanio() == 9 && arbol.altura() == 4,
                "deberia quedar un nodo mas, con su caso, y el arbol en 4 niveles");

        Busqueda busqueda = new Busqueda();
        CasoDiario enLista = busqueda.porFipsYFecha(etl.getCasosValidos(), "15003", "2021-03-07");
        int comparacionesLista = busqueda.getComparaciones();
        CasoDiario enArbol = busqueda.porFipsYFechaEnArbol(arbol, "15003", "2021-03-07");
        int comparacionesArbol = busqueda.getComparaciones();
        reportar("Busqueda comparada: mismo registro, menos comparaciones en el arbol",
                enLista != null && enLista == enArbol && enArbol.getCasos() == 277
                        && comparacionesArbol < comparacionesLista,
                "lista: " + comparacionesLista + " comparaciones, arbol: " + comparacionesArbol);

        reportar("Busqueda comparada: lo que no existe da null en los dos",
                busqueda.porFipsYFechaEnArbol(arbol, "15003", "2020-01-01") == null
                        && busqueda.porFipsYFechaEnArbol(arbol, "88888", "2021-03-07") == null
                        && busqueda.porFipsYFechaEnArbol(arbol, null, "2021-03-07") == null
                        && busqueda.porFipsYFecha(etl.getCasosValidos(), "88888", "2021-03-07") == null,
                "una fecha o un FIPS que no estan deberian dar null");

        ResumenETL r = etl.getResumen();
        reportar("Resumen: fechas y condados con casos",
                r.getFechaMinima().equals("2021-03-01") && r.getFechaMaxima().equals("2021-03-07")
                        && r.getCondadosConCasos() == 5,
                "fechas " + r.getFechaMinima() + " a " + r.getFechaMaxima()
                        + ", condados con casos " + r.getCondadosConCasos());

        // ranking del 2021-03-07 segun el LEEME: Honolulu 277, Autauga 149,
        // Elmore 129, Chilton 109, Adjuntas 79. Alabama = 149 + 129 + 109 = 387
        reportar("Resumen: top de condados y de estados",
                r.getCondadosConMasCasos().tamanio() == 5
                        && r.getCondadosConMasCasos().obtener(0).equals("Honolulu, Hawaii: 277 casos")
                        && r.getCondadosConMasCasos().obtener(4).equals("Adjuntas, Puerto Rico: 79 casos")
                        && r.getEstadosConMasCasos().tamanio() == 3
                        && r.getEstadosConMasCasos().obtener(0).equals("Alabama: 387 casos")
                        && r.getEstadosConMasCasos().obtener(1).equals("Hawaii: 277 casos"),
                "condados: " + texto(r.getCondadosConMasCasos()) + " | estados: "
                        + texto(r.getEstadosConMasCasos()));
    }

    private static String texto(ListaEnlazada<String> lista) {
        StringBuilder sb = new StringBuilder();
        for (String linea : lista) {
            sb.append(linea).append("; ");
        }
        return sb.toString();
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
}
