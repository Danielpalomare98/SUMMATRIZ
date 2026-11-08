# Documentación SUMMATRIZ

Nov 8, 2026 · @Daniel

SUMMATRIZ suma dos matrices lanzando un hilo por cada casilla, y un hilo final que solo muestra el resultado cuando todos los demás han terminado. Está montado con el patrón MVP, igual que el proyecto MVP1.

## 1. Qué hace el programa

El programa suma dos matrices A y B del mismo tamaño y obtiene C, donde cada casilla es `C[i][j] = A[i][j] + B[i][j]`.

Lo especial es cómo lo hace: en vez de recorrer la matriz con dos bucles, **lanza un hilo por cada casilla**. Una matriz de 3x3 lanza 9 hilos de suma que trabajan a la vez.

Además hay un **hilo final** que se encarga de procesar y mostrar el resultado. Este hilo se arranca el primero, pero se queda bloqueado esperando. Solo continúa cuando el último hilo de suma ha terminado. Así nunca se enseña un resultado a medias.

Ejemplo con una matriz 2x2:

| Casilla | A | B | Hilo que la calcula | C |
| --- | --- | --- | --- | --- |
| \[0\]\[0\] | 5 | 7 | Hilo-Suma\[0\]\[0\] | 12 |
| \[0\]\[1\] | 3 | 4 | Hilo-Suma\[0\]\[1\] | 7 |
| \[1\]\[0\] | 7 | 5 | Hilo-Suma\[1\]\[0\] | 12 |
| \[1\]\[1\] | 1 | 6 | Hilo-Suma\[1\]\[1\] | 7 |

Cuando los 4 hilos terminan, el Hilo-Final calcula un resumen (suma total, máximo y mínimo) y manda la matriz C a la ventana.

## 2. Estructura del proyecto

El código está en `SUMMATRIZ/src` y se divide en tres paquetes, uno por cada capa del MVP, más el `Main`.

```
src/
├── Main.java
├── model/       → los datos y los hilos
├── presenter/   → el intermediario
└── view/        → la ventana Swing
```

| Archivo | Paquete | Para qué sirve |
| --- | --- | --- |
| Main.java | (raíz) | Crea la vista, el modelo y el presentador, y arranca el hilo de la vista |
| Parametros.java | model | Guarda la configuración: filas, columnas, rango de valores y retardo de los hilos. Tiene `validar()` |
| IModel.java | model | Interfaz con lo que el presentador puede pedirle al modelo |
| Model.java | model | Genera matrices aleatorias y lanza todos los hilos al sumar |
| Resultado.java | model | Recurso compartido: la matriz C y el contador de hilos pendientes |
| HiloSuma.java | model | El hilo que suma una sola casilla |
| HiloFinal.java | model | El hilo que espera a todos y procesa el resultado |
| IPresenter.java | presenter | Interfaz con las acciones de la vista y los avisos del modelo |
| Presenter.java | presenter | Recibe lo que pide la vista, valida, llama al modelo y pasa los avisos a la vista |
| IView.java | view | Interfaz con lo que el presentador puede mostrar |
| View.java | view | La ventana principal (JFrame). Monta todos los paneles |
| DataPanel.java | view | Panel de arriba: barra de hilos terminados y estado del hilo final |
| ConfigPanel.java | view | Panel izquierdo: parámetros |
| MatricesPanel.java | view | Panel central: las tablas A + B = C |
| Viewer.java | view | Registro de mensajes con la hora |
| ControlPanel.java | view | Botones "Generar matrices aleatorias" y "Sumar con hilos" |

Los archivos de la vista y el presentador siguen el mismo esquema que en MVP1. Lo nuevo de verdad son `Resultado`, `HiloSuma` y `HiloFinal`.

## 3. El patrón MVP

MVP significa **Modelo – Vista – Presentador**. La idea es separar el programa en tres partes para que cada una haga una sola cosa:

- **Modelo** (`model`): los datos y la lógica. Aquí viven las matrices y los hilos. No sabe nada de Swing ni de botones.
- **Vista** (`view`): la ventana. Solo dibuja y recoge clics. No suma nada ni toma decisiones.
- **Presentador** (`presenter`): el intermediario. La vista y el modelo nunca se hablan directamente: todo pasa por él.

&#91;embedded content: MVP de SUMMATRIZ · flechas hacia abajo = peticiones, hacia arriba = avisos\]

Las flechas hacia abajo son peticiones del usuario; las de arriba, avisos que suben desde los hilos hasta la ventana.

