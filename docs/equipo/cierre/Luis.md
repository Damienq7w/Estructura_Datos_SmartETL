# Luis — Pestaña Errores y prompts de Gemini del grafo y de los errores

**Rama:** `Rama-Luis-Silva` · **Antes:** lee `LEEME.md` de esta carpeta.

## Tus archivos

- `src/gui/PanelErrores.java`
- `output/ia/prompts/explicar_grafo.txt` y `analizar_errores.txt`: los genera el programa.
- `output/ia/respuestas/explicar_grafo.md` y `analizar_errores.md`: lo que responde Gemini.
- `output/ia/INDICE.md`: agregas tus 2 filas.

## Hoy, sábado

### 1. `PanelErrores`

| Botón | Muestra |
| --- | --- |
| Rechazos por motivo | Una tabla de texto por archivo (casos, condados, vecindad) con la cantidad de cada `TipoError` y el total. Sale de `getResumen().getCasos().getRechazadosPorTipo(tipo)`, recorriendo `TipoError.values()` |
| Últimos errores | Los 20 de la cima de la pila, con `ErrorETL.mostrar()`, más el tamaño total |

- **La pila se recorre con su iterador (`for (ErrorETL e : pila)`), nunca con `desapilar`.** Si desapilas, `Load` ya no puede escribir los errores.
- Agrega un campo de texto para filtrar por tipo: muestra solo los errores de ese `TipoError`.

Commit: `PanelErrores: rechazos por motivo y pila de errores`

## Domingo hasta las 18:00

### 2. Prompts del grafo y de los errores

Ya existen las plantillas `prompts/explicar_grafo.txt` y `prompts/analizar_errores.txt`. Con el `AnalizadorIA` del PR 17, que usa el modo manual:

1. Arma cada prompt solo con números del grafo y de los errores: 3.143 vértices, 9.483 aristas, rechazos por tipo. **Nunca registros completos.**
2. Llama a `new AnalizadorIA().analizar("explicar_grafo", prompt)`; el prompt queda guardado en `output/ia/prompts/`.
3. Pega ese prompt en Gemini, a mano, y guarda la respuesta tal cual en `output/ia/respuestas/explicar_grafo.md`.
4. Revisa que las cifras de Gemini sean las reales. Si inventó o cambió algo, anótalo.
5. Agrega una fila por cada prompt en `output/ia/INDICE.md`: fecha, modelo, tarea, archivos y la corrección con su motivo.

Haz lo mismo con `analizar_errores`.

Commit: `IA: explicacion del grafo y analisis de errores`

## Cómo sabes que terminaste

- [ ] La pestaña muestra los rechazos por tipo y la suma da 10.803 en casos con la base real.
- [ ] Después de abrir la pestaña Errores, "Cargar" sigue escribiendo `errores_etl.txt` completo (prueba que no desapilaste).
- [ ] Hay 2 prompts, 2 respuestas y 2 filas en `INDICE.md`.

## En la defensa te pueden pedir

- Por qué los errores van en una pila y no en una cola: el último error es lo primero que se revisa.
- Por qué a Gemini solo se le mandan números: los datos pueden ser muchos y el resumen es lo único verificable.
