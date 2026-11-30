package ia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.Vertice;
import model.Condado;
import model.ResumenETL;
import model.TipoError;

/**
 * Arma los prompts "explicar_grafo" y "analizar_errores" para Gemini.
 *
 * Responsable: LUIS.
 *
 * Igual que GeneradorPrompt: lee la plantilla de prompts/ y le agrega
 * SOLO NUMEROS (cantidades del grafo y conteos por tipo de error).
 * Nunca se envian registros completos: los datos son muchos y el
 * resumen es lo unico que se puede verificar.
 */
public class PromptsGrafoErrores {

    public static final String EXPLICAR_GRAFO = "explicar_grafo";
    public static final String ANALIZAR_ERRORES = "analizar_errores";

    private static final Path CARPETA_PLANTILLAS = Path.of("prompts");
    private static final Path CARPETA_SALIDA = Path.of("output", "ia", "prompts");

    // ---------------------------------------------------------------------
    // explicar_grafo
    // ---------------------------------------------------------------------

    /**
     * Prompt para explicar el grafo de esta ejecucion.
     *
     * @param grafo        grafo de condados vecinos
     * @param componentes  grupos separados (lo calcula el BFS de Joel)
     * @param fips         condado del que se describen los vecinos
     */
    public String generarExplicarGrafo(Grafo<Condado> grafo, int componentes, String fips)
            throws IOException {
        StringBuilder prompt = new StringBuilder(leerPlantilla(EXPLICAR_GRAFO))
                .append("\n\nDatos del grafo (no dirigido, listas de adyacencia)\n")
                .append("Vértices (condados): ").append(grafo.numeroVertices()).append('\n')
                .append("Aristas (pares de condados vecinos): ").append(grafo.numeroAristas()).append('\n')
                .append("Componentes conectados (grupos separados): ").append(componentes).append('\n')
                .append("Máximo de vecinos de un condado: ").append(maximoVecinos(grafo)).append('\n');

        String buscado = fips == null ? "" : fips.trim();
        Condado condado = buscarPorFips(grafo, buscado);
        prompt.append("\nCondado indicado\n");
        if (condado == null) {
            prompt.append("FIPS ").append(buscado).append(": no existe en el grafo (dato faltante)\n");
            return prompt.toString();
        }

        ListaEnlazada<Vertice<Condado>> vecinos = grafo.vecinos(condado);
        prompt.append(condado.getFips()).append(" | ").append(condado.getNombre())
                .append(" | ").append(condado.getEstado()).append('\n')
                .append("Cantidad de vecinos: ").append(vecinos.tamanio()).append('\n')
                .append("FIPS | Condado | Estado\n");
        for (Vertice<Condado> vecino : vecinos) {
            Condado c = vecino.getDato();
            prompt.append(c.getFips()).append(" | ").append(c.getNombre())
                    .append(" | ").append(c.getEstado()).append('\n');
        }
        return prompt.toString();
    }

    private Condado buscarPorFips(Grafo<Condado> grafo, String fips) {
        for (Vertice<Condado> vertice : grafo.getVertices()) {
            if (vertice.getDato().getFips().equals(fips)) {
                return vertice.getDato();
            }
        }
        return null;
    }

    private int maximoVecinos(Grafo<Condado> grafo) {
        int maximo = 0;
        for (Vertice<Condado> vertice : grafo.getVertices()) {
            maximo = Math.max(maximo, vertice.getAdyacentes().tamanio());
        }
        return maximo;
    }

    // ---------------------------------------------------------------------
    // analizar_errores
    // ---------------------------------------------------------------------

    /** Prompt para analizar los errores: solo la tabla de conteos por tipo. */
    public String generarAnalizarErrores(ResumenETL resumen) throws IOException {
        StringBuilder prompt = new StringBuilder(leerPlantilla(ANALIZAR_ERRORES))
                .append("\n\nTabla de conteos por tipo de error\n")
                .append("Archivo | Tipo de error | Cantidad\n");
        agregarTabla(prompt, "casos", resumen.getCasos());
        agregarTabla(prompt, "condados", resumen.getCondados());
        agregarTabla(prompt, "vecindad", resumen.getVecindad());
        return prompt.toString();
    }

    /** Solo los tipos con al menos un rechazo, mas el total del archivo. */
    private void agregarTabla(StringBuilder prompt, String archivo, ResumenETL.Contadores contadores) {
        int total = 0;
        for (TipoError tipo : TipoError.values()) {
            int cantidad = contadores.getRechazadosPorTipo(tipo);
            if (cantidad > 0) {
                prompt.append(archivo).append(" | ").append(tipo).append(" | ").append(cantidad).append('\n');
                total += cantidad;
            }
        }
        prompt.append(archivo).append(" | TOTAL RECHAZADOS | ").append(total).append('\n');
    }

    // ---------------------------------------------------------------------
    // Archivos
    // ---------------------------------------------------------------------

    private String leerPlantilla(String nombre) throws IOException {
        Path ruta = CARPETA_PLANTILLAS.resolve(nombre + ".txt");
        return Files.readString(ruta, StandardCharsets.UTF_8).stripTrailing();
    }

    /** Guarda el prompt en output/ia/prompts/<nombre>.txt y devuelve la ruta. */
    public Path guardar(String nombre, String prompt) throws IOException {
        Files.createDirectories(CARPETA_SALIDA);
        Path ruta = CARPETA_SALIDA.resolve(nombre + ".txt");
        Files.writeString(ruta, prompt, StandardCharsets.UTF_8);
        return ruta;
    }
}
