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
        pestanas.addTab("ETL", Tema.seccion("Proceso ETL",                          
                "Extraer los tres archivos, validar cada fila y cargar los datos limpios.",
                new PanelETL(estado, barraEstado)));
        pestanas.addTab("Errores", Tema.seccion("Errores del ETL",                  
                "Rechazos por motivo y los ultimos errores guardados en la pila.",
                new PanelErrores(estado)));
        pestanas.addTab("Arbol", Tema.seccion("Arbol binario de busqueda",         
                "Buscar un condado por FIPS y comparar contra la lista enlazada.",
                new PanelArbol(estado)));
        pestanas.addTab("Grafo", Tema.seccion("Grafo de vecindad",                 
                "Vecinos de un condado, recorrido BFS, ruta mas corta y componentes conexas.",
                new PanelGrafo(estado)));
        pestanas.addTab("Ordenamiento", Tema.seccion("Ordenamiento",               
                "Ranking de condados por casos: insercion contra seleccion, y DFS con ciclos.",
                new PanelOrdenamiento(estado)));
        pestanas.addTab("Flujogramas", Tema.seccion("Flujogramas",                 
                "Los siete diagramas, dibujados y animados aqui mismo. Pase el raton por un nodo.",
                new PanelFlujogramas(estado)));
        pestanas.addTab("Reporte IA", Tema.seccion("Reporte final con IA",         
                "Pegue su clave de Gemini, pruebela y genere el PDF con cifras y diagramas.",
                new PanelReporte(estado)));
        add(pestanas, BorderLayout.CENTER);

        barraEstado.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        barraEstado.setForeground(Tema.SUAVE);
        add(barraEstado, BorderLayout.SOUTH);

        setSize(1280, 820);
        setLocationRelativeTo(null);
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
