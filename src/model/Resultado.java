package model;

/**
 * Recurso compartido: la matriz resultado C.
 *
 * Cada hilo de suma guarda aquí su casilla y descuenta uno de "pendientes".
 * El hilo final se queda esperando (wait) dentro de esperarFin() y no sale
 * de ahí hasta que pendientes llega a 0, es decir, hasta que TODOS los
 * hilos de suma han terminado.
 */
public class Resultado {
    private final int[][] matriz;
    private final int total;
    private int pendientes;

    public Resultado(int filas, int columnas) {
        this.matriz = new int[filas][columnas];
        this.total = filas * columnas;
        this.pendientes = total;
    }

    /** Lo llama cada hilo de suma al terminar su casilla. */
    public synchronized void guardar(int fila, int columna, int valor) {
        matriz[fila][columna] = valor;
        pendientes--;
        notifyAll(); // despierta al hilo final para que revise si ya han acabado todos
    }

    /** Lo llama el hilo final: se bloquea mientras quede algún hilo de suma trabajando. */
    public synchronized void esperarFin() throws InterruptedException {
        while (pendientes > 0) {
            wait();
        }
    }

    public synchronized int getPendientes() {
        return pendientes;
    }

    public synchronized int getTerminados() {
        return total - pendientes;
    }

    public int getTotal() {
        return total;
    }

    /** Devuelve una copia para que nadie toque la matriz original desde fuera. */
    public synchronized int[][] getMatriz() {
        int[][] copia = new int[matriz.length][];
        for (int i = 0; i < matriz.length; i++) copia[i] = matriz[i].clone();
        return copia;
    }
}
