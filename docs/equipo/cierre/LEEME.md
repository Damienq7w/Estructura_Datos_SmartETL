# Cierre del proyecto: todo listo el domingo 29 de noviembre

Cada integrante tiene su archivo en esta carpeta con lo que le toca exactamente.
Este archivo tiene lo que vale para todos.

## Dónde va a estar todo

```
src/
  gui/                          <- interfaz grafica (nuevo)
    VentanaPrincipal.java       Sara    ventana con las 7 pestanas
    Componentes.java            (lista) area de texto, segundo plano, main de prueba
    PanelETL.java               Sara    extraer, transformar, cargar, resumen
    PanelErrores.java           Luis    rechazos por motivo y pila de errores
    PanelArbol.java             Damian  buscar condado, lista vs arbol, alturas
    PanelGrafo.java             Joel    vecinos, BFS, ruta mas corta, componentes
    PanelOrdenamiento.java      Kenneth ranking insercion vs seleccion, DFS
    PanelFlujogramas.java       Josue   ver los 7 flujogramas
    PanelReporte.java           Damian  prompt, respuesta de Gemini, PDF
  algoritmos/
    BFS.java                    Joel    (nuevo, con los metodos ya declarados)
    DFS.java                    Kenneth (esta en su rama, falta el PR)
  ia/
    ReporteFinal.java           Damian  (nuevo) HTML y PDF del reporte final
  Main.java                     Sara    abre la ventana; "consola" abre el menu de siempre
test/
  PruebaBFS.java                Joel    (nuevo)
  PruebaDFS.java                Kenneth (nuevo)
output/diagramas/               los 7 flujogramas: etl, cola, pila, lista, bst, bfs, dfs
output/ia/                      prompts, respuestas de Gemini e INDICE.md de evidencias
output/reportes/                reporte_final.html y reporte_final.pdf
prompts/ejemplos/               Damian  modelos de flujograma y de reporte para Gemini
docs/DOCUMENTACION.md           Damian  documentacion general (domingo en la noche)
```

Los archivos ya existen con los botones puestos y un `TODO` donde va tu código.
Todo compila. Lo que falta responde "Pendiente (nombre)" en pantalla.

## Reglas para todos

1. **Toca solo tus archivos.** Si necesitas algo de otro, pídeselo; no lo cambies tú.
2. **El panel solo muestra; no calcula.** El cálculo va en `algoritmos/`, `estructuras/` o `etl/`.
3. **Resultados en `JTextArea`.** Nada de `JTable`, `JList` ni colecciones de `java.util`. `JComboBox` con arreglo sí.
4. **Todo botón usa `Componentes.enSegundoPlano(boton, salida, () -> ...)`**, para que la ventana no se congele y los errores salgan en pantalla.
5. **El ETL se pide en cada clic** con `Componentes.etlListo(estado)`. No lo guardes en el constructor.
6. **Prueba tu panel solo:** cada panel trae su `main`, que abre tu pestaña con los datos de `data/pruebas`. No tienes que esperar a nadie.
7. **El FIPS siempre es `String`** de 5 dígitos.
8. Commits cortos en español: `PanelGrafo: ruta mas corta`.

## Comandos

```
git fetch origin
git switch <tu-rama>
git merge origin/main
javac -encoding UTF-8 -d bin -sourcepath "src;test" src/Main.java src/gui/*.java test/*.java
java -cp bin gui.PanelGrafo          (tu panel solo)
java -cp bin gui.VentanaPrincipal    (la ventana entera)
java -cp bin PruebaBFS               (tus pruebas)
git add <tus archivos>
git commit -m "PanelGrafo: ruta mas corta"
git push
```

Después abre el PR en GitHub hacia `main`.

## Horario

| Cuándo | Qué |
| --- | --- |
| **Sábado 28** | Cada uno trae `main` a su rama (`git merge origin/main`) y empieza su panel. Lo de "hoy" de tu archivo. |
| **Domingo 29, 18:00** | Último momento para abrir tu PR. Ese mismo PR lleva tu **nota para la documentación** (ver abajo). |
| **Domingo 18:00 a 21:00** | Revisión y fusión, en este orden: Sara → Kenneth → Joel → Luis → Josue → Damian. |
| **Domingo 21:00** | Corrida completa con la base real desde la ventana: PDF final y capturas. |
| **Domingo en la noche** | Damian publica `docs/DOCUMENTACION.md`. |
| **Lunes 30** | Control de IA con el PDF. |
| **1 al 3 de diciembre** | Nada nuevo: solo arreglos, ensayo y estudiar tu parte. |
| **Jueves 4** | Defensa. |

## Tu nota para la documentación

En la descripción de tu PR del domingo, 5 a 10 líneas:

- Qué hiciste (clases y métodos).
- Cómo lo hiciste (qué estructura usaste y por qué).
- Un problema que tuviste y cómo lo resolviste.
- Una cifra real que salga de tu parte (por ejemplo: "17 componentes en la base real").

Eso va con tu nombre en la documentación general.