Cada capa se usa a través de una **interfaz** (`IModel`, `IView`, `IPresenter`). El presentador guarda un `IView` y un `IModel`, no las clases concretas. Así podrías cambiar la ventana Swing por una de consola sin tocar el modelo.

Cómo se conectan las tres piezas en `Main`:

```java
IView view = new View();
IModel model = new Model();
IPresenter presenter = new Presenter(view, model);
```

El constructor del `Presenter` llama a `view.setPresenter(this)` y a `model.setPresenter(this)`. Desde ese momento la vista y el modelo saben a quién avisar.

Hay dos direcciones de comunicación:

1. **Vista → Presentador → Modelo**: el usuario pulsa un botón. Por ejemplo, "Sumar con hilos" llama a `presenter.sumar(a, b)`, que comprueba las matrices y llama a `model.sumar(a, b)`.
2. **Modelo → Presentador → Vista**: los hilos avisan de algo. Por ejemplo, el hilo final llama a `presenter.notificarResultado(c, resumen)`, que llama a `view.mostrarResultado(c, resumen)`.

## 4. Los hilos

Hay tres clases que forman el núcleo del ejercicio: `HiloSuma` hace el trabajo, `Resultado` es donde se guarda y `HiloFinal` espera y procesa. Las dos clases de hilo implementan `Runnable`, igual que `Producer` y `Consumer` en MVP1.

### 4.1 HiloSuma: un hilo por casilla

Cada `HiloSuma` recibe su fila y su columna, las dos matrices y el objeto `Resultado` compartido. Su `run()` hace esto:

```java
// 1. Espera un tiempo aleatorio para simular trabajo
Thread.sleep(ThreadLocalRandom.current().nextInt(retardoMax + 1));

// 2. Hace su suma
int suma = a[fila][columna] + b[fila][columna];

// 3. La guarda en el recurso compartido
resultado.guardar(fila, columna, suma);

// 4. Avisa de que ha terminado (sin enseñar el valor)
model.hiloTerminado(nombre, resultado.getTerminados(), resultado.getTotal());
```

El `sleep` aleatorio no es necesario para sumar. Está para que se vea en pantalla que los hilos van a la vez y terminan en distinto orden. Si pones el retardo a 0 en los parámetros, la suma es casi instantánea.

### 4.2 Resultado: el recurso compartido

`Resultado` es el objeto que comparten todos los hilos. Tiene la matriz C y un contador `pendientes`, que empieza valiendo filas × columnas (9 en una 3x3).

Sus métodos son `synchronized`. Eso significa que solo un hilo puede estar dentro a la vez. Sin esto, dos hilos podrían hacer `pendientes--` al mismo tiempo y el contador acabaría mal (una condición de carrera).

```java
public synchronized void guardar(int fila, int columna, int valor) {
    matriz[fila][columna] = valor;
    pendientes--;
    notifyAll(); // despierta al hilo final
}
```

Es el mismo papel que hace `Resource` (el almacén) en MVP1.

### 4.3 HiloFinal: el que espera

El `HiloFinal` hace tres cosas, en este orden:

1. Llama a `resultado.esperarFin()` y se queda bloqueado ahí.
2. Cuando sale, recorre la matriz C y calcula la suma total, el máximo y el mínimo.
3. Llama a `model.resultadoFinal(c, resumen)`, que acaba mostrando la matriz C en la ventana.

### 4.4 Dónde se lanzan: Model.sumar()

```java
// Primero el hilo final (se queda esperando)
new Thread(new HiloFinal(resultado, this), "Hilo-Final").start();

// Después, un hilo de suma por cada casilla
for (int i = 0; i < filas; i++) {
    for (int j = 0; j < columnas; j++) {
        HiloSuma tarea = new HiloSuma(i, j, a, b, resultado, this);
        new Thread(tarea, "Hilo-Suma[" + i + "][" + j + "]").start();
    }
}
```

El hilo final se arranca el primero a propósito. Así se demuestra que no basta con arrancar antes: aunque empiece primero, no hace nada hasta que acaban los demás. Cada hilo lleva un nombre, como `Hilo-Suma[1][2]`, para reconocerlo en el registro.

## 5. La clave: cómo espera el hilo final

El hilo final espera con `wait()` y los hilos de suma lo despiertan con `notifyAll()`. Todo ocurre en dos métodos de `Resultado`:

```java
// Lo llama el HiloFinal
public synchronized void esperarFin() throws InterruptedException {
    while (pendientes > 0) {
        wait();          // se duerme y suelta el candado
    }
}

// Lo llama cada HiloSuma al terminar
public synchronized void guardar(int fila, int columna, int valor) {
    matriz[fila][columna] = valor;
    pendientes--;
    notifyAll();         // despierta a quien esté esperando
}
```

