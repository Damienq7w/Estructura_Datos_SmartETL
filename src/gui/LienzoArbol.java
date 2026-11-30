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

import estructuras.ArbolBST;
import estructuras.NodoArbol;
import model.IndiceCondado;

/**
 * Dibuja el arbol BST de condados. Dos modos:
 *  - general: los primeros niveles del arbol, aparecen nivel por nivel;
 *  - busqueda: el camino que recorre la busqueda desde la raiz, una
 *    comparacion tras otra; en cada paso se ve tambien la rama descartada.
 *
 * El arbol tiene miles de nodos: entero no se entiende, por eso solo se dibuja
 * lo que explica cada operacion. Clic en un nodo: busca ese FIPS.
 */
public class LienzoArbol extends JPanel {

    public static final int NIVELES_GENERAL = 5;
    private static final long PASO_MS = 380;

    /** Copia de lo que se dibuja; nodo 0 = raiz. */
    public static final class Vista {
        public final String titulo;
        public final boolean esBusqueda;
        public final String[] fips;
        public final String[] nombre;
        public final String[] estado;
        public final int[] nivel;
        public final int[] padre;
        /** -1 hijo izquierdo, +1 derecho, 0 raiz. */
        public final int[] lado;
        /** Paso de la busqueda (0 = raiz) o -1 si es rama descartada. */
        public final int[] paso;
        public int largoCamino;
        public boolean encontrado;
        /** Si no se encontro: lado vacio donde deberia estar (-1 o +1). */
        public int ladoVacio;
        public final int nodosTotales;
        public final int altura;
        int n;

        Vista(String titulo, boolean esBusqueda, int capacidad, int nodosTotales, int altura) {
            this.titulo = titulo;
            this.esBusqueda = esBusqueda;
            this.nodosTotales = nodosTotales;
            this.altura = altura;
            fips = new String[capacidad];
            nombre = new String[capacidad];
            estado = new String[capacidad];
            nivel = new int[capacidad];
            padre = new int[capacidad];
            lado = new int[capacidad];
            paso = new int[capacidad];
        }

        public int nodos() {
            return n;
        }

        int agregar(IndiceCondado d, int nivelNodo, int padreNodo, int ladoNodo, int pasoNodo) {
            fips[n] = d.getFips();
            nombre[n] = d.getNombre();
            estado[n] = d.getEstado();
            nivel[n] = nivelNodo;
            padre[n] = padreNodo;
            lado[n] = ladoNodo;
            paso[n] = pasoNodo;
            return n++;
        }
    }

    /** Los primeros NIVELES_GENERAL niveles, en orden por niveles. */
    public static Vista general(ArbolBST<IndiceCondado> arbol) {
        int capacidad = (1 << NIVELES_GENERAL) - 1;
        Vista v = new Vista("Arbol BST de condados · primeros " + NIVELES_GENERAL + " niveles", false,
                capacidad, arbol.tamanio(), arbol.altura());
        if (arbol.getRaiz() == null) {
            return v;
        }
        @SuppressWarnings("unchecked")
        NodoArbol<IndiceCondado>[] cola = new NodoArbol[capacidad];
        cola[0] = arbol.getRaiz();
        v.agregar(arbol.getRaiz().getDato(), 0, -1, 0, -1);
        // cola[i] corresponde a v.fips[i]: se avanza con un indice, sin otra estructura
        for (int i = 0; i < v.n; i++) {
            if (v.nivel[i] == NIVELES_GENERAL - 1) {
                continue;
            }
            NodoArbol<IndiceCondado> izq = cola[i].getIzquierdo();
            NodoArbol<IndiceCondado> der = cola[i].getDerecho();
            if (izq != null) {
                cola[v.n] = izq;
                v.agregar(izq.getDato(), v.nivel[i] + 1, i, -1, -1);
            }
            if (der != null) {
                cola[v.n] = der;
                v.agregar(der.getDato(), v.nivel[i] + 1, i, 1, -1);
            }
        }
        return v;
    }

