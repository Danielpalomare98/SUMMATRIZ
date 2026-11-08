package model;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Un hilo por cada casilla de la matriz: calcula C[fila][columna] = A[fila][columna] + B[fila][columna].
 */
public class HiloSuma implements Runnable {
    private final int fila;
    private final int columna;
    private final int[][] a;
    private final int[][] b;
    private final Resultado resultado;
    private final Model model;

    public HiloSuma(int fila, int columna, int[][] a, int[][] b, Resultado resultado, Model model) {
        this.fila = fila;
        this.columna = columna;
        this.a = a;
        this.b = b;
        this.resultado = resultado;
        this.model = model;
    }

    @Override
    public void run() {
        String nombre = Thread.currentThread().getName();
        try {
            model.registrar(nombre + " empieza a sumar la casilla [" + fila + "][" + columna + "]");

            // Retardo aleatorio para simular trabajo: así los hilos terminan en distinto orden
            int retardoMax = model.getParametros().retardoMaximo;
            if (retardoMax > 0) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(retardoMax + 1));
            }

            int suma = a[fila][columna] + b[fila][columna];
            resultado.guardar(fila, columna, suma);

            // Solo se avisa de que ha terminado; el valor NO se muestra hasta que lo procese el hilo final
            model.hiloTerminado(nombre, resultado.getTerminados(), resultado.getTotal());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            model.registrar(nombre + " interrumpido");
        }
    }
}
