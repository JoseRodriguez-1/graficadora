# Visualizador de Datos

Aplicacion Java Swing para cargar datos desde archivos `CSV` o bases `SQLite` y visualizarlos en tres tipos de grafica:

- Grafico de pastel
- Grafica de secuencia temporal
- Diagrama de caja (boxplot)

El proyecto esta implementado en Java y organizado bajo el package base `com.jarr.graficador`.

## Objetivo

El programa permite:

- Leer datos desde dos fuentes distintas: `CSV` y `SQLite`.
- Validar que los datos cumplan las reglas del dominio.
- Construir una representacion uniforme en memoria con `RegistroDato`.
- Calcular estadisticas descriptivas.
- Mostrar tres vistas graficas diferentes sobre el mismo conjunto de datos.

## Estructura General

Las clases principales del proyecto son:

- `RegistroDato`: modelo inmutable de un registro de datos.
- `FuenteDatos`: interfaz comun para cualquier fuente de carga.
- `FuenteCSV`: lectura y validacion de archivos CSV.
- `FuenteSQLite`: lectura y validacion de archivos SQLite.
- `FuenteDatosFactory`: seleccion de la fuente adecuada segun la extension del archivo.
- `Estadistica`: calculos estadisticos reutilizables.
- `Grafico`: superclase abstracta comun para todas las graficas.
- `GraficoPastel`: vista de proporcion por categoria.
- `GraficoSecuencia`: vista de secuencia de valores por categoria.
- `GraficoCaja`: vista estadistica tipo boxplot.
- `VentanaPrincipal`: interfaz grafica principal.
- `Main`: punto de entrada de la aplicacion.
- `GeneradorBD`: utilidad separada para generar una base SQLite de prueba.

## Flujo de Funcionamiento

El flujo principal del programa es este:

1. El usuario abre la aplicacion.
2. `Main` crea una instancia de `VentanaPrincipal`.
3. La ventana muestra tres pestañas, una por grafica.
4. El usuario usa `Archivo > Abrir archivo...`.
5. `VentanaPrincipal` obtiene una implementacion de `FuenteDatos` usando `FuenteDatosFactory`.
6. La fuente concreta carga el archivo y devuelve una `List<RegistroDato>`.
7. La ventana envia esa lista a las tres graficas con `setDatos(...)`.
8. Cada grafica llama a `repaint()`.
9. Swing vuelve a dibujar los paneles y cada grafica renderiza su contenido.

## Fuentes de Datos

El proyecto soporta dos formatos de entrada:

- `.csv`
- `.db` o `.sqlite`

La seleccion se hace por extension del archivo con `FuenteDatosFactory`.

### Interfaz `FuenteDatos`

`FuenteDatos` define el contrato comun:

```java
List<RegistroDato> cargar(File archivo) throws Exception;
```

La ventaja es que la interfaz grafica no necesita conocer si los datos vienen de un CSV o de una base SQLite.

### `FuenteDatosFactory`

`FuenteDatosFactory.paraArchivo(File archivo)` decide que implementacion usar:

- `FuenteCSV` si termina en `.csv`
- `FuenteSQLite` si termina en `.db` o `.sqlite`
- lanza `IllegalArgumentException` si el formato no esta soportado

## Formato CSV

El archivo CSV esperado debe cumplir estas reglas:

- Debe estar en UTF-8.
- Debe tener encabezado en la primera fila.
- Cada fila de datos debe tener exactamente dos columnas separadas por coma.
- La primera columna debe ser una sola letra mayuscula entre `A` y `Z`.
- La segunda columna debe ser un entero entre `0` y `60`.
- En todo el archivo solo puede haber dos categorias diferentes.

Ejemplo:

```csv
categoria,valor
A,23
G,14
A,8
G,45
```

### Clase `FuenteCSV`

`FuenteCSV` implementa `FuenteDatos`.

Su metodo `cargar(File archivo)`:

- lee todas las lineas con `Files.readAllLines(..., StandardCharsets.UTF_8)`
- ignora la primera fila por ser encabezado
- divide cada linea por comas
- valida categoria y valor
- crea objetos `RegistroDato`
- lanza `IllegalArgumentException` con numero de linea si alguna fila no cumple
- lanza `IllegalArgumentException` si hay mas de dos categorias distintas

## Formato SQLite

El archivo SQLite esperado debe contener una tabla llamada `datos` con columnas `categoria` y `valor`.

Consulta usada por la aplicacion:

```sql
SELECT categoria, valor FROM datos ORDER BY id
```

### Clase `FuenteSQLite`

`FuenteSQLite` implementa `FuenteDatos`.

Su metodo `cargar(File archivo)`:

