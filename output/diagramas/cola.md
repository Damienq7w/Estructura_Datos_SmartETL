# Flujograma de la cola

**Fecha y hora:** 2026-11-29 01:26:46

**Origen:** Cola propia de Joel

```mermaid
flowchart TD
    N1{"ENCOLAR"}
    N2["DESENCOLAR"]
    N1 -->|4 veces| N1
    N1 -->|1 vez| N2
    N2 -->|4 veces| N2
```

Corrida de cinco elementos. Cada ENCOLAR y DESENCOLAR registra el dato y el tamanio resultante.
