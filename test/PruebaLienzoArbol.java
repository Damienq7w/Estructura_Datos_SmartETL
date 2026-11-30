import estructuras.ArbolBST;
import gui.Componentes;
import gui.LienzoArbol;
import model.IndiceCondado;

// Lo que dibuja la pestana Arbol, con data/pruebas y sin abrir ventanas.
public class PruebaLienzoArbol {

    private static int ok = 0;
    private static int falla = 0;

    public static void main(String[] args) throws Exception {
        ArbolBST<IndiceCondado> arbol = Componentes.estadoDePrueba().getEtl().getArbol();
        String raiz = arbol.getRaiz().getDato().getFips();

        LienzoArbol.Vista general = LienzoArbol.general(arbol);
        int esperados = Math.min(arbol.tamanio(), (1 << LienzoArbol.NIVELES_GENERAL) - 1);
        reportar("General: empieza en la raiz", general.fips[0].equals(raiz) && general.nivel[0] == 0, "");
        reportar("General: hasta " + LienzoArbol.NIVELES_GENERAL + " niveles",
                general.nodos() <= esperados && general.nodos() > 0, general.nodos() + " nodos");
        reportar("General: hijos ordenados como BST", hijosOrdenados(general), "");

        String fips = general.fips[general.nodos() - 1]; // un nodo profundo
        LienzoArbol.Vista encontrado = LienzoArbol.busqueda(arbol, fips);
        IndiceCondado.buscar(arbol, fips);
        int comparaciones = arbol.getComparaciones();
        reportar("Busqueda: tantos pasos como comparaciones",
                encontrado.encontrado && encontrado.largoCamino == comparaciones,
                encontrado.largoCamino + " vs " + comparaciones);
        reportar("Busqueda: va de la raiz al buscado",
                encontrado.fips[0].equals(raiz) && encontrado.fips[ultimoPaso(encontrado)].equals(fips), "");
        reportar("Busqueda: hijos ordenados como BST", hijosOrdenados(encontrado), "");

        LienzoArbol.Vista falta = LienzoArbol.busqueda(arbol, "99999");
        IndiceCondado.buscar(arbol, "99999");
        reportar("FIPS que no existe: camino completo y hueco",
                !falta.encontrado && falta.largoCamino == arbol.getComparaciones() && falta.ladoVacio != 0,
                falta.largoCamino + " pasos");

        System.out.println();
        System.out.println("Pruebas OK: " + ok);
        System.out.println("Pruebas con FALLA: " + falla);
    }

    private static int ultimoPaso(LienzoArbol.Vista v) {
        for (int i = 0; i < v.nodos(); i++) {
            if (v.paso[i] == v.largoCamino - 1) {
                return i;
            }
        }
        return -1;
    }

    // cada hijo izquierdo es menor que su padre y cada derecho mayor, un nivel abajo
    private static boolean hijosOrdenados(LienzoArbol.Vista v) {
        for (int i = 1; i < v.nodos(); i++) {
            int p = v.padre[i];
            int r = v.fips[i].compareTo(v.fips[p]);
            if (p < 0 || v.nivel[i] != v.nivel[p] + 1 || (v.lado[i] < 0 ? r >= 0 : r <= 0)) {
                return false;
            }
        }
        return true;
    }

    private static void reportar(String nombre, boolean condicion, String detalle) {
        if (condicion) {
            System.out.println(nombre + ": OK");
            ok++;
        } else {
            System.out.println(nombre + ": FALLA - " + detalle);
            falla++;
        }
    }
}
