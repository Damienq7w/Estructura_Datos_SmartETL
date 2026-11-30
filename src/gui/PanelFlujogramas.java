package gui;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import menu.EstadoETL;

/** Visualiza los siete flujogramas generados desde las bitacoras. */
public class PanelFlujogramas extends JPanel {
    public static final String[] DIAGRAMAS = {
        "etl.md", "cola.md", "pila.md", "lista.md", "bst.md", "bfs.md", "dfs.md"
    };
    private static final String[] RESPONSABLES = {
        "Josue", "Joel", "Kenneth", "Kenneth", "Damian", "Joel", "Kenneth"
    };
    private static final Path CARPETA = Path.of("output", "diagramas");
    private final JTextArea salida = Componentes.areaResultado();

    public PanelFlujogramas(EstadoETL estado) {
        super(new BorderLayout());
        JComboBox<String> elegir = new JComboBox<>(DIAGRAMAS);
        JButton ver = new JButton("Ver texto");
        JButton abrir = new JButton("Abrir dibujado en el navegador");
        JButton todos = new JButton("Estado de los 7");

        ver.addActionListener(e -> {
            String nombre = (String) elegir.getSelectedItem();
            Componentes.enSegundoPlano(ver, salida, () -> leerDiagrama(nombre));
        });
        abrir.addActionListener(e -> {
            String nombre = (String) elegir.getSelectedItem();
            Componentes.enSegundoPlano(abrir, salida, () -> abrirDiagrama(nombre));
        });
        todos.addActionListener(e -> Componentes.enSegundoPlano(todos, salida,
                PanelFlujogramas::estadoDiagramas));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(elegir);
        controles.add(ver);
        controles.add(abrir);
        controles.add(todos);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    private static int indice(String nombre) {
        for (int i = 0; i < DIAGRAMAS.length; i++) {
            if (DIAGRAMAS[i].equals(nombre)) return i;
        }
        throw new IllegalArgumentException("Diagrama desconocido: " + nombre);
    }

    private static String falta(String nombre) {
        return "Falta: lo genera " + RESPONSABLES[indice(nombre)] + " (" + nombre + ")";
    }

    public static String leerDiagrama(String nombre) throws IOException {
        indice(nombre);
        Path archivo = CARPETA.resolve(nombre);
        return Files.isRegularFile(archivo)
                ? Files.readString(archivo, StandardCharsets.UTF_8) : falta(nombre);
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

    private static String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static Path crearHtml(String nombre) throws IOException {
        indice(nombre);
        Path archivo = CARPETA.resolve(nombre);
        if (!Files.isRegularFile(archivo)) throw new IOException(falta(nombre));
        String mermaid = extraerMermaid(Files.readString(archivo, StandardCharsets.UTF_8));
        Path html = Files.createTempFile("smartetl-flujograma-", ".html");
        String contenido = "<!doctype html><html lang=\"es\"><head>"
                + "<meta charset=\"UTF-8\"><title>SmartETL - " + nombre + "</title>"
                + "<style>body{font-family:Arial,sans-serif;margin:24px}"
                + ".mermaid{overflow:auto}</style></head><body><h1>" + nombre + "</h1>"
                + "<p>Se necesita conexion a Internet para dibujar con Mermaid.</p>"
                + "<pre class=\"mermaid\">" + escaparHtml(mermaid) + "</pre>"
                + "<script src=\"https://cdn.jsdelivr.net/npm/mermaid@10.9.1/dist/mermaid.min.js\"></script>"
                + "<script>if(window.mermaid){mermaid.initialize({startOnLoad:true,"
                + "securityLevel:'strict'});}else{document.body.insertAdjacentHTML('afterbegin',"
                + "'<p>No se pudo cargar Mermaid. Revise su conexion a Internet.</p>');}</script>"
                + "</body></html>";
        Files.writeString(html, contenido, StandardCharsets.UTF_8);
        return html;
    }

    private static String abrirDiagrama(String nombre) throws IOException {
        indice(nombre);
        if (!Files.isRegularFile(CARPETA.resolve(nombre))) return falta(nombre);
        Path html = crearHtml(nombre);
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            return "No hay navegador disponible. Abra manualmente: " + html.toUri();
        }
        Desktop.getDesktop().browse(html.toUri());
        return "Abierto: " + nombre + "\nHTML: " + html
                + "\nMermaid necesita conexion a Internet para dibujarse.";
    }

    public static void main(String[] args) {
        Componentes.mostrarSolo("Prueba: PanelFlujogramas", new PanelFlujogramas(new EstadoETL()));
    }
}
