# Flujograma del DFS

**Fecha y hora:** 2026-11-28 20:26:20

**Origen:** Prueba automatizada con bitacora activa

```mermaid
flowchart TD
    N1{"APILAR_VECINO"}
    N2{"DESAPILAR"}
    N3{"VISITAR"}
    N4{"YA_VISITADO"}
    N1 -->|3 veces| N2
    N2 -->|4 veces| N3
    N3 -->|2 veces| N1
    N1 -->|1 vez| N1
    N3 -->|2 veces| N4
    N4 -->|1 vez| N1
    N1 -->|1 vez| N4
    N4 -->|2 veces| N2
    N4 -->|1 vez| N4
    N2 -->|1 vez| N4
```

Ejecucion real de DFS iterativo sobre un grafo con vecinos compartidos.
