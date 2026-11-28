package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import menu.EstadoETL;

/**
 * Pestana Flujogramas: elegir uno de los 7, ver su texto Mermaid y abrirlo
 * dibujado en el navegador.
 *
 * Responsable: JOSUE. Detalle en docs/equipo/cierre/Josue.md
 *
 * Lee los archivos de output/diagramas/ (los genera cada responsable con
 * Bitacora + GeneradorFlujograma). El JComboBox usa un arreglo, no java.util.
 */
public class PanelFlujogramas extends JPanel {

    /** Los 7 que pide la rubrica, en output/diagramas/ */
    public static final String[] DIAGRAMAS = {
        "etl.md", "cola.md", "pila.md", "lista.md", "bst.md", "bfs.md", "dfs.md"
    };

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelFlujogramas(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JComboBox<String> elegir = new JComboBox<>(DIAGRAMAS);
        JButton ver = new JButton("Ver texto");
        JButton abrir = new JButton("Abrir dibujado en el navegador");

        // TODO Josue: leer output/diagramas/<elegido>; si no existe, decir quien lo debe.
        // abrir: armar un .html con el bloque mermaid y abrirlo con java.awt.Desktop
        ver.addActionListener(e -> Componentes.enSegundoPlano(ver, salida,
                () -> "Pendiente (Josue): ver " + elegir.getSelectedItem()));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(elegir);
        controles.add(ver);
        controles.add(abrir);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        Componentes.mostrarSolo("Prueba: PanelFlujogramas", new PanelFlujogramas(new EstadoETL()));
    }
}
