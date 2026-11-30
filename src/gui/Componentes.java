package gui;

import etl.EjecutorETL;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import menu.EstadoETL;

/**
 * Uso tipico dentro de un panel:
 *
 *   JTextArea salida = Componentes.areaResultado();
 *   boton.addActionListener(e -> Componentes.enSegundoPlano(boton, salida, () -> {
 *       EjecutorETL etl = Componentes.etlListo(estado);   // lanza aviso si falta el ETL
 *       return "texto que se muestra";
 *   }));
 */
public final class Componentes {

    private Componentes() {
    }

    /** Lo que corre fuera de la ventana y devuelve el texto a mostrar. */
    public interface Tarea {
        String ejecutar() throws Exception;
    }

    /** Area de texto de solo lectura, letra de ancho fijo para que las columnas se alineen. */
    public static JTextArea areaResultado() {
        JTextArea area = new JTextArea(20, 80);
        area.setEditable(false);
        area.setFont(Tema.MONO);
        area.setBackground(Tema.FONDO_TEXTO);
        area.setForeground(Tema.TEXTO);
        area.setMargin(new java.awt.Insets(10, 12, 10, 12));
        return area;
    }

    /**
     * Panel con los controles arriba (en una tarjeta) y el resultado abajo.
     * Todas las pestanas pasan por aqui, asi el diseno se cambia en un solo lugar.
     */
    public static JPanel conResultado(JComponent controles, JTextArea salida) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Tema.FONDO);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        panel.add(Tema.tarjeta(controles), BorderLayout.NORTH);
        JScrollPane desplazable = new JScrollPane(salida);
        desplazable.setBorder(javax.swing.BorderFactory.createLineBorder(Tema.BORDE));
        panel.add(desplazable, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Corre la tarea en un SwingWorker para que la ventana no se congele.
     * Mientras corre, el boton queda desactivado; si falla, se muestra el mensaje.
     */
    public static void enSegundoPlano(JButton boton, JTextArea salida, Tarea tarea) {
        boton.setEnabled(false);
        salida.setText("Procesando...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return tarea.ejecutar();
            }

            @Override
            protected void done() {
                try {
                    salida.setText(get());
                } catch (Exception e) {
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    salida.setText("No se pudo completar: " + causa.getMessage());
                }
                salida.setCaretPosition(0);
                boton.setEnabled(true);
            }
        }.execute();
    }

    /**
     * El ETL ya transformado. Leerlo en cada clic (no guardarlo en el constructor):
     * si en la pestana ETL se vuelve a correr, el panel debe ver el nuevo.
     */
    public static EjecutorETL etlListo(EstadoETL estado) {
        EjecutorETL etl = estado.getEtl();
        if (etl == null || !etl.estaTransformado()) {
            throw new IllegalStateException("Primero ejecute el ETL en la pestana ETL (al menos Extraer y Transformar)");
        }
        return etl;
    }

    /** Para el main de prueba de cada panel: ETL ya transformado con data/pruebas. */
    public static EstadoETL estadoDePrueba() throws Exception {
        EstadoETL estado = new EstadoETL();
        EjecutorETL etl = estado.nuevoEtl(true);
        etl.extraer();
        etl.transformar();
        return estado;
    }

    /** Abre un panel solo, en su propia ventana, para probarlo sin VentanaPrincipal. */
    public static void mostrarSolo(String titulo, JComponent panel) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame(titulo);
            ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            ventana.add(panel);
            ventana.setSize(1000, 700);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
