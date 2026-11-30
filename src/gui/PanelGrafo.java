package gui;

import algoritmos.BFS;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.Vertice;
import etl.EjecutorETL;
import model.Condado;
import menu.EstadoETL;

/**
 * Pestana Grafo: vecinos, BFS, ruta mas corta y componentes.
 *
 * Responsable: JOEL. Detalle en docs/equipo/cierre/Joel.md
 *
 * Usa: Componentes.etlListo(estado).getGrafo() y la clase algoritmos.BFS.
 * Para buscar un vertice por FIPS: recorrer grafo.getVertices() y comparar getFips().
 */
public class PanelGrafo extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();
    private final LienzoGrafo lienzo = new LienzoGrafo();

    public PanelGrafo(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JTextField origen = new JTextField("01001", 6);
        JTextField destino = new JTextField("01021", 6);
        JTextField saltos = new JTextField("2", 3);
        JButton vecinos = new JButton("Vecinos");
        JButton bfs = new JButton("BFS por niveles");
        JButton ruta = new JButton("Ruta mas corta");
        JButton aK = new JButton("A k saltos");
        JButton componentes = new JButton("Componentes");

        vecinos.addActionListener(e -> Componentes.enSegundoPlano(vecinos, salida,
                () -> mostrarVecinos(origen.getText())));
        bfs.addActionListener(e -> Componentes.enSegundoPlano(bfs, salida,
                () -> mostrarBfs(origen.getText(), saltos.getText())));
        ruta.addActionListener(e -> Componentes.enSegundoPlano(ruta, salida,
                () -> mostrarRuta(origen.getText(), destino.getText())));
        aK.addActionListener(e -> Componentes.enSegundoPlano(aK, salida,
                () -> mostrarSaltos(origen.getText(), saltos.getText())));
        componentes.addActionListener(e -> Componentes.enSegundoPlano(componentes, salida,
                this::mostrarComponentes));
        // clic en un nodo del dibujo: pasa a ser el origen y se dibuja su vecindad
        lienzo.alElegirNodo(fips -> {
            origen.setText(fips);
            Componentes.enSegundoPlano(bfs, salida, () -> mostrarBfs(fips, saltos.getText()));
        });

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Origen FIPS:"));
        controles.add(origen);
        controles.add(new JLabel("Destino FIPS:"));
        controles.add(destino);
        controles.add(new JLabel("k:"));
        controles.add(saltos);
        controles.add(vecinos);
        controles.add(bfs);
        controles.add(ruta);
        controles.add(aK);
        controles.add(componentes);
        add(Componentes.conResultado(controles, salida, lienzo), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelGrafo", new PanelGrafo(Componentes.estadoDePrueba()));
    }

    private EjecutorETL etlListo() {
        return Componentes.etlListo(estado);
    }

    private Grafo<Condado> grafo() {
        return etlListo().getGrafo();
    }

    private Condado condado(Grafo<Condado> grafo, String fips) {
        for (Vertice<Condado> vertice : grafo.getVertices()) {
            if (vertice.getDato().getFips().equals(fips.trim())) {
                return vertice.getDato();
            }
        }
        return null;
    }

    private String mostrarVecinos(String fips) {
        Grafo<Condado> grafo = grafo();
        Condado condado = condado(grafo, fips);
        if (condado == null) return "No existe el condado con FIPS " + fips.trim();
        StringBuilder texto = new StringBuilder("Vecinos de ").append(fips.trim()).append(":\n");
        ListaEnlazada<Vertice<Condado>> vecinos = grafo.vecinos(condado);
        for (Vertice<Condado> vecino : vecinos) texto.append(vecino.getDato().mostrar()).append('\n');
        texto.append("Total: ").append(vecinos.tamanio());
        dibujar(LienzoGrafo.desde(grafo, condado, 1));
        return texto.toString();
    }

    private String mostrarBfs(String fips, String kTexto) {
        Grafo<Condado> grafo = grafo();
        Condado origen = condado(grafo, fips);
        if (origen == null) return "No existe el condado con FIPS " + fips.trim();
        ListaEnlazada<Condado> recorrido = new BFS<Condado>().recorrer(grafo, origen);
        dibujar(LienzoGrafo.desde(grafo, origen, saltosDibujo(kTexto)));
        return "BFS desde " + fips.trim() + " (" + recorrido.tamanio() + " vertices):\n"
                + listar(recorrido, 30);
    }

    private String mostrarRuta(String origenFips, String destinoFips) {
        Grafo<Condado> grafo = grafo();
        Condado origen = condado(grafo, origenFips);
        Condado destino = condado(grafo, destinoFips);
        if (origen == null || destino == null) return "Origen o destino no existe";
        ListaEnlazada<Condado> ruta = new BFS<Condado>().rutaMasCorta(grafo, origen, destino);
        if (ruta.estaVacia()) return "No existe ruta entre los condados indicados";
        dibujar(LienzoGrafo.ruta(grafo, ruta));
        return "Ruta mas corta (" + (ruta.tamanio() - 1) + " saltos):\n" + listar(ruta, 30);
    }

    private String mostrarSaltos(String origenFips, String kTexto) {
        int k = Integer.parseInt(kTexto.trim());
        Grafo<Condado> grafo = grafo();
        Condado origen = condado(grafo, origenFips);
        if (origen == null) return "No existe el condado con FIPS " + origenFips.trim();
        ListaEnlazada<Condado> resultado = new BFS<Condado>().aKSaltos(grafo, origen, k);
        dibujar(LienzoGrafo.desde(grafo, origen, k));
        return "Condados a " + k + " saltos o menos (sin origen): " + resultado.tamanio() + "\n"
                + listar(resultado, 30);
    }

    private String mostrarComponentes() {
        return "Grupos separados: " + new BFS<Condado>().contarComponentes(grafo());
    }

    /** El dibujo se cambia en el hilo de la ventana. */
    private void dibujar(LienzoGrafo.Vista vista) {
        javax.swing.SwingUtilities.invokeLater(() -> lienzo.mostrar(vista));
    }

    /** k del campo para el dibujo del BFS (2 si esta vacio o no es numero). */
    private static int saltosDibujo(String kTexto) {
        try {
            return Math.max(1, Integer.parseInt(kTexto.trim()));
        } catch (NumberFormatException e) {
            return 2;
        }
    }

    private String listar(Iterable<Condado> datos, int limite) {
        StringBuilder texto = new StringBuilder();
        int mostrados = 0;
        for (Condado dato : datos) {
            if (mostrados++ == limite) {
                texto.append("...\n");
                break;
            }
            texto.append(dato.getFips()).append(" | ").append(dato.getNombre())
                    .append(" | ").append(dato.getEstado()).append('\n');
        }
        return texto.toString();
    }
}
