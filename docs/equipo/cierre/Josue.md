# Josue — Pestaña Flujogramas, flujograma del ETL y evidencias

**Rama:** `rama--Josue` · **Antes:** lee `LEEME.md` de esta carpeta.

## Tus archivos

- `src/gui/PanelFlujogramas.java`
- `test/PruebaETLBitacora.java`: nuevo; genera `output/diagramas/etl.md`.
- `output/diagramas/LEEME.md`: el índice de los 7 flujogramas.
- `output/ia/INDICE.md`: lo cuidas, que estén las filas de todos.

## Hoy, sábado

### 1. Revisar el PR 17 de Damian

- En GitHub: **Files changed** y después **Review**.
- Compílalo y corre `PruebaArbolBitacora` y `PruebaIndiceCondado`.
- Apruébalo o comenta lo que veas.

### 2. `PanelFlujogramas`

| Botón | Hace |
| --- | --- |
| Ver texto | Lee `output/diagramas/<elegido>` y lo muestra. Si no existe, dice "Falta: lo genera <nombre>" (`cola` y `bfs`: Joel; `pila`, `lista` y `dfs`: Kenneth; `bst`: Damian; `etl`: Josue) |
| Abrir dibujado en el navegador | Saca el bloque `mermaid`, lo mete en un `.html` temporal con el script de Mermaid (`https://cdn.jsdelivr.net/npm/mermaid@10.9.1/dist/mermaid.min.js`) y lo abre con `java.awt.Desktop.getDesktop().browse(...)` |

Agrega un tercer botón, **Estado de los 7**, que diga cuáles existen y cuáles faltan.

Commit: `PanelFlujogramas: ver y abrir los diagramas`

## Domingo hasta las 18:00

### 3. Flujograma del ETL

`EjecutorETL` no avisa a la bitácora y es de Sara, así que no lo cambies. En tu prueba:

1. Corre el ETL con los datos de prueba, paso por paso.
2. Registra tú cada paso en la `Bitacora`, por ejemplo:
   - `bitacora.registrar("ETL", "EXTRAER", ...)`
   - luego `TRANSFORMAR`, `VALIDO`, `RECHAZADO`, `CARGAR`, con los conteos reales de `getResumen()`.
3. Genera el diagrama con `GeneradorFlujograma.generar(...)` y guárdalo con `guardarMarkdown("etl.md", ...)`.

Ya hiciste algo parecido con `etl-por-etapas`; reúsalo.

Commit: `ETL: flujograma de una corrida real`

### 4. Juntar los 7 y las evidencias

- `output/diagramas/LEEME.md`: una línea por flujograma, con qué muestra, quién lo hizo y de qué corrida sale.
- `output/ia/INDICE.md`: revisa que estén las filas de Luis (grafo y errores) y de Damian (reporte del ETL). Completa la sección "Asistentes utilizados", con lo que cada uno usó.

Commit: `Docs: indice de flujogramas y evidencias de IA`

## Cómo sabes que terminaste

- [ ] La pestaña muestra cualquiera de los 7 y lo abre dibujado.
- [ ] Existe `etl.md`, sale de una corrida real y sus cifras coinciden con `reporte_etl.txt`.
- [ ] `INDICE.md` no tiene filas vacías.

## En la defensa te pueden pedir

- Cómo sale un flujograma de una ejecución: la bitácora anota eventos, se cuentan las transiciones de un evento al siguiente y eso se escribe como Mermaid.
- Por qué el flujograma es real y no dibujado a mano: sus conteos salen de la corrida.
