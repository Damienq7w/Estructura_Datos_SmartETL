# SmartETL-DS + IA — Documentación general

Sistema ETL en Java que limpia **1.185.373 registros reales** de casos de COVID-19 por condado de
Estados Unidos (año 2021), los organiza en estructuras de datos propias (sin colecciones de
`java.util`) y usa Gemini para redactar un reporte analítico del proceso.

- Qué se planificó y las reglas del equipo: [`PROYECTO.md`](PROYECTO.md).
- Tareas de cada integrante: [`equipo/`](equipo/) y [`equipo/cierre/`](equipo/cierre/).
- Evidencias del uso de IA: [`../output/ia/INDICE.md`](../output/ia/INDICE.md).

---

## 1. Cómo ejecutarlo

Requisitos: Java 21 (JDK). No usa Maven ni Gradle.

```powershell
python tools/preparar_base.py          # descarga data/casos_diarios.csv (48 MB, no está en el repo)
javac -encoding UTF-8 -d bin -sourcepath "src;test" src/Main.java src/gui/*.java test/*.java
java -Xmx1g -cp bin Main               # abre la ventana
java -Xmx1g -cp bin Main consola       # menú de consola (el de las primeras entregas)
```

`-Xmx1g` (o más) hace falta porque la base completa vive en memoria (más de un millón de objetos).
Las pruebas se corren una por una: `java -cp bin PruebaArbolBST`, `java -cp bin PruebaBFS`, etc.
Usan los datos pequeños de `data/pruebas/`, con errores puestos a propósito.

## 2. Arquitectura

```
data/ (casos_diarios.csv, condados.csv, vecindad.tsv)
   │  Extract: lee cada fila tal cual y la encola           → Cola<RegistroCrudo>
   ▼
Transform: desencola, valida y decide
   ├── válida o reparada                                    → ListaEnlazada de válidos
   └── sin arreglo, con su motivo (TipoError)               → Pila<ErrorETL>
   ▼
Load: escribe output/*_limpios.csv, errores_etl.txt y reporte_etl.txt
   ▼
Árbol BST de condados (clave FIPS)   +   Grafo de vecindad (no dirigido)
   ▼
Búsquedas, BFS, DFS, ordenamiento        (pestañas de la interfaz)
   ▼
Resumen calculado por el programa ──► Gemini redacta el análisis ──► reporte_final.pdf
```

Regla de la IA: **los números los calcula el programa; Gemini solo interpreta y redacta.**
Gemini nunca recibe registros, solo el resumen (conteos, porcentajes y los 5 condados y estados
con más casos).

## 3. Paquetes y clases (57 clases, unas 9.600 líneas)

| Paquete | Clases | Para qué |
| --- | --- | --- |
| `model` | `CasoDiario`, `Condado`, `Vecindad`, `Registro`, `RegistroCrudo`, `Esquema`, `ErrorETL`, `TipoError`, `ResumenETL`, `IndiceCondado` | Los datos y los motivos de rechazo |
| `estructuras` | `Nodo`, `ListaEnlazada`, `ListaSecuencial`, `Cola`, `Pila`, `NodoArbol`, `ArbolBST`, `Vertice`, `Grafo`, `OyenteEventos` | Estructuras propias |
| `etl` | `Extract`, `Transform`, `Load`, `EjecutorETL`, `Conteo` | Las tres fases y su coordinación |
| `algoritmos` | `Busqueda`, `Ordenamiento`, `BFS`, `DFS`, `Comparador` | Búsqueda, ordenamiento y recorridos |
| `ia` | `Bitacora`, `Evento`, `Transicion`, `GeneradorFlujograma`, `GeneradorPrompt`, `AnalizadorIA`, `ClienteGemini`, `ReporteFinal` | Bitácora, flujogramas, prompts, Gemini y PDF |
| `menu` | `MenuETL`, `EstadoETL` | Menú de consola y estado compartido |
| `gui` | `VentanaPrincipal`, `Panel*` (8), `Lienzo*` (3), `Tema`, `Iconos`, `Componentes`, `VistaResultado` | Interfaz gráfica Swing |

## 4. Estructuras de datos

