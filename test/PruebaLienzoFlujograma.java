import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import gui.LienzoFlujograma;
import gui.PanelFlujogramas;

// Lectura del Mermaid que dibuja la pestana Flujogramas, sin abrir ventanas.
public class PruebaLienzoFlujograma {

    private static int ok = 0;
    private static int falla = 0;

    public static void main(String[] args) throws Exception {
        LienzoFlujograma.Diagrama d = LienzoFlujograma.leer(
                "flowchart TD\n    N1{\"COMPARAR\"}\n    N2[\"IR_IZQUIERDA\"]\n"
                + "    N1 -->|10 veces| N2\n    N2 -->|1 vez| N1\n    N1 --> N1\n    N2 --> N9\n");
        reportar("Nodos y forma", d.nodos() == 3 && d.rombo[0] && !d.rombo[1]
                && d.textos[1].equals("IR_IZQUIERDA"), d.nodos() + " nodos");
        reportar("Flechas, etiquetas y veces", d.flechas() == 4 && d.veces[0] == 10 && d.veces[1] == 1
                && d.etiquetas[0].equals("10 veces") && d.etiquetas[2].isEmpty() && d.veces[2] == 1,
                d.flechas() + " flechas");
        reportar("Nodo no declarado usa su id", d.textos[2].equals("N9") && d.hasta[3] == 2, d.textos[2]);

        boolean vacio = false;
        try {
            LienzoFlujograma.leer("flowchart TD\n");
        } catch (IllegalArgumentException e) {
            vacio = true;
        }
        reportar("Sin nodos avisa", vacio, "");

        int leidos = 0;
        for (String nombre : PanelFlujogramas.DIAGRAMAS) {
            Path archivo = Path.of("output", "diagramas", nombre);
            if (Files.isRegularFile(archivo)) {
                LienzoFlujograma.leer(PanelFlujogramas.extraerMermaid(
                        Files.readString(archivo, StandardCharsets.UTF_8)));
                leidos++;
            }
        }
        reportar("Los diagramas del repo se leen", leidos == PanelFlujogramas.DIAGRAMAS.length, leidos + "/7");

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
