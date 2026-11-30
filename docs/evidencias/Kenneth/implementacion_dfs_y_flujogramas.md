# Evidencia de DFS, ciclos y flujogramas

## Implementación

- `DFS<T>` realiza el recorrido en profundidad de forma iterativa, con `Pila`.
- `tieneCiclo` y `ejemploCiclo` distinguen grafos dirigidos y no dirigidos.
- `Pila` y `ListaEnlazada` admiten un `OyenteEventos` opcional; sin oyente conservan el mismo comportamiento.
- Los diagramas `pila.md`, `lista.md` y `dfs.md` salen de pruebas ejecutadas con `Bitacora` activa.

## Pruebas añadidas

| Prueba | Comprueba |
| --- | --- |
| `PruebaDFS` | Recorrido, reinicio de marcas, límites y grafo real de `data/pruebas`. |
| `PruebaCiclosDFS` | Caminos y ciclos dirigidos/no dirigidos; evita falsos positivos. |
| `PruebaPilaBitacora` | Eventos de pila y generación de `pila.md`. |
| `PruebaListaBitacora` | Eventos de lista y generación de `lista.md`. |
| `PruebaDFSBitacora` | Eventos DFS y generación de `dfs.md`. |

## Resultado de validación

La compilación completa y las 25 clases `Prueba*.java` terminaron sin fallos el 28 de noviembre de 2026.

```powershell
javac -encoding UTF-8 -d bin -sourcepath "src;test" src/Main.java src/gui/*.java test/*.java
java -cp bin PruebaDFS
java -cp bin PruebaCiclosDFS
java -cp bin PruebaPilaBitacora
java -cp bin PruebaListaBitacora
java -cp bin PruebaDFSBitacora
```
