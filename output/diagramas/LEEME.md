# Índice de los siete flujogramas

Cada diagrama procede de eventos de una ejecución registrados en `Bitacora`;
`GeneradorFlujograma` cuenta las transiciones y escribe Mermaid.
Las cantidades en las aristas son transiciones observadas, no filas del ETL.
La pestaña Flujogramas permite leerlos, abrirlos dibujados y consultar su presencia.
El navegador necesita Internet para cargar Mermaid 10.9.1; la lectura de texto funciona sin conexión.

Estado verificado sobre `main` c7001de más la entrega de Josue, 29 de noviembre de 2026.

| Archivo | Qué muestra | Responsable | Corrida de origen y disponibilidad |
| --- | --- | --- | --- |
| [etl.md](etl.md) | Extraer, transformar, resumir válidos y rechazados, cargar | Josue | `PruebaETLBitacora`, `data/pruebas`: 59 filas, 50 válidas, 9 rechazadas en esta versión; generado y contrastado con `output/etl-prueba/reporte_etl.txt`. |
| [cola.md](cola.md) | Encolar y desencolar | Joel | `GenerarDiagramasJoel`: cinco elementos; disponible en `main`. |
| [pila.md](pila.md) | Apilar, desapilar y pila vacía | Kenneth | Existe en su PR 18; pendiente de integración. Corrida exacta: consultar el archivo al integrar. |
| [lista.md](lista.md) | Inserción, recorrido y eliminación | Kenneth | Existe en su PR 18; pendiente de integración. Corrida exacta: consultar el archivo al integrar. |
| [bst.md](bst.md) | Búsquedas y decisiones en el árbol | Damian | Existe en su PR 17; búsquedas sobre 3.143 condados de la base real; pendiente de integración. |
| [bfs.md](bfs.md) | Visitar, encolar vecinos y reconocer visitados | Joel | `GenerarDiagramasJoel`, grafo de `data/pruebas`, origen FIPS `01001`; disponible en `main`. |
| [dfs.md](dfs.md) | Recorrido en profundidad y eventos de la pila | Kenneth | Existe en su PR 18; pendiente de integración. Corrida exacta: consultar el archivo al integrar. |

## Regenerar el ETL y comprobar sus cifras

Desde la raíz, después de compilar:

```text
java -cp bin PruebaETLBitacora
```

La prueba ejecuta las tres etapas, comprueba el cuadre por total y por motivo,
contrasta cada bloque de `reporte_etl.txt` y cuenta las filas de los archivos escritos.
Escribe sus salidas en `output/etl-prueba/`, sin sobrescribir el reporte de la base real.

**Dependencia de Luis:** `Transform` en esta versión de `main` aún acepta el caso duplicado.
Por eso hay 36 casos válidos y 6 rechazados, situación ya documentada en
`data/pruebas/LEEME.md` y `PruebaETLCompleto`.
Cuando se integre la detección, repetir la prueba: debe producir 35 y 7 en casos
(49 válidos y 10 rechazados entre los tres archivos).
No se sustituyen los resultados observados por los esperados.

## Revisión del PR 17

Se compiló la rama `Damian_Arbol_IA` en el commit `4fdf218` y se ejecutaron
`PruebaArbolBitacora` (10 comprobaciones) y `PruebaIndiceCondado` (14).
Ambas terminaron sin fallas. La revisión se realizó localmente; no se publicó
una aprobación en GitHub.
