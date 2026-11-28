package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import menu.EstadoETL;

/**
 * Pestana Reporte IA: armar el prompt, leer la respuesta de Gemini y generar
 * el reporte final en HTML y PDF.
 *
 * Responsable: DAMIAN. Detalle en docs/equipo/cierre/Damian.md
 *
 * Usa: ia.GeneradorPrompt, ia.AnalizadorIA (PR 17) e ia.ReporteFinal.
 */
public class PanelReporte extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelReporte(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JButton prompt = new JButton("1. Preparar prompt");
        JButton respuesta = new JButton("2. Leer respuesta de Gemini");
        JButton pdf = new JButton("3. Generar reporte PDF");

        // TODO Damian
        pdf.addActionListener(e -> Componentes.enSegundoPlano(pdf, salida,
                () -> "Pendiente (Damian): reporte PDF"));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(prompt);
        controles.add(respuesta);
        controles.add(pdf);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelReporte", new PanelReporte(Componentes.estadoDePrueba()));
    }
}