- abre una conexion JDBC con `jdbc:sqlite:<ruta>`
- ejecuta `SELECT categoria, valor FROM datos ORDER BY id`
- recorre cada fila del `ResultSet`
- valida que `categoria` sea una sola letra mayuscula `A-Z`
- valida que `valor` este entre `0` y `60`
- crea objetos `RegistroDato`
- lanza `IllegalArgumentException` si hay mas de dos categorias distintas
- convierte problemas de tabla o estructura inesperada en el mensaje:
  - `El archivo no contiene una tabla 'datos' con la estructura esperada`

## Clase `RegistroDato`

`RegistroDato` representa una fila individual ya validada, sin importar de que fuente vino.

### Responsabilidad

- Guardar la categoria.
- Guardar el valor numerico.
- Exponer ambos datos de forma segura.

### Caracteristicas

- Es un POJO inmutable.
- Tiene los campos `private final char categoria` y `private final int valor`.
- Solo se puede inicializar por constructor.
- Tiene getters:
  - `getCategoria()`
  - `getValor()`
- Implementa `toString()` para depuracion.

## Clase `Estadistica`

`Estadistica` es una clase utilitaria. No se instancia.

### Metodos disponibles

- `media(List<Integer> datos)`
- `desviacionEstandar(List<Integer> datos)`
- `minimo(List<Integer> datos)`
- `maximo(List<Integer> datos)`
- `q1(List<Integer> datos)`
- `q2(List<Integer> datos)`
- `q3(List<Integer> datos)`

### Reglas generales

- Todos los metodos lanzan `IllegalArgumentException` si la lista es `null` o esta vacia.
- No modifican la lista original.

### Estadisticas implementadas

#### Media

Suma todos los elementos y divide entre `N`.

#### Desviacion estandar

Usa la desviacion estandar poblacional:

```text
sqrt( sum((x - media)^2) / N )
```

No usa `N - 1`.

#### Minimo y maximo

Recorren la lista y localizan el menor y mayor valor.

#### Cuartiles

Los cuartiles se calculan sobre una copia ordenada usando interpolacion lineal estandar:

```text
h = (k / 4) * (n - 1)
i = floor(h)
f = h - i
Qk = datos[i] + f * (datos[i + 1] - datos[i])
```

Para `k = 1, 2, 3` se obtienen `q1`, `q2` y `q3`.

## Superclase `Grafico`

`Grafico` es la base comun de las tres vistas. Hereda de `JPanel`.

### Responsabilidad

- Mantener la lista de datos.
- Mantener el titulo y metadatos visuales.
- Proveer el ciclo comun de dibujo.
- Delegar el dibujo especifico a las subclases.

### Atributos principales

- `titulo`
- `nombreEjeX`
- `nombreEjeY`
- `leyenda`
- `datos`

### Constructor

- Inicializa `datos` como lista vacia.
- Configura el fondo blanco del panel.

### `setDatos(List<RegistroDato> datos)`

- Si recibe `null`, guarda una lista vacia.
- Si recibe una lista valida, crea una copia.
- Llama a `repaint()` para redibujar el componente.

### `paintComponent(Graphics g)`

Este metodo define el comportamiento comun de renderizado:

1. Limpia el panel llamando a `super.paintComponent(g)`.
2. Convierte `Graphics` a `Graphics2D`.
3. Activa antialiasing.
4. Dibuja el titulo centrado si existe.
5. Llama al metodo abstracto `dibujar(Graphics2D g2)`.

### Metodo abstracto

```java
protected abstract void dibujar(Graphics2D g2);
```

Cada subclase implementa este metodo con su propia logica.

## Clase `GraficoPastel`

`GraficoPastel` representa la proporcion de observaciones por categoria.

### Idea de la grafica

No usa el valor numerico para el tamaño del sector. Usa la cantidad de registros por categoria.

Si hay 20 registros y 8 pertenecen a `A`, entonces `A` ocupa:

```text
(8 / 20) * 360 = 144 grados
```

### Atributos propios

- `mostrarPorcentaje`

Si es `false`, las etiquetas muestran conteos. Si es `true`, muestran porcentaje.

### Proceso de dibujo

1. Si no hay datos, no dibuja nada.
2. Cuenta cuantos registros hay por categoria con un `Map<Character, Integer>`.
3. Ordena alfabeticamente las categorias para asignar colores de forma determinista.
4. Calcula el area disponible para el circulo.
5. Obtiene el mayor diametro posible sin salir del panel.
6. Dibuja cada sector con `fillArc(...)`.
7. Dibuja el borde de cada sector con `drawArc(...)`.
8. Calcula el angulo medio del sector para posicionar el texto.
9. Dibuja la etiqueta centrada dentro del sector.

### Colores actuales

