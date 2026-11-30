Durante la ejecución se registraron un total de 23.572 registros rechazados distribuidos en tres archivos:

* vecindad (12.717 rechazados): Es el archivo con mayor volumen de errores. Los dos tipos registrados corresponden a DUPLICADO (9.483) y AUTO_VECINDAD (3.234).
* casos (10.803 rechazados): Ocupa el segundo lugar en volumen. Está compuesto por CONDADO_DESCONOCIDO (9.708) y AREA_SIN_FIPS (1.095).
* condados (52 rechazados): Presenta la menor cantidad de incidencias, todas bajo la categoría NO_ES_CONDADO (52).

Las categorías de error más frecuentes de toda la ejecución son CONDADO_DESCONOCIDO (9.708 casos) y DUPLICADO (9.483 casos), las cuales concentran en conjunto más del 81 % del total de registros rechazados.
