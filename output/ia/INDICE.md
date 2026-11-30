# Índice de evidencias de uso de IA

Los datos del proyecto son públicos y están agrupados por condado. No contienen información personal.

## Asistentes utilizados durante el desarrollo

ChatGPT se utilizó para orientar la implementación del módulo de bitácora,
proponer código y pruebas, y preparar las plantillas de prompts.
Las pruebas de Java se ejecutaron localmente en el proyecto.

| Asistente | Uso comprobado | Responsable / evidencia |
| --- | --- | --- |
| ChatGPT / Codex | Orientación y código de bitácora; cierre de PanelFlujogramas, prueba del ETL e índices; revisión local del PR 17 | Josue. Los resultados del programa se verificaron ejecutando Java. |
| Gemini | Respuesta al prompt del ETL por etapas | Josue; prompt y respuesta originales enlazados abajo. El modelo exacto no está registrado. |
| Otros asistentes del equipo | Por confirmar con cada integrante; no atribuir usos sin evidencia | Cada integrante debe aportar nombre del asistente y tarea realizada. |

## Ejecuciones con IA

Los prompts enviados se guardan en `prompts/` y las respuestas recibidas en
`respuestas/`, dentro de esta misma carpeta.

| Fecha y hora    | Modelo | Tarea                                   | Prompt enviado                       | Respuesta recibida                                 | Corrección y motivo                                                                                                                                  |
| --------------- | ------ | --------------------------------------- | ------------------------------------ | -------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| 2026-11-16 9:30 | Gemini | Reporte y flujograma del ETL por etapas | [Prompt](prompts/etl-por-etapas.txt) | [Respuesta original](respuestas/etl-por-etapas.md) | Cifras y transiciones verificadas. Los 2 casos con advertencias y los 2 condados reparados ya están incluidos en sus respectivos conteos de válidos. |

Agrega una fila después de cada ejecución con IA. Si la respuesta se valida
sin cambios, registra «Sin correcciones».


## Control del cierre — 29 de noviembre de 2026

Esta tabla distingue las evidencias recibidas de las entregas pendientes.
Las tareas pendientes no representan consultas ya realizadas a Gemini.
No se inventan fechas, modelos ni respuestas.

| Responsable | Tarea prevista | Evidencia esperada | Estado y acción necesaria |
| --- | --- | --- | --- |
| Josue | ETL por etapas | `prompts/etl-por-etapas.txt` y `respuestas/etl-por-etapas.md` | Recibida. Sus 59 leídos, 50 válidos y 9 rechazados coinciden con la versión actual; reparaciones y advertencias están incluidas en válidos. |
| Luis | Explicar grafo | `prompts/explicar_grafo.txt` y `respuestas/explicar_grafo.md` | Pendiente en `main`. Luis debe aportar los archivos, fecha, modelo y validación de cifras. |
| Luis | Analizar errores | `prompts/analizar_errores.txt` y `respuestas/analizar_errores.md` | Pendiente en `main`. Luis debe aportar los archivos, fecha, modelo y correcciones con motivo. |
| Damian | Reporte final del ETL | Prompt y respuesta finales en las carpetas de este índice | Pendiente en `main`. Damian debe registrar las rutas efectivas, fecha, modelo y comparación con la corrida final. |

### Verificación del ETL actual

`PruebaETLBitacora` genera `output/diagramas/etl.md` y compara sus cifras con
`output/etl-prueba/reporte_etl.txt`. La corrida actual entrega 42/36/6 en casos,
9/8/1 en condados y 8/6/2 en vecindad (leídos/válidos/rechazados).
La detección del caso duplicado sigue pendiente de Luis: después de integrarla,
regenerar el diagrama y revisar cualquier nueva respuesta de IA contra el nuevo resumen.
La respuesta histórica de Gemini se conserva tal como fue recibida.