- Primera categoria alfabetica: rosa
- Segunda categoria alfabetica: morado

### Etiquetas

Los textos tienen dos modos:

- Conteo: `A 9`
- Porcentaje: `A 43%`

## Clase `GraficoSecuencia`

`GraficoSecuencia` muestra la evolucion de los valores por categoria en el orden en que aparecen en la fuente de datos.

### Idea de la grafica

Cada categoria se dibuja como una serie de puntos conectados.

No reordena los datos por valor. Conserva el orden original de aparicion.

### Atributos propios

- `categoriasVisibles`

Es un `Set<Character>` con las categorias que deben mostrarse.

### `setDatos(...)`

Cuando recibe nuevos datos:

1. Limpia `categoriasVisibles`.
2. Agrega todas las categorias encontradas.
3. Llama a `super.setDatos(...)`.

Eso hace que, por defecto, todas las categorias cargadas queden visibles.

### `setCategoriaVisible(char categoria, boolean visible)`

- Si `visible` es `true`, agrega la categoria al set.
- Si `visible` es `false`, la elimina.
- Luego llama a `repaint()`.

### Proceso de dibujo

1. Si no hay datos o no hay categorias visibles, termina.
2. Define el area de plot con margenes.
3. Dibuja eje X y eje Y.
4. Dibuja marcas del eje Y cada 5 unidades, de `0` a `60`.
5. Ordena alfabeticamente las categorias visibles.
6. Para cada categoria:
   - Filtra sus valores.
   - Calcula media y desviacion estandar.
   - Dibuja lineas horizontales de referencia.
   - Dibuja puntos y lineas consecutivas.
7. Dibuja marcas del eje X segun el numero maximo de puntos visibles.
8. Dibuja la etiqueta vertical `Valor`.

## Clase `GraficoCaja`

`GraficoCaja` muestra un resumen estadistico por categoria en formato boxplot.

### Idea de la grafica

Cada categoria se resume con:

- minimo
- q1
- mediana
- q3
- maximo
- media

### Atributos propios

- `categoriasVisibles`
- `plotYActual`
- `plotAltoActual`

### `setDatos(...)`

Funciona igual que en `GraficoSecuencia`:

1. Limpia las categorias visibles.
2. Agrega todas las categorias encontradas.
3. Llama a `super.setDatos(...)`.

### Proceso de dibujo

1. Si no hay datos o no hay categorias visibles, termina.
2. Define el area de plot.
3. Dibuja el eje X base.
4. Dibuja el eje Y con marcas `0..60`.
5. Dibuja la etiqueta vertical `Valor`.
6. Ordena alfabeticamente las categorias visibles.
7. Filtra solo categorias que realmente tengan datos.
8. Divide horizontalmente el ancho del plot en secciones iguales.
9. Para cada categoria:
   - Filtra sus valores.
   - Calcula minimo, maximo, q1, q2, q3 y media.
   - Dibuja la caja entre `q1` y `q3`.
   - Dibuja la mediana como linea horizontal gruesa.
   - Dibuja los bigotes hacia minimo y maximo.
   - Dibuja la media como un circulo amarillo.

## Clase `VentanaPrincipal`

`VentanaPrincipal` extiende `JFrame` y coordina toda la interfaz grafica.

### Configuracion de la ventana

- Titulo: `Visualizador de Datos - Trabajo Final`
- Tamaño inicial: `1100 x 700`
- `EXIT_ON_CLOSE`
- `BorderLayout`
- Centrada en pantalla

### Menu Archivo

#### Abrir archivo...

- Usa `JFileChooser`.
- Filtra por archivos `.csv`, `.db` y `.sqlite`.
- Usa `FuenteDatosFactory` para obtener la fuente correcta.
- Si la carga es correcta, llama a `cargarDatos(...)`.
- Si ocurre un error, muestra `JOptionPane` con mensaje de error.

#### Salir

- Cierra la aplicacion con `System.exit(0)`.

### Pestañas

- `Pastel`: cambia entre conteo y porcentaje.
- `Secuencia`: permite mostrar u ocultar categorias visibles.
- `Boxplot`: permite mostrar u ocultar categorias visibles.

Nota: hoy los checkboxes de categorias siguen fijos a `A` y `G`, con un `TODO` para volverlos dinamicos segun el archivo cargado.

## Clase `Main`

`Main` es el punto de entrada actual de la aplicacion.

### Funcionamiento

- Usa `SwingUtilities.invokeLater(...)`.
- Crea la `VentanaPrincipal`.
- La hace visible.

Eso es correcto en Swing porque la interfaz debe crearse en el Event Dispatch Thread.

## Utilidad `GeneradorBD`

`GeneradorBD` es una herramienta independiente. No forma parte del flujo normal de la aplicacion.

