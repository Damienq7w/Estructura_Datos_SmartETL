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
| Gemini | Respuestas a los prompts de explicación del grafo y análisis de errores | Luis; prompts y respuestas originales enlazados abajo. El modelo exacto no está registrado. |
| Claude | Orientación, código y pruebas de Transform, Grafo, PanelErrores y PromptsGrafoErrores; revisión de las cifras de las respuestas de Gemini | Luis. Las pruebas se ejecutaron localmente y las cifras se compararon con la corrida real del ETL. |
| Otros asistentes del equipo | Por confirmar con cada integrante; no atribuir usos sin evidencia | Cada integrante debe aportar nombre del asistente y tarea realizada. |

## Ejecuciones con IA

Los prompts enviados se guardan en `prompts/` y las respuestas recibidas en
`respuestas/`, dentro de esta misma carpeta.

| Fecha y hora    | Modelo | Tarea                                   | Prompt enviado                       | Respuesta recibida                                 | Corrección y motivo                                                                                                                                  |
| --------------- | ------ | --------------------------------------- | ------------------------------------ | -------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| 2026-11-16 9:30 | Gemini | Reporte y flujograma del ETL por etapas | [Prompt](prompts/etl-por-etapas.txt) | [Respuesta original](respuestas/etl-por-etapas.md) | Cifras y transiciones verificadas. Los 2 casos con advertencias y los 2 condados reparados ya están incluidos en sus respectivos conteos de válidos. |
| 2026-11-30 9:15 | Gemini | Explicación del grafo de condados vecinos | [Prompt](prompts/explicar_grafo.txt) | [Respuesta original](respuestas/explicar_grafo.md) | Cifras verificadas sin cambios: 3.234 vértices, 9.483 aristas, 17 componentes, máximo 14 vecinos, promedio 5,86 y los 5 vecinos de 01001. Se aclara que la ubicación de 01001 en el componente continental y la mención de islas son suposiciones de Gemini, no datos del prompt. La guía indicaba 3.143 vértices, pero ese número son los condados válidos de condados.csv; el grafo real tiene 3.234. |
| 2026-11-30 9:19 | Gemini | Análisis de errores del ETL por tipo | [Prompt](prompts/analizar_errores.txt) | [Respuesta original](respuestas/analizar_errores.md) | Cifras verificadas sin cambios: 23.572 rechazados (vecindad 12.717, casos 10.803, condados 52) y 81,4 % entre CONDADO_DESCONOCIDO y DUPLICADO. Se aclara que Gemini llama "casos" a los 9.483 DUPLICADO, que son filas de vecindad, y que los rechazos de vecindad son esperados porque el archivo trae cada par dos veces (A-B y B-A) y cada condado como vecino de sí mismo. |

Agrega una fila después de cada ejecución con IA. Si la respuesta se valida
sin cambios, registra «Sin correcciones».


## Control del cierre — 29 de noviembre de 2026

Esta tabla distingue las evidencias recibidas de las entregas pendientes.
Las tareas pendientes no representan consultas ya realizadas a Gemini.
No se inventan fechas, modelos ni respuestas.

| Responsable | Tarea prevista | Evidencia esperada | Estado y acción necesaria |
| --- | --- | --- | --- |
| Josue | ETL por etapas | `prompts/etl-por-etapas.txt` y `respuestas/etl-por-etapas.md` | Recibida. Sus 59 leídos, 50 válidos y 9 rechazados coinciden con la versión actual; reparaciones y advertencias están incluidas en válidos. |
| Luis | Explicar grafo | `prompts/explicar_grafo.txt` y `respuestas/explicar_grafo.md` | Recibida el 2026-11-30. Cifras validadas contra la corrida real del ETL; sin correcciones de cifras. |
| Luis | Analizar errores | `prompts/analizar_errores.txt` y `respuestas/analizar_errores.md` | Recibida el 2026-11-30. Cifras validadas contra la corrida real del ETL; aclaraciones de redacción anotadas en la tabla de ejecuciones. |
| Damian | Reporte final del ETL | Prompt y respuesta finales en las carpetas de este índice | Pendiente en `main`. Damian debe registrar las rutas
