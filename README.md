# SmartETL-DS + IA — Estructura de Datos (Java)

**Grupo 04 · Universidad Técnica de Ambato · Carrera de Software · Tercero "B"**

Proyecto final integrador de Estructura de Datos. Sistema ETL que limpia **1.185.373 registros
reales** de casos de COVID-19 por condado de Estados Unidos (año 2021) con estructuras de datos
implementadas por el equipo (sin colecciones de `java.util`), los indexa en un **árbol BST**, modela
la vecindad entre condados como **grafo** recorrido con **BFS y DFS**, genera **flujogramas** a partir
de una bitácora de las operaciones reales y usa **Gemini** para redactar un reporte analítico.

| Documento | Contenido |
| --- | --- |
| [`docs/DOCUMENTACION.md`](docs/DOCUMENTACION.md) | Documentación general: arquitectura, estructuras, resultados, IA, interfaz y pruebas |
| [`Documento/Informe_Final_SmartETL_Grupo04.pdf`](Documento/Informe_Final_SmartETL_Grupo04.pdf) · [`.docx`](Documento/Informe_Final_SmartETL_Grupo04.docx) | Informe final del grupo (PDF y Word) |
| [`docs/PROYECTO.md`](docs/PROYECTO.md) | Plan del proyecto, reglas del equipo y rúbrica |
| [`output/ia/INDICE.md`](output/ia/INDICE.md) | Evidencias del uso de IA |

## Qué hace

```
data/ (datos sucios)
   │  Extract: lee cada fila y la encola                    → Cola
   ▼
Transform: valida, repara lo que tiene arreglo y rechaza con motivo
   ├── válidos                                              → Lista enlazada
   └── rechazados (archivo, línea y motivo)                 → Pila de errores
   ▼
Load: archivos limpios, errores_etl.txt y reporte_etl.txt   → output/
   ▼
Árbol BST de condados (por FIPS)  +  Grafo de vecindad
   ▼
Búsqueda, ordenamiento, BFS, DFS  →  Gemini redacta el análisis  →  reporte_final.pdf
```

Todo se usa desde una **ventana con 8 pestañas** (Inicio, ETL, Errores, Árbol, Grafo, Ordenamiento,
Flujogramas y Reporte IA). La pestaña Árbol dibuja el árbol y anima cada búsqueda comparación por
comparación; la pestaña Grafo dibuja la vecindad por niveles del BFS y la ruta más corta; la pestaña
Flujogramas dibuja los 7 flujogramas. El menú de consola de las primeras entregas sigue disponible.

## Resultado con la base completa

| Archivo | Leídos | Válidos | Reparados | Advertencias | Rechazados |
| --- | ---: | ---: | ---: | ---: | ---: |
| Casos diarios | 1.185.373 | 1.174.570 | 0 | 28.470 | 10.803 |
| Condados | 3.195 | 3.143 | 316 | 0 | 52 |
| Vecindad | 22.200 | 9.483 | 0 | 0 | 12.717 |

Siempre se cumple **leídos = válidos + rechazados**. Además:

- **Árbol BST:** 3.230 condados. Insertado en el orden del archivo (que viene ordenado por FIPS)
  tendría altura 95; construido "por medios" queda con **altura 12**, la mínima posible.
- **Grafo:** 3.234 vértices, 9.483 aristas, **17 componentes** conexos y con ciclos.
- El ETL completo tarda unos 10 segundos.

## Cómo ejecutarlo

Requisitos: **Java 21** (JDK) y Python 3 solo para descargar la base.

### 1. Preparar la base (la primera vez)

`casos_diarios.csv` no está en el repositorio porque pesa 48 MB:

```bash
python tools/preparar_base.py      # Windows
python3 tools/preparar_base.py     # Linux / Mac
```

El script guarda los tres archivos en `data/` tal como los publica su fuente, sin modificarlos. Sin
Python, se puede descargar `casos_diarios.csv` desde el enlace de la tabla de abajo y guardarlo en
`data/` con ese nombre.

### 2. Compilar y abrir

Doble clic en `compilar.bat` (Windows) o `./compilar.sh` (Linux / Mac), o desde la raíz:

