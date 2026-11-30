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
    public static final Font NEGRITA = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    public static final Font TITULO = new Font("Segoe UI Semibold", Font.PLAIN, 19);
    public static final Font MONO = new Font(existe("Cascadia Mono") ? "Cascadia Mono" : "Consolas", Font.PLAIN, 13);

    private Tema() {
    }

    private static boolean existe(String familia) {
        for (String f : java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (f.equals(familia)) {
                return true;
            }
        }
        return false;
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
        UIManager.put("TabbedPane.font", NEGRITA.deriveFont(14f));
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 20, 8, 20));
        UIManager.put("ToolTip.background", Color.WHITE);
    }

    /**
     * Encabezado oscuro con degradado, titulo y subtitulo. Abajo tiene una
     * linea de acento con un brillo que la recorre despacio (animacion suave).
     */
    public static JPanel encabezado(String titulo, String subtitulo) {
        JPanel panel = new JPanel(new BorderLayout()) {
            private final long inicio = System.currentTimeMillis();
            private final javax.swing.Timer reloj = new javax.swing.Timer(40, e -> {
                if (isShowing()) {
                    repaint(0, getHeight() - 4, getWidth(), 4);
                }
            });

            {
                reloj.start();
            }

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new java.awt.GradientPaint(0, 0, PRIMARIO, w, h, new Color(0x2B5C8F)));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(0x2F80ED));
                g2.fillRect(0, h - 3, w, 3);
                double avance = ((System.currentTimeMillis() - inicio) % 4000) / 4000.0;
                int x = (int) (avance * (w + 300)) - 300;
                g2.setPaint(new java.awt.GradientPaint(x, 0, new Color(0x2F80ED), x + 150, 0,
                        new Color(0xA7D3FF), true));
                g2.fillRect(x, h - 3, 300, 3);
            }
        };
        panel.setBorder(BorderFactory.createEmptyBorder(14, 22, 16, 22));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 24));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitulo);
        s.setFont(NORMAL);
        s.setForeground(new Color(0xCFE0F5));
        JLabel derecha = new JLabel("<html><div style='text-align:right'>Estructuras de Datos<br>"
                + "Universidad Tecnica de Ambato</div></html>");
        derecha.setFont(NORMAL);
        derecha.setForeground(new Color(0xCFE0F5));
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(t, BorderLayout.NORTH);
        textos.add(s, BorderLayout.SOUTH);
        JLabel logo = new JLabel(new javax.swing.ImageIcon(Iconos.logo(48)));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        panel.add(logo, BorderLayout.WEST);
        panel.add(textos, BorderLayout.CENTER);
        panel.add(derecha, BorderLayout.EAST);
        return panel;
    }

    /** Titulo grande y una linea que explica la pestana, encima de su contenido. */
    public static JPanel seccion(String titulo, String descripcion, javax.swing.Icon icono, JComponent contenido) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(FONDO);
        JLabel t = new JLabel(titulo, icono, JLabel.LEFT);
        t.setIconTextGap(10);
        t.setFont(TITULO);
        t.setForeground(PRIMARIO);
        JLabel d = new JLabel(descripcion);
        d.setFont(NORMAL);
        d.setForeground(SUAVE);
        JPanel cabecera = new JPanel(new BorderLayout(0, 2));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));
        cabecera.add(t, BorderLayout.NORTH);
        cabecera.add(d, BorderLayout.SOUTH);
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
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
