package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;

import menu.EstadoETL;

/**
 * Pestana Flujogramas: los siete diagramas dibujados dentro de la ventana
 * (LienzoFlujograma), sin abrir el navegador. A la izquierda se elige el
 * diagrama; a la derecha se ve animado, o su texto Mermaid.
 */
public class PanelFlujogramas extends JPanel {
    public static final String[] DIAGRAMAS = {
        "etl.md", "cola.md", "pila.md", "lista.md", "bst.md", "bfs.md", "dfs.md"
    };
    private static final String[] TIPOS = {
        "Proceso completo", "Estructura lineal", "Estructura lineal", "Estructura lineal",
        "Arbol", "Grafo", "Grafo"
    };
    private static final String[] TITULOS = {
        "Proceso ETL", "Cola", "Pila", "Lista enlazada", "Arbol BST: busqueda",
        "Grafo: recorrido BFS", "Grafo: recorrido DFS"
    };
    private static final String[] DESCRIPCIONES = {
        "Extraer, transformar, separar validos y rechazados y cargar.",
        "Encolar y desencolar: el primero en entrar es el primero en salir.",
        "Apilar y desapilar: el ultimo en entrar es el primero en salir.",
        "Insertar, enlazar y comparar nodos al recorrer la lista.",
        "Cada comparacion decide ir a la izquierda o a la derecha hasta encontrar el FIPS.",
        "Visitar por niveles: encolar vecinos y saltar los ya visitados.",
        "Ir en profundidad con una pila: apilar vecinos, desapilar y visitar."
    };
    private static final Path CARPETA = Path.of("output", "diagramas");

    private final LienzoFlujograma lienzo = new LienzoFlujograma();
    private final JTextArea texto = Componentes.areaResultado();
    private final JLabel titulo = new JLabel();
    private final JLabel descripcion = new JLabel();
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel vista = new JPanel(tarjetas);
    private final JToggleButton verTexto = new JToggleButton("Ver texto Mermaid");
    private final JList<String> lista = new JList<>(DIAGRAMAS);

