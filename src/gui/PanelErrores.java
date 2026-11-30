package gui;

import algoritmos.BFS;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import estructuras.Grafo;
import estructuras.Pila;
import etl.EjecutorETL;
import ia.PromptsGrafoErrores;
import menu.EstadoETL;
import model.Condado;
import model.ErrorETL;
import model.ResumenETL;
import model.TipoError;

/**
 * Pestana Errores: rechazos por motivo y ultimos errores de la pila.
 *
 * Responsable: LUIS. Detalle en docs/equipo/cierre/Luis.md
 *
 * Usa: Componentes.etlListo(estado).getResumen() para los numeros y la
 * pila de errores del ETL.
 *
 * IMPORTANTE: la pila se recorre con su iterador (for-each), nunca con
 * desapilar. Si se desapila, Load ya no puede escribir errores_etl.txt.
 */
public class PanelErrores extends JPanel {

    /** Cuantos errores se muestran desde la cima. */
    public static final int CANTIDAD_ULTIMOS = 20;

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelErrores(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JTextField filtro = new JTextField("", 18);
        JButton rechazos = new JButton("Rechazos por motivo");
        JButton ultimos = new JButton("Ultimos errores");
        JButton filtrar = new JButton("Filtrar por tipo");
        JTextField fipsGrafo = new JTextField("01001", 6);
        JButton prompts = new JButton("Generar prompts IA");

        rechazos.addActionListener(e -> Componentes.enSegundoPlano(rechazos, salida,
                () -> textoRechazos(etlListo().getResumen())));
        ultimos.addActionListener(e -> Componentes.enSegundoPlano(ultimos, salida,
                () -> textoUltimos(etlListo().getErrores(), null)));
        filtrar.addActionListener(e -> Componentes.enSegundoPlano(filtrar, salida,
                () -> textoFiltrado(etlListo().getErrores(), filtro.getText())));
        prompts.addActionListener(e -> Componentes.enSegundoPlano(prompts, salida,
                () -> generarPrompts(fipsGrafo.getText())));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(rechazos);
        controles.add(ultimos);
        controles.add(new JLabel("Tipo:"));
        controles.add(filtro);
        controles.add(filtrar);
        controles.add(new JLabel("FIPS para IA:"));
        controles.add(fipsGrafo);
        controles.add(prompts);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelErrores", new PanelErrores(Componentes.estadoDePrueba()));
    }

    private EjecutorETL etlListo() {
        return Componentes.etlListo(estado);
    }

    // ---------------------------------------------------------------------
    // Boton "Generar prompts IA"
    // ---------------------------------------------------------------------

    /**
     * Arma los prompts explicar_grafo y analizar_errores con los numeros de
     * esta ejecucion y los guarda en output/ia/prompts/. Despues se pegan
     * a mano en Gemini (modo manual).
     */
    private String generarPrompts(String fips) {
        try {
            EjecutorETL etl = etlListo();
            Grafo<Condado> grafo = etl.getGrafo();
            int componentes = new BFS<Condado>().contarComponentes(grafo);

            PromptsGrafoErrores generador = new PromptsGrafoErrores();
            String grafoTexto = generador.generarExplicarGrafo(grafo, componentes, fips);
            String erroresTexto = generador.generarAnalizarErrores(etl.getResumen());
            Path rutaGrafo = generador.guardar(PromptsGrafoErrores.EXPLICAR_GRAFO, grafoTexto);
            Path rutaErrores = generador.guardar(PromptsGrafoErrores.ANALIZAR_ERRORES, erroresTexto);

            return "Prompts guardados:\n  " + rutaGrafo + "\n  " + rutaErrores
                    + "\n\nPegalos en Gemini y guarda cada respuesta en output/ia/respuestas/.\n\n"
                    + "===== " + PromptsGrafoErrores.EXPLICAR_GRAFO + " =====\n" + grafoTexto
                    + "\n===== " + PromptsGrafoErrores.ANALIZAR_ERRORES + " =====\n" + erroresTexto;
        } catch (Exception ex) {
            return "No se pudieron generar los prompts: " + ex.getMessage();
        }
    }

    // ---------------------------------------------------------------------
    // Boton "Rechazos por motivo"
    // ---------------------------------------------------------------------

    /** Una tabla de texto por archivo con la cantidad de cada TipoError y el total. */
    public static String textoRechazos(ResumenETL resumen) {
        return tabla("CASOS", resumen.getCasos())
                + tabla("CONDADOS", resumen.getCondados())
                + tabla("VECINDAD", resumen.getVecindad());
    }

    private static String tabla(String titulo, ResumenETL.Contadores contadores) {
        StringBuilder texto = new StringBuilder("== ").append(titulo).append(" ==\n");
        texto.append(String.format("  %-22s %10s\n", "Tipo de error", "Cantidad"));
        int total = 0;
        for (TipoError tipo : TipoError.values()) {
            int cantidad = contadores.getRechazadosPorTipo(tipo);
            total += cantidad;
            texto.append(String.format("  %-22s %10d\n", tipo, cantidad));
        }
        texto.append(String.format("  %-22s %10d\n\n", "TOTAL", total));
        return texto.toString();
    }

    // ---------------------------------------------------------------------
    // Boton "Ultimos errores" y filtro por tipo
    // ---------------------------------------------------------------------

    /** Convierte el texto a TipoError; si esta vacio muestra todos. */
    public static String textoFiltrado(Pila<ErrorETL> pila, String texto) {
        String limpio = texto == null ? "" : texto.trim().toUpperCase();
        if (limpio.isEmpty()) {
            return textoUltimos(pila, null);
        }
        try {
            return textoUltimos(pila, TipoError.valueOf(limpio));
        } catch (IllegalArgumentException e) {
            StringBuilder aviso = new StringBuilder("No existe el tipo \"").append(texto.trim())
                    .append("\". Tipos validos:\n");
            for (TipoError tipo : TipoError.values()) {
                aviso.append("  ").append(tipo).append('\n');
            }
            return aviso.toString();
        }
    }

    /**
     * Los primeros CANTIDAD_ULTIMOS errores desde la cima (los mas recientes).
     * Si filtro no es null, solo los de ese tipo.
     * Recorre con el iterador: la pila queda intacta.
     */
    public static String textoUltimos(Pila<ErrorETL> pila, TipoError filtro) {
        StringBuilder texto = new StringBuilder("Errores en la pila: ").append(pila.tamanio()).append('\n');
        if (filtro != null) {
            texto.append("Filtro: ").append(filtro).append('\n');
        }
        texto.append("Ultimos ").append(CANTIDAD_ULTIMOS).append(" (desde la cima):\n");

        int mostrados = 0;
        int coincidencias = 0;
        for (ErrorETL error : pila) {              // iterador, NO desapilar
            if (filtro != null && error.getTipo() != filtro) {
                continue;
            }
            coincidencias++;
            if (mostrados < CANTIDAD_ULTIMOS) {
                texto.append(String.format("%2d. ", ++mostrados)).append(error.mostrar()).append('\n');
            }
        }
        if (coincidencias == 0) {
            texto.append("(no hay errores").append(filtro != null ? " de tipo " + filtro : "").append(")\n");
        } else if (filtro != null) {
            texto.append("Total de errores ").append(filtro).append(": ").append(coincidencias).append('\n');
        }
        return texto.toString();
    }
}
