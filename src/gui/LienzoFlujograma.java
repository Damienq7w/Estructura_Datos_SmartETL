package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Dibuja un flujograma Mermaid (flowchart TD) dentro de la ventana, sin
 * navegador ni Internet. Solo entiende lo que escribe GeneradorFlujograma:
 *   N1["TEXTO"]  rectangulo        N1{"TEXTO"}  rombo (decision)
 *   N1 -->|3 veces| N2              flecha con etiqueta
 *
 * Los nodos van de arriba a abajo en el orden del archivo. Las flechas al
 * siguiente nodo son rectas; las que vuelven atras pasan por la derecha, las
 * que saltan hacia adelante por la izquierda y las que vuelven al mismo nodo
 * hacen un lazo. Animacion: los nodos aparecen uno tras otro y unos puntos
 * recorren cada flecha (mas rapido cuanto mas veces ocurrio la transicion).
 */
public class LienzoFlujograma extends JPanel {

    // ------------------------------------------------------------------
    // Modelo: lo que sale de leer el Mermaid (arreglos, sin java.util)
    // ------------------------------------------------------------------

    /** Resultado de leer el texto Mermaid. */
    public static final class Diagrama {
        public final String[] ids;
        public final String[] textos;
        public final boolean[] rombo;
        public final int[] desde;
        public final int[] hasta;
        public final String[] etiquetas;
        public final int[] veces;

        Diagrama(int nodos, int flechas) {
            ids = new String[nodos];
            textos = new String[nodos];
            rombo = new boolean[nodos];
            desde = new int[flechas];
            hasta = new int[flechas];
            etiquetas = new String[flechas];
            veces = new int[flechas];
        }

        public int nodos() {
            return ids.length;
        }

        public int flechas() {
            return desde.length;
        }
    }

    private static final Pattern NODO = Pattern.compile("^\\s*(\\w+)\\s*([\\[{])\"(.*)\"[\\]}]\\s*$");
    private static final Pattern FLECHA = Pattern.compile("^\\s*(\\w+)\\s*-->\\s*(?:\\|([^|]*)\\|)?\\s*(\\w+)\\s*$");
    private static final Pattern NUMERO = Pattern.compile("(\\d+)");

    /** Lee el bloque Mermaid. Una flecha hacia un nodo no declarado crea el nodo con su id. */
    public static Diagrama leer(String mermaid) {
        String[] lineas = mermaid.split("\\R");
        String[] ids = new String[lineas.length * 2];
        String[] textos = new String[ids.length];
        boolean[] rombo = new boolean[ids.length];
        int[] desde = new int[lineas.length];
        int[] hasta = new int[lineas.length];
        String[] etiquetas = new String[lineas.length];
        int nodos = 0;
        int flechas = 0;
        for (String linea : lineas) {
            Matcher n = NODO.matcher(linea);
            Matcher f = FLECHA.matcher(linea);
            if (n.matches()) {
                int i = buscar(ids, nodos, n.group(1));
                if (i < 0) {
                    i = nodos++;
                    ids[i] = n.group(1);
                }
                textos[i] = n.group(3);
                rombo[i] = n.group(2).equals("{");
            } else if (f.matches()) {
                int a = buscar(ids, nodos, f.group(1));
                if (a < 0) {
                    a = nodos++;
                    ids[a] = f.group(1);
                    textos[a] = f.group(1);
                }
                int b = buscar(ids, nodos, f.group(3));
                if (b < 0) {
                    b = nodos++;
                    ids[b] = f.group(3);
                    textos[b] = f.group(3);
                }
                desde[flechas] = a;
                hasta[flechas] = b;
                etiquetas[flechas] = f.group(2) == null ? "" : f.group(2).trim();
                flechas++;
            }
        }
        if (nodos == 0) {
            throw new IllegalArgumentException("El flujograma no tiene nodos");
        }
        Diagrama d = new Diagrama(nodos, flechas);
        for (int i = 0; i < nodos; i++) {
            d.ids[i] = ids[i];
            d.textos[i] = textos[i];
            d.rombo[i] = rombo[i];
        }
        for (int i = 0; i < flechas; i++) {
            d.desde[i] = desde[i];
            d.hasta[i] = hasta[i];
            d.etiquetas[i] = etiquetas[i];
            Matcher m = NUMERO.matcher(etiquetas[i]);
            d.veces[i] = m.find() ? Integer.parseInt(m.group(1)) : 1;
        }
        return d;
    }

