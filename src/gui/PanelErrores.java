package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import menu.EstadoETL;

/**
 * Pestana Errores: rechazos por motivo y los ultimos errores de la pila.
 *
 * Responsable: LUIS. Detalle en docs/equipo/cierre/Luis.md
 *
 * Usa: Componentes.etlListo(estado).getErrores() (Pila<ErrorETL>, se recorre
 * con su iterador SIN desapilar) y getResumen().getCasos().getRechazadosPorTipo(tipo).
 */
public class PanelErrores extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelErrores(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JButton porMotivo = new JButton("Rechazos por motivo");
        JButton ultimos = new JButton("Ultimos errores (cima de la pila)");

        // TODO Luis: tabla de texto por archivo y por TipoError, y los N de la cima
        porMotivo.addActionListener(e -> Componentes.enSegundoPlano(porMotivo, salida,
                () -> "Pendiente (Luis): rechazos por motivo"));
        ultimos.addActionListener(e -> Componentes.enSegundoPlano(ultimos, salida,
                () -> "Pendiente (Luis): ultimos errores"));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(porMotivo);
        controles.add(ultimos);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelErrores", new PanelErrores(Componentes.estadoDePrueba()));
    }
}
