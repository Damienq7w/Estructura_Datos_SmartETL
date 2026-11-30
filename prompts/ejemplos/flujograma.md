Ejemplo del formato de flujograma que se espera. Copia este estilo:
- empieza con "flowchart TD";
- un nodo por accion de la tabla de transiciones, con id N1, N2, ... y la etiqueta entre comillas;
- las decisiones van como rombo {"..."}; las acciones, como rectangulo ["..."];
- cada flecha lleva cuantas veces ocurrio la transicion: |1 vez| o |N veces|;
- usa SOLO las acciones y conteos de la tabla de transiciones; no agregues pasos.

```mermaid
flowchart TD
    N1["Leer archivos y encolar filas"]
    N2{"Validar filas y separar validos y errores"}
    N3["Escribir archivos limpios, errores y reporte"]
    N1 -->|1 vez| N2
    N2 -->|1 vez| N3
```
