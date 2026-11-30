package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

/**
 * Diseno de la interfaz, todo en un solo lugar y solo con Swing (sin librerias):
 * colores planos, letra Segoe UI, tarjetas con borde fino y un encabezado oscuro.
 * Ideas tomadas de FlatLaf (JFormDesigner) y flatlaf-dashboard (DJ-Raven):
 * estilo casi plano, sin sombras ni degradados, con espacio alrededor.
 */
public final class Tema {

    public static final Color PRIMARIO = new Color(0x1E3A5F);
    public static final Color ACENTO = new Color(0x2F80ED);
    public static final Color FONDO = new Color(0xF3F6FA);
    public static final Color FONDO_TEXTO = Color.WHITE;
    public static final Color TARJETA = Color.WHITE;
    public static final Color BORDE = new Color(0xD5DDE8);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color SUAVE = new Color(0x64748B);
    public static final Color OK = new Color(0x27AE60);
    public static final Color AVISO = new Color(0xF2994A);

    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 13);

    private Tema() {
    }

    /** Se llama una vez, antes de crear la ventana. */
    public static void aplicar() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.put("nimbusBase", PRIMARIO);
                    UIManager.put("nimbusBlueGrey", new Color(0xC9D4E3));
                    UIManager.put("control", FONDO);
                    UIManager.put("nimbusFocus", ACENTO);
                    UIManager.put("nimbusSelectionBackground", ACENTO);
                    UIManager.put("nimbusLightBackground", Color.WHITE);
                    UIManager.put("text", TEXTO);
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // sin Nimbus queda el aspecto por defecto de Java; el programa funciona igual
        }
        String[] claves = { "Button.font", "Label.font", "TextField.font", "PasswordField.font",
            "CheckBox.font", "ComboBox.font", "TabbedPane.font", "ToolTip.font", "OptionPane.messageFont" };
        for (String clave : claves) {
            UIManager.put(clave, NORMAL);
        }
        UIManager.put("TabbedPane.font", NEGRITA);
        UIManager.put("TabbedPane.tabInsets", new Insets(6, 16, 6, 16));
    }

    /** Encabezado oscuro con titulo y subtitulo, arriba de la ventana. */
    public static JPanel encabezado(String titulo, String subtitulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARIO);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.BOLD, 20));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitulo);
        s.setFont(NORMAL);
        s.setForeground(new Color(0xCFE0F5));
        panel.add(t, BorderLayout.NORTH);
        panel.add(s, BorderLayout.SOUTH);
        return panel;
    }

    /** Envuelve los controles de una pestana en una tarjeta blanca con borde fino. */
    public static JComponent tarjeta(JComponent contenido) {
        contenido.setOpaque(false);
        if (contenido.getLayout() instanceof FlowLayout) {
            ((FlowLayout) contenido.getLayout()).setHgap(8);
            ((FlowLayout) contenido.getLayout()).setVgap(6);
        }
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        tarjeta.add(contenido, BorderLayout.CENTER);
        return tarjeta;
    }

    /** Boton principal de una pestana: en color de acento. */
    public static JButton principal(JButton boton) {
        boton.setBackground(ACENTO);
        boton.setForeground(Color.WHITE);
        boton.setFont(NEGRITA);
        return boton;
    }
}