Qué hace cada pieza:

- **`synchronized`**: para entrar en el método, el hilo tiene que coger el "candado" del objeto `Resultado`. Si otro hilo lo tiene, espera su turno.
- **`wait()`**: el hilo final se duerme y suelta el candado. Soltarlo es importante: si no, ningún hilo de suma podría entrar en `guardar()` y el programa se quedaría colgado.
- **`notifyAll()`**: despierta a todos los hilos que están en `wait()` sobre ese objeto. Aquí solo está el hilo final.
- **`while` y no `if`**: cada vez que el hilo final se despierta, vuelve a comprobar `pendientes`. Si quedan hilos, vuelve a dormirse. Solo sale del bucle cuando `pendientes` es 0.

Con una matriz 3x3 pasa esto:

| Momento | pendientes | Qué hace el hilo final |
| --- | --- | --- |
| Se arranca | 9 | Entra en `esperarFin()` y hace `wait()` |
| Termina el 1er hilo de suma | 8 | Se despierta, ve 8 > 0 y vuelve a `wait()` |
| … | … | Lo mismo con cada hilo |
| Termina el 9º hilo de suma | 0 | Se despierta, ve 0 y sale del bucle |
| Después | 0 | Procesa la matriz C y la manda a la ventana |

Por eso es imposible que el resultado salga antes de tiempo. El hilo final no puede pasar de `esperarFin()` mientras quede un solo hilo trabajando.

**Otras formas de hacerlo.** También se podría usar `join()` sobre cada hilo de suma, o un `CountDownLatch`. Se eligió `wait()` / `notifyAll()` porque es lo mismo que usa `Resource` en MVP1, así que ya lo conoces de clase.

## 6. Recorrido completo de una suma

Esto es lo que pasa, en orden, desde que pulsas "Sumar con hilos" hasta que aparece la matriz C:

1. **Vista.** `ControlPanel` detecta el clic. `View` lee las tablas A y B con `matricesPanel.getMatrizA()` y `getMatrizB()`, y llama a `presenter.sumar(a, b)`.
2. **Presentador.** Comprueba que ninguna casilla está vacía (si lo está, llega `null`) y que las dos matrices tienen el mismo tamaño. Si algo falla, llama a `view.mostrarError(...)` y para.
3. **Presentador.** Limpia la matriz C, desactiva los botones con `view.mostrarSumando(true)` y llama a `model.sumar(a, b)`.
4. **Modelo.** Crea un `Resultado` nuevo con `pendientes = filas × columnas`.
5. **Modelo.** Arranca el `HiloFinal`, que entra en `esperarFin()` y se duerme.
6. **Modelo.** Arranca un `HiloSuma` por casilla. Todos trabajan a la vez.
7. **Cada HiloSuma.** Duerme un rato aleatorio, suma, llama a `guardar()` y avisa con `hiloTerminado()`. El presentador mueve la barra de progreso (3/9, 4/9…).
8. **HiloFinal.** Cuando `pendientes` llega a 0, sale de `esperarFin()`, calcula la suma total, el máximo y el mínimo, y llama a `model.resultadoFinal(c, resumen)`.
9. **Presentador → Vista.** `notificarResultado()` llama a `view.mostrarResultado()`, y la tabla C se rellena.
10. **Final.** El hilo final llama a `sumaTerminada()`. El presentador reactiva los botones con `view.mostrarSumando(false)`.

En el registro de la ventana se ve este orden. Primero salen los mensajes de "empieza a sumar", luego los "ha terminado (x/9)" en cualquier orden, y al final "Hilo-Final: todos los hilos han terminado".

## 7. La vista

La ventana (`View`) es un `JFrame` con `BorderLayout`, montado igual que en MVP1:

| Zona | Panel | Qué muestra |
| --- | --- | --- |
| Arriba (NORTH) | DataPanel | Hilos terminados (por ejemplo, 5 / 9), barra de progreso, estado del hilo final y si el proceso está sumando o parado |
| Izquierda (WEST) | ConfigPanel | Filas, columnas, valor mínimo y máximo, y retardo máximo de cada hilo |
| Centro (CENTER) | MatricesPanel + Viewer | Arriba, las tablas A + B = C. Abajo, el registro. Van en un `JSplitPane` para poder cambiar el tamaño |
| Abajo (SOUTH) | ControlPanel | Botones "Generar matrices aleatorias" y "Sumar con hilos" |

