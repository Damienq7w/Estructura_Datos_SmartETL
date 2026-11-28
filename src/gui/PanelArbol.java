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
 * Pestana Arbol: buscar un condado por FIPS, comparar la busqueda en la lista
 * contra el arbol, y ver alturas y recorridos.
 *
 * Responsable: DAMIAN. Detalle en docs/equipo/cierre/Damian.md
 *
 * Usa (PR 17): etl.getArbol(), IndiceCondado.buscar, Busqueda.porFipsYFecha
 * y porFipsYFechaEnArbol, etl.getAlturaAntesDeRebalancear().
 */
public class PanelArbol extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelArbol(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JTextField fips = new JTextField("01001", 6);
        JTextField fecha = new JTextField("2021-03-07", 10);
        JButton buscar = new JButton("Buscar condado");
        JButton comparar = new JButton("Lista vs arbol");
        JButton datos = new JButton("Altura y recorridos");

        // TODO Damian
        comparar.addActionListener(e -> Componentes.enSegundoPlano(comparar, salida,
                () -> "Pendiente (Damian): lista vs arbol"));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("FIPS:"));
        controles.add(fips);
        controles.add(new JLabel("Fecha:"));
        controles.add(fecha);
        controles.add(buscar);
        controles.add(comparar);
        controles.add(datos);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelArbol", new PanelArbol(Componentes.estadoDePrueba()));
    }
}
