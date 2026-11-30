import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.Scanner;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import gui.VentanaPrincipal;
import menu.EstadoETL;
import menu.MenuETL;

public class Main {

    public static void main(String[] args) {
        boolean pideConsola = args.length > 0 && args[0].equalsIgnoreCase("consola");

        if (pideConsola) {
            abrirConsola();
        } else if (GraphicsEnvironment.isHeadless()) {
            System.out.println("No hay pantalla disponible: se abre el menu de consola");
            abrirConsola();
        } else {
            abrirVentana();
        }
    }

    private static void abrirVentana() {
        SwingUtilities.invokeLater(() -> {
            String faltantes = archivosFaltantes();
            if (!faltantes.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Faltan archivos de la base real:\n" + faltantes
                                + "\nPara generarlos ejecute: python tools/preparar_base.py"
                                + "\n\nPuede abrir igual y trabajar con los datos de prueba"
                                + "\n(casilla de la pestana ETL).",
                        "Faltan archivos de datos", JOptionPane.WARNING_MESSAGE);
            }
            new VentanaPrincipal(new EstadoETL()).setVisible(true);
        });
    }

    private static void abrirConsola() {
        if (!verificarArchivos()) {
            return;
        }

        EstadoETL estado = new EstadoETL();
        MenuETL menuETL = new MenuETL(estado);

        Scanner teclado = new Scanner(System.in);
        int opcion = -1;

        while (opcion != 0) {
            mostrarMenu();
            opcion = leerOpcion(teclado);

            if (opcion == 0) {
                System.out.println("Hasta luego");
            } else if (!menuETL.ejecutar(opcion, teclado)) {
                System.out.println("Opcion no valida");
            }
        }

        teclado.close();
    }

    private static String archivosFaltantes() {
        String[] rutas = { EstadoETL.RUTA_CASOS, EstadoETL.RUTA_CONDADOS, EstadoETL.RUTA_VECINDAD };
        StringBuilder faltantes = new StringBuilder();

        for (String ruta : rutas) {
            if (!new File(ruta).exists()) {
                faltantes.append("  - ").append(ruta).append("\n");
            }
        }

        return faltantes.toString();
    }

    private static boolean verificarArchivos() {
        String[] rutas = { EstadoETL.RUTA_CASOS, EstadoETL.RUTA_CONDADOS, EstadoETL.RUTA_VECINDAD };

        for (String ruta : rutas) {
            File archivo = new File(ruta);
            if (!archivo.exists()) {
                System.out.println("Falta el archivo: " + ruta);
                System.out.println("Se busco en: " + archivo.getAbsolutePath());
                System.out.println("Ejecute: python tools/preparar_base.py");
                return false;
            }
        }

        return true;
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println(" 1. Cargar casos diarios (Extract)");
        System.out.println(" 2. Mostrar registros");
        System.out.println(" 3. Buscar por codigo FIPS y fecha");
        System.out.println(" 4. Buscar por nombre de condado");
        System.out.println(" 5. Ver incidencias de lectura");
        System.out.println(" 6. Estadisticas de la base");
        System.out.println(" 7. Ver condados y vecindad");
        System.out.println(" 8. Comparar ListaEnlazada vs ListaSecuencial");
        System.out.println(" 9. Ver esquema fijo de la base");
        System.out.println("--- Proceso ETL (cola, Transform y Load) ---");
        System.out.println("10. Ejecutar ETL completo");
        System.out.println("11. ETL paso 1: extraer a la cola");
        System.out.println("12. ETL paso 2: ver la cola");
        System.out.println("13. ETL paso 3: transformar");
        System.out.println("14. ETL paso 4: ver los validos");
        System.out.println("15. ETL paso 5: ver la pila de errores");
        System.out.println("16. ETL paso 6: cargar a output/");
        System.out.println(" 0. Salir");
        System.out.print("Elija una opcion: ");
    }

    private static int leerOpcion(Scanner teclado) {
        String entrada = teclado.nextLine().trim();
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
