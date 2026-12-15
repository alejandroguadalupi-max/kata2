# Kata 2 · Entrada, salida y carga de datos

Kata 2 de Ingeniería de Software 2 (ULPGC). El programa lee un dataset de empleados desde
un `InputStream`, convierte cada fila en un objeto, calcula un resumen por departamento
(número de empleados y sueldo medio) y lo escribe en un `OutputStream`.

El objetivo es separar tres cosas: **de dónde vienen los datos**, **qué se calcula con ellos**
y **adónde va el resultado**.

## Estructura

    data/employees.tsv                 dataset (25 empleados, separado por tabuladores)
    src/main/java/software/ulpgc/
        Employee.java                  entidad: una fila del dataset
        EmployeeLoader.java            interfaz de carga: InputStream -> List<Employee>
        TsvEmployeeLoader.java         adaptador TSV: separador, cabecera y columnas
        InvalidRowException.java       error con el número de fila y el motivo
        InputSources.java              orígenes concretos: fichero y URL
        DepartmentSummary.java         resultado por departamento
        DepartmentSummarizer.java      transformación: agrupa y calcula la media
        SummaryWriter.java             escritor: recibe cualquier OutputStream
        Main.java                      conecta origen, transformación y destino
    src/test/java/software/ulpgc/
        TsvEmployeeLoaderTest.java     carga, errores y orígenes
        SummaryTest.java               resumen, reordenado y escritura en memoria

| Pieza | Qué sabe | Qué no sabe |
|---|---|---|
| `TsvEmployeeLoader` | separador, cabecera y columnas | de dónde vienen los bytes |
| `DepartmentSummarizer` | cómo agrupar y promediar | ni el origen ni el destino |
| `SummaryWriter` | el formato de la tabla | si escribe en consola, fichero o memoria |
| `Main` | qué origen y qué destinos usar | cómo se parsea ni cómo se calcula |

**Para añadir otro origen** (por ejemplo, un recurso del classpath) basta con un método nuevo
en `InputSources` que devuelva un `InputStream`. **Para otro formato** (CSV), otra
implementación de `EmployeeLoader`. **Para otro destino**, se pasa otro `OutputStream` a
`SummaryWriter`. El resumen no cambia en ningún caso.

## Requisitos

- JDK 21 (Temurin 21)
- Maven 3.x (JUnit 5 se descarga como dependencia de test)

**Nota sobre el JDK:** el proyecto base venía configurado para Java 27, que no estaba
instalado. Se cambió `maven.compiler.source/target` a 21 en el `pom.xml` y el SDK del
proyecto en IntelliJ (File → Project Structure → SDK 21).

## Compilar, probar y ejecutar

    mvn test
    java -cp target/classes software.ulpgc.Main

Sin argumentos lee `data/employees.tsv`. Se le puede pasar otra ruta o una URL:

    java -cp target/classes software.ulpgc.Main "https://raw.githubusercontent.com/sachin365123/CSV-files-for-Data-Science-and-Machine-Learning/refs/heads/main/Employee%20Dataset%20-%20TSV.txt"

El resumen se escribe en la consola (`System.out`) y también en el fichero `summary.txt`
(`FileOutputStream`), que no se sube al repositorio.

### Ejemplo de salida

    Department             Employees  Avg. income
    Development                    1      4011.00
    R&D                            7      5254.71
    Sales                          3      7988.00
    Software Development          13      3546.15
    Training                       1      5993.00
    Summary also saved to summary.txt

### Errores controlados

    java -cp target/classes software.ulpgc.Main no-existe.tsv
    Error: File not found: no-existe.tsv

    java -cp target/classes software.ulpgc.Main "http://"
    Error: Invalid URL: http://

Si la URL responde con un código distinto de 200 (por ejemplo, una redirección `http` →
`https` o una página inexistente), no se procesa una respuesta vacía en silencio:

    Error: URL answered HTTP 301: http://raw.githubusercontent.com/...
    Error: URL answered HTTP 404: https://raw.githubusercontent.com/...

Este caso se descubrió en la Rep 2: con `http://` en vez de `https://`, la primera versión
mostraba una tabla vacía sin ningún aviso.

Una fila mal formada se informa con su número de línea, por ejemplo
`Error: Row 2 is invalid: it has 2 columns`.

## Verificación

11 tests JUnit (`mvn test`), uno o más por cada caso de la verificación esperada:

| Caso | Test |
|---|---|
| Fichero correcto | `loads_the_real_file` (25 empleados) |
| Otro origen: memoria (`ByteArrayInputStream`) | `loads_each_row_as_an_employee` |
| Salida en memoria (`ByteArrayOutputStream`) | `writer_sends_the_summary_to_any_output_stream` |
| Ruta inexistente | `missing_file_gives_a_clear_message` |
| URL inválida | `invalid_url_gives_a_clear_message` |
| Fichero vacío o solo cabecera | `empty_input_gives_no_employees`, `no_employees_gives_an_empty_summary` |
| Fila mal formada | `row_with_missing_columns_is_reported_with_its_line`, `row_with_non_numeric_income_is_reported` |
| El resumen no cambia al reordenar | `summary_does_not_change_if_rows_are_reordered` |
| Agrupación y media | `groups_by_department_with_count_and_average` |

Además se comprobó a mano la ejecución con fichero y con URL, la salida en consola y en
`summary.txt`, y los mensajes de error.

## Repeticiones de la kata

Cada repetición reconstruye las clases de `src/main` desde cero en `develop`, con tres
commits marcados con el prefijo "Rep N:" (entidad y cargador; resumen, escritor y Main;
limpieza y README) y termina con merge en `master` y push. La estructura es siempre la
misma: cargador, entidad, transformación y escritor.

| Repetición | Fecha | Tiempo | Variación |
|---|---|---|---|
| Rep 1 | 15/12/2026 | 60 min | Origen: fichero. Destinos: consola y fichero |
| Rep 2 | 15/12/2026 | 17 min | Origen: URL (argumento de Main). Errores HTTP controlados |
| Rep 3 | 15/12/2026 | 12 min | Origen y destino en memoria (depuración con los tests) |
Conclusión: la Rep 1 fue la más lenta (60 min) por problemas de entorno: Maven sin cargar en IntelliJ, clases creadas fuera del paquete y ficheros nuevos que no entraban en el commit. En la Rep 2 (17 min) ya no hubo esos problemas y apareció un fallo real: con `http://` la URL devolvía una redirección y el programa mostraba una tabla vacía sin avisar, así que se añadió la comprobación del código HTTP. En la Rep 3 (12 min) todo salió a la primera y pude centrarme en depurar con orígenes y destinos en memoria.
## Vídeo

**PENDIENTE — pega aquí el enlace**
