package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.Timer;

import algoritmos.BFS;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.Vertice;
import model.Condado;

/**
 * Dibuja el grafo de vecindad alrededor de un condado: el origen al centro y
 * un anillo por cada salto del BFS (1 salto, 2 saltos...). Los nodos aparecen
 * nivel por nivel, como los visita el BFS. Tambien dibuja la ruta mas corta
 * como una cadena de condados.
 *
 * El grafo completo tiene 3.234 condados: dibujarlo entero no se entiende,
 * por eso se muestra solo la vecindad del condado elegido (hasta MAXIMO nodos).
 * Clic en un nodo: lo pone como nuevo origen.
 */
public class LienzoGrafo extends JPanel {

    public static final int MAXIMO = 90;

    /** Lo que se dibuja: una copia de los datos, asi otro BFS no la cambia mientras se pinta. */
    public static final class Vista {
        public final String titulo;
        public final boolean esRuta;
        public final String[] fips;
        public final String[] nombre;
        public final String[] estado;
        public final int[] nivel;
        public final int[] padre;
        public final int[] aristaA;
        public final int[] aristaB;
        public final boolean recortada;

        Vista(String titulo, boolean esRuta, int nodos, int aristas, boolean recortada) {
            this.titulo = titulo;
            this.esRuta = esRuta;
            this.recortada = recortada;
            fips = new String[nodos];
            nombre = new String[nodos];
            estado = new String[nodos];
            nivel = new int[nodos];
            padre = new int[nodos];
            aristaA = new int[aristas];
            aristaB = new int[aristas];
        }

        public int nodos() {
            return fips.length;
        }

        public int aristas() {
            return aristaA.length;
        }

        public int maxNivel() {
            int m = 0;
            for (int n : nivel) {
                m = Math.max(m, n);
            }
            return m;
        }
    }

    /** Vecindad de origen hasta k saltos, en orden de BFS. */
    public static Vista desde(Grafo<Condado> grafo, Condado origen, int k) {
        ListaEnlazada<Condado> orden = new BFS<Condado>().recorrer(grafo, origen);
        // el BFS dejo en cada vertice su distancia y su anterior
        @SuppressWarnings("unchecked")
        Vertice<Condado>[] elegidos = new Vertice[MAXIMO];
        int n = 0;
        boolean recortada = false;
        for (Condado c : orden) {
            Vertice<Condado> v = grafo.buscarVertice(c);
            if (v.getDistancia() > k) {
                break; // el BFS va por niveles: desde aqui todos estan mas lejos
            }
            if (n == MAXIMO) {
                recortada = true;
                break;
            }
            elegidos[n++] = v;
        }
        String titulo = origen.getNombre() + ", " + origen.getEstado() + " · hasta " + k
                + (k == 1 ? " salto" : " saltos");
        return armar(elegidos, n, titulo, false, recortada);
    }

    /** La ruta mas corta como cadena: cada condado es un salto mas. */
    public static Vista ruta(Grafo<Condado> grafo, ListaEnlazada<Condado> ruta) {
        int total = Math.min(ruta.tamanio(), MAXIMO);
        @SuppressWarnings("unchecked")
        Vertice<Condado>[] elegidos = new Vertice[total];
        int n = 0;
        for (Condado c : ruta) {
            if (n == total) {
                break;
            }
            elegidos[n++] = grafo.buscarVertice(c);
        }
        String titulo = "Ruta mas corta: " + (ruta.tamanio() - 1) + " saltos";
        Vista v = armar(elegidos, n, titulo, true, ruta.tamanio() > MAXIMO);
        for (int i = 0; i < n; i++) {
            v.nivel[i] = i;
            v.padre[i] = i - 1;
        }
        return v;
    }

    private static Vista armar(Vertice<Condado>[] elegidos, int n, String titulo, boolean esRuta, boolean recortada) {
        // aristas entre los elegidos, cada una una sola vez
        int[] a = new int[n * 14];
        int[] b = new int[n * 14];
        int m = 0;
        for (int i = 0; i < n; i++) {
            for (Vertice<Condado> vecino : elegidos[i].getAdyacentes()) {
                int j = indice(elegidos, n, vecino);
                if (j > i && m < a.length) {
                    a[m] = i;
                    b[m] = j;
                    m++;
                }
            }
        }
        Vista v = new Vista(titulo, esRuta, n, m, recortada);
        for (int i = 0; i < n; i++) {
            Condado c = elegidos[i].getDato();
            v.fips[i] = c.getFips();
            v.nombre[i] = c.getNombre();
            v.estado[i] = c.getEstado();
            v.nivel[i] = elegidos[i].getDistancia();
            v.padre[i] = indice(elegidos, n, elegidos[i].getAnterior());
        }
        for (int k = 0; k < m; k++) {
            v.aristaA[k] = a[k];
            v.aristaB[k] = b[k];
        }
        return v;
    }

