package gui;

import java.awt.BorderLayout;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import menu.EstadoETL;

/**
 * Ventana del programa: una pestana por parte del proyecto.
 * Todas las pestanas comparten el mismo EstadoETL, asi lo que se corre
 * en la pestana ETL lo ven las demas.
 *
 * Responsable: SARA. Ya abre y muestra las 7 pestanas; falta lo que dice
 * docs/equipo/cierre/Sara.md (titulo, tamano, icono, aviso si faltan los datos).
 */
public class VentanaPrincipal extends JFrame {

    public static final String ESTADO_SIN_EJECUTAR = "ETL sin ejecutar";

    private final JLabel barraEstado = new JLabel(ESTADO_SIN_EJECUTAR);

    public VentanaPrincipal(EstadoETL estado) {
        super("SmartETL - Grupo 04");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("ETL", new PanelETL(estado));                   // Sara
        pestanas.addTab("Errores", new PanelErrores(estado));           // Luis
        pestanas.addTab("Arbol", new PanelArbol(estado));               // Damian
        pestanas.addTab("Grafo", new PanelGrafo(estado));               // Joel
        pestanas.addTab("Ordenamiento", new PanelOrdenamiento(estado)); // Kenneth
        pestanas.addTab("Flujogramas", new PanelFlujogramas(estado));   // Josue
        pestanas.addTab("Reporte IA", new PanelReporte(estado));        // Damian
        add(pestanas, BorderLayout.CENTER);

        barraEstado.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(barraEstado, BorderLayout.SOUTH);

        setSize(1100, 750);
        setLocationRelativeTo(null);
    }

    public JLabel getBarraEstado() {
        return barraEstado;
    }

    public static String estadoListo(int casosValidos) {
        return String.format(Locale.forLanguageTag("es"), "ETL listo: %,d casos validos", casosValidos);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(new EstadoETL()).setVisible(true));
    }
}
