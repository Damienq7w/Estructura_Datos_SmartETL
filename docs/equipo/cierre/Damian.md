# Damian — Pestaña Árbol, reporte final en PDF, revisión e integración

**Rama:** `Damian_Cunalata` (y `Damian_Arbol_IA`, del PR 17) · **Antes:** lee `LEEME.md` de esta carpeta.

## Tus archivos

- `src/gui/PanelArbol.java`
- `src/gui/PanelReporte.java`
- `src/ia/ReporteFinal.java`
- `prompts/ejemplos/flujograma.md` y `prompts/ejemplos/reporte.md`: nuevos.
- `prompts/reporte_etl.txt`: le agregas el pedido de seguir los ejemplos.
- `docs/DOCUMENTACION.md`: el domingo en la noche.

## Hoy, sábado

### 1. Esqueleto en `main`

Fusionar esta rama (`Damian_Esqueleto`) primero, para que todos partan de ella.

### 2. Ejemplos para Gemini

- `prompts/ejemplos/flujograma.md`: el modelo de diagrama. Empieza con `flowchart TD`, usa los nodos y etiquetas con conteo de `bst.md`, y lleva una línea por transición.
- `prompts/ejemplos/reporte.md`: el esqueleto fijo del reporte, con estos títulos: Resumen, Cifras por archivo, Rechazos por motivo, Estructuras usadas, Flujogramas, Conclusiones.
- `GeneradorPrompt` pega los dos ejemplos al final del prompt, con la orden "sigue exactamente este formato".

### 3. `ReporteFinal`

- `generarHtml`: una plantilla fija con portada, tablas de cifras, el texto de Gemini y los 7 flujogramas (Mermaid se dibuja en el HTML). Si falta un flujograma, dice "pendiente".
- `convertirPdf`: corre `msedge --headless --print-to-pdf=<pdf> <html>`. Si Edge no está, devuelve el HTML y avisa que se imprima a PDF a mano.
- Control: compara los conteos del diagrama de Gemini con los de la bitácora; las diferencias van a `INDICE.md`.
- Una prueba con datos de prueba, en una carpeta temporal.

## Domingo hasta las 18:00

### 4. `PanelArbol`

| Botón | Muestra |
| --- | --- |
| Buscar condado | Nombre, estado, días con casos y último caso del historial |
| Lista vs árbol | El mismo registro con las dos búsquedas, y las comparaciones de cada una |
| Altura y recorridos | Nodos, altura antes y después de rebalancear (95 → 12), y los 10 primeros en inorden, preorden y postorden |

### 5. `PanelReporte`

| Botón | Hace |
| --- | --- |
| 1. Preparar prompt | Guarda el prompt con `AnalizadorIA` |
| 2. Leer respuesta de Gemini | Lee la respuesta guardada |
| 3. Generar reporte PDF | Genera el HTML y el PDF, y abre el resultado |

### 6. Revisión e integración

- Del domingo 18:00 a las 21:00: revisar con el agente revisor y fusionar en orden.
- Corrida final con la base real.

### 7. Documentación general, domingo en la noche

Va en `docs/DOCUMENTACION.md`, con las notas de cada PR.