    private static int indice(Vertice<Condado>[] elegidos, int n, Vertice<Condado> buscado) {
        for (int i = 0; i < n; i++) {
            if (elegidos[i] == buscado) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    private static final Color[] COLOR_NIVEL = {
        Tema.OK, Tema.ACENTO, new Color(0x8E6CEF), Tema.AVISO, new Color(0xE0567A), new Color(0x64748B)
    };
    private static final Font LETRA = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font LETRA_NEGRITA = new Font("Segoe UI Semibold", Font.PLAIN, 12);

    private Vista vista;
    private double[] x;
    private double[] y;
    private int encima = -1;
    private long inicio;
    private Consumer<String> alElegir;
    private final Timer reloj = new Timer(30, e -> {
        if (isShowing()) {
            repaint();
        } else {
            // fuera de pantalla se detiene (si no, Java nunca termina); al volver a pintarse arranca
            ((Timer) e.getSource()).stop();
        }
    });

    public LienzoGrafo() {
        setBackground(new Color(0xFBFCFE));
        setPreferredSize(new Dimension(620, 520));
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int nuevo = nodoEn(e.getX(), e.getY());
                if (nuevo != encima) {
                    encima = nuevo;
                    setCursor(Cursor.getPredefinedCursor(nuevo >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    setToolTipText(nuevo < 0 ? null : "<html><b>" + vista.nombre[nuevo] + ", " + vista.estado[nuevo]
                            + "</b><br>FIPS " + vista.fips[nuevo] + " · " + vista.nivel[nuevo]
                            + (vista.nivel[nuevo] == 1 ? " salto" : " saltos")
                            + (alElegir != null ? "<br>Clic para usarlo como origen" : "") + "</html>");
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int nodo = nodoEn(e.getX(), e.getY());
                if (nodo >= 0 && alElegir != null) {
                    alElegir.accept(vista.fips[nodo]);
                }
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    /** Que hacer al hacer clic en un nodo (recibe su FIPS). */
    public void alElegirNodo(Consumer<String> accion) {
        alElegir = accion;
    }

    public void mostrar(Vista nueva) {
        vista = nueva;
        x = null;
        encima = -1;
        inicio = System.currentTimeMillis();
        if (vista != null) {
            reloj.start();
        } else {
            reloj.stop();
        }
        repaint();
    }

    private void ubicar(int w, int h) {
        int n = vista.nodos();
        x = new double[n];
        y = new double[n];
        if (vista.esRuta) {
            // serpiente: filas de izquierda a derecha y de vuelta
            int porFila = Math.max(2, Math.min(n, (w - 80) / 110));
            int filas = (n + porFila - 1) / porFila;
            double paso = (w - 120.0) / Math.max(1, porFila - 1);
            // arriba queda espacio para el titulo y la leyenda
            double alto = Math.min(110, (h - 160.0) / Math.max(1, filas - 1));
            for (int i = 0; i < n; i++) {
                int fila = i / porFila;
                int col = i % porFila;
                if (fila % 2 == 1) {
                    col = porFila - 1 - col;
                }
                x[i] = 60 + col * paso;
                y[i] = 128 + fila * alto;
            }
            return;
        }
        double cx = w / 2.0;
        double cy = h / 2.0 + 14;
        int niveles = Math.max(1, vista.maxNivel());
        double radio = (Math.min(w, h - 60) / 2.0 - 46) / niveles;
        double[] angulo = new double[n];
        for (int nivel = 0; nivel <= niveles; nivel++) {
            // los del nivel, ordenados por el angulo del padre (asi se cruzan menos lineas)
            int[] del = new int[n];
            int c = 0;
            for (int i = 0; i < n; i++) {
                if (vista.nivel[i] == nivel) {
                    del[c++] = i;
                }
            }
            for (int i = 1; i < c; i++) { // insercion
                int actual = del[i];
                double clave = vista.padre[actual] >= 0 ? angulo[vista.padre[actual]] : 0;
                int j = i - 1;
                while (j >= 0 && (vista.padre[del[j]] >= 0 ? angulo[vista.padre[del[j]]] : 0) > clave) {
                    del[j + 1] = del[j];
                    j--;
                }
                del[j + 1] = actual;
            }
            double giro = nivel * 0.35; // cada anillo un poco girado
            for (int k = 0; k < c; k++) {
                int i = del[k];
                angulo[i] = c == 1 && nivel > 0 && vista.padre[i] >= 0
                        ? angulo[vista.padre[i]] : giro + 2 * Math.PI * k / Math.max(1, c);
                x[i] = cx + Math.cos(angulo[i]) * radio * nivel;
                y[i] = cy + Math.sin(angulo[i]) * radio * nivel;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (vista != null && !reloj.isRunning()) {
            reloj.start();
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        if (vista == null) {
            g2.setColor(Tema.SUAVE);
            g2.setFont(LETRA_NEGRITA.deriveFont(14f));
            String t = "Escriba un FIPS y pulse Vecinos, BFS o Ruta para dibujar el grafo.";
            g2.drawString(t, (w - g2.getFontMetrics().stringWidth(t)) / 2, h / 2);
            g2.dispose();
            return;
        }
        ubicar(w, h);
        long t = System.currentTimeMillis() - inicio;

        // anillos guia
        if (!vista.esRuta) {
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] { 4f, 6f }, 0f));
            g2.setColor(new Color(0xDCE4EF));
            int niveles = vista.maxNivel();
            for (int nivel = 1; nivel <= niveles; nivel++) {
                int origen = 0;
                double r = Math.hypot(x[primeroDeNivel(nivel)] - x[origen], y[primeroDeNivel(nivel)] - y[origen]);
                g2.draw(new Ellipse2D.Double(x[origen] - r, y[origen] - r, 2 * r, 2 * r));
            }
        }

        // aristas
        for (int k = 0; k < vista.aristas(); k++) {
            int a = vista.aristaA[k];
            int b = vista.aristaB[k];
            float alfa = Math.min(aparicion(t, a), aparicion(t, b));
            if (alfa <= 0) {
                continue;
            }
            boolean arbol = vista.padre[a] == b || vista.padre[b] == a; // arista que uso el BFS
            boolean resaltada = encima >= 0 && (a == encima || b == encima);
            Color c = resaltada ? Tema.ACENTO : arbol ? new Color(0x93A8C4) : new Color(0xD5DDE8);
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (255 * alfa)));
            g2.setStroke(new BasicStroke(resaltada ? 2.6f : arbol ? 2f : 1.1f));
            g2.draw(new Line2D.Double(x[a], y[a], x[b], y[b]));
        }

        // nodos
        boolean conNombres = vista.nodos() <= 30 || vista.esRuta;
        for (int i = vista.nodos() - 1; i >= 0; i--) {
            float alfa = aparicion(t, i);
            if (alfa <= 0) {
                continue;
            }
            int nivel = vista.nivel[i];
            Color color = vista.esRuta
                    ? (i == 0 ? Tema.OK : i == vista.nodos() - 1 ? Tema.AVISO : Tema.ACENTO)
                    : COLOR_NIVEL[Math.min(nivel, COLOR_NIVEL.length - 1)];
            double r = (i == 0 ? 17 : 11) * (0.6 + 0.4 * alfa) + (i == encima ? 3 : 0);
            if (i == 0 && !vista.esRuta) { // pulso en el origen
                double pulso = (t % 1800) / 1800.0;
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (90 * (1 - pulso))));
                double rp = r + 18 * pulso;
                g2.fill(new Ellipse2D.Double(x[i] - rp, y[i] - rp, 2 * rp, 2 * rp));
            }
            g2.setColor(new Color(15, 23, 42, (int) (30 * alfa)));
            g2.fill(new Ellipse2D.Double(x[i] - r + 1, y[i] - r + 2.5, 2 * r, 2 * r));
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (255 * alfa)));
            g2.fill(new Ellipse2D.Double(x[i] - r, y[i] - r, 2 * r, 2 * r));
            g2.setColor(new Color(255, 255, 255, (int) (255 * alfa)));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Double(x[i] - r, y[i] - r, 2 * r, 2 * r));
            if (vista.esRuta) {
                g2.setFont(LETRA_NEGRITA);
                String num = String.valueOf(i);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(num, (float) (x[i] - fm.stringWidth(num) / 2.0), (float) (y[i] + fm.getAscent() / 2.0 - 2));
            }
            if (conNombres || i == 0 || i == encima || nivel <= 1) {
                etiqueta(g2, i, r, alfa);
            }
        }

