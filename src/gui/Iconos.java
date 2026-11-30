package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;

/**
 * Logo e iconos del proyecto, dibujados con Java2D (sin archivos de imagen,
 * asi no hay que cargar nada ni cambiar como se compila). Todo se dibuja en
 * una caja de 24x24 y se escala al tamano pedido.
 */
public final class Iconos {

    public static final String INICIO = "inicio";
    public static final String ETL = "etl";
    public static final String ERRORES = "errores";
    public static final String ARBOL = "arbol";
    public static final String GRAFO = "grafo";
    public static final String ORDEN = "orden";
    public static final String FLUJO = "flujo";
    public static final String IA = "ia";
    public static final String COLA = "cola";
    public static final String PILA = "pila";
    public static final String LISTA = "lista";
    public static final String DATOS = "datos";

    private Iconos() {
    }

    /** Icono de linea, del color dado, para pestanas, botones y tarjetas. */
    public static Icon icono(String tipo, int tamano, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.scale(tamano / 24.0, tamano / 24.0);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                dibujar(g2, tipo, color);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return tamano;
            }

            @Override
            public int getIconHeight() {
                return tamano;
            }
        };
    }

    private static void dibujar(Graphics2D g, String tipo, Color color) {
        switch (tipo) {
            case INICIO: {
                Path2D.Double casa = new Path2D.Double();
                casa.moveTo(3, 11);
                casa.lineTo(12, 3.5);
                casa.lineTo(21, 11);
                g.draw(casa);
                g.draw(new RoundRectangle2D.Double(5.5, 10, 13, 10.5, 2, 2));
                g.draw(new Rectangle2D.Double(10, 14.5, 4, 6));
                break;
            }
            case DATOS:
            case ETL: {
                // cilindro de base de datos con flecha de salida
                g.draw(new Ellipse2D.Double(3, 3, 12, 4.5));
                g.draw(new Line2D.Double(3, 5.2, 3, 17));
                g.draw(new Line2D.Double(15, 5.2, 15, 17));
                g.draw(new java.awt.geom.Arc2D.Double(3, 14.8, 12, 4.5, 180, 180, java.awt.geom.Arc2D.OPEN));
                g.draw(new java.awt.geom.Arc2D.Double(3, 9.8, 12, 4.5, 180, 180, java.awt.geom.Arc2D.OPEN));
                if (tipo.equals(ETL)) {
                    g.draw(new Line2D.Double(15.5, 12, 22, 12));
                    g.draw(new Line2D.Double(19, 9, 22, 12));
                    g.draw(new Line2D.Double(19, 15, 22, 12));
                }
                break;
            }
            case ERRORES: {
                Path2D.Double tri = new Path2D.Double();
                tri.moveTo(12, 3);
                tri.lineTo(22, 20.5);
                tri.lineTo(2, 20.5);
                tri.closePath();
                g.draw(tri);
                g.draw(new Line2D.Double(12, 9.5, 12, 14));
                g.fill(new Ellipse2D.Double(10.8, 16.3, 2.4, 2.4));
                break;
            }
            case ARBOL: {
                g.draw(new Line2D.Double(12, 6, 6, 13));
                g.draw(new Line2D.Double(12, 6, 18, 13));
                g.draw(new Line2D.Double(6, 13, 3.5, 19));
                g.draw(new Line2D.Double(6, 13, 8.5, 19));
                nodo(g, 12, 5, 3, color);
                nodo(g, 6, 13, 2.6, color);
                nodo(g, 18, 13, 2.6, color);
                nodo(g, 3.5, 19.5, 2.2, color);
                nodo(g, 8.5, 19.5, 2.2, color);
                break;
            }
            case GRAFO: {
                double[][] p = { { 5, 6 }, { 18, 4.5 }, { 12, 12 }, { 4.5, 18.5 }, { 19.5, 18 } };
                int[][] a = { { 0, 1 }, { 0, 2 }, { 1, 2 }, { 2, 3 }, { 2, 4 }, { 3, 4 }, { 1, 4 } };
                for (int[] e : a) {
                    g.draw(new Line2D.Double(p[e[0]][0], p[e[0]][1], p[e[1]][0], p[e[1]][1]));
                }
                for (double[] q : p) {
                    nodo(g, q[0], q[1], 2.5, color);
                }
                break;
            }
            case ORDEN: {
                double[] alto = { 5, 9, 13, 17 };
                for (int i = 0; i < alto.length; i++) {
                    g.fill(new RoundRectangle2D.Double(3 + i * 5, 21 - alto[i], 3.4, alto[i], 1.5, 1.5));
                }
                break;
            }
            case FLUJO: {
                g.draw(new RoundRectangle2D.Double(7, 2, 10, 5, 2, 2));
                Path2D.Double rombo = new Path2D.Double();
                rombo.moveTo(12, 10);
                rombo.lineTo(16.5, 13.5);
                rombo.lineTo(12, 17);
                rombo.lineTo(7.5, 13.5);
                rombo.closePath();
                g.draw(rombo);
                g.draw(new RoundRectangle2D.Double(7, 19.5, 10, 3.5, 2, 2));
                g.draw(new Line2D.Double(12, 7, 12, 10));
                g.draw(new Line2D.Double(12, 17, 12, 19.5));
                break;
            }
            case IA: {
                estrella(g, 10, 12, 7.5);
                estrella(g, 19, 5, 3.2);
                estrella(g, 19, 19, 2.6);
                break;
            }
            case COLA: {
                for (int i = 0; i < 4; i++) {
                    g.draw(new RoundRectangle2D.Double(1.5 + i * 5, 8, 4, 8, 1.5, 1.5));
                }
                g.draw(new Line2D.Double(20, 12, 23, 12));
                g.draw(new Line2D.Double(21, 10, 23, 12));
                g.draw(new Line2D.Double(21, 14, 23, 12));
                break;
            }
            case PILA: {
                for (int i = 0; i < 4; i++) {
                    g.draw(new RoundRectangle2D.Double(5, 3 + i * 5, 14, 3.8, 1.5, 1.5));
                }
                break;
            }
            case LISTA: {
                for (int i = 0; i < 3; i++) {
                    g.draw(new RoundRectangle2D.Double(1 + i * 8, 9, 5, 6, 1.5, 1.5));
                    if (i < 2) {
                        g.draw(new Line2D.Double(6 + i * 8, 12, 9 + i * 8, 12));
                    }
                }
                break;
            }
            default:
                g.draw(new Ellipse2D.Double(4, 4, 16, 16));
        }
    }

    private static void nodo(Graphics2D g, double x, double y, double r, Color color) {
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
        g.setColor(color);
        g.draw(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    private static void estrella(Graphics2D g, double x, double y, double r) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x, y - r);
        p.quadTo(x, y, x + r, y);
        p.quadTo(x, y, x, y + r);
        p.quadTo(x, y, x - r, y);
        p.quadTo(x, y, x, y - r);
        g.fill(p);
    }

    /**
     * Logo de SmartETL: cuadro con degradado azul, una base de datos y
     * encima un pequeno arbol de nodos (datos que se ordenan en estructuras).
     */
    public static BufferedImage logo(int tamano) {
        BufferedImage img = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(tamano / 64.0, tamano / 64.0);
        g.setPaint(new GradientPaint(0, 0, new Color(0x2F80ED), 64, 64, new Color(0x1E3A5F)));
        g.fill(new RoundRectangle2D.Double(0, 0, 64, 64, 18, 18));

        // base de datos
        g.setColor(new Color(255, 255, 255, 235));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(12, 30, 24, 8));
        g.draw(new Line2D.Double(12, 34, 12, 50));
        g.draw(new Line2D.Double(36, 34, 36, 50));
        g.draw(new java.awt.geom.Arc2D.Double(12, 46, 24, 8, 180, 180, java.awt.geom.Arc2D.OPEN));
        g.draw(new java.awt.geom.Arc2D.Double(12, 39, 24, 8, 180, 180, java.awt.geom.Arc2D.OPEN));

        // arbol de nodos que sale de los datos
        Color verde = new Color(0x6FE3A0);
        g.setColor(verde);
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(24, 28, 44, 14));
        g.draw(new Line2D.Double(44, 14, 38, 26));
        g.draw(new Line2D.Double(44, 14, 52, 26));
        g.fill(new Ellipse2D.Double(39.5, 9.5, 9, 9));
        g.fill(new Ellipse2D.Double(34.5, 23, 7, 7));
        g.fill(new Ellipse2D.Double(48.5, 23, 7, 7));

        // chispa de la IA
        g.setColor(new Color(0xFFD166));
        estrella(g, 52, 46, 7);
        g.dispose();
        return img;
    }
}