    private static int buscar(String[] ids, int cantidad, String id) {
        for (int i = 0; i < cantidad; i++) {
            if (ids[i].equals(id)) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    private static final Color FONDO = new Color(0xFBFCFE);
    private static final Color CUADRICULA = new Color(0xE9EEF5);
    private static final Color RECT_RELLENO = new Color(0xE8F1FD);
    private static final Color RECT_BORDE = Tema.ACENTO;
    private static final Color ROMBO_RELLENO = new Color(0xFFF4E5);
    private static final Color ROMBO_BORDE = Tema.AVISO;
    private static final Color INICIO_RELLENO = new Color(0xE6F6EC);
    private static final Color INICIO_BORDE = Tema.OK;
    private static final Color FLECHA_COLOR = new Color(0x8A9BB3);
    private static final Font LETRA_NODO = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font LETRA_ETIQUETA = new Font("Segoe UI", Font.PLAIN, 11);

    private static final int ALTO_RECT = 46;
    private static final int ALTO_ROMBO = 66;
    private static final int SEPARACION = 56;
    private static final int MARGEN_ARRIBA = 36;
    private static final int CARRIL = 46;

    private Diagrama diagrama;
    private double[] cx;
    private double[] cy;
    private double[] ancho;
    private double[] alto;
    private CubicCurve2D.Double[] curvas;
    private Point2D.Double[] posEtiqueta;
    private int maxVeces = 1;
    private int encima = -1;
    private long inicio;
    private final Timer reloj = new Timer(30, e -> {
        if (isShowing()) {
            repaint();
        } else {
            // fuera de pantalla se detiene (si no, Java nunca termina); al volver a pintarse arranca
            ((Timer) e.getSource()).stop();
        }
    });

    public LienzoFlujograma() {
        setBackground(FONDO);
        setOpaque(true);
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int nuevo = nodoEn(e.getPoint());
                if (nuevo != encima) {
                    encima = nuevo;
                    setToolTipText(nuevo < 0 ? null : resumenNodo(nuevo));
                    repaint();
                }
            }
        };
        addMouseMotionListener(raton);
    }

    /** Cambia el diagrama y reinicia la animacion. null deja el lienzo vacio. */
    public void mostrar(Diagrama d) {
        diagrama = d;
        encima = -1;
        cx = null;
        maxVeces = 1;
        if (d != null) {
            for (int v : d.veces) {
                maxVeces = Math.max(maxVeces, v);
            }
        }
        reiniciarAnimacion();
        revalidate();
    }