    /** El camino de buscar(fips): cada nodo comparado y la rama que se descarto. */
    public static Vista busqueda(ArbolBST<IndiceCondado> arbol, String fips) {
        int altura = arbol.altura();
        Vista v = new Vista("Busqueda de FIPS " + fips, true, 2 * altura + 1, arbol.tamanio(), altura);
        IndiceCondado clave = new IndiceCondado(fips, "", "");
        NodoArbol<IndiceCondado> actual = arbol.getRaiz();
        int padre = -1;
        int lado = 0;
        while (actual != null) {
            int yo = v.agregar(actual.getDato(), v.largoCamino, padre, lado, v.largoCamino);
            v.largoCamino++;
            int r = clave.compareTo(actual.getDato());
            if (r == 0) {
                v.encontrado = true;
                return v;
            }
            NodoArbol<IndiceCondado> sigue = r < 0 ? actual.getIzquierdo() : actual.getDerecho();
            NodoArbol<IndiceCondado> descarta = r < 0 ? actual.getDerecho() : actual.getIzquierdo();
            lado = r < 0 ? -1 : 1;
            if (descarta != null) {
                v.agregar(descarta.getDato(), v.largoCamino, yo, -lado, -1);
            }
            padre = yo;
            actual = sigue;
        }
        v.ladoVacio = lado;
        return v;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    private static final Color[] COLOR_NIVEL = {
        Tema.PRIMARIO, Tema.ACENTO, new Color(0x8E6CEF), Tema.AVISO, new Color(0xE0567A)
    };
    private static final Color DESCARTADA = new Color(0xC7D0DC);
    private static final Color ERROR = new Color(0xDC2626);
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

    public LienzoArbol() {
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
                            + "</b><br>FIPS " + vista.fips[nuevo] + " · nivel " + vista.nivel[nuevo]
                            + (vista.esBusqueda && vista.paso[nuevo] >= 0 ? "<br>Comparacion " + (vista.paso[nuevo] + 1)
                                    : vista.esBusqueda ? "<br>Rama descartada" : "")
                            + (alElegir != null ? "<br>Clic para buscarlo" : "") + "</html>");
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
        // x en unidades: cada hijo se separa del padre la mitad que el nivel anterior
        // (en la busqueda, desde el nivel 3 la separacion queda fija y el camino zigzaguea)
        int niveles = 0;
        for (int i = 0; i < n; i++) {
            niveles = Math.max(niveles, vista.nivel[i]);
            if (i > 0) {
                int d = vista.nivel[i];
                double separacion = vista.esBusqueda ? Math.max(1, 1 << Math.max(0, 3 - d))
                        : 1 << Math.max(0, NIVELES_GENERAL - 1 - d);
                x[i] = x[vista.padre[i]] + vista.lado[i] * separacion;
            }
        }
        double min = 0;
        double max = 0;
        for (int i = 0; i < n; i++) {
            min = Math.min(min, x[i]);
            max = Math.max(max, x[i]);
        }
        if (vista.esBusqueda && !vista.encontrado) { // lugar del hueco
            int ultimo = ultimoDelCamino();
            if (ultimo >= 0) {
                double hueco = x[ultimo] + vista.ladoVacio;
                min = Math.min(min, hueco);
                max = Math.max(max, hueco);
            }
        }
        double izq = 40;
        double der = w - 40;
        double escala = max > min ? Math.min(60, (der - izq) / (max - min)) : 0;
        double centro = (izq + der) / 2 - (min + max) / 2 * escala;
        double arriba = 80;
        double alto = Math.min(78, (h - arriba - 40) / Math.max(1.0, niveles + (vista.encontrado ? 0 : 1)));
        for (int i = 0; i < n; i++) {
            x[i] = centro + x[i] * escala;
            y[i] = arriba + vista.nivel[i] * alto;
        }
        escalaX = escala;
        altoNivel = alto;
    }

    private double escalaX;
    private double altoNivel;

