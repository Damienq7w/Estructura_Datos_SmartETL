package gui;

import java.awt.BorderLayout;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import menu.EstadoETL;

/**
 * Ventana del programa: una pestana por parte del proyecto.
 * Todas las pestanas comparten el mismo EstadoETL, asi lo que se corre
 * en la pestana ETL lo ven las demas.
 */
public class VentanaPrincipal extends JFrame {

    public static final String ESTADO_SIN_EJECUTAR = "ETL sin ejecutar";

    private final JLabel barraEstado = new JLabel(ESTADO_SIN_EJECUTAR);

    public VentanaPrincipal(EstadoETL estado) {
        super("SmartETL - Grupo 04");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        Tema.aplicar(); // antes de crear las pestanas, para que tomen el diseno

        add(Tema.encabezado("SmartETL-DS + IA",
                "Grupo 04 · Limpieza de casos COVID-19 por condado con estructuras de datos propias"),
                BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Tema.NEGRITA.deriveFont(14f));
        pestanas.addTab("Inicio", new PanelInicio(pestanas));
        pestanas.setTabComponentAt(0, etiquetaPestana("Inicio", Iconos.INICIO));
        agregar(pestanas, "ETL", Iconos.ETL, "Proceso ETL",
                "Extraer los tres archivos, validar cada fila y cargar los datos limpios.",
                new PanelETL(estado, barraEstado));
        agregar(pestanas, "Errores", Iconos.ERRORES, "Errores del ETL",
                "Rechazos por motivo y los ultimos errores guardados en la pila.",
                new PanelErrores(estado));
        agregar(pestanas, "Arbol", Iconos.ARBOL, "Arbol binario de busqueda",
                "Buscar un condado por FIPS y comparar contra la lista enlazada.",
                new PanelArbol(estado));
        agregar(pestanas, "Grafo", Iconos.GRAFO, "Grafo de vecindad",
                "Vecinos de un condado, recorrido BFS, ruta mas corta y componentes conexas.",
                new PanelGrafo(estado));
        agregar(pestanas, "Ordenamiento", Iconos.ORDEN, "Ordenamiento",
                "Ranking de condados por casos: insercion contra seleccion, y DFS con ciclos.",
                new PanelOrdenamiento(estado));
        agregar(pestanas, "Flujogramas", Iconos.FLUJO, "Flujogramas",
                "Los siete diagramas, dibujados y animados aqui mismo. Pase el raton por un nodo.",
                new PanelFlujogramas(estado));
        agregar(pestanas, "Reporte IA", Iconos.IA, "Reporte final con IA",
                "Pegue su clave de Gemini, pruebela y genere el PDF con cifras y diagramas.",
                new PanelReporte(estado));
        add(pestanas, BorderLayout.CENTER);

        barraEstado.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        barraEstado.setForeground(Tema.SUAVE);
        add(barraEstado, BorderLayout.SOUTH);

        setIconImage(Iconos.logo(64));
        setSize(1320, 860);
        setLocationRelativeTo(null);
    }

    /** Pestana con icono y, encima del panel, su titulo grande con el mismo icono. */
    private static void agregar(JTabbedPane pestanas, String nombre, String icono, String titulo,
            String descripcion, javax.swing.JComponent panel) {
        pestanas.addTab(nombre, Tema.seccion(titulo, descripcion, Iconos.icono(icono, 26, Tema.ACENTO), panel));
        pestanas.setTabComponentAt(pestanas.getTabCount() - 1, etiquetaPestana(nombre, icono));
    }

    /** Nombre de la pestana con su icono a la izquierda. */
    private static JLabel etiquetaPestana(String nombre, String icono) {
        JLabel l = new JLabel(nombre, Iconos.icono(icono, 17, Tema.PRIMARIO), JLabel.LEFT);
        l.setIconTextGap(7);
        l.setFont(Tema.NEGRITA.deriveFont(14f));
        l.setForeground(Tema.PRIMARIO);
        l.setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 6));
        return l;
    }

    public JLabel getBarraEstado() {
        return barraEstado;
    }

    public static String estadoListo(int casosValidos) {
        return String.format(Locale.forLanguageTag("es"), "ETL listo: %,d casos validos", casosValidos);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(new EstadoETL()).setVisible(true));
    }
}