    public void reiniciarAnimacion() {
        inicio = System.currentTimeMillis();
        if (diagrama != null) {
            reloj.start();
        } else {
            reloj.stop();
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (diagrama == null) {
            return new Dimension(400, 300);
        }
        calcularPosiciones(getFontMetrics(LETRA_NODO), Math.max(getWidth(), 700));
        double abajo = 0;
        double izquierda = Double.MAX_VALUE;
        double derecha = 0;
        for (int i = 0; i < diagrama.nodos(); i++) {
            abajo = Math.max(abajo, cy[i] + alto[i] / 2);
        }
        for (CubicCurve2D.Double c : curvas) {
            izquierda = Math.min(izquierda, Math.min(c.ctrlx1, c.ctrlx2));
            derecha = Math.max(derecha, Math.max(c.ctrlx1, c.ctrlx2));
        }
        int anchoNecesario = (int) Math.max(700, derecha - Math.min(0, izquierda) + 140);
        return new Dimension(anchoNecesario, (int) abajo + MARGEN_ARRIBA + 20);
    }

    private void calcularPosiciones(FontMetrics fm, int anchoLienzo) {
        int n = diagrama.nodos();
        cx = new double[n];
        cy = new double[n];
        ancho = new double[n];
        alto = new double[n];
        double y = MARGEN_ARRIBA;
        double centro = anchoLienzo / 2.0;
        for (int i = 0; i < n; i++) {
            int texto = fm.stringWidth(diagrama.textos[i]);
            ancho[i] = diagrama.rombo[i] ? Math.max(170, texto + 80) : Math.max(170, texto + 44);
            alto[i] = diagrama.rombo[i] ? ALTO_ROMBO : ALTO_RECT;
            cx[i] = centro;
            cy[i] = y + alto[i] / 2;
            y += alto[i] + SEPARACION;
        }

        int f = diagrama.flechas();
        curvas = new CubicCurve2D.Double[f];
        posEtiqueta = new Point2D.Double[f];
        int carrilDerecho = 0;
        int carrilIzquierdo = 0;
        double mitadMax = 0;
        for (int i = 0; i < n; i++) {
            mitadMax = Math.max(mitadMax, ancho[i] / 2);
        }
        for (int k = 0; k < f; k++) {
            int a = diagrama.desde[k];
            int b = diagrama.hasta[k];
            double xd = cx[a] + ancho[a] / 2;
            double xi = cx[a] - ancho[a] / 2;
            if (a == b) {
                // lazo a la derecha del nodo
                curvas[k] = new CubicCurve2D.Double(xd, cy[a] - 10, xd + 70, cy[a] - 44, xd + 70, cy[a] + 44, xd, cy[a] + 10);
                posEtiqueta[k] = new Point2D.Double(xd + 58, cy[a]);
            } else if (b == a + 1) {
                double y1 = cy[a] + alto[a] / 2;
                double y2 = cy[b] - alto[b] / 2;
                curvas[k] = new CubicCurve2D.Double(cx[a], y1, cx[a], y1 + (y2 - y1) / 3, cx[b], y2 - (y2 - y1) / 3, cx[b], y2);
                posEtiqueta[k] = new Point2D.Double(cx[a] + 10, (y1 + y2) / 2);
            } else if (b < a) {
                int carril = carrilDerecho++;
                double x = cx[a] + mitadMax + 90 + CARRIL * carril;
                double dy = 6 + 7 * (carril % 3);
                double xa = borde(a, dy, 1);
                double xb = borde(b, -dy, 1);
                curvas[k] = new CubicCurve2D.Double(xa, cy[a] + dy, x, cy[a] + dy, x, cy[b] - dy, xb, cy[b] - dy);
                posEtiqueta[k] = new Point2D.Double(x * 0.75 + xa * 0.25 - 26, (cy[a] + cy[b]) / 2 + 16 * (carril % 2));
            } else {
                int carril = carrilIzquierdo++;
                double x = cx[a] - mitadMax - 70 - CARRIL * carril;
                double dy = 6 + 7 * (carril % 3);
                double xa = borde(a, dy, -1);
                double xb = borde(b, -dy, -1);
                curvas[k] = new CubicCurve2D.Double(xa, cy[a] + dy, x, cy[a] + dy, x, cy[b] - dy, xb, cy[b] - dy);
                posEtiqueta[k] = new Point2D.Double(x * 0.75 + xa * 0.25 - 26, (cy[a] + cy[b]) / 2 + 16 * (carril % 2));
            }
        }
    }

    /** x del borde izquierdo (lado -1) o derecho (lado 1) del nodo, a dy del centro; en el rombo se mete hacia dentro. */
    private double borde(int i, double dy, int lado) {
        double mitad = ancho[i] / 2;
        if (diagrama.rombo[i]) {
            mitad *= 1 - Math.min(1, Math.abs(dy) / (alto[i] / 2));
        }
        return cx[i] + lado * mitad;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (diagrama != null && !reloj.isRunning()) {
            reloj.start();
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        g2.setColor(CUADRICULA);
        for (int x = 0; x < getWidth(); x += 24) {
            for (int y = 0; y < getHeight(); y += 24) {
                g2.fillRect(x, y, 2, 2);
            }
        }
        if (diagrama == null) {
            g2.dispose();
            return;
        }
        calcularPosiciones(g2.getFontMetrics(LETRA_NODO), getWidth());
        long t = System.currentTimeMillis() - inicio;

        for (int k = 0; k < diagrama.flechas(); k++) {
            float aparecer = Math.min(aparicion(t, diagrama.desde[k]), aparicion(t, diagrama.hasta[k]));
            if (aparecer > 0) {
                dibujarFlecha(g2, k, aparecer, t);
            }
        }
        for (int i = 0; i < diagrama.nodos(); i++) {
            float aparecer = aparicion(t, i);
            if (aparecer > 0) {
                dibujarNodo(g2, i, aparecer);
            }
        }
        g2.dispose();
    }

    /** 0 a 1: cada nodo aparece 140 ms despues del anterior y tarda 350 ms. */
    private static float aparicion(long t, int indice) {
        return (float) Math.max(0, Math.min(1, (t - indice * 140) / 350.0));
    }

    private void dibujarNodo(Graphics2D g2, int i, float alfa) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, alfa));
        double sube = (1 - alfa) * 12; // entra deslizando hacia arriba
        double x = cx[i] - ancho[i] / 2;
        double y = cy[i] - alto[i] / 2 + sube;
        boolean resaltado = i == encima;

