# Joel — BFS, ruta más corta, componentes y pestaña Grafo

**Rama:** `Rama-Joel` · **Antes:** lee `LEEME.md` de esta carpeta.

**Es lo más urgente del grupo.** BFS y DFS valen 0,75 y la parte de grafos 1,00.
Sin tu BFS esos puntos quedan a medias.

## Tus archivos

- `src/algoritmos/BFS.java`: ya tiene los 5 métodos declarados; tú los llenas.
- `test/PruebaBFS.java`: nuevo.
- `src/gui/PanelGrafo.java`
- `src/estructuras/Cola.java`: solo para agregarle el oyente.
- `test/PruebaColaBitacora.java` y `test/PruebaBFSBitacora.java`: nuevos; generan los flujogramas.

Mira `DFS.java` en la rama `Kenneth_Chalco`: tu `BFS` tiene la misma forma.

## Hoy, sábado

### 1. `recorrer(grafo, origen)`

```
grafo.reiniciarRecorrido()
v = grafo.buscarVertice(origen); si es null -> lista vacia
marcar v visitado, distancia 0, encolar v           (usa TU Cola)
mientras la cola no este vacia:
    actual = desencolar; agregarlo al resultado; avisar("VISITAR", ...)
    para cada vecino de actual.getAdyacentes():
        si no esta visitado: visitado, distancia = actual+1, anterior = actual,
                             encolar; avisar("ENCOLAR_VECINO", ...)
        si ya esta visitado: avisar("VECINO_YA_VISITADO", ...)
```

Commit: `BFS: recorrido por niveles con la cola propia`

### 2. `test/PruebaBFS.java`

Usa el grafo de `data/pruebas`, con el patrón de `test/PruebaIndiceCondado.java`: `EjecutorETL` con las rutas de prueba, luego `extraer()`, `transformar()` y `getGrafo()`.

Antes, dibuja el grafo en papel y calcula a mano el orden de visita. Pruebas mínimas:

- El orden de visita desde un condado es el que calculaste.
- Un origen que no existe devuelve una lista vacía.
- Dos BFS seguidos dan el mismo resultado; eso prueba que reinicias las marcas.

## Domingo hasta las 18:00

### 3. Los otros 4 métodos

| Método | Idea |
| --- | --- |
| `existeRuta` | Haz el BFS desde el origen y mira si el destino quedó visitado |
| `rutaMasCorta` | BFS desde el origen; desde el destino sigue `getAnterior()` hasta el origen, apilando en la `Pila` de Kenneth; desapila para tener la ruta en orden |
| `aKSaltos` | BFS; quédate con los que tengan `getDistancia() <= k`, sin contar el origen |
| `contarComponentes` | Reinicia **una vez**. Por cada vértice no visitado, lanza un BFS desde él **sin reiniciar** y suma 1. **Con la base real deben salir 17** |

Para `contarComponentes` necesitas un BFS interno que no llame a `reiniciarRecorrido()`; hazlo como método privado y que `recorrer` lo use.

Commits: `BFS: existe ruta y ruta mas corta` · `BFS: a k saltos y componentes`

### 4. `PanelGrafo`

Los botones ya están. Para pasar de un FIPS de texto al vértice, recorre `grafo.getVertices()` y compara `getDato().getFips()`.

| Botón | Muestra |
| --- | --- |
| Vecinos | Nombre y estado del condado, y sus vecinos con FIPS |
| BFS por niveles | Los condados agrupados por distancia: nivel 0, nivel 1, nivel 2… |
| Ruta más corta | `01001 Autauga -> ... -> 01021 Chilton`, con el número de saltos; o "no hay ruta" |
| A k saltos | Cuántos son y la lista |
| Componentes | El total (17 con la base real) |

Commit: `PanelGrafo: vecinos, BFS, ruta y componentes`

### 5. Flujogramas de cola y BFS

1. Agrega a tu `Cola` un oyente opcional, igual que `ArbolBST` en el PR 17: un campo `OyenteEventos oyente`, `setOyente(...)` y un `avisar(...)` privado. Avisa con `ENCOLAR` y `DESENCOLAR`. Si no hay oyente, no hace nada.
2. Copia el patrón de `test/PruebaArbolBitacora.java` (PR 17):
   - Crea una `Bitacora` y actívala con `activar()`.
   - Pásala como oyente.
   - Corre unas operaciones.
   - Genera el diagrama con `new GeneradorFlujograma().generar(bitacora.tablaTransiciones())`.
   - Guárdalo con `guardarMarkdown("cola.md", ...)`.
3. Haz lo mismo con el BFS en el grafo de prueba para generar `bfs.md`.

Commits: `Cola: avisos a la bitacora` · `BFS: avisos a la bitacora y flujograma`

## Cómo sabes que terminaste

- [ ] `PruebaBFS` pasa sin fallas.
- [ ] Con la base real, la pestaña Grafo da 17 componentes.
- [ ] Existen `output/diagramas/cola.md` y `bfs.md`, y GitHub los dibuja.
- [ ] Todas las pruebas de antes siguen pasando, incluida `PruebaCola`.

## En la defensa te pueden pedir

- Por qué el BFS da la ruta más corta: visita por niveles, así que la primera vez que llega a un condado lo hace por el camino con menos saltos.
- Hacer un BFS a mano mostrando cómo queda la cola en cada paso.
- La diferencia con el DFS de Kenneth: el BFS usa cola; el DFS, pila.
