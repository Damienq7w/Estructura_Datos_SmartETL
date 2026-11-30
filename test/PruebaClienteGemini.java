import ia.ClienteGemini;

// solo las funciones de JSON: no se conecta a internet ni usa clave
public class PruebaClienteGemini {

    private static int ok = 0;
    private static int falla = 0;

    public static void main(String[] args) {
        String raro = "linea 1\n\"comillas\" y \\barra\\\ttab ñ";
        String json = ClienteGemini.cuerpo(raro);
        reportar("El cuerpo escapa comillas, barras y saltos",
                json.equals("{\"contents\":[{\"parts\":[{\"text\":\"linea 1\\n\\\"comillas\\\" y \\\\barra\\\\\\ttab ñ\"}]}]}"),
                json);

        String respuesta = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"" + ClienteGemini.escapar(raro)
                + "\"}],\"role\":\"model\"}}]}";
        reportar("Ida y vuelta: lo escapado se lee igual", ClienteGemini.extraerTexto(respuesta).equals(raro),
                ClienteGemini.extraerTexto(respuesta));

        String dosPartes = "{\"candidates\":[{\"content\":{\"parts\":["
                + "{\"text\":\"pensando...\",\"thought\":true},"
                + "{\"text\":\"Hola \"},{\"text\":\"mundo \\u00e1\"}]}}]}";
        reportar("Une las partes y salta el razonamiento",
                ClienteGemini.extraerTexto(dosPartes).equals("Hola mundo á"),
                ClienteGemini.extraerTexto(dosPartes));

        String error = "{\"error\":{\"code\":400,\"message\":\"API key not valid. Please pass a valid API key.\","
                + "\"status\":\"INVALID_ARGUMENT\"}}";
        reportar("Lee el mensaje de error",
                ClienteGemini.mensajeDeError(error).equals("API key not valid. Please pass a valid API key."),
                ClienteGemini.mensajeDeError(error));

        reportar("Sin texto devuelve vacio", ClienteGemini.extraerTexto("{\"candidates\":[]}").isEmpty(), "");

        boolean sinClave = false;
        try {
            new ClienteGemini(new char[0], ClienteGemini.MODELO_POR_DEFECTO);
        } catch (IllegalArgumentException e) {
            sinClave = !e.getMessage().contains("key=");
        }
        reportar("Sin clave no se crea el cliente", sinClave, "deberia lanzar IllegalArgumentException");

        boolean modeloMalo = false;
        try {
            new ClienteGemini("x".toCharArray(), "../otro");
        } catch (IllegalArgumentException e) {
            modeloMalo = true;
        }
        reportar("El modelo no puede cambiar la URL", modeloMalo, "deberia rechazar '../otro'");

        String lista = "{\"models\": [{\"name\": \"models/gemini-3.5-flash\", \"supportedGenerationMethods\": "
                + "[\"generateContent\", \"countTokens\"]}, {\"name\":\"models/text-embedding-004\", "
                + "\"supportedGenerationMethods\": [\"embedContent\"]}, {\"name\": \"models/gemini-3.5-flash-lite\", "
                + "\"supportedGenerationMethods\": [\"generateContent\"]}]}";
        String[] modelos = ClienteGemini.modelosDeTexto(lista);
        reportar("Lista de modelos: solo los que generan texto", modelos.length == 2
                && modelos[0].equals("gemini-3.5-flash") && modelos[1].equals("gemini-3.5-flash-lite"),
                modelos.length + " modelos");
        char[] copiada = " \"AIzaPrueba123\"\r\n".toCharArray();
        String limpia = new String(ClienteGemini.limpiarClave(copiada));
        reportar("Clave pegada sin espacios ni comillas", limpia.equals("AIzaPrueba123") && copiada[1] == 0, limpia);

        System.out.println();
        System.out.println("Pruebas OK: " + ok);
        System.out.println("Pruebas con FALLA: " + falla);
    }

    private static void reportar(String nombre, boolean condicion, String detalle) {
        if (condicion) {
            System.out.println(nombre + ": OK");
            ok++;
        } else {
            System.out.println(nombre + ": FALLA - " + detalle);
            falla++;
        }
    }
}