### Proposito

- Crear una base SQLite de prueba desde Java.
- Generar una tabla `datos`.
- Insertar 40 registros balanceados entre las categorias `A` y `G`.

### Funcionamiento

- Recibe opcionalmente la ruta del archivo `.db`.
- Si no se proporciona, usa `datos_prueba.db` en el directorio actual.
- Si el archivo ya existe, lo elimina y lo recrea.
- Usa JDBC con `org.sqlite.JDBC`.
- Crea la tabla:

```sql
CREATE TABLE datos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    categoria TEXT NOT NULL CHECK(length(categoria) = 1),
    valor INTEGER NOT NULL CHECK(valor >= 0 AND valor <= 60)
);
```

- Inserta 40 filas usando `PreparedStatement`.
- Usa transaccion explicita con `setAutoCommit(false)`, `commit()` y `rollback()`.
- Al final imprime:
  - ruta absoluta del archivo creado
  - conteo de registros insertados

### Ejecucion esperada

Ejemplo:

```bash
java com.jarr.graficador.GeneradorBD
java com.jarr.graficador.GeneradorBD mi_base.db
```

## Script SQL de Referencia

El proyecto incluye [docs/esquema_bd.sql](/C:/Users/pepel/graficos/docs/esquema_bd.sql).

Ese archivo:

- crea la tabla `datos`
- inserta los mismos 40 registros que `GeneradorBD`
- puede ejecutarse con `sqlite3` o DB Browser for SQLite

## Interaccion Entre Las Clases

La relacion entre las clases puede resumirse asi:

```text
Main
  -> VentanaPrincipal
      -> FuenteDatosFactory
          -> FuenteCSV
          -> FuenteSQLite
      -> GraficoPastel
      -> GraficoSecuencia
      -> GraficoCaja
          -> Estadistica
```

Y a nivel de datos:

```text
CSV / SQLite -> FuenteDatos -> List<RegistroDato> -> Graficas
```

## Ejemplo de Uso

1. Ejecutar la aplicacion.
2. Ir a `Archivo > Abrir archivo...`.
3. Seleccionar un archivo `.csv`, `.db` o `.sqlite` valido.
4. Cambiar entre pestañas para ver:
   - proporcion de categorias
   - secuencia de valores
   - distribucion estadistica
5. En la pestaña de pastel, alternar entre conteo y porcentaje.
6. En las pestañas de secuencia y boxplot, activar o desactivar categorias visibles.

## Decisiones de Diseño

### 1. Polimorfismo para las fuentes de datos

La interfaz `FuenteDatos` desacopla la interfaz grafica del formato real del archivo.

### 2. Herencia para reutilizar logica comun

La superclase `Grafico` evita duplicar:

- fondo del panel
- almacen de datos
- titulo
- `repaint()`
- ciclo base de dibujo

### 3. Estadisticas separadas en una utilidad

`Estadistica` mantiene desacoplado el calculo matematico del dibujo visual.

### 4. Datos inmutables

`RegistroDato` es inmutable para evitar errores por modificaciones accidentales.

### 5. Copia defensiva de listas

`setDatos(...)` copia la lista recibida para proteger el estado interno de cada grafica.

## Limitaciones Actuales

- Las categorias visibles en `VentanaPrincipal` estan fijas a `A` y `G`.
- El sistema de colores de las graficas esta pensado principalmente para dos categorias.
- Las fuentes de datos validan un maximo de dos categorias por especificacion del proyecto.
- No se han agregado pruebas unitarias.

## Posibles Mejoras

- Generar los checkboxes de categorias de forma dinamica.
- Agregar leyendas visuales para los colores.
- Soportar mas de dos categorias con una paleta extendida.
- Agregar exportacion de imagen.
- Agregar pruebas unitarias para `FuenteCSV`, `FuenteSQLite`, `Estadistica` y conversion de coordenadas.

## Ejecucion

Si el proyecto esta configurado con Maven, se puede compilar y ejecutar con el punto de entrada `com.jarr.graficador.Main`.

Si se ejecuta desde un IDE:

1. Abrir el proyecto Maven.
2. Seleccionar la clase `Main`.
3. Ejecutar la aplicacion.

## Resumen

Este proyecto toma datos desde `CSV` o `SQLite`, los transforma en objetos `RegistroDato`, calcula estadisticas con `Estadistica`, y presenta tres representaciones visuales diferentes sobre el mismo conjunto de datos. La superclase `Grafico` concentra el comportamiento comun de dibujo, mientras que cada subclase implementa una interpretacion distinta:

- `GraficoPastel`: composicion por categoria
- `GraficoSecuencia`: comportamiento por orden de aparicion
- `GraficoCaja`: resumen estadistico de distribucion