        leyenda(g2);
        g2.dispose();
    }

    private int primeroDeNivel(int nivel) {
        for (int i = 0; i < vista.nodos(); i++) {
            if (vista.nivel[i] == nivel) {
                return i;
            }
        }
        return 0;
    }

    /** Cada nivel aparece 550 ms despues del anterior; dentro del nivel, uno tras otro. */
    private float aparicion(long t, int i) {
        int nivel = vista.nivel[i];
        int dentro = 0;
        for (int j = 0; j < i; j++) {
            if (vista.nivel[j] == nivel) {
                dentro++;
            }
        }
        long cuando = vista.esRuta ? i * 160L : nivel * 550L + dentro * 25L;
        return (float) Math.max(0, Math.min(1, (t - cuando) / 300.0));
    }

    private void etiqueta(Graphics2D g2, int i, double r, float alfa) {
        String texto = vista.nombre[i];
        if (texto.length() > 18) {
            texto = texto.substring(0, 17) + "…";
        }
        g2.setFont(i == 0 || i == encima ? LETRA_NEGRITA : LETRA);
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(texto) + 10;
        int th = fm.getHeight();
        double lx = x[i] - tw / 2.0;
        double ly = y[i] + r + 3;
        g2.setColor(new Color(255, 255, 255, (int) (215 * alfa)));
        g2.fill(new RoundRectangle2D.Double(lx, ly, tw, th, th, th));
        g2.setColor(new Color(31, 41, 55, (int) (255 * alfa)));
        g2.drawString(texto, (float) lx + 5, (float) (ly + fm.getAscent()));
    }

    private void leyenda(Graphics2D g2) {
        g2.setFont(LETRA_NEGRITA.deriveFont(14f));
        g2.setColor(Tema.PRIMARIO);
        g2.drawString(vista.titulo, 16, 24);
        g2.setFont(LETRA);
        g2.setColor(Tema.SUAVE);
        String sub = vista.nodos() + " condados, " + vista.aristas() + " colindancias"
                + (vista.recortada ? " (se muestran los primeros " + MAXIMO + ")" : "");
        g2.drawString(sub, 16, 40);

        int y0 = 58;
        if (vista.esRuta) {
            punto(g2, 16, y0, Tema.OK, "Origen");
            punto(g2, 16, y0 + 18, Tema.ACENTO, "Paso intermedio");
            punto(g2, 16, y0 + 36, Tema.AVISO, "Destino");
            return;
        }
        int niveles = vista.maxNivel();
        for (int nivel = 0; nivel <= niveles; nivel++) {
            String t = nivel == 0 ? "Origen" : nivel + (nivel == 1 ? " salto" : " saltos");
            punto(g2, 16, y0 + nivel * 18, COLOR_NIVEL[Math.min(nivel, COLOR_NIVEL.length - 1)], t);
        }
        g2.setColor(new Color(0x93A8C4));
        g2.setStroke(new BasicStroke(2f));
        int yl = y0 + (niveles + 1) * 18;
        g2.drawLine(16, yl - 4, 30, yl - 4);
        g2.setColor(Tema.SUAVE);
        g2.drawString("Arista que uso el BFS", 36, yl);
    }

    private static void punto(Graphics2D g2, int x, int y, Color color, String texto) {
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x, y - 10, 12, 12));
        g2.setColor(Tema.SUAVE);
        g2.drawString(texto, x + 18, y);
    }

    private int nodoEn(int px, int py) {
        if (vista == null || x == null) {
            return -1;
        }
        for (int i = 0; i < vista.nodos(); i++) {
            if (Math.hypot(px - x[i], py - y[i]) <= (i == 0 ? 19 : 13)) {
                return i;
            }
        }
        return -1;
    }
}