    public PanelFlujogramas(EstadoETL estado) {
        super(new BorderLayout(12, 0));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new Renglon());
        lista.setFixedCellHeight(58);
        lista.setBackground(Tema.TARJETA);
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarElegido();
            }
        });
        JScrollPane izquierda = new JScrollPane(lista);
        izquierda.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        izquierda.setPreferredSize(new java.awt.Dimension(250, 0));
        add(izquierda, BorderLayout.WEST);

        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.PRIMARIO);
        descripcion.setFont(Tema.NORMAL);
        descripcion.setForeground(Tema.SUAVE);
        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(descripcion);

        JButton repetir = Tema.principal(new JButton("Repetir animacion"));
        JButton recargar = new JButton("Recargar");
        JButton estadoTodos = new JButton("Estado de los 7");
        repetir.addActionListener(e -> {
            verTexto.setSelected(false);
            tarjetas.show(vista, "dibujo");
            lienzo.reiniciarAnimacion();
        });
        recargar.addActionListener(e -> mostrarElegido());
        verTexto.addActionListener(e -> tarjetas.show(vista, verTexto.isSelected() ? "texto" : "dibujo"));
        estadoTodos.addActionListener(e -> {
            texto.setText(estadoDiagramas());
            texto.setCaretPosition(0);
            verTexto.setSelected(true);
            tarjetas.show(vista, "texto");
        });
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(repetir);
        botones.add(verTexto);
        botones.add(recargar);
        botones.add(estadoTodos);

        JPanel cabecera = new JPanel(new BorderLayout(10, 0));
        cabecera.add(textos, BorderLayout.CENTER);
        cabecera.add(botones, BorderLayout.EAST);

        JScrollPane dibujo = new JScrollPane(lienzo);
        dibujo.setBorder(null);
        dibujo.getVerticalScrollBar().setUnitIncrement(16);
        vista.add(dibujo, "dibujo");
        vista.add(new JScrollPane(texto), "texto");
        vista.setBorder(BorderFactory.createLineBorder(Tema.BORDE));

        JPanel derecha = new JPanel(new BorderLayout(0, 10));
        derecha.setOpaque(false);
        derecha.add(Tema.tarjeta(cabecera), BorderLayout.NORTH);
        derecha.add(vista, BorderLayout.CENTER);
        add(derecha, BorderLayout.CENTER);

        lista.setSelectedIndex(0);
    }

    /** Lee el archivo elegido y lo dibuja; si falta o no se entiende, lo dice en el texto. */
    private void mostrarElegido() {
        int i = Math.max(0, lista.getSelectedIndex());
        String nombre = DIAGRAMAS[i];
        titulo.setText(TITULOS[i]);
        descripcion.setText(DESCRIPCIONES[i]);
        descripcion.setToolTipText("output/diagramas/" + nombre);
        try {
            String contenido = leerDiagrama(nombre);
            texto.setText(contenido);
            texto.setCaretPosition(0);
            lienzo.mostrar(LienzoFlujograma.leer(extraerMermaid(contenido)));
            if (!verTexto.isSelected()) {
                tarjetas.show(vista, "dibujo");
            }
        } catch (IOException | IllegalArgumentException e) {
            lienzo.mostrar(null);
            texto.setText(e.getMessage().startsWith("Falta") ? e.getMessage()
                    : "No se pudo dibujar " + nombre + ": " + e.getMessage());
            verTexto.setSelected(true);
            tarjetas.show(vista, "texto");
        }
    }

    /** Cada renglon de la lista: titulo en negrita y responsable abajo. */
    private static final class Renglon extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean elegido, boolean foco) {
            JLabel l = (JLabel) super.getListCellRendererComponent(lista, valor, indice, elegido, foco);
            boolean existe = Files.isRegularFile(CARPETA.resolve(DIAGRAMAS[indice]));
            String color = elegido ? "#FFFFFF" : "#64748B";
            l.setText("<html><span style='font-size:11px'><b>" + (indice + 1) + ". " + TITULOS[indice]
                    + "</b></span><br><span style='color:" + color + "'>" + TIPOS[indice]
                    + (existe ? "" : " · falta") + "</span></html>");
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 1, 0, elegido ? Tema.ACENTO : Tema.TARJETA),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            l.setBackground(elegido ? Tema.PRIMARIO : Tema.TARJETA);
            l.setForeground(elegido ? Color.WHITE : Tema.TEXTO);
            l.setFont(l.getFont().deriveFont(Font.PLAIN));
            return l;
        }
    }

    private static int indice(String nombre) {
        for (int i = 0; i < DIAGRAMAS.length; i++) {
            if (DIAGRAMAS[i].equals(nombre)) return i;
        }
        throw new IllegalArgumentException("Diagrama desconocido: " + nombre);
    }

    private static String falta(String nombre) {
        return "Falta: todavia no se genero " + nombre;
    }

    public static String leerDiagrama(String nombre) throws IOException {
        indice(nombre);
        Path archivo = CARPETA.resolve(nombre);
        if (!Files.isRegularFile(archivo)) {
            throw new IOException(falta(nombre));
        }
        return Files.readString(archivo, StandardCharsets.UTF_8);
    }

    public static String estadoDiagramas() {
        StringBuilder texto = new StringBuilder("Estado de los 7 flujogramas\n\n");
        int presentes = 0;
        for (String nombre : DIAGRAMAS) {
            if (Files.isRegularFile(CARPETA.resolve(nombre))) {
                texto.append("Existe: ").append(nombre).append('\n');
                presentes++;
            } else {
                texto.append(falta(nombre)).append('\n');
            }
        }
        return texto.append("\nDisponibles: ").append(presentes)
                .append("/7; faltantes: ").append(7 - presentes).toString();
    }

    public static String extraerMermaid(String markdown) {
        Matcher bloque = Pattern.compile(
                "(?m)^```mermaid[ \\t]*\\r?\\n([\\s\\S]*?)^```[ \\t]*\\r?$"
        ).matcher(markdown);
        if (!bloque.find() || bloque.group(1).isBlank()) {
            throw new IllegalArgumentException("El archivo no contiene un bloque mermaid valido");
        }
        return bloque.group(1).strip();
    }

    public static void main(String[] args) {
        Tema.aplicar();
        Componentes.mostrarSolo("Prueba: PanelFlujogramas", new PanelFlujogramas(new EstadoETL()));
    }
}
