package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import algoritmos.Busqueda;
import estructuras.ArbolBST;
import estructuras.ListaEnlazada;
import etl.EjecutorETL;
import menu.EstadoETL;
import model.CasoDiario;
import model.IndiceCondado;

/**
 * Pestana Arbol: buscar un condado por FIPS, comparar la busqueda en la lista
 * contra el arbol, y ver alturas y recorridos.
 *
 * Usa: etl.getArbol(), IndiceCondado.buscar, Busqueda.porFipsYFecha
 * y porFipsYFechaEnArbol, etl.getAlturaAntesDeRebalancear().
 */
public class PanelArbol extends JPanel {

    private static final int PRIMEROS = 10;

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();
    private final LienzoArbol lienzo = new LienzoArbol();

    public PanelArbol(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JTextField fips = new JTextField("06037", 6);
        JTextField fecha = new JTextField("2021-03-07", 10);
        JButton buscar = Tema.principal(new JButton("Buscar condado"));
        JButton comparar = new JButton("Lista vs arbol");
        JButton datos = new JButton("Altura y recorridos");

        buscar.addActionListener(e -> {
            String f = fips.getText();
            Componentes.enSegundoPlano(buscar, salida, () -> buscarCondado(f));
        });
        comparar.addActionListener(e -> {
            String f = fips.getText();
            String d = fecha.getText();
            Componentes.enSegundoPlano(comparar, salida, () -> compararBusquedas(f, d));
        });
        datos.addActionListener(e -> Componentes.enSegundoPlano(datos, salida, this::alturaYRecorridos));
        // clic en un nodo del dibujo: se busca ese condado
        lienzo.alElegirNodo(f -> {
            fips.setText(f);
            Componentes.enSegundoPlano(buscar, salida, () -> buscarCondado(f));
        });

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("FIPS:"));
        controles.add(fips);
        controles.add(new JLabel("Fecha:"));
        controles.add(fecha);
        controles.add(buscar);
        controles.add(comparar);
        controles.add(datos);
        add(Componentes.conResultado(controles, salida, lienzo), BorderLayout.CENTER);
    }

    public String buscarCondado(String fips) {
        String f = validarFips(fips);
        ArbolBST<IndiceCondado> arbol = Componentes.etlListo(estado).getArbol();
        IndiceCondado indice = IndiceCondado.buscar(arbol, f);
        int comparaciones = arbol.getComparaciones();
        dibujar(LienzoArbol.busqueda(arbol, f));
        if (indice == null) {
            return "No hay ningun condado con FIPS " + f + ".\n"
                    + "El arbol lo descarto en " + comparaciones + " comparaciones (sin recorrer los "
                    + String.format("%,d", arbol.tamanio()) + " nodos).";
        }
        ListaEnlazada<CasoDiario> historial = indice.getHistorial();
        StringBuilder t = new StringBuilder();
        t.append("CONDADO ").append(indice.getFips()).append(": ").append(indice.getNombre())
                .append(", ").append(indice.getEstado()).append("\n\n");
        t.append("Encontrado en ").append(comparaciones).append(" comparaciones dentro de un arbol de ")
                .append(String.format("%,d", arbol.tamanio())).append(" nodos y altura ")
                .append(arbol.altura()).append(".\n\n");
        if (historial.estaVacia()) {
            return t.append("No tiene casos validos (todos rechazados o sin datos).").toString();
        }
        CasoDiario mayor = historial.obtener(0);
        for (CasoDiario caso : historial) {
            if (caso.getCasos() > mayor.getCasos()) {
                mayor = caso;
            }
        }
        CasoDiario ultimo = historial.ultimo();
        t.append(String.format("Dias con datos:   %,d%n", historial.tamanio()));
        t.append("Primer registro:  ").append(historial.obtener(0).getFecha()).append('\n');
        t.append("Ultimo registro:  ").append(ultimo.getFecha())
                .append(String.format(" - %,d casos acumulados, %s muertes%n", ultimo.getCasos(),
                        ultimo.getMuertes() < 0 ? "sin dato de" : String.format("%,d", ultimo.getMuertes())));
        t.append("Maximo de casos:  ").append(String.format("%,d", mayor.getCasos()))
                .append(" el ").append(mayor.getFecha()).append('\n');
        return t.toString();
    }

    public String compararBusquedas(String fips, String fecha) {
        String f = validarFips(fips);
        String d = fecha == null ? "" : fecha.trim();
        if (!d.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Escriba la fecha como AAAA-MM-DD, por ejemplo 2021-03-07");
        }
        EjecutorETL etl = Componentes.etlListo(estado);
        Busqueda busqueda = new Busqueda();

        long t0 = System.nanoTime();
        CasoDiario enLista = busqueda.porFipsYFecha(etl.getCasosValidos(), f, d);
        double msLista = (System.nanoTime() - t0) / 1_000_000.0;
        int compLista = busqueda.getComparaciones();

        t0 = System.nanoTime();
        CasoDiario enArbol = busqueda.porFipsYFechaEnArbol(etl.getArbol(), f, d);
        double msArbol = (System.nanoTime() - t0) / 1_000_000.0;
        int compArbol = busqueda.getComparaciones();
        dibujar(LienzoArbol.busqueda(etl.getArbol(), f));

        StringBuilder t = new StringBuilder("BUSQUEDA COMPARADA: FIPS " + f + " en " + d + "\n\n");
        t.append(enArbol == null ? "No existe ese registro.\n\n"
                : "Registro: " + enArbol.getCondado() + ", " + enArbol.getEstado()
                        + String.format(" - %,d casos%n%n", enArbol.getCasos()));
        t.append(String.format("%-26s %15s %12s%n", "Estructura", "Comparaciones", "Tiempo ms"));
        t.append(String.format("%-26s %,15d %12.3f%n", "Lista enlazada (lineal)", compLista, msLista));
        t.append(String.format("%-26s %,15d %12.3f%n", "Arbol BST + historial", compArbol, msArbol));
        if (compArbol > 0) {
            t.append(String.format("%nEl arbol hizo %.1f veces menos comparaciones.%n", (double) compLista / compArbol));
        }
        t.append("\nLa lista revisa registro por registro (O(n)); el arbol baja por niveles\n"
                + "hasta el condado (O(log n)) y solo recorre el historial de ese condado.\n");
        if ((enLista == null) != (enArbol == null)) {
            t.append("\nATENCION: las dos busquedas no coinciden.\n");
        }
        return t.toString();
    }

    public String alturaYRecorridos() {
        EjecutorETL etl = Componentes.etlListo(estado);
        ArbolBST<IndiceCondado> arbol = etl.getArbol();
        dibujar(LienzoArbol.general(arbol));
        StringBuilder t = new StringBuilder("ARBOL BST DE CONDADOS (clave: FIPS)\n\n");
        t.append(String.format("Nodos:                        %,d%n", arbol.tamanio()));
        t.append(String.format("Condados fuera de catalogo:   %,d (aparecen en casos, no en condados.csv)%n",
                etl.getCondadosFueraDeCatalogo()));
        t.append("Altura antes de rebalancear:  ").append(etl.getAlturaAntesDeRebalancear()).append('\n');
        t.append("Altura despues (por medios):  ").append(arbol.altura()).append('\n');
        t.append(String.format("Altura minima posible:        %d (log2 de %,d)%n%n",
                (int) Math.ceil(Math.log(arbol.tamanio() + 1) / Math.log(2)), arbol.tamanio()));
        t.append(recorrido("InOrden (sale ordenado por FIPS)", arbol.inOrden()));
        t.append(recorrido("PreOrden (la raiz primero)", arbol.preOrden()));
        t.append(recorrido("PostOrden (la raiz al final)", arbol.postOrden()));
        return t.toString();
    }

    private static String recorrido(String titulo, ListaEnlazada<IndiceCondado> lista) {
        StringBuilder t = new StringBuilder(titulo + ", primeros " + PRIMEROS + ":\n  ");
        int i = 0;
        for (IndiceCondado indice : lista) {
            if (i++ == PRIMEROS) {
                break;
            }
            t.append(indice.getFips()).append(' ');
        }
        return t.append("\n\n").toString();
    }

    /** El dibujo se cambia en el hilo de la ventana. */
    private void dibujar(LienzoArbol.Vista vista) {
        javax.swing.SwingUtilities.invokeLater(() -> lienzo.mostrar(vista));
    }

    /** El FIPS siempre es texto de 5 digitos; "1001" se completa a "01001". */
    static String validarFips(String fips) {
        String f = fips == null ? "" : fips.trim();
        if (f.matches("\\d{4}")) {
            f = "0" + f;
        }
        if (!f.matches("\\d{5}")) {
            throw new IllegalArgumentException("El FIPS debe tener 5 digitos, por ejemplo 06037");
        }
        return f;
    }

    public static void main(String[] args) throws Exception {
        Tema.aplicar();
        Componentes.mostrarSolo("Prueba: PanelArbol", new PanelArbol(Componentes.estadoDePrueba()));
    }
}
