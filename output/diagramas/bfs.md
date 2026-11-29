# Flujograma del BFS

**Fecha y hora:** 2026-11-29 01:26:46

**Origen:** BFS propio de Joel sobre datos de prueba

```mermaid
flowchart TD
    N1["ENCOLAR"]
    N2{"VISITAR"}
    N3{"ENCOLAR_VECINO"}
    N4{"VECINO_YA_VISITADO"}
    N1 -->|1 vez| N2
    N2 -->|1 vez| N3
    N3 -->|1 vez| N3
    N3 -->|2 veces| N2
    N2 -->|3 veces| N4
    N4 -->|2 veces| N4
    N4 -->|1 vez| N2
    N4 -->|1 vez| N3
```

Corrida BFS desde 01001. Se registran visitas, encolados de vecinos y vecinos ya visitados.
