# Flujograma ETL de una corrida real

**Fecha y hora:** 2026-11-29 11:54:34

**Origen:** PruebaETLBitacora con data/pruebas (42 casos, 9 condados, 8 vecindades)

```mermaid
flowchart TD
    N1["EXTRAER"]
    N2["TRANSFORMAR"]
    N3["VALIDO"]
    N4["RECHAZADO"]
    N5["CARGAR"]
    N1 -->|1 vez| N2
    N2 -->|1 vez| N3
    N3 -->|1 vez| N4
    N4 -->|1 vez| N5
```

Los eventos resumen etapas completadas; no representan una bifurcacion por fila.
Cada etiqueta de arista cuenta transiciones entre eventos de la bitacora, no filas procesadas. Los conteos de filas se muestran abajo.

| Archivo | Leidos | Validos | Reparados | Advertencias | Rechazados |
| --- | --- | --- | --- | --- | --- |
| Casos | 42 | 36 | 0 | 2 | 6 |
| Condados | 9 | 8 | 2 | 0 | 1 |
| Vecindad | 8 | 6 | 0 | 0 | 2 |

Reparados y advertencias estan incluidos en validos.

Cuadre: 59 = 50 + 9.

Reporte contrastado automaticamente: `output/etl-prueba/reporte_etl.txt`.
Regenerar: `java -cp bin PruebaETLBitacora`.

| Evento registrado | Detalle de la corrida |
| --- | --- |
| EXTRAER | Filas encoladas: 59 |
| TRANSFORMAR | Filas procesadas: 59 |
| VALIDO | Total: 50 |
| RECHAZADO | Total: 9 |
| CARGAR | Archivos limpios, errores y reporte escritos |

**Dependencia pendiente de Luis:** esta version de Transform aun acepta el caso duplicado. Por eso casos da 36 validos y 6 rechazados. Al integrar su correccion, volver a ejecutar esta prueba; el resultado esperado definitivo es 35 y 7.
