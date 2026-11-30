import algoritmos.BFS;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.Vertice;
import gui.Componentes;
import gui.LienzoGrafo;
import model.Condado;

// Lo que dibuja la pestana Grafo, con data/pruebas y sin abrir ventanas.
public class PruebaLienzoGrafo {

    private static int ok = 0;
    private static int falla = 0;

    public static void main(String[] args) throws Exception {
        Grafo<Condado> grafo = Componentes.estadoDePrueba().getEtl().getGrafo();
        Condado origen = buscar(grafo, "01001");

        LienzoGrafo.Vista uno = LienzoGrafo.desde(grafo, origen, 1);
        int vecinos = grafo.vecinos(origen).tamanio();
        reportar("1 salto: origen y sus vecinos", uno.nodos() == vecinos + 1 && uno.fips[0].equals("01001")
                && uno.nivel[0] == 0 && uno.maxNivel() == 1, uno.nodos() + " nodos, " + vecinos + " vecinos");

        LienzoGrafo.Vista dos = LienzoGrafo.desde(grafo, origen, 2);
        int esperados = new BFS<Condado>().aKSaltos(grafo, origen, 2).tamanio() + 1;
        reportar("2 saltos: mismos condados que aKSaltos", dos.nodos() == esperados, dos.nodos() + " vs " + esperados);

        boolean aristasBien = true;
        for (int k = 0; k < dos.aristas(); k++) {
            int a = dos.aristaA[k];
            int b = dos.aristaB[k];
            aristasBien &= a < b && grafo.existeArista(buscar(grafo, dos.fips[a]), buscar(grafo, dos.fips[b]));
            for (int j = 0; j < k; j++) {
                aristasBien &= !(dos.aristaA[j] == a && dos.aristaB[j] == b);
            }
        }
        reportar("Aristas reales y sin repetir", aristasBien && dos.aristas() > 0, dos.aristas() + " aristas");

        boolean padresBien = true;
        for (int i = 1; i < dos.nodos(); i++) {
            padresBien &= dos.padre[i] >= 0 && dos.nivel[dos.padre[i]] == dos.nivel[i] - 1;
        }
        reportar("Cada nodo cuelga de uno del nivel anterior", padresBien, "");

        Condado destino = buscar(grafo, "01021");
        ListaEnlazada<Condado> camino = new BFS<Condado>().rutaMasCorta(grafo, origen, destino);
        LienzoGrafo.Vista ruta = LienzoGrafo.ruta(grafo, camino);
        reportar("Ruta: de origen a destino en orden", ruta.esRuta && ruta.nodos() == camino.tamanio()
                && ruta.fips[0].equals("01001") && ruta.fips[ruta.nodos() - 1].equals("01021"),
                ruta.nodos() + " nodos");

        System.out.println();
        System.out.println("Pruebas OK: " + ok);
        System.out.println("Pruebas con FALLA: " + falla);
    }

    private static Condado buscar(Grafo<Condado> grafo, String fips) {
        for (Vertice<Condado> v : grafo.getVertices()) {
            if (v.getDato().getFips().equals(fips)) {
                return v.getDato();
            }
        }
        throw new IllegalStateException("Falta " + fips + " en data/pruebas");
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
