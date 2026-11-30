package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Pestana Inicio: que es el proyecto, como fluyen los datos y que
 * estructuras se usan. Cada tarjeta lleva a su pestana al hacer clic.
 */
public class PanelInicio extends JPanel {

    // pestanas a las que lleva cada paso (indices en VentanaPrincipal)
    public static final int P_ETL = 1;
    public static final int P_ERRORES = 2;
    public static final int P_ARBOL = 3;
    public static final int P_GRAFO = 4;
    public static final int P_ORDEN = 5;
    public static final int P_FLUJO = 6;
    public static final int P_IA = 7;

    private final JTabbedPane pestanas;
    private final Tarjeta[] pasos = new Tarjeta[5];
    private int pasoActivo = 0;

    public PanelInicio(JTabbedPane pestanas) {
        super(new BorderLayout());
        this.pestanas = pestanas;
        setBackground(Tema.FONDO);

        JPanel contenido = new Ajustado();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));

        contenido.add(portada());
        contenido.add(Box.createVerticalStrut(22));
        contenido.add(tituloSeccion("Como funciona", "Los datos pasan por cinco pasos. Haga clic en uno para ir a su pestana."));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(flujo());
        contenido.add(Box.createVerticalStrut(22));
        contenido.add(tituloSeccion("Estructuras de datos propias",
                "Todas estan programadas por el grupo, sin las colecciones de Java."));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(estructuras());
        contenido.add(Box.createVerticalStrut(22));
        contenido.add(tituloSeccion("Datos de entrada", "Casos de COVID-19 de 2021 por condado de Estados Unidos."));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(datos());

        JScrollPane desplazable = new JScrollPane(contenido);
        desplazable.setBorder(null);
        desplazable.getVerticalScrollBar().setUnitIncrement(18);
        add(desplazable, BorderLayout.CENTER);

        // el paso resaltado avanza solo: muestra el orden en que fluyen los datos
        new Timer(1200, e -> {
            if (isShowing()) {
                pasos[pasoActivo].setActivo(false);
                pasoActivo = (pasoActivo + 1) % pasos.length;
                pasos[pasoActivo].setActivo(true);
            }
        }).start();
        pasos[0].setActivo(true);
    }

    // ------------------------------------------------------------------

    private JComponent portada() {
        JPanel panel = new JPanel(new BorderLayout(22, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new java.awt.GradientPaint(0, 0, Color.WHITE, getWidth(), 0, new Color(0xEAF2FD)));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
                g2.setColor(Tema.BORDE);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 22, 22));
                // franja de acento a la izquierda
                g2.setColor(Tema.ACENTO);
                g2.fill(new RoundRectangle2D.Double(0, 18, 5, getHeight() - 36, 5, 5));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        panel.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(new JLabel(new ImageIcon(Iconos.logo(104))), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("SmartETL-DS + IA");
        titulo.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 32));
        titulo.setForeground(Tema.PRIMARIO);
        JLabel sub = new JLabel("<html><div style='width:620px'>Limpia mas de un millon de registros de casos COVID-19, los organiza en "
                + "estructuras de datos propias (colas, pilas, listas, arboles y grafos) y genera un "
                + "reporte final con flujogramas y analisis de inteligencia artificial.</div></html>");
        sub.setFont(Tema.NORMAL.deriveFont(15f));
        sub.setForeground(Tema.TEXTO);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.add(chip("Java 21 · Swing", Tema.ACENTO));
        chips.add(chip("Estructuras propias", Tema.OK));
        chips.add(chip("ETL de 1,18 millones de filas", Tema.PRIMARIO));
        chips.add(chip("Reporte con Gemini", Tema.AVISO));

        JButton empezar = Tema.principal(new JButton("Empezar: ejecutar el ETL"));
        empezar.setIcon(Iconos.icono(Iconos.ETL, 18, Color.WHITE));
        empezar.addActionListener(e -> pestanas.setSelectedIndex(P_ETL));
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fila.setOpaque(false);
        fila.add(empezar);

        for (JComponent c : new JComponent[] { titulo, sub, chips, fila }) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(sub);
        textos.add(Box.createVerticalStrut(12));
        textos.add(chips);
        textos.add(Box.createVerticalStrut(14));
        textos.add(fila);
        panel.add(textos, BorderLayout.CENTER);
        limitarAlto(panel);
        return panel;
    }

    private JComponent flujo() {
        String[][] texto = {
            { "Extraer", "Lee los 3 archivos y mete cada fila en una cola." },
            { "Transformar", "Valida y corrige; los errores van a una pila." },
            { "Cargar", "Escribe los CSV limpios y el reporte del ETL." },
            { "Analizar", "Arbol BST, grafo de vecinos y ordenamientos." },
            { "Reportar", "Flujogramas y PDF final con analisis de IA." }
        };
        String[] icono = { Iconos.DATOS, Iconos.ERRORES, Iconos.ETL, Iconos.ARBOL, Iconos.IA };
        int[] destino = { P_ETL, P_ERRORES, P_ETL, P_ARBOL, P_IA };

        // las flechas entre tarjetas se pintan sobre el panel
        JPanel fila = new JPanel(new GridLayout(1, 5, 30, 0)) {
            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.ACENTO);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < pasos.length - 1; i++) {
                    int x1 = pasos[i].getX() + pasos[i].getWidth() + 6;
                    int x2 = pasos[i + 1].getX() - 6;
                    int y = pasos[i].getY() + pasos[i].getHeight() / 2;
                    g2.drawLine(x1, y, x2, y);
                    Path2D.Double punta = new Path2D.Double();
                    punta.moveTo(x2 - 6, y - 5);
                    punta.lineTo(x2, y);
                    punta.lineTo(x2 - 6, y + 5);
                    g2.draw(punta);
                }
                g2.dispose();
            }
        };
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < pasos.length; i++) {
            pasos[i] = tarjeta(icono[i], (i + 1) + ". " + texto[i][0], texto[i][1], destino[i], true);
            fila.add(pasos[i]);
        }
        limitarAlto(fila);
        return fila;
    }

    private JComponent estructuras() {
        String[][] datos = {
            { Iconos.COLA, "Cola", "Guarda las filas leidas en orden de llegada (Extract) y sirve al BFS." },
            { Iconos.PILA, "Pila", "Guarda los errores del ETL; el ultimo en llegar es el primero en verse." },
            { Iconos.LISTA, "Lista enlazada", "Busqueda secuencial para comparar contra el arbol." },
            { Iconos.ARBOL, "Arbol BST", "Indice de condados por FIPS: busca en pocas comparaciones." },
            { Iconos.GRAFO, "Grafo", "Condados vecinos: BFS, DFS, rutas y componentes conexas." },
            { Iconos.ORDEN, "Ordenamiento", "Insercion y seleccion para el ranking de condados por casos." }
        };
        int[] destino = { P_ETL, P_ERRORES, P_ARBOL, P_ARBOL, P_GRAFO, P_ORDEN };
        JPanel rejilla = new JPanel(new GridLayout(2, 3, 14, 14));
        rejilla.setOpaque(false);
        rejilla.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < datos.length; i++) {
            rejilla.add(tarjeta(datos[i][0], datos[i][1], datos[i][2], destino[i], false));
        }
        limitarAlto(rejilla);
        return rejilla;
    }

    private JComponent datos() {
        String[][] archivos = {
            { "casos_diarios.csv", "Casos por condado y por dia de 2021." },
            { "condados.csv", "Nombre, estado y FIPS de cada condado." },
            { "vecindad.tsv", "Que condados son vecinos entre si." }
        };
        JPanel fila = new JPanel(new GridLayout(1, 3, 14, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(LEFT_ALIGNMENT);
        for (String[] a : archivos) {
            fila.add(tarjeta(Iconos.DATOS, a[0], a[1], P_ETL, false));
        }
        limitarAlto(fila);
        return fila;
    }

    // ------------------------------------------------------------------

    private static JComponent tituloSeccion(String titulo, String descripcion) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setOpaque(false);
        panel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel t = new JLabel(titulo);
        t.setFont(Tema.TITULO);
        t.setForeground(Tema.PRIMARIO);
        JLabel d = new JLabel(descripcion);
        d.setForeground(Tema.SUAVE);
        panel.add(t, BorderLayout.NORTH);
        panel.add(d, BorderLayout.SOUTH);
        limitarAlto(panel);
        return panel;
    }

    private static JLabel chip(String texto, Color color) {
        JLabel l = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 28));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
                g2.setColor(color);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Tema.NEGRITA.deriveFont(12f));
        l.setForeground(color.darker());
        l.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        return l;
    }

    private Tarjeta tarjeta(String icono, String titulo, String texto, int destino, boolean vertical) {
        Tarjeta t = new Tarjeta();
        t.setLayout(new BorderLayout(12, 6));
        t.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel ic = new JLabel(new IconoEnCirculo(icono));
        JLabel ti = new JLabel(titulo);
        ti.setFont(Tema.NEGRITA.deriveFont(15f));
        ti.setForeground(Tema.PRIMARIO);
        // ancho fijo en el HTML para que el texto parta en lineas y la tarjeta calcule bien su alto
        JLabel tx = new JLabel("<html><div style='width:" + (vertical ? 140 : 230) + "px'>" + texto + "</div></html>");
        tx.setForeground(Tema.SUAVE);
        tx.setVerticalAlignment(SwingConstants.TOP);

        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(ti, BorderLayout.NORTH);
        textos.add(tx, BorderLayout.CENTER);
        t.add(ic, vertical ? BorderLayout.NORTH : BorderLayout.WEST);
        if (vertical) {
            ic.setHorizontalAlignment(SwingConstants.LEFT);
        } else {
            ic.setVerticalAlignment(SwingConstants.TOP);
        }
        t.add(textos, BorderLayout.CENTER);

        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        t.setToolTipText("Clic para abrir su pestana");
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (destino < pestanas.getTabCount()) {
                    pestanas.setSelectedIndex(destino);
                }
            }
        });
        return t;
    }

    /** Panel que toma el ancho de la ventana: sin barra horizontal, las rejillas se reparten el espacio. */
    private static final class Ajustado extends JPanel implements javax.swing.Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientacion, int direccion) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientacion, int direccion) {
            return r.height - 40;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Para que BoxLayout no estire el componente a lo alto. */
    private static void limitarAlto(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    /** Icono del proyecto sobre un circulo de color suave. */
    private static final class IconoEnCirculo implements javax.swing.Icon {
        private final javax.swing.Icon icono;

        IconoEnCirculo(String tipo) {
            icono = Iconos.icono(tipo, 24, Tema.ACENTO);
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xE8F1FD));
            g2.fillOval(x, y, 44, 44);
            g2.dispose();
            icono.paintIcon(c, g, x + 10, y + 10);
        }

        @Override
        public int getIconWidth() {
            return 44;
        }

        @Override
        public int getIconHeight() {
            return 44;
        }
    }

    /** Tarjeta blanca redondeada; se eleva al pasar el raton y se marca cuando esta activa. */
    private static final class Tarjeta extends JPanel {
        private boolean encima;
        private boolean activo;

        Tarjeta() {
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 5;
            int sube = encima ? 0 : 2;
            g2.setColor(new Color(15, 23, 42, encima ? 30 : 14));
            g2.fill(new RoundRectangle2D.Double(1, sube + 3, w - 1, h, 16, 16));
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, sube, w, h, 16, 16));
            g2.setColor(encima || activo ? Tema.ACENTO : Tema.BORDE);
            g2.setStroke(new BasicStroke(encima || activo ? 2f : 1f));
            g2.draw(new RoundRectangle2D.Double(0, sube, w, h, 16, 16));
            if (activo) {
                g2.setColor(Tema.ACENTO);
                g2.fill(new RoundRectangle2D.Double(16, sube, w - 32, 4, 4, 4));
            }
            g2.dispose();
        }
    }
}
