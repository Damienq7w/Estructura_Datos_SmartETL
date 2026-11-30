package ia;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Modo automatico del AnalizadorIA: envia el prompt a Gemini por HTTPS y
 * devuelve el texto de la respuesta.
 *
 * La clave NUNCA se guarda en disco ni se escribe en mensajes: vive solo en
 * memoria mientras el programa esta abierto, y viaja en la cabecera
 * x-goog-api-key (no en la URL, para que no quede en registros).
 *
 * No hay libreria de JSON: el cuerpo se arma escapando el texto y la
 * respuesta se lee buscando los campos "text" de candidates[0].content.parts.
 */
public class ClienteGemini {

    // el que funciona hoy con la clave del grupo
    public static final String MODELO_POR_DEFECTO = "gemini-3.5-flash";
    public static final String[] MODELOS = { MODELO_POR_DEFECTO };
    public static final String ORIGEN_AUTOMATICO = "Gemini (modo automatico, API)";

    private static final String URL_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final Duration ESPERA = Duration.ofSeconds(120);

    private final char[] clave;
    private final String modelo;

    public ClienteGemini(char[] clave, String modelo) {
        if (clave == null || clave.length == 0) {
            throw new IllegalArgumentException("Falta la clave de la API de Gemini");
        }
        if (modelo == null || !modelo.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalArgumentException("Modelo no valido: " + modelo);
        }
        this.clave = clave.clone();
        this.modelo = modelo;
    }

    /** Envia el prompt y devuelve el texto. Si Gemini responde con error, lanza IOException con el estado. */
    public String generar(String prompt) throws IOException, InterruptedException {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(URL_BASE + modelo + ":generateContent"))
                .timeout(ESPERA)
                .header("Content-Type", "application/json; charset=utf-8")
                .header("x-goog-api-key", new String(clave))
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo(prompt), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> respuesta = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20)).build()
                .send(pedido, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (respuesta.statusCode() != 200) {
            throw new IOException("Gemini respondio HTTP " + respuesta.statusCode() + ": "
                    + recortar(mensajeDeError(respuesta.body()), 400));
        }
        String texto = extraerTexto(respuesta.body());
        if (texto.isBlank()) {
            throw new IOException("Gemini no devolvio texto: " + recortar(respuesta.body(), 400));
        }
        return texto;
    }

    // ---------------------------------------------------------------
    // JSON minimo (funciones puras, probadas en PruebaClienteGemini)
    // ---------------------------------------------------------------

    /** {"contents":[{"parts":[{"text":"..."}]}]} */
    public static String cuerpo(String prompt) {
        return "{\"contents\":[{\"parts\":[{\"text\":\"" + escapar(prompt) + "\"}]}]}";
    }

    /** Texto de JSON: comillas, barras, saltos de linea y controles se escapan. */
    public static String escapar(String texto) {
        StringBuilder sb = new StringBuilder(texto.length() + 16);
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /**
     * Une todos los "text" que aparecen en la respuesta (las partes del primer
     * candidato). Se salta las partes de razonamiento ("thought": true) porque
     * no son parte de la respuesta.
     */
    public static String extraerTexto(String json) {
        StringBuilder texto = new StringBuilder();
        int desde = 0;
        while (true) {
            int clave = json.indexOf("\"text\"", desde);
            if (clave < 0) {
                break;
            }
            int inicio = json.indexOf('"', json.indexOf(':', clave) + 1);
            if (inicio < 0) {
                break;
            }
            int[] fin = new int[1];
            String valor = leerCadena(json, inicio, fin);
            // la parte es un objeto: si trae "thought": true es razonamiento interno
            int abre = json.lastIndexOf('{', clave);
            int cierra = json.indexOf('}', fin[0]);
            String parte = abre >= 0 && cierra > abre ? json.substring(abre, cierra) : "";
            if (!parte.matches("(?s).*\"thought\"\\s*:\\s*true.*")) {
                texto.append(valor);
            }
            desde = fin[0];
        }
        return texto.toString();
    }

    /** "message" del objeto error, o el cuerpo entero si no lo trae. */
    public static String mensajeDeError(String json) {
        int clave = json.indexOf("\"message\"");
        if (clave < 0) {
            return json;
        }
        int inicio = json.indexOf('"', json.indexOf(':', clave) + 1);
        return inicio < 0 ? json : leerCadena(json, inicio, new int[1]);
    }

    /** Lee la cadena JSON que empieza en la comilla de 'inicio'; fin[0] queda despues de la comilla final. */
    static String leerCadena(String json, int inicio, int[] fin) {
        StringBuilder sb = new StringBuilder();
        int i = inicio + 1;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') {
                i++;
                break;
            }
            if (c == '\\' && i + 1 < json.length()) {
                char e = json.charAt(i + 1);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        if (i + 5 < json.length()) {
                            sb.append((char) Integer.parseInt(json.substring(i + 2, i + 6), 16));
                            i += 4;
                        }
                        break;
                    default: sb.append(e); // \" \\ \/
                }
                i += 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        fin[0] = i;
        return sb.toString();
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo) + "...";
    }
}
