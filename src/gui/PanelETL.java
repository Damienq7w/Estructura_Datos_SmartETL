package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import etl.EjecutorETL;
import etl.Load;
import menu.EstadoETL;
import model.ResumenETL;
import model.TipoError;

/**
 * Pestana ETL: correr el proceso paso a paso o completo y ver el resumen.
 *
 * Usa: estado.nuevoEtl(datosDePrueba), EjecutorETL.extraer(), transformar(),
 * cargar(), ejecutarTodo() y getResumen(). No calcula nada: solo muestra.
 * Cada boton llama a un metodo que devuelve el texto, asi se prueba sin ventana
 * (test/PruebaPaneles).
 */
public class PanelETL extends JPanel {

    private final EstadoETL estado;
    private final JLabel barraEstado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelETL(EstadoETL estado) {
        this(estado, null);
    }

    /** barraEstado: la etiqueta de abajo de la ventana; puede ser null. */
    public PanelETL(EstadoETL estado, JLabel barraEstado) {
        super(new BorderLayout());
        this.estado = estado;
        this.barraEstado = barraEstado;

        JCheckBox datosDePrueba = new JCheckBox("Usar datos de prueba (data/pruebas)");
        JButton extraer = new JButton("1. Extraer");
        JButton transformar = new JButton("2. Transformar");
        JButton cargar = new JButton("3. Cargar");
        JButton todo = Tema.principal(new JButton("ETL completo"));

        extraer.addActionListener(e -> {
            boolean prueba = datosDePrueba.isSelected();
            Componentes.enSegundoPlano(extraer, salida, () -> extraer(prueba));
        });
        transformar.addActionListener(e -> Componentes.enSegundoPlano(transformar, salida, this::transformar));
        cargar.addActionListener(e -> Componentes.enSegundoPlano(cargar, salida, this::cargar));
        todo.addActionListener(e -> {
            boolean prueba = datosDePrueba.isSelected();
            Componentes.enSegundoPlano(todo, salida, () -> ejecutarTodo(prueba));
        });

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(datosDePrueba);
        controles.add(extraer);
        controles.add(transformar);
        controles.add(cargar);
        controles.add(todo);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);

