package model;

import presenter.IPresenter;

import java.util.concurrent.ThreadLocalRandom;

public class Model implements IModel {
    private IPresenter presenter;
    private volatile Parametros parametros = Parametros.porDefecto();
    private volatile boolean sumando = false;

    @Override
    public void setPresenter(IPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public Parametros getParametros() {
        return parametros;
    }

    @Override
    public void configurar(Parametros parametros) {
        this.parametros = parametros;
    }

    /** Genera una matriz aleatoria con el tamaño y rango de los parámetros. */
    @Override
    public int[][] generarMatriz() {
        Parametros p = parametros;
        int[][] m = new int[p.filas][p.columnas];
        for (int i = 0; i < p.filas; i++) {
            for (int j = 0; j < p.columnas; j++) {
                m[i][j] = ThreadLocalRandom.current().nextInt(p.valorMinimo, p.valorMaximo + 1);
            }
        }
        return m;
    }

    /**
     * Lanza la suma:
     *  1) Arranca el hilo final (se queda esperando).
     *  2) Arranca un hilo de suma por cada casilla.
     * El hilo final no hace nada hasta que acaban todos los de suma.
     */
    @Override
    public synchronized void sumar(int[][] a, int[][] b) {
        if (sumando) return;
        sumando = true;

        int filas = a.length;
        int columnas = a[0].length;
        Resultado resultado = new Resultado(filas, columnas);

        registrar("Se van a lanzar " + (filas * columnas) + " hilos de suma + 1 hilo final");
        progreso(0, filas * columnas);

        // Se arranca primero a propósito, para demostrar que espera a los demás
        new Thread(new HiloFinal(resultado, this), "Hilo-Final").start();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                HiloSuma tarea = new HiloSuma(i, j, a, b, resultado, this);
                new Thread(tarea, "Hilo-Suma[" + i + "][" + j + "]").start();
            }
        }
    }

    @Override
    public boolean estaSumando() {
        return sumando;
    }

    // ---- Avisos que llegan desde los hilos y se pasan al presentador ----

    void hiloTerminado(String nombre, int terminados, int total) {
        registrar(nombre + " ha terminado (" + terminados + "/" + total + ")");
        progreso(terminados, total);
    }

    void progreso(int terminados, int total) {
        if (presenter != null) presenter.notificarProgreso(terminados, total);
    }

    void estadoHiloFinal(String estado) {
        if (presenter != null) presenter.notificarEstadoHiloFinal(estado);
    }

    void resultadoFinal(int[][] c, String resumen) {
        if (presenter != null) presenter.notificarResultado(c, resumen);
    }

    void sumaTerminada() {
        sumando = false;
        if (presenter != null) presenter.notificarFinSuma();
    }

    void registrar(String mensaje) {
        if (presenter != null) presenter.notificarMensaje(mensaje);
    }
}
