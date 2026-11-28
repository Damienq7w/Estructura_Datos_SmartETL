package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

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

        // TODO Joel: cada boton llama a BFS y muestra el resultado en texto
        componentes.addActionListener(e -> Componentes.enSegundoPlano(componentes, salida,
                () -> "Pendiente (Joel): componentes"));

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
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelGrafo", new PanelGrafo(Componentes.estadoDePrueba()));
    }
}
