package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import menu.EstadoETL;

/**
 * Pestana ETL: correr el proceso paso a paso o completo y ver el resumen.
 *
 * Responsable: SARA. Detalle en docs/equipo/cierre/Sara.md
 *
 * Usa: estado.nuevoEtl(datosDePrueba), EjecutorETL.extraer(), transformar(),
 * cargar(), ejecutarTodo() y getResumen(). No calcula nada: solo muestra.
 */
public class PanelETL extends JPanel {

    private final EstadoETL estado;
    private final JTextArea salida = Componentes.areaResultado();

    public PanelETL(EstadoETL estado) {
        super(new BorderLayout());
        this.estado = estado;

        JCheckBox datosDePrueba = new JCheckBox("Usar datos de prueba (data/pruebas)");
        JButton extraer = new JButton("1. Extraer");
        JButton transformar = new JButton("2. Transformar");
        JButton cargar = new JButton("3. Cargar");
        JButton todo = new JButton("ETL completo");

        // TODO Sara: cada boton llama a su paso con Componentes.enSegundoPlano(...)
        // y muestra lo que devuelve: filas en la cola, validos/rechazados, resumen.
        todo.addActionListener(e -> Componentes.enSegundoPlano(todo, salida,
                () -> "Pendiente (Sara): ETL completo"));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(datosDePrueba);
        controles.add(extraer);
        controles.add(transformar);
        controles.add(cargar);
        controles.add(todo);
        add(Componentes.conResultado(controles, salida), BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        Componentes.mostrarSolo("Prueba: PanelETL", new PanelETL(new EstadoETL()));
    }
}
