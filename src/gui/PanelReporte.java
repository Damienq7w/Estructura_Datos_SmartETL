package gui;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import estructuras.ListaEnlazada;
import etl.EjecutorETL;
import ia.AnalizadorIA;
import ia.Bitacora;
import ia.ClienteGemini;
import ia.GeneradorPrompt;
import ia.ReporteFinal;
import ia.Transicion;
import menu.EstadoETL;
import model.ResumenETL;

/**
 * Pestana Reporte IA: la clave de Gemini, el prompt, la respuesta y el
 * reporte final en HTML y PDF.
 *
 * Dos modos:
 *  - automatico: con la clave escrita en esta pestana (o en la variable de
 *    entorno GEMINI_API_KEY) el programa envia el prompt a Gemini;
 *  - manual: sin clave, se copia output/ia/prompts/reporte_final.txt en
 *    Gemini y se pega la respuesta en output/ia/respuestas/reporte_final.md.
 *
 * La clave solo vive en memoria: no se guarda en disco ni se muestra.
 */
public class PanelReporte extends JPanel {

    public static final String NOMBRE = "reporte_final";
    private static final Path EJEMPLO_REPORTE = Path.of("prompts", "ejemplos", "reporte.md");
    private static final Path EJEMPLO_FLUJOGRAMA = Path.of("prompts", "ejemplos", "flujograma.md");
    private static final Path REGISTRO = Path.of("output", "ia", "ejecuciones.md");

    private final EstadoETL estado;
    private final AnalizadorIA analizador = new AnalizadorIA();
    private final JTextArea salida = Componentes.areaResultado();
    private final JLabel estadoClave = new JLabel();

    private char[] clave = new char[0];
    private String origenRespuesta = AnalizadorIA.ORIGEN_MANUAL;