        salida.setText("PROCESO ETL\n\n"
                + "Como usar esta pestana:\n"
                + "  - Elija los datos: base real o datos de prueba (casilla de arriba).\n"
                + "  - Pulse ETL completo, o vaya paso a paso: 1. Extraer, 2. Transformar, 3. Cargar.\n"
                + "  - Con la base real (1,18 millones de filas) tarda unos segundos.\n"
                + "  - Las demas pestanas usan el resultado de esta.");
    }

    // ---------------------------------------------------------------
    // Lo que hace cada boton (devuelve el texto que se muestra)
    // ---------------------------------------------------------------

    public String extraer(boolean datosDePrueba) throws Exception {
        EjecutorETL etl = estado.nuevoEtl(datosDePrueba);
        etl.extraer();
        avisar("Extraido: " + (datosDePrueba ? "datos de prueba" : "base real") + " - falta transformar");
        return "PASO 1 - EXTRACT (" + (datosDePrueba ? "datos de prueba" : "base real") + ")\n\n"
                + "Cada fila cruda entro a su cola, sin revisarla:\n"
                + String.format("  Cola de casos:     %,12d filas%n", etl.getColaCasos().tamanio())
                + String.format("  Cola de condados:  %,12d filas%n", etl.getColaCondados().tamanio())
                + String.format("  Cola de vecindad:  %,12d filas%n", etl.getColaVecindad().tamanio())
                + "\nSiguiente: 2. Transformar.";
    }

    public String transformar() {
        EjecutorETL etl = estado.getEtl();
        if (etl == null) {
            throw new IllegalStateException("Primero extraiga los datos (paso 1)");
        }
        etl.transformar();
        ResumenETL r = etl.getResumen();
        avisar(VentanaPrincipal.estadoListo(r.getCasos().getValidos()));
        return "PASO 2 - TRANSFORM\n\nLas colas se vaciaron: cada fila fue a la lista de validos o a la pila de errores.\n\n"
                + textoResumen(r) + "\nSiguiente: 3. Cargar (escribe los archivos en output/).";
    }

    public String cargar() throws Exception {
        EjecutorETL etl = estado.getEtl();
        if (etl == null) {
            throw new IllegalStateException("Primero extraiga y transforme los datos");
        }
        ResumenETL r = etl.cargar();
        Load load = etl.getLoad();
        return "PASO 3 - LOAD\n\nArchivos escritos:\n"
                + "  " + load.ruta(Load.ARCHIVO_CASOS) + "\n"
                + "  " + load.ruta(Load.ARCHIVO_CONDADOS) + "\n"
                + "  " + load.ruta(Load.ARCHIVO_VECINDAD) + "\n"
                + "  " + load.ruta(Load.ARCHIVO_ERRORES) + "\n"
                + "  " + load.ruta(Load.ARCHIVO_REPORTE) + "\n\n"
                + textoResumen(r);
    }

    public String ejecutarTodo(boolean datosDePrueba) throws Exception {
        EjecutorETL etl = estado.nuevoEtl(datosDePrueba);
        ResumenETL r = etl.ejecutarTodo();
        avisar(VentanaPrincipal.estadoListo(r.getCasos().getValidos()));
        return "ETL COMPLETO (" + (datosDePrueba ? "datos de prueba" : "base real") + ")\n\n"
                + textoResumen(r) + "\nArchivos escritos en " + etl.getLoad().ruta("") + "\n"
                + "Ya puede usar las demas pestanas.";
    }

    /** El resumen en texto, con la misma forma que reporte_etl.txt. */
    public static String textoResumen(ResumenETL r) {
        StringBuilder t = new StringBuilder();
        t.append(String.format("%-14s %12s %12s %10s %12s %11s  %s%n",
                "Archivo", "Leidos", "Validos", "Reparados", "Advertencias", "Rechazados", "Cuadra"));
        fila(t, "Casos", r.getCasos());
        fila(t, "Condados", r.getCondados());
        fila(t, "Vecindad", r.getVecindad());
        t.append("\nRechazos por motivo (casos / condados / vecindad):\n");
        for (TipoError tipo : TipoError.values()) {
            int a = r.getCasos().getRechazadosPorTipo(tipo);
            int b = r.getCondados().getRechazadosPorTipo(tipo);
            int c = r.getVecindad().getRechazadosPorTipo(tipo);
            if (a + b + c > 0) {
                t.append(String.format("  %-26s %,8d / %,d / %,d%n", tipo, a, b, c));
            }
        }
        if (!r.getFechaMinima().isEmpty()) {
            t.append("\nResultado limpio\n");
            t.append("  Fechas: ").append(r.getFechaMinima()).append(" a ").append(r.getFechaMaxima()).append('\n');
            t.append(String.format("  Condados con casos: %,d%n", r.getCondadosConCasos()));
            t.append("  Condados con mas casos:\n");
            for (String linea : r.getCondadosConMasCasos()) {
                t.append("    - ").append(linea).append('\n');
            }
            t.append("  Estados con mas casos:\n");
            for (String linea : r.getEstadosConMasCasos()) {
                t.append("    - ").append(linea).append('\n');
            }
        }
        t.append("\nCuadre: ").append(r.cuadra() ? "SI (leidos = validos + rechazados)" : "NO")
                .append("   Tiempo: ").append(r.getTiempoMs()).append(" ms\n");
        return t.toString();
    }

    private static void fila(StringBuilder t, String nombre, ResumenETL.Contadores c) {
        t.append(String.format("%-14s %,12d %,12d %,10d %,12d %,11d  %s%n", nombre, c.getLeidos(),
                c.getValidos(), c.getReparados(), c.getAdvertencias(), c.getRechazados(),
                c.cuadra() ? "si" : "NO"));
    }

    private void avisar(String texto) {
        if (barraEstado != null) {
            SwingUtilities.invokeLater(() -> barraEstado.setText(texto));
        }
    }

    public static void main(String[] args) {
        Tema.aplicar();
        Componentes.mostrarSolo("Prueba: PanelETL", new PanelETL(new EstadoETL()));
    }
}
