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
 * Pestana Ordenamiento: ranking de una fecha con insercion y con seleccion,
 * y sus comparaciones e intercambios lado a lado. Tambien el DFS y los ciclos.
 *
 * Responsable: KENNETH. Detalle en docs/equipo/cierre/Kenneth.md
 *
 * Usa: algoritmos.Ordenamiento (rankingPorCasosEnFecha, insercion, seleccion,
 * getComparaciones, getIntercambios) y algoritmos.DFS (recorrer, tieneCiclo).
 */
public class PanelOrdenamiento extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelOrdenamiento(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JTextField fecha = new JTextField("2021-03-07", 10);
        JTextField cuantos = new JTextField("10", 4);
        JButton comparar = new JButton("Ranking: insercion vs seleccion");
        JButton dfs = new JButton("DFS y ciclos");

        // TODO Kenneth: ranking con los dos metodos y tabla de comparaciones; DFS desde un FIPS
        comparar.addActionListener(e -> Componentes.enSegundoPlano(comparar, salida,
                () -> "Pendiente (Kenneth): ranking"));
        dfs.addActionListener(e -> Componentes.enSegundoPlano(dfs, salida,
                () -> "Pendiente (Kenneth): DFS"));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Fecha:"));
        controles.add(fecha);
        controles.add(new JLabel("Top:"));
        controles.add(cuantos);
        controles.add(comparar);
        controles.add(dfs);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelOrdenamiento", new PanelOrdenamiento(Componentes.estadoDePrueba()));
    }
}