    public PanelReporte(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        // --- apartado de la clave ---
        JPasswordField campoClave = new JPasswordField(34);
        // editable por si Google cambia el nombre; hoy funciona gemini-3.5-flash
        JComboBox<String> campoModelo = new JComboBox<>(ClienteGemini.MODELOS);
        campoModelo.setEditable(true);
        campoModelo.setPrototypeDisplayValue("gemini-3.5-flash-lite-preview");
        JButton pegar = new JButton("Pegar");
        JCheckBox mostrar = new JCheckBox("Mostrar");
        JButton usarClave = Tema.principal(new JButton("Usar esta clave"));
        JButton probar = new JButton("Probar");
        JButton borrarClave = new JButton("Olvidar clave");
        JButton verModelos = new JButton("Ver modelos de mi clave");

        char eco = campoClave.getEchoChar();
        mostrar.setOpaque(false);
        mostrar.addActionListener(e -> campoClave.setEchoChar(mostrar.isSelected() ? (char) 0 : eco));
        Runnable pegarClave = () -> {
            try {
                Object copiado = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
                campoClave.setText(new String(ClienteGemini.limpiarClave(copiado.toString().toCharArray())));
                salida.setText("Clave pegada. Pulse \"Probar\" para comprobarla.");
            } catch (Exception ex) {
                salida.setText("No hay texto copiado. Copie la clave en AI Studio y vuelva a pulsar \"Pegar\".");
            }
        };
        pegar.addActionListener(e -> pegarClave.run());
        // clic derecho -> Pegar (Swing no trae menu propio en los campos)
        JPopupMenu menu = new JPopupMenu();
        JMenuItem itemPegar = new JMenuItem("Pegar");
        itemPegar.addActionListener(e -> pegarClave.run());
        menu.add(itemPegar);
        campoClave.setComponentPopupMenu(menu);
        verModelos.addActionListener(e -> Componentes.enSegundoPlano(verModelos, salida,
                () -> verModelosDeClave(campoModelo)));
        String deEntorno = System.getenv("GEMINI_API_KEY");
        if (deEntorno != null && !deEntorno.isBlank()) {
            clave = deEntorno.trim().toCharArray();
        }
        actualizarEstadoClave(deEntorno != null && !deEntorno.isBlank() ? "de la variable GEMINI_API_KEY" : "");

        usarClave.addActionListener(e -> {
            char[] escrita = ClienteGemini.limpiarClave(campoClave.getPassword());
            campoClave.setText("");
            if (escrita.length == 0) {
                salida.setText("Escriba la clave en el campo y pulse \"Usar esta clave\".\n"
                        + "La clave se crea gratis en https://aistudio.google.com/apikey");
                return;
            }
            borrar(clave);
            clave = escrita;
            actualizarEstadoClave("escrita en esta ventana");
            salida.setText("Clave lista (solo en memoria; se borra al cerrar el programa).\n"
                    + "Ahora: 1. Preparar prompt y 2. Enviar a Gemini.");
        });
        probar.addActionListener(e -> {
            char[] escrita = ClienteGemini.limpiarClave(campoClave.getPassword());
            if (escrita.length > 0) { // si hay una clave escrita, se prueba esa y queda en uso
                campoClave.setText("");
                borrar(clave);
                clave = escrita;
                actualizarEstadoClave("escrita en esta ventana");
            }
            String modelo = modeloElegido(campoModelo);
            Componentes.enSegundoPlano(probar, salida, () -> probarConexion(modelo));
        });
        borrarClave.addActionListener(e -> {
            borrar(clave);
            clave = new char[0];
            actualizarEstadoClave("");
            salida.setText("Clave olvidada. Queda el modo manual.");
        });

        JPanel filaClave = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaClave.add(new JLabel("Clave API de Gemini:"));
        filaClave.add(campoClave);
        filaClave.add(pegar);
        filaClave.add(mostrar);
        filaClave.add(usarClave);
        filaClave.add(probar);
        filaClave.add(borrarClave);

        JPanel filaModelo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaModelo.add(new JLabel("Modelo:"));
        filaModelo.add(campoModelo);
        filaModelo.add(verModelos);
        filaModelo.add(estadoClave);

        // --- pasos del reporte ---
        JButton preparar = new JButton("1. Preparar prompt");
        JButton enviar = Tema.principal(new JButton("2. Enviar a Gemini"));
        JButton leer = new JButton("2b. Leer respuesta manual");
        JButton pdf = Tema.principal(new JButton("3. Generar reporte PDF"));

        preparar.addActionListener(e -> Componentes.enSegundoPlano(preparar, salida, this::prepararPrompt));
        enviar.addActionListener(e -> {
            String modelo = modeloElegido(campoModelo);
            Componentes.enSegundoPlano(enviar, salida, () -> enviarAGemini(modelo));
        });
        leer.addActionListener(e -> Componentes.enSegundoPlano(leer, salida, this::leerRespuestaManual));
        pdf.addActionListener(e -> Componentes.enSegundoPlano(pdf, salida, () -> generarReporte(true)));

        JPanel filaPasos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaPasos.add(preparar);
        filaPasos.add(enviar);
        filaPasos.add(leer);
        filaPasos.add(pdf);

        JPanel controles = new JPanel(new GridLayout(3, 1));
        controles.add(filaClave);
        controles.add(filaModelo);
        controles.add(filaPasos);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);

