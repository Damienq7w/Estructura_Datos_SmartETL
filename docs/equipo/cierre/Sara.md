# Sara — Ventana principal y pestaña ETL

**Rama:** `Sara-Tacuri` · **Antes:** lee `LEEME.md` de esta carpeta.

Vas primero: los demás prueban su pestaña solos, pero la ventana entera es tuya.

## Tus archivos

- `src/gui/VentanaPrincipal.java`
- `src/gui/PanelETL.java`
- `src/Main.java`

## Hoy, sábado (PR antes de las 20:00)

### 1. `Main` abre la ventana

- Sin argumentos, `Main` abre la `VentanaPrincipal`.
- Con el argumento `consola` (`java -cp bin Main consola`) muestra el menú de siempre. No borres el menú.
- Si faltan los archivos de `data/`, avisa con un `JOptionPane` en lugar de imprimir, y deja abrir igual para trabajar con datos de prueba.
- Abre la ventana con `SwingUtilities.invokeLater(...)`, como en el `main` de `VentanaPrincipal`.

### 2. `VentanaPrincipal`

Ya abre las 7 pestañas. Tú agregas:

- Una barra de estado abajo (un `JLabel`) que diga "ETL sin ejecutar" o "ETL listo: 1.174.570 casos válidos".
- La pestaña ETL la actualiza al terminar cada paso. Puedes pasarle el `JLabel` a `PanelETL` en su constructor.

Commit: `VentanaPrincipal: pestanas y barra de estado`

## Domingo hasta las 18:00

### 3. `PanelETL`

Los botones ya están. Cada uno usa `Componentes.enSegundoPlano(...)`:

| Botón | Llama a | Muestra |
| --- | --- | --- |
| 1. Extraer | `estado.nuevoEtl(prueba)` y luego `etl.extraer()` | Filas en cada cola: `getColaCasos().tamanio()`, la de condados y la de vecindad |
| 2. Transformar | `estado.getEtl().transformar()` | Válidos, reparados y rechazados de cada archivo (`getResumen()`) |
| 3. Cargar | `etl.cargar()` | Los archivos escritos, con `etl.getLoad().ruta(Load.ARCHIVO_CASOS)` y los demás |
| ETL completo | `estado.nuevoEtl(prueba).ejecutarTodo()` | Todo lo anterior y el cuadre: `resumen.cuadra()` |

- La casilla "Usar datos de prueba" decide el `true` o `false` de `nuevoEtl`.
- Si se toca un paso fuera de orden, `EjecutorETL` lanza un `IllegalStateException` con su mensaje, y `enSegundoPlano` ya lo muestra. No tienes que validar nada.
- Para que el resumen se vea igual que `reporte_etl.txt`, puedes copiar la forma de `Load.escribirReporte`, pero armando un `StringBuilder` en el panel.

Commit: `PanelETL: pasos del ETL y resumen`

## Cómo sabes que terminaste

- [ ] `java -cp bin Main` abre la ventana y `java -cp bin Main consola` abre el menú.
- [ ] Con la base real, "ETL completo" muestra 1.185.373 leídos, 1.174.570 válidos, 10.803 rechazados, y que sí cuadra.
- [ ] Con datos de prueba, las cifras coinciden con `data/pruebas/LEEME.md`.
- [ ] Tocar "Transformar" antes de "Extraer" muestra el aviso; no rompe la ventana.

## En la defensa te pueden pedir

- Por qué el ETL corre en un `SwingWorker`: si corriera en el hilo de la ventana, esta se congela unos 6 segundos.
- Agregar en vivo un botón que muestre los primeros 10 casos válidos.
