# Flujograma de la lista enlazada

**Fecha y hora:** 2026-11-28 20:26:22

**Origen:** Prueba automatizada con bitacora activa

```mermaid
flowchart TD
    N1["INSERTAR"]
    N2{"ENLAZAR"}
    N3{"COMPARAR"}
    N1 -->|2 veces| N2
    N2 -->|1 vez| N1
    N2 -->|1 vez| N3
    N3 -->|1 vez| N3
    N3 -->|1 vez| N2
```

Ejecucion real de insertar, comparar, eliminar y enlazar nodos.