Algunos detalles:

- Las tablas A y B son `JTable` editables: puedes escribir tus propios números. La tabla C no se puede editar y se queda vacía hasta que acaba el hilo final.
- Mientras se suma, los botones y las tablas A y B se desactivan. Así no se pueden lanzar dos sumas a la vez ni cambiar los datos a mitad.
- El registro solo dice qué hilo ha terminado, no su valor, para no enseñar el resultado antes de tiempo.

### Por qué se usa SwingUtilities.invokeLater

Todos los métodos `mostrar...` de `View` meten su código dentro de `SwingUtilities.invokeLater(...)`:

```java
@Override
public void mostrarProgreso(int terminados, int total) {
    SwingUtilities.invokeLater(() -> dataPanel.actualizarProgreso(terminados, total));
}
```

Swing tiene una regla: los componentes de la ventana solo se deben tocar desde un hilo especial, el **hilo de eventos de Swing** (EDT). Pero aquí quien llama a `mostrarProgreso` es un `HiloSuma`, no el EDT. `invokeLater` deja el cambio en la cola del EDT para que lo haga él. Si no se hiciera así, la ventana podría pintarse mal o dar errores raros de vez en cuando.

## 8. Preguntas típicas del profesor

**¿Cuántos hilos se crean?** Filas × columnas hilos de suma, más 1 hilo final. Con una 3x3 son 9 + 1 = 10. Además están el hilo de la vista que se lanza en `Main` y el hilo de eventos de Swing.

**¿Cómo te aseguras de que el resultado no sale antes de tiempo?** El hilo final está en un `while (pendientes > 0) wait();`. Solo sale cuando el contador llega a 0, y eso solo ocurre cuando todos los hilos de suma han llamado a `guardar()`.

**¿Para qué sirve `synchronized`?** Para que dos hilos no modifiquen `pendientes` ni la matriz a la vez. Además, `wait()` y `notifyAll()` solo se pueden llamar dentro de un bloque `synchronized`. Si no, Java lanza `IllegalMonitorStateException`.

**¿Por qué `while` y no `if` antes del `wait()`?** Porque el hilo final se despierta cada vez que termina un hilo de suma, no solo con el último. Con un `if` saldría en el primer aviso, con la matriz a medias.

**¿Por qué `notifyAll()` y no `notify()`?** Aquí solo espera un hilo, así que `notify()` también funcionaría. `notifyAll()` es más seguro si en el futuro esperasen varios hilos.

**¿Los hilos de suma necesitan `synchronized` para leer A y B?** No. Las matrices A y B solo se leen, nadie las cambia mientras se suma (las tablas están desactivadas). Además, cada hilo escribe en una casilla distinta de C.

**¿Qué diferencia hay con `join()`?** `join()` hace que un hilo espere a que otro hilo concreto acabe. El hilo final podría hacer `join()` sobre los 9 hilos uno a uno. Con `wait()` / `notifyAll()` espera a un contador, sin necesitar la lista de hilos.

**¿Por qué el hilo final se lanza el primero?** Para demostrar que el orden de arranque no importa. Aunque empiece antes, no puede seguir hasta que terminen los demás.

**¿Por qué se usan interfaces?** Para que cada capa dependa de lo que hace la otra, no de cómo lo hace. El presentador trabaja con `IView`, así que la ventana Swing se podría cambiar por otra sin tocar el modelo.

## 9. Cómo ejecutarlo y probarlo

1. Abre la carpeta `SUMMATRIZ` en IntelliJ.
2. Ejecuta `Main.java`. Al arrancar ya aparecen dos matrices 3x3 aleatorias.
3. Pulsa **Sumar con hilos**. Mira cómo sube la barra y cómo la matriz C sigue vacía hasta 9 / 9.
4. Cambia filas, columnas o el rango de valores y pulsa **Aplicar y generar** para probar otros tamaños (hasta 10x10).
5. Escribe tus propios números en A o B para comprobar la suma a mano.

Pruebas que conviene hacer para la entrega:

- **Retardo alto (por ejemplo, 5000 ms):** se ve muy claro que el hilo final sigue "Esperando" mientras la barra no llega al final.
- **Retardo 0:** la suma es casi inmediata, pero el orden del registro sigue siendo el mismo: el hilo final siempre es el último.
- **Casilla vacía o con letras:** sale un mensaje de error y no se lanza ningún hilo.
- **Matriz 1x1:** se lanza 1 hilo de suma y 1 hilo final.