```bash
javac -encoding UTF-8 -d bin -sourcepath src src/Main.java
java -Xmx1g -cp bin Main             # ventana
java -Xmx1g -cp bin Main consola     # menú de consola
```

`-Xmx1g` es necesario: la base completa vive en memoria. En la ventana, empiece por la pestaña
**ETL → ETL completo**; las demás pestañas usan ese resultado.

### 3. Reporte con IA (opcional)

En la pestaña **Reporte IA** pegue una clave gratuita de Gemini (se crea en
[aistudio.google.com/apikey](https://aistudio.google.com/apikey)) o defina la variable de entorno
`GEMINI_API_KEY`. La clave vive solo en memoria y **nunca se guarda en el repositorio**. Luego:
**2. Enviar a Gemini** y **3. Generar reporte PDF** (`output/reportes/reporte_final.pdf`).

### 4. Pruebas

```bash
javac -encoding UTF-8 -d bin -sourcepath "src;test" src/Main.java src/gui/*.java test/*.java
java -cp bin PruebaArbolBST          # una clase de prueba; hay 40 en test/
```

Cada prueba imprime `OK` o `FALLA` por caso y un resumen final. Usan los datos pequeños de
`data/pruebas/`, con errores puestos a propósito.

## Base de datos

| Archivo | Columnas | Filas | En el repo | Fuente | Descarga directa |
| --- | --- | ---: | --- | --- | --- |
| `casos_diarios.csv` | `date,county,state,fips,cases,deaths` | 1.185.373 | ❌ | [The New York Times — covid-19-data](https://github.com/nytimes/covid-19-data) | [us-counties-2021.csv](https://raw.githubusercontent.com/nytimes/covid-19-data/master/us-counties-2021.csv) |
| `condados.csv` | `fips,name,state` | 3.195 | ✅ | [kjhealy/fips-codes](https://github.com/kjhealy/fips-codes) | [state_and_county_fips_master.csv](https://raw.githubusercontent.com/kjhealy/fips-codes/master/state_and_county_fips_master.csv) |
| `vecindad.tsv` | `county_name`, `county_id`, `adjacent_county_name`, `adjacent_county_id` | 22.200 | ✅ | [turibe/us-county-adjacency](https://github.com/turibe/us-county-adjacency) | [county_adjacency.tsv](https://raw.githubusercontent.com/turibe/us-county-adjacency/main/county_adjacency.tsv) |

Los problemas que traen los datos y cómo los trata el Transform:

| Problema | Cantidad | Decisión |
| --- | ---: | --- |
| Casos sin FIPS con condado `Unknown` | 9.708 | Rechazado (`CONDADO_DESCONOCIDO`) |
| Casos sin FIPS de New York City, Kansas City y Joplin | 1.095 | Rechazado (`AREA_SIN_FIPS`) |
| Casos con `deaths` vacío (Puerto Rico) | 28.470 | Válido con advertencia "sin dato" |
| Condados con FIPS de 4 dígitos (`1001` en vez de `01001`) | 316 | Reparado: se completa a 5 dígitos |
| Filas del catálogo que son el país o un estado | 52 | Rechazado (`NO_ES_CONDADO`) |
| Vecindad: condado vecino de sí mismo | 3.234 | Rechazado (`AUTO_VECINDAD`) |
| Vecindad: el mismo par repetido al revés | 9.483 | Rechazado (`DUPLICADO`), se guarda una vez |

Importante: `cases` y `deaths` son **acumulados**; el FIPS se maneja siempre como **texto** (como
número `01001` pierde el cero); y **no abrir `casos_diarios.csv` con Excel**, que corta el archivo
en 1.048.576 filas sin avisar.

## Estructuras de datos

| Estructura | Uso | Operaciones principales |
| --- | --- | --- |
| `ListaEnlazada` | Casos y condados válidos | insertar O(1) (guarda la cola), obtener, eliminar, iterador |
| `ListaSecuencial` | Casos de un día para ordenar | insertar, obtener O(1), crece duplicando |
| `Cola` | Extract → Transform (FIFO) | encolar, desencolar, frente, estaVacia, tamanio, mostrar |
| `Pila` | Errores del Transform (LIFO) y DFS | apilar, desapilar, cima, estaVacia, tamanio, mostrar |
| `ArbolBST` | Índice de condados por FIPS | insertar, buscar, eliminar, 3 recorridos, altura, construirPorMedios |
| `Grafo` | Vecindad entre condados | agregarVertice, agregarArista, existeArista, vecinos |

Algoritmos: búsqueda lineal contra búsqueda en el árbol (con conteo de comparaciones), ordenamiento
por inserción y por selección, y BFS (recorrido, ruta más corta, k saltos, componentes) y DFS
(recorrido y ciclos). El detalle está en [`docs/DOCUMENTACION.md`](docs/DOCUMENTACION.md).

## La IA en el proyecto

- **Los números los calcula el programa; Gemini solo interpreta y redacta.** Nunca recibe registros,
  solo el resumen. El programa comprueba que el texto de Gemini traiga las cifras exactas.
- Las estructuras avisan cada operación a una **bitácora**, que genera los **7 flujogramas** Mermaid
  (ETL, cola, pila, lista, árbol, BFS y DFS) en `output/diagramas/`.
- Prompts, respuestas y cada llamada a Gemini quedan en `output/ia/` como evidencia.
- La IA no escribió las estructuras de datos (regla 18 del enunciado).

## Estructura del repositorio

```
src/
├── Main.java          abre la ventana; con "consola" abre el menú
├── model/             CasoDiario, Condado, Vecindad, ErrorETL, TipoError, ResumenETL, IndiceCondado...
├── estructuras/       Nodo, ListaEnlazada, ListaSecuencial, Cola, Pila, NodoArbol, ArbolBST, Vertice, Grafo
├── etl/               Extract, Transform, Load, EjecutorETL, Conteo
├── algoritmos/        Busqueda, Ordenamiento, BFS, DFS, Comparador
├── ia/                Bitacora, GeneradorFlujograma, GeneradorPrompt, AnalizadorIA, ClienteGemini, ReporteFinal
├── menu/              MenuETL, EstadoETL
└── gui/               VentanaPrincipal, 8 paneles, LienzoArbol, LienzoGrafo, LienzoFlujograma, Tema...
test/                  40 clases de prueba
data/                  la base (y data/pruebas/ con errores a propósito)
prompts/               plantillas de prompts para Gemini
output/                lo que genera el programa (diagramas/ e ia/ van al repo como evidencia)
docs/                  documentación, plan y tareas del equipo
Documento/             informe final (Word y PDF)
tools/preparar_base.py descarga la base
```

## Equipo

| Integrante | A cargo de | Rama |
| --- | --- | --- |
| Cunalata Mendoza Damian Alexander | Líder técnico e integración: árbol BST, IndiceCondado, búsqueda comparada, Gemini, reporte PDF e interfaz | `Damian_*` |
| Tisalema Guashco Darwin Joel | Cola, Extract, BFS y pestaña Grafo | `Rama-Joel` |
| Chalco Tasna Kenneth Mateo | Pila, listas, ordenamiento, DFS y pestaña Ordenamiento | `Kenneth_Chalco` |
| Silva Camuendo Luis Alexander | Transform, ErrorETL, TipoError, Grafo y pestaña Errores | `Rama-Luis-Silva` |
| Tacuri Santillan Mónica Sara | Load, ResumenETL, menú, Main, ventana principal y datos de prueba | `Sara-Tacuri` |
| Camacho Monta Josue Jampier | Bitácora, flujogramas, prompts, evidencias de IA e informe | `rama--Josue` |

Cada integrante sube su código desde su cuenta, en su rama, y lo integra a `main` con un Pull
Request revisado (compila, pasan las pruebas y se cumplen las reglas).

## Restricciones respetadas

- Ninguna colección de `java.util` para guardar datos (`ArrayList`, `LinkedList`, `Stack`, `Queue`,
  `HashMap`, `Arrays.sort`, `Collections.sort`).
- Las estructuras no imprimen dentro de sus operaciones; operar sobre una vacía lanza excepción con
  mensaje.
- Ninguna clave en el repositorio.
