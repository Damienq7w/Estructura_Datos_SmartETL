# Flujograma de busqueda en el arbol BST de condados

**Fecha y hora:** 2026-11-28 17:05:54

**Origen:** Ejecucion real de ArbolBST (3 busquedas sobre 3143 condados)

```mermaid
flowchart TD
    N1{"COMPARAR"}
    N2["IR_IZQUIERDA"]
    N3["ENCONTRADO"]
    N4{"IR_DERECHA"}
    N5["NO_ENCONTRADO"]
    N1 -->|10 veces| N2
    N2 -->|10 veces| N1
    N1 -->|2 veces| N3
    N3 -->|2 veces| N1
    N1 -->|23 veces| N4
    N4 -->|22 veces| N1
    N4 -->|1 vez| N5
```

## Que muestra

Este diagrama sale de una ejecucion real: se construyo el arbol con los 3143 condados de data/condados.csv (por medios, altura 12) y despues se encendio la bitacora para buscar tres FIPS: 01001 (existe), 56045 (existe) y 99999 (no existe). Cada flecha indica cuantas veces se paso de una accion a la siguiente en esas tres busquedas.

Los rombos son decisiones: despues de COMPARAR el arbol puede ir a la izquierda o a la derecha, o terminar con ENCONTRADO o NO_ENCONTRADO, segun la clave buscada sea menor, mayor o igual a la del nodo.