| Estructura | Dónde se usa | Operaciones | Costo |
| --- | --- | --- | --- |
| `ListaEnlazada<T>` | Casos y condados válidos, resultados | insertar (al final), insertarAlInicio, obtener, eliminar, tamanio, iterador | insertar O(1) (guarda la cola), obtener O(n) |
| `ListaSecuencial<T>` | Ordenar los casos de un día, comparación con la enlazada | insertar, obtener, eliminar, capacidad | obtener O(1), crecer duplica el arreglo |
| `Cola<T>` | Extract encola cada fila cruda; Transform la vacía (FIFO) | encolar, desencolar, frente, estaVacia, tamanio, mostrar | todas O(1) |
| `Pila<T>` | Errores del Transform (el último rechazado en la cima, LIFO); DFS | apilar, desapilar, cima, estaVacia, tamanio, mostrar | todas O(1) |
| `ArbolBST<T>` | Índice de condados por FIPS (`IndiceCondado` + historial de casos) | insertar, buscar, eliminar, inOrden, preOrden, postOrden, altura, contarNodos, construirPorMedios | O(altura) |
| `Grafo<T>` | Vecindad entre condados (no dirigido, listas de adyacencia) | agregarVertice, agregarArista, existeArista, vecinos, buscarVertice | vecinos O(grado) |

Operar sobre una estructura vacía lanza una excepción con mensaje; las estructuras no imprimen
dentro de sus operaciones (devuelven valores; el menú o la ventana muestran).

### El árbol y por qué se rebalancea

`condados.csv` viene **ordenado por FIPS**. Insertado en ese orden, el BST queda como una lista:
**altura 95** con 3.230 nodos. `construirPorMedios` lo reconstruye insertando primero el elemento
del medio y luego cada mitad: queda con **altura 12**, que es la mínima posible
(⌈log₂ 3.231⌉ = 12). Buscar un condado cuesta como máximo 12 comparaciones en lugar de miles.

### El grafo

3.234 vértices (condados) y 9.483 aristas (colindancias, guardadas una sola vez). No es conexo:
tiene **17 componentes** (Alaska, Hawái y los territorios no tocan al resto). DFS encuentra ciclos
(tres condados que se tocan entre sí forman uno).

## 5. El proceso ETL con la base real

| Archivo | Leídos | Válidos | Reparados | Advertencias | Rechazados |
| --- | ---: | ---: | ---: | ---: | ---: |
| Casos diarios | 1.185.373 | 1.174.570 | 0 | 28.470 | 10.803 |
| Condados | 3.195 | 3.143 | 316 | 0 | 52 |
| Vecindad | 22.200 | 9.483 | 0 | 0 | 12.717 |

Siempre se cumple **leídos = válidos + rechazados** (el cuadre), y el programa lo comprueba.

| Motivo (`TipoError`) | Cantidad | Qué es |
| --- | ---: | --- |
| `CONDADO_DESCONOCIDO` | 9.708 | Sin FIPS y el condado dice `Unknown` |
| `AREA_SIN_FIPS` | 1.095 | Sin FIPS: New York City, Kansas City y Joplin (no son condados) |
| `NO_ES_CONDADO` | 52 | Filas del catálogo que son el país o un estado |
| `DUPLICADO` | 9.483 | En vecindad, cada par viene dos veces (A-B y B-A) |
| `AUTO_VECINDAD` | 3.234 | Un condado listado como vecino de sí mismo |

- **Reparados (316):** FIPS de 4 dígitos que perdieron el cero inicial; se completan a 5.
  El FIPS siempre es `String`, nunca `int`.
- **Advertencias (28.470):** casos de Puerto Rico con muertes vacías; se aceptan marcados "sin dato".
- Rango de fechas: 2021-01-01 a 2021-12-31; 3.218 condados con casos; el ETL tarda unos 10 s.

Salida en `output/`: `casos_limpios.csv`, `condados_limpios.csv`, `vecindad_limpia.csv`,
`errores_etl.txt` (cada rechazo con archivo, línea y motivo) y `reporte_etl.txt` (se escribe
siempre, sin internet).

## 6. Búsqueda y ordenamiento