    private int ultimoDelCamino() {
        for (int i = vista.nodos() - 1; i >= 0; i--) {
            if (vista.paso[i] == vista.largoCamino - 1) {
                return i;
            }
        }
        return -1;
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

        if (vista == null || vista.nodos() == 0) {
            g2.setColor(Tema.SUAVE);
            g2.setFont(LETRA_NEGRITA.deriveFont(14f));
            String t = "Pulse Buscar condado o Altura y recorridos para dibujar el arbol.";
            g2.drawString(t, (w - g2.getFontMetrics().stringWidth(t)) / 2, h / 2);
            g2.dispose();
            return;
        }
        ubicar(w, h);
        long t = System.currentTimeMillis() - inicio;

        // aristas, con la etiqueta < o > de la comparacion
        for (int i = 1; i < vista.nodos(); i++) {
            float alfa = aparicion(t, i);
            if (alfa <= 0) {
                continue;
            }
            int p = vista.padre[i];
            boolean camino = vista.esBusqueda && vista.paso[i] >= 0;
            Color c = camino ? Tema.ACENTO : vista.esBusqueda ? DESCARTADA : new Color(0x93A8C4);
            g2.setColor(conAlfa(c, alfa));
            if (vista.esBusqueda && !camino) {
                g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                        new float[] { 4f, 5f }, 0f));
            } else {
                g2.setStroke(new BasicStroke(camino ? 3f : 1.6f));
            }
            double ex = x[p] + (x[i] - x[p]) * alfa;
            double ey = y[p] + (y[i] - y[p]) * alfa;
            g2.draw(new Line2D.Double(x[p], y[p], ex, ey));
            if (camino || vista.nivel[i] <= 2) {
                g2.setFont(LETRA);
                g2.setColor(conAlfa(camino ? Tema.ACENTO : Tema.SUAVE, alfa));
                String signo = vista.lado[i] < 0 ? "<" : ">";
                g2.drawString(signo, (float) ((x[p] + x[i]) / 2 + (vista.lado[i] < 0 ? -12 : 6)),
                        (float) ((y[p] + y[i]) / 2));
            }
        }

        // hueco donde deberia estar el FIPS que no existe
        if (vista.esBusqueda && !vista.encontrado) {
            int u = ultimoDelCamino();
            float alfa = u >= 0 ? (float) Math.max(0, Math.min(1, (t - vista.largoCamino * PASO_MS) / 300.0)) : 0;
            if (alfa > 0) {
                double hx = x[u] + vista.ladoVacio * escalaX;
                double hy = y[u] + altoNivel;
                g2.setColor(conAlfa(ERROR, alfa));
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                        new float[] { 4f, 4f }, 0f));
                g2.draw(new Line2D.Double(x[u], y[u], hx, hy));
                g2.draw(new Ellipse2D.Double(hx - 11, hy - 11, 22, 22));
                g2.setFont(LETRA_NEGRITA);
                String txt = "null: no existe";
                g2.drawString(txt, (float) (hx - g2.getFontMetrics().stringWidth(txt) / 2.0), (float) (hy + 27));
            }
        }

        // nodos
        for (int i = vista.nodos() - 1; i >= 0; i--) {
            float alfa = aparicion(t, i);
            if (alfa <= 0) {
                continue;
            }
            Color color = colorDe(i, t);
            double r = (i == 0 ? 15 : vista.esBusqueda && vista.paso[i] < 0 ? 9 : 12) * (0.6 + 0.4 * alfa)
                    + (i == encima ? 3 : 0);
            boolean ultimo = vista.esBusqueda && vista.encontrado && vista.paso[i] == vista.largoCamino - 1;
            if (ultimo && t > vista.largoCamino * PASO_MS) { // pulso en el encontrado
                double pulso = (t % 1600) / 1600.0;
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (90 * (1 - pulso))));
                double rp = r + 16 * pulso;
                g2.fill(new Ellipse2D.Double(x[i] - rp, y[i] - rp, 2 * rp, 2 * rp));
            }
            g2.setColor(new Color(15, 23, 42, (int) (30 * alfa)));
            g2.fill(new Ellipse2D.Double(x[i] - r + 1, y[i] - r + 2.5, 2 * r, 2 * r));
            g2.setColor(conAlfa(color, alfa));
            g2.fill(new Ellipse2D.Double(x[i] - r, y[i] - r, 2 * r, 2 * r));
            g2.setColor(new Color(255, 255, 255, (int) (255 * alfa)));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Double(x[i] - r, y[i] - r, 2 * r, 2 * r));
            if (vista.esBusqueda && vista.paso[i] >= 0) {
                g2.setFont(LETRA_NEGRITA.deriveFont(11f));
                String num = String.valueOf(vista.paso[i] + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(num, (float) (x[i] - fm.stringWidth(num) / 2.0), (float) (y[i] + fm.getAscent() / 2.0 - 2));
            }
            if (!vista.esBusqueda && vista.nivel[i] == NIVELES_GENERAL - 1 && i != encima) {
                continue; // el ultimo nivel no cabe con etiquetas: se ven con el raton
            }
            etiqueta(g2, i, r, alfa);
        }

        leyenda(g2);
        g2.dispose();
    }

    private Color colorDe(int i, long t) {
        if (!vista.esBusqueda) {
            return COLOR_NIVEL[Math.min(vista.nivel[i], COLOR_NIVEL.length - 1)];
        }
        if (vista.paso[i] < 0) {
            return DESCARTADA;
        }
        boolean ultimo = vista.paso[i] == vista.largoCamino - 1;
        if (ultimo && vista.encontrado && t > vista.largoCamino * PASO_MS) {
            return Tema.OK;
        }
        // el nodo que se esta comparando ahora brilla en naranja
        long ahora = t / PASO_MS;
        return ahora == vista.paso[i] ? Tema.AVISO : Tema.ACENTO;
    }

    /** Busqueda: un paso cada PASO_MS; general: nivel por nivel. */
    private float aparicion(long t, int i) {
        long cuando;
        if (vista.esBusqueda) {
            int paso = vista.paso[i] >= 0 ? vista.paso[i] : vista.nivel[i];
            cuando = paso * PASO_MS;
        } else {
            cuando = vista.nivel[i] * 450L + i % 16 * 18L;
        }
        return (float) Math.max(0, Math.min(1, (t - cuando) / 280.0));
    }

    private void etiqueta(Graphics2D g2, int i, double r, float alfa) {
        boolean resaltar = i == encima || (vista.esBusqueda && vista.paso[i] >= 0);
        String texto = vista.fips[i];
        if (resaltar && vista.esBusqueda && vista.paso[i] == vista.largoCamino - 1 || i == encima || i == 0) {
            String nom = vista.nombre[i].length() > 16 ? vista.nombre[i].substring(0, 15) + "…" : vista.nombre[i];
            texto += " " + nom;
        }
        g2.setFont(resaltar ? LETRA_NEGRITA.deriveFont(11f) : LETRA.deriveFont(10f));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(texto) + 8;
        int th = fm.getHeight();
        // en la busqueda la etiqueta va al costado para no tapar al hijo
        double lx;
        double ly;
        if (vista.esBusqueda) {
            lx = vista.lado[i] < 0 && vista.paso[i] < 0 ? x[i] - r - 4 - tw : x[i] + r + 4;
            ly = y[i] - th / 2.0;
        } else {
            lx = x[i] - tw / 2.0;
            ly = y[i] + r + 2;
        }
        g2.setColor(new Color(255, 255, 255, (int) (220 * alfa)));
        g2.fill(new RoundRectangle2D.Double(lx, ly, tw, th, th, th));
        g2.setColor(conAlfa(vista.esBusqueda && vista.paso[i] < 0 ? Tema.SUAVE : new Color(31, 41, 55), alfa));
        g2.drawString(texto, (float) lx + 4, (float) (ly + fm.getAscent()));
    }

    private void leyenda(Graphics2D g2) {
        g2.setFont(LETRA_NEGRITA.deriveFont(14f));
        g2.setColor(Tema.PRIMARIO);
        g2.drawString(vista.titulo, 16, 24);
        g2.setFont(LETRA);
        g2.setColor(Tema.SUAVE);
        String sub = String.format("%,d nodos · altura %d", vista.nodosTotales, vista.altura);
        if (vista.esBusqueda) {
            sub += " · " + vista.largoCamino + " comparaciones · "
                    + (vista.encontrado ? "encontrado" : "no existe");
        }
        g2.drawString(sub, 16, 40);

        int y0 = 58;
        if (vista.esBusqueda) {
            punto(g2, 16, y0, Tema.ACENTO, "Camino de la busqueda");
            punto(g2, 16, y0 + 18, DESCARTADA, "Rama descartada");
            punto(g2, 16, y0 + 36, vista.encontrado ? Tema.OK : ERROR, vista.encontrado ? "Encontrado" : "No existe");
            return;
        }
        for (int nivel = 0; nivel < NIVELES_GENERAL; nivel++) {
            punto(g2, 16, y0 + nivel * 18, COLOR_NIVEL[nivel], nivel == 0 ? "Raiz" : "Nivel " + nivel);
        }
    }

    private static Color conAlfa(Color c, float alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (255 * alfa));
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
            if (Math.hypot(px - x[i], py - y[i]) <= 14) {
                return i;
            }
        }
        return -1;
    }
}