        java.awt.Shape forma;
        if (diagrama.rombo[i]) {
            Path2D.Double p = new Path2D.Double();
            p.moveTo(cx[i], y);
            p.lineTo(x + ancho[i], y + alto[i] / 2);
            p.lineTo(cx[i], y + alto[i]);
            p.lineTo(x, y + alto[i] / 2);
            p.closePath();
            forma = p;
        } else {
            forma = new RoundRectangle2D.Double(x, y, ancho[i], alto[i], 18, 18);
        }
        Color relleno = i == 0 ? INICIO_RELLENO : diagrama.rombo[i] ? ROMBO_RELLENO : RECT_RELLENO;
        Color borde = i == 0 ? INICIO_BORDE : diagrama.rombo[i] ? ROMBO_BORDE : RECT_BORDE;

        // sombra suave
        g.translate(0, resaltado ? 5 : 3);
        g.setColor(new Color(15, 23, 42, resaltado ? 40 : 22));
        g.fill(forma);
        g.translate(0, resaltado ? -5 : -3);

        g.setColor(resaltado ? borde.brighter() : relleno);
        g.fill(forma);
        g.setColor(borde);
        g.setStroke(new BasicStroke(resaltado ? 2.6f : 1.6f));
        g.draw(forma);

        g.setFont(LETRA_NODO);
        FontMetrics fm = g.getFontMetrics();
        String texto = diagrama.textos[i];
        g.setColor(resaltado ? Color.WHITE : Tema.TEXTO);
        g.drawString(texto, (float) (cx[i] - fm.stringWidth(texto) / 2.0),
                (float) (y + alto[i] / 2 + fm.getAscent() / 2.0 - 2));
        g.dispose();
    }

    private void dibujarFlecha(Graphics2D g2, int k, float alfa, long t) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, alfa));
        CubicCurve2D.Double c = curvas[k];
        boolean resaltada = encima >= 0 && (diagrama.desde[k] == encima || diagrama.hasta[k] == encima);
        float grosor = 1.4f + 2.6f * diagrama.veces[k] / maxVeces;
        Color color = resaltada ? Tema.ACENTO : FLECHA_COLOR;

        g.setColor(color);
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(c);

        // punta de flecha en la direccion de la ultima parte de la curva
        double dx = c.x2 - c.ctrlx2;
        double dy = c.y2 - c.ctrly2;
        if (dx == 0 && dy == 0) {
            dx = c.x2 - c.x1;
            dy = c.y2 - c.y1;
        }
        double largo = Math.hypot(dx, dy);
        dx /= largo;
        dy /= largo;
        double tam = 9 + grosor;
        Path2D.Double punta = new Path2D.Double();
        punta.moveTo(c.x2, c.y2);
        punta.lineTo(c.x2 - dx * tam - dy * tam * 0.55, c.y2 - dy * tam + dx * tam * 0.55);
        punta.lineTo(c.x2 - dx * tam + dy * tam * 0.55, c.y2 - dy * tam - dx * tam * 0.55);
        punta.closePath();
        g.fill(punta);

        // puntos que recorren la flecha: cuantas mas veces, mas rapido
        double vuelta = 2600 - 1500.0 * diagrama.veces[k] / maxVeces;
        for (int p = 0; p < 2; p++) {
            double u = ((t / vuelta) + k * 0.17 + p * 0.5) % 1.0;
            Point2D.Double punto = puntoEn(c, u);
            g.setColor(new Color(Tema.ACENTO.getRed(), Tema.ACENTO.getGreen(), Tema.ACENTO.getBlue(), 200));
            g.fill(new java.awt.geom.Ellipse2D.Double(punto.x - 4, punto.y - 4, 8, 8));
        }

        // etiqueta en una pastilla blanca
        String etiqueta = diagrama.etiquetas[k];
        if (!etiqueta.isEmpty()) {
            g.setFont(LETRA_ETIQUETA);
            FontMetrics fm = g.getFontMetrics();
            int w = fm.stringWidth(etiqueta) + 14;
            int h = fm.getHeight() + 4;
            double x = posEtiqueta[k].x;
            double y = posEtiqueta[k].y - h / 2.0;
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
            g.setColor(resaltada ? Tema.ACENTO : Tema.BORDE);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(x, y, w, h, h, h));
            g.setColor(resaltada ? Tema.ACENTO : Tema.SUAVE);
            g.drawString(etiqueta, (float) x + 7, (float) (y + 2 + fm.getAscent()));
        }
        g.dispose();
    }

    /** Punto de la curva de Bezier cubica en u (0 a 1). */
    static Point2D.Double puntoEn(CubicCurve2D.Double c, double u) {
        double v = 1 - u;
        double a = v * v * v;
        double b = 3 * v * v * u;
        double d = 3 * v * u * u;
        double e = u * u * u;
        return new Point2D.Double(a * c.x1 + b * c.ctrlx1 + d * c.ctrlx2 + e * c.x2,
                a * c.y1 + b * c.ctrly1 + d * c.ctrly2 + e * c.y2);
    }

    private int nodoEn(Point p) {
        if (diagrama == null || cx == null) {
            return -1;
        }
        for (int i = 0; i < diagrama.nodos(); i++) {
            if (Math.abs(p.x - cx[i]) <= ancho[i] / 2 && Math.abs(p.y - cy[i]) <= alto[i] / 2) {
                return i;
            }
        }
        return -1;
    }

    /** Texto del globo al pasar el raton: cuantas veces entra y sale del nodo. */
    private String resumenNodo(int i) {
        int entra = 0;
        int sale = 0;
        for (int k = 0; k < diagrama.flechas(); k++) {
            if (diagrama.hasta[k] == i) {
                entra += diagrama.veces[k];
            }
            if (diagrama.desde[k] == i) {
                sale += diagrama.veces[k];
            }
        }
        return "<html><b>" + diagrama.textos[i] + "</b>" + (diagrama.rombo[i] ? " (decision)" : "")
                + "<br>llega " + entra + " veces · sale " + sale + " veces</html>";
    }
}