        salida.setText("REPORTE FINAL CON IA\n\n"
                + "Como crear la clave (gratis):\n"
                + "  - Entre a aistudio.google.com/apikey con su cuenta de Google.\n"
                + "  - Pulse \"Create API key\" y copie la clave (empieza con AIza).\n"
                + "  - Aqui pulse \"Pegar\" (o clic derecho en el campo) y luego \"Probar\".\n"
                + "  - Si un modelo falla, elija otro o pulse \"Ver modelos de mi clave\".\n\n"
                + "Pasos del reporte:\n"
                + "  - Corra el ETL en la pestana ETL.\n"
                + "  - 1. Preparar prompt, 2. Enviar a Gemini, 3. Generar reporte PDF.\n"
                + "  - Sin clave: modo manual (copiar el prompt en Gemini y 2b. Leer respuesta).\n\n"
                + "El PDF sale en output/reportes/reporte_final.pdf con las cifras del ETL, "
                + "el analisis de Gemini y los 7 flujogramas.");
    }

    private static String modeloElegido(JComboBox<String> combo) {
        Object elegido = combo.getEditor().getItem();
        String modelo = elegido == null ? "" : elegido.toString().trim();
        return modelo.isEmpty() ? ClienteGemini.MODELO_POR_DEFECTO : modelo;
    }

    /** Boton Probar: una pregunta corta para saber si la clave y el modelo funcionan. No necesita el ETL. */
    public String probarConexion(String modelo) throws Exception {
        if (clave.length == 0) {
            return "Escriba la clave en el campo y pulse \"Probar\".\n"
                    + "La clave se crea gratis en https://aistudio.google.com/apikey";
        }
        long inicio = System.currentTimeMillis();
        try {
            String respuesta = new ClienteGemini(clave, modelo).generar(
                    "Responde unicamente con la palabra: conectado");
            return "CONEXION CORRECTA con " + modelo + " (" + (System.currentTimeMillis() - inicio) + " ms)\n"
                    + "Gemini respondio: " + respuesta.strip() + "\n\n"
                    + "La clave queda en uso (solo en memoria). Ahora: 1. Preparar prompt -> 2. Enviar a Gemini.";
        } catch (Exception e) {
            return "LA PRUEBA FALLO con " + modelo + "\n" + e.getMessage() + "\n\n"
                    + "Revise que la clave este bien copiada. Si dice 429 o RESOURCE_EXHAUSTED, ese modelo\n"
                    + "no tiene cuota gratis o se acabo la del dia: elija otro modelo y pulse Probar.";
        }
    }

    /** Boton "Ver modelos de mi clave": pide la lista a Google y la pone en el selector. */
    private String verModelosDeClave(JComboBox<String> combo) throws Exception {
        if (clave.length == 0) {
            return "Primero pegue la clave y pulse \"Usar esta clave\" o \"Probar\".";
        }
        String[] modelos = new ClienteGemini(clave, ClienteGemini.MODELO_POR_DEFECTO).listarModelos();
        if (modelos.length == 0) {
            return "Google no devolvio modelos para esta clave.";
        }
        SwingUtilities.invokeLater(() -> {
            Object actual = combo.getEditor().getItem();
            combo.removeAllItems();
            for (String m : modelos) {
                combo.addItem(m);
            }
            combo.setSelectedItem(actual);
        });
        StringBuilder t = new StringBuilder("MODELOS DISPONIBLES PARA SU CLAVE\n\n");
        t.append("Ya estan en el selector Modelo. Elija uno y pulse Probar:\n");
        for (String m : modelos) {
            t.append("  - ").append(m).append('\n');
        }
        t.append("\nLos flash y flash-lite suelen tener cuota gratis; los pro normalmente no.");
        return t.toString();
    }

    /** Sobrescribe la clave vieja en memoria antes de soltarla. */
    private static void borrar(char[] texto) {
        for (int i = 0; i < texto.length; i++) {
            texto[i] = '\0';
        }
    }

    private void actualizarEstadoClave(String origen) {
        if (clave.length == 0) {
            estadoClave.setText("Sin clave: modo manual");
            estadoClave.setForeground(Tema.AVISO);
        } else {
            estadoClave.setText("Clave cargada (" + origen + ")");
            estadoClave.setForeground(Tema.OK);
        }
    }

    // ---------------------------------------------------------------
    // Lo que hace cada boton
    // ---------------------------------------------------------------

    /** Arma el prompt solo con numeros del resumen y lo guarda en output/ia/prompts/. */
    public String prepararPrompt() throws Exception {
        String prompt = armarPrompt(Componentes.etlListo(estado));
        analizador.analizar(NOMBRE, prompt);
        return "Prompt guardado en " + analizador.rutaPrompt(NOMBRE) + "\n"
                + "Solo lleva numeros del resumen: ningun registro de los datos sale del programa.\n\n"
                + "Siguiente: 2. Enviar a Gemini (con clave) o modo manual:\n"
                + analizador.instrucciones(NOMBRE) + "\n\n"
                + "------------------------------------------------------------\n" + prompt;
    }

    /** Modo automatico. Sin clave explica el modo manual; si Gemini falla, dice por que. */
    public String enviarAGemini(String modelo) throws Exception {
        String prompt = armarPrompt(Componentes.etlListo(estado));
        analizador.analizar(NOMBRE, prompt);
        if (clave.length == 0) {
            return "No hay clave cargada, asi que se usa el modo manual:\n"
                    + analizador.instrucciones(NOMBRE) + "\n\nDespues pulse \"2b. Leer respuesta manual\".";
        }
        String respuesta;
        try {
            respuesta = new ClienteGemini(clave, modelo).generar(prompt);
        } catch (Exception e) {
            return "No se pudo obtener la respuesta de Gemini.\n" + e.getMessage() + "\n\n"
                    + "Revise la clave y el modelo, o use el modo manual:\n" + analizador.instrucciones(NOMBRE);
        }
        Path archivo = analizador.rutaRespuesta(NOMBRE);
        Files.createDirectories(archivo.getParent());
        Files.writeString(archivo, respuesta, StandardCharsets.UTF_8);
        origenRespuesta = ClienteGemini.ORIGEN_AUTOMATICO + ", modelo " + modelo;
        registrar(modelo, respuesta);
        return "Respuesta de Gemini guardada en " + archivo + "\n"
                + controlCifras(respuesta) + "\n\nSiguiente: 3. Generar reporte PDF.\n\n"
                + "------------------------------------------------------------\n" + respuesta;
    }

    /** Modo manual: lee la respuesta que la persona pego en output/ia/respuestas/. */
    public String leerRespuestaManual() throws Exception {
        String prompt = armarPrompt(Componentes.etlListo(estado));
        String respuesta = analizador.analizar(NOMBRE, prompt);
        if (respuesta == null) {
            return "Todavia no hay respuesta.\n" + analizador.instrucciones(NOMBRE);
        }
        origenRespuesta = AnalizadorIA.ORIGEN_MANUAL;
        return "Respuesta leida de " + analizador.rutaRespuesta(NOMBRE) + "\n" + controlCifras(respuesta)
                + "\n\n------------------------------------------------------------\n" + respuesta;
    }

    /** HTML siempre; PDF con Edge si esta. abrir=false para las pruebas. */
    public String generarReporte(boolean abrir) throws Exception {
        EjecutorETL etl = Componentes.etlListo(estado);
        Path archivoRespuesta = analizador.rutaRespuesta(NOMBRE);
        String textoIA = Files.isRegularFile(archivoRespuesta)
                ? Files.readString(archivoRespuesta, StandardCharsets.UTF_8) : null;

        ReporteFinal reporte = new ReporteFinal();
        Path html = reporte.generarHtml(etl, textoIA, origenRespuesta);
        if (textoIA != null) {
            analizador.guardarReporte(NOMBRE, "Reporte final del ETL redactado por la IA", origenRespuesta, textoIA);
        }
        StringBuilder t = new StringBuilder("Reporte HTML: ").append(html.toAbsolutePath()).append('\n');
        if (textoIA == null) {
            t.append("Aviso: todavia no hay respuesta de Gemini; la seccion 4 del reporte queda pendiente.\n");
        }
        try {
            Path pdf = reporte.convertirPdf(html);
            t.append("Reporte PDF:  ").append(pdf.toAbsolutePath()).append('\n');
            if (abrir && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdf.toFile());
            }
        } catch (Exception e) {
            t.append("No se pudo crear el PDF: ").append(e.getMessage()).append('\n');
            if (abrir && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(html.toAbsolutePath().toUri());
            }
        }
        return t.append("\nEl PDF incluye: cifras del ETL, datos limpios, estructuras usadas,\n")
                .append("analisis de la IA con control de cifras y los 7 flujogramas.").toString();
    }

    // ---------------------------------------------------------------
    // Prompt: plantilla de Josue + datos extra + ejemplos de formato
    // ---------------------------------------------------------------

    public String armarPrompt(EjecutorETL etl) throws Exception {
        ResumenETL r = etl.getResumen();
        Bitacora bitacora = new Bitacora(10);
        bitacora.activar();
        bitacora.registrar("ETL", "Leer archivos y encolar filas", "");
        bitacora.registrar("ETL", "Validar filas y separar validos y errores", "");
        bitacora.registrar("ETL", "Escribir archivos limpios, errores y reporte", "");
        ListaEnlazada<Transicion> transiciones = bitacora.tablaTransiciones();

        StringBuilder p = new StringBuilder(new GeneradorPrompt().generarReporteETL(r, transiciones));
        p.append("\nResultado limpio\n")
                .append("Rango de fechas: ").append(r.getFechaMinima()).append(" a ").append(r.getFechaMaxima()).append('\n')
                .append("Condados con casos: ").append(r.getCondadosConCasos()).append('\n')
                .append("Condados con mas casos:\n");
        for (String linea : r.getCondadosConMasCasos()) {
            p.append("- ").append(linea).append('\n');
        }
        p.append("Estados con mas casos:\n");
        for (String linea : r.getEstadosConMasCasos()) {
            p.append("- ").append(linea).append('\n');
        }
        p.append("Cuadre (leidos = validos + rechazados): ").append(r.cuadra() ? "si" : "no").append('\n');
        p.append("Arbol de condados: ").append(etl.getArbol().tamanio()).append(" nodos, altura ")
                .append(etl.getAlturaAntesDeRebalancear()).append(" antes de rebalancear y ")
                .append(etl.getArbol().altura()).append(" despues\n");
        p.append("Grafo de vecindad: ").append(etl.getGrafo().numeroVertices()).append(" vertices, ")
                .append(etl.getGrafo().numeroAristas()).append(" aristas\n");

        p.append("\n").append(leer(EJEMPLO_REPORTE)).append("\n\n").append(leer(EJEMPLO_FLUJOGRAMA)).append('\n');
        return p.toString();
    }

    private static String leer(Path archivo) throws Exception {
        return Files.isRegularFile(archivo) ? Files.readString(archivo, StandardCharsets.UTF_8).strip() : "";
    }

    private String controlCifras(String respuesta) {
        String faltan = ReporteFinal.cifrasQueFaltan(respuesta, estado.getEtl().getResumen());
        return faltan.isEmpty() ? "Control de cifras: OK, la respuesta trae las cifras principales del ETL."
                : "Control de cifras: la respuesta NO menciona " + faltan + ". Revisela antes de entregar.";
    }

    /** Una linea por ejecucion automatica: evidencia para output/ia/INDICE.md. */
    private void registrar(String modelo, String respuesta) throws Exception {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String faltan = ReporteFinal.cifrasQueFaltan(respuesta, estado.getEtl().getResumen());
        if (!Files.exists(REGISTRO)) {
            Files.createDirectories(REGISTRO.getParent());
            Files.writeString(REGISTRO, "# Ejecuciones automaticas con Gemini\n\n"
                    + "| Fecha y hora | Modelo | Prompt | Respuesta | Control de cifras |\n"
                    + "| --- | --- | --- | --- | --- |\n", StandardCharsets.UTF_8);
        }
        Files.writeString(REGISTRO, "| " + fecha + " | " + modelo + " | `prompts/" + NOMBRE + ".txt` | `respuestas/"
                + NOMBRE + ".md` | " + (faltan.isEmpty() ? "OK" : "Faltan: " + faltan) + " |\n",
                StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    public static void main(String[] args) throws Exception {
        Tema.aplicar();
        Componentes.mostrarSolo("Prueba: PanelReporte", new PanelReporte(Componentes.estadoDePrueba()));
    }
}
