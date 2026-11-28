# Kenneth — DFS, pestaña Ordenamiento y flujogramas de pila, lista y DFS

**Rama:** `Kenneth_Chalco` · **Antes:** lee `LEEME.md` de esta carpeta.

## Tus archivos

- `src/algoritmos/DFS.java`: ya está hecho en tu rama.
- `test/PruebaDFS.java`: nuevo.
- `src/gui/PanelOrdenamiento.java`
- `src/estructuras/Pila.java` y `src/estructuras/ListaEnlazada.java`: solo para agregarles el oyente.
- `test/PruebaPilaBitacora.java`, `test/PruebaListaBitacora.java` y `test/PruebaDFSBitacora.java`: nuevos; generan los flujogramas.

## Hoy, sábado

### 1. Abre el PR del DFS

1. Trae `main` a tu rama (`git merge origin/main`); te faltan cosas de la semana pasada.
2. Escribe `test/PruebaDFS.java` con el grafo de `data/pruebas`, siguiendo el patrón de `test/PruebaIndiceCondado.java`. Pruebas mínimas:
   - El orden de visita desde un condado es el que calculaste a mano.
   - Un origen que no existe devuelve una lista vacía.
   - `tieneCiclo` da `true` en el grafo de vecindad, que es no dirigido.
   - `tieneCiclo` da `false` en un grafo dirigido sin ciclos que armes tú con 3 o 4 vértices.
3. Abre el PR hoy, con `DFS.java`, `PruebaDFS.java` y tus evidencias de `docs/evidencias/Kenneth/`.

Commit: `DFS: pruebas del recorrido y ciclos`

## Domingo hasta las 18:00

### 2. `PanelOrdenamiento`

| Botón | Hace | Muestra |
| --- | --- | --- |
| Ranking: inserción vs selección | `rankingPorCasosEnFecha` con la fecha escrita; ordena dos copias, una con `insercion` y otra con `seleccion` | El top N de los dos (debe ser igual) y una tabla: método, comparaciones, intercambios y milisegundos |
| DFS y ciclos | `new DFS<Condado>().recorrer(grafo, condado)` desde un FIPS, más `tieneCiclo` | Cuántos condados alcanza, los primeros 20, y si hay ciclo con su ejemplo |

- Para pasar de un FIPS al `Condado`, recorre `grafo.getVertices()`.
- Usa el `getComparaciones()` y el `getIntercambios()` de `Ordenamiento`, que ya existen.

Commit: `PanelOrdenamiento: ranking comparado y DFS`

### 3. Flujogramas de pila, lista y DFS

1. Agrega a `Pila` y a `ListaEnlazada` un oyente opcional, igual que `ArbolBST` en el PR 17: un campo `OyenteEventos oyente`, `setOyente(...)` y un `avisar(...)` privado. Si no hay oyente, no hacen nada.
   - Pila: `APILAR`, `DESAPILAR`, `PILA_VACIA`.
   - Lista: `INSERTAR`, `RECORRER`, `ELIMINAR`.
   - DFS (ya tiene oyente): `VISITAR`, `APILAR_VECINO`, `VECINO_YA_VISITADO`.
2. Copia el patrón de `test/PruebaArbolBitacora.java` (PR 17):
   - Crea una `Bitacora` y actívala con `activar()`.
   - Pásala como oyente y corre unas operaciones.
   - Genera el diagrama con `GeneradorFlujograma.generar(bitacora.tablaTransiciones())`.
   - Guárdalo con `guardarMarkdown(...)` en `pila.md`, `lista.md` y `dfs.md`.

**Cuidado:** muchas clases usan `ListaEnlazada` y `Pila`. Si el oyente es `null`, no puede cambiar nada. Corre **todas** las pruebas antes del PR.

Commits: `Pila y ListaEnlazada: avisos a la bitacora` · `DFS: flujograma`

## Cómo sabes que terminaste

- [ ] Tu PR del DFS está abierto hoy, con `PruebaDFS` pasando.
- [ ] La pestaña muestra que inserción y selección dan el mismo top, y sus comparaciones lado a lado.
- [ ] Existen `pila.md`, `lista.md` y `dfs.md`, y GitHub los dibuja.
- [ ] Las 23 pruebas de antes siguen pasando.

## En la defensa te pueden pedir

- Por qué inserción hace menos comparaciones cuando la lista ya viene casi ordenada.
- Cómo detecta un ciclo el DFS en un grafo no dirigido: encuentra un vecino ya visitado que no es su padre.
- La diferencia con el BFS de Joel: el DFS usa pila; el BFS, cola.
