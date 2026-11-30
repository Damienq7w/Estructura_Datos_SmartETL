package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import algoritmos.DFS;
import algoritmos.Ordenamiento;
import etl.EjecutorETL;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.ListaSecuencial;
import menu.EstadoETL;
import model.CasoDiario;
import model.Condado;

/**
 * Pestana Ordenamiento: ranking de una fecha con insercion y con seleccion,
 * y sus comparaciones e intercambios lado a lado. Tambien el DFS y los ciclos.
 *
 * Responsable: KENNETH. Detalle en docs/equipo/cierre/Kenneth.md
 *
 * Usa: algoritmos.Ordenamiento (rankingPorCasosEnFecha, insercion, seleccion,
 * getComparaciones, getIntercambios) y algoritmos.DFS (recorrer, tieneCiclo).
 */
public class PanelOrdenamiento extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelOrdenamiento(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JTextField fecha = new JTextField("2021-03-07", 10);
        JTextField cuantos = new JTextField("10", 4);
        JTextField fips = new JTextField("01001", 6);
        JButton comparar = new JButton("Ranking: insercion vs seleccion");
        JButton dfs = new JButton("DFS y ciclos");

        comparar.addActionListener(e -> {
            String fechaElegida = fecha.getText().trim();
            String topElegido = cuantos.getText().trim();
            Componentes.enSegundoPlano(comparar, salida, () -> mostrarRanking(fechaElegida, topElegido));
        });
        dfs.addActionListener(e -> {
            String fipsElegido = fips.getText().trim();
            Componentes.enSegundoPlano(dfs, salida, () -> mostrarDfs(fipsElegido));
        });

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Fecha:"));
        controles.add(fecha);
        controles.add(new JLabel("Top:"));
        controles.add(cuantos);
        controles.add(comparar);
        controles.add(new JLabel("FIPS DFS:"));
        controles.add(fips);
        controles.add(dfs);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) throws Exception {
        Componentes.mostrarSolo("Prueba: PanelOrdenamiento", new PanelOrdenamiento(Componentes.estadoDePrueba()));
    }

    private String mostrarRanking(String fecha, String textoTop) {
        if (!fecha.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return "Escribe la fecha con el formato AAAA-MM-DD.";
        }
        try {
            LocalDate.parse(fecha);
        } catch (DateTimeParseException e) {
            return "La fecha " + fecha + " no es válida.";
        }
        int top = leerTop(textoTop);
        EjecutorETL etl = Componentes.etlListo(estado);
        ListaEnlazada<CasoDiario> validos = etl.getCasosValidos();

        ListaSecuencial<CasoDiario> porInsercion = copiarDeFecha(validos, fecha);
        if (porInsercion.estaVacia()) {
            return "No hay casos válidos para " + fecha + ".";
        }
        ListaSecuencial<CasoDiario> porSeleccion = new ListaSecuencial<>();
        for (CasoDiario caso : porInsercion) {
            porSeleccion.insertar(caso);
        }
        algoritmos.Comparador<CasoDiario> comparador = PanelOrdenamiento::compararCasosDescendente;
        Ordenamiento insercion = new Ordenamiento();
        Ordenamiento seleccion = new Ordenamiento();
        long inicioInsercion = System.nanoTime();
        insercion.insercion(porInsercion, comparador);
        double tiempoInsercion = (System.nanoTime() - inicioInsercion) / 1_000_000.0;

        long inicioSeleccion = System.nanoTime();
        seleccion.seleccion(porSeleccion, comparador);
        double tiempoSeleccion = (System.nanoTime() - inicioSeleccion) / 1_000_000.0;

        StringBuilder texto = new StringBuilder();
        texto.append("Ranking de casos para ").append(fecha)
                .append(" (").append(porInsercion.tamanio()).append(" registros)\n\n");
        texto.append("Tiempo aproximado de ordenamiento, sin filtrar ni copiar.\n");
        texto.append(String.format("%-12s %15s %15s %12s%n", "Metodo", "Comparaciones",
                "Intercambios", "Tiempo ms"));
        texto.append(String.format("%-12s %15d %15d %12.3f%n", "Insercion",
                insercion.getComparaciones(), insercion.getIntercambios(), tiempoInsercion));
        texto.append(String.format("%-12s %15d %15d %12.3f%n%n", "Seleccion",
                seleccion.getComparaciones(), seleccion.getIntercambios(), tiempoSeleccion));

        boolean coinciden = rankingCoincide(porInsercion, porSeleccion);
        if (!coinciden) {
            texto.append("Los algoritmos produjeron rankings distintos.\n");
        }
        int limite = Math.min(top, porInsercion.tamanio());
        texto.append("Top ").append(limite)
                .append(coinciden ? " (ambos métodos):\n" : " (inserción / selección):\n");
        for (int i = 0; i < limite; i++) {
            CasoDiario caso = porInsercion.obtener(i);
            texto.append(String.format("%2d. %s | %s | casos=%d", i + 1,
                    caso.getFips(), caso.getCondado(), caso.getCasos()));
            if (!coinciden) {
                CasoDiario seleccionado = porSeleccion.obtener(i);
                texto.append(String.format(" / %s | %s | casos=%d", seleccionado.getFips(),
                        seleccionado.getCondado(), seleccionado.getCasos()));
            }
            texto.append('\n');
        }
        return texto.toString();
    }

    private String mostrarDfs(String fips) {
        if (!fips.matches("[0-9]{5}")) {
            return "Escribe un FIPS de cinco dígitos, por ejemplo 01001.";
        }
        EjecutorETL etl = Componentes.etlListo(estado);
        Grafo<Condado> grafo = etl.getGrafo();
        Condado origen = buscarPorFips(grafo, fips);
        if (origen == null) {
            return "No existe un condado con FIPS " + fips + ".";
        }

        DFS<Condado> dfs = new DFS<>();
        ListaEnlazada<Condado> recorrido = dfs.recorrer(grafo, origen);
        ListaEnlazada<Condado> ciclo = dfs.ejemploCiclo(grafo);
        StringBuilder texto = new StringBuilder();
        texto.append("DFS desde ").append(origen.getFips()).append(" ")
                .append(origen.getNombre()).append("\n");
        texto.append("Alcanza ").append(recorrido.tamanio()).append(" condados. Primeros 20:\n");
        int posicion = 0;
        for (Condado condado : recorrido) {
            if (posicion++ == 20) {
                break;
            }
            texto.append(String.format("%2d. %s %s%n", posicion, condado.getFips(),
                    condado.getNombre()));
        }
        texto.append("\nTiene ciclo: ").append(!ciclo.estaVacia() ? "si" : "no");
        if (!ciclo.estaVacia()) {
            texto.append("\nEjemplo: ");
            for (Condado condado : ciclo) {
                if (texto.charAt(texto.length() - 1) != ' ') {
                    texto.append(" -> ");
                }
                texto.append(condado.getFips());
            }
        }
        return texto.toString();
    }

    private static int leerTop(String texto) {
        try {
            int top = Integer.parseInt(texto);
            if (top <= 0) {
                throw new NumberFormatException();
            }
            return top;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El top debe ser un entero positivo.");
        }
    }

    private static ListaSecuencial<CasoDiario> copiarDeFecha(
            ListaEnlazada<CasoDiario> casos, String fecha) {
        ListaSecuencial<CasoDiario> copia = new ListaSecuencial<>();
        for (CasoDiario caso : casos) {
            if (fecha.equals(caso.getFecha())) {
                copia.insertar(caso);
            }
        }
        return copia;
    }

    private static int compararCasosDescendente(CasoDiario primero, CasoDiario segundo) {
        int comparacion = Integer.compare(segundo.getCasos(), primero.getCasos());
        return comparacion != 0 ? comparacion : primero.getFips().compareTo(segundo.getFips());
    }

    private static boolean rankingCoincide(ListaSecuencial<CasoDiario> primero,
                                            ListaSecuencial<CasoDiario> segundo) {
        if (primero.tamanio() != segundo.tamanio()) {
            return false;
        }
        for (int i = 0; i < primero.tamanio(); i++) {
            if (!primero.obtener(i).equals(segundo.obtener(i))) {
                return false;
            }
        }
        return true;
    }

    private static Condado buscarPorFips(Grafo<Condado> grafo, String fips) {
        for (estructuras.Vertice<Condado> vertice : grafo.getVertices()) {
            if (fips.equals(vertice.getDato().getFips())) {
                return vertice.getDato();
            }
        }
        return null;
    }
}