- **Lista contra árbol:** buscar un caso por FIPS y fecha recorre la lista enlazada (O(n), cientos
  de miles de comparaciones) o baja por el árbol hasta el condado y revisa solo su historial
  (12 comparaciones más los días de ese condado). La pestaña Árbol muestra las dos cifras.
- **Ordenamiento:** inserción y selección (implementados por el equipo) sobre los casos de un solo
  día (unos 3.250 registros), con conteo de comparaciones e intercambios. Ordenar el archivo
  completo con un O(n²) no es viable, por eso se ordena un día.

## 7. La IA en el proyecto

1. **Bitácora:** las estructuras avisan cada operación (`OyenteEventos`); la `Bitacora` cuenta las
   transiciones entre acciones (por ejemplo COMPARAR → IR_IZQUIERDA).
2. **Flujogramas:** `GeneradorFlujograma` convierte esas transiciones en Mermaid. Hay 7 en
   `output/diagramas/`: ETL, cola, pila, lista, árbol BST, BFS y DFS, salidos de ejecuciones reales.
   La pestaña Flujogramas los dibuja con animación, sin navegador.
3. **Reporte con Gemini:** la pestaña Reporte IA arma el prompt con las cifras del ETL,
   los porcentajes ya calculados y qué significa cada motivo; Gemini devuelve un análisis
   (causas de los rechazos, interpretación de los datos, estructuras, conclusiones y
   recomendaciones). Se puede agregar una pregunta propia y Gemini la responde en su sección.
4. **Control de cifras:** el programa verifica que el texto de Gemini mencione los casos leídos,
   válidos y rechazados; si falta alguno lo avisa en pantalla y en el PDF.
5. **PDF:** `ReporteFinal` arma un HTML (cifras del programa + texto de Gemini + 7 flujogramas) y lo
   convierte a PDF con Edge sin interfaz: `output/reportes/reporte_final.pdf`.
   **Sin respuesta de Gemini no hay reporte.**

La clave de Gemini (gratis en aistudio.google.com/apikey) se pega en la pestaña Reporte IA o se
pone en la variable de entorno `GEMINI_API_KEY`. Vive solo en memoria y viaja en la cabecera
`x-goog-api-key`; **nunca se guarda en el repositorio**. Cada llamada se registra en
`output/ia/ejecuciones.md` (fecha, modelo y control de cifras).

## 8. La interfaz

| Pestaña | Qué hace |
| --- | --- |
| Inicio | Presentación del proyecto y del flujo ETL |
| ETL | Extraer, transformar y cargar, paso a paso o completo; resumen con el cuadre |
| Errores | Rechazos por motivo y la pila de errores (cima primero) |
| Árbol | Buscar un condado; lista contra árbol; alturas y recorridos. **Dibuja** el árbol y el camino de cada búsqueda, comparación por comparación |
| Grafo | Vecinos, BFS por niveles, ruta más corta, a k saltos y componentes. **Dibuja** la vecindad y la ruta; clic en un nodo lo usa como origen |
| Ordenamiento | Ranking de un día con inserción contra selección; DFS y ciclos |
| Flujogramas | Los 7 flujogramas dibujados y animados |
| Reporte IA | Clave y modelo de Gemini, prompt, respuesta y PDF |

Los resultados se muestran con diseño (tablas, títulos y cifras resaltadas); "Ver texto plano"
muestra el texto tal cual para copiarlo.

## 9. Pruebas

40 clases de prueba en `test/`, una por cada clase propia o flujo (estructuras, ETL completo,
árbol, grafo, BFS, DFS, ordenamiento, IA, interfaz y dibujos). Cada una imprime `OK` o `FALLA`
por caso y un resumen "Pruebas OK / Pruebas con FALLA". Estado al 30 de noviembre: **40 de 40 sin
fallas**.

## 10. Reglas que cumple el código

- Ninguna colección de `java.util` (`ArrayList`, `LinkedList`, `HashMap`, `Arrays.sort`, etc.).
- Las estructuras no imprimen; operar sobre una vacía lanza excepción con mensaje.
- Ninguna clave en el repositorio.
- La IA no escribió las estructuras: se usó para entender, revisar y probar; los prompts y
  respuestas quedan como evidencia en `output/ia/`.
