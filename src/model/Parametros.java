package model;

/**
 * Parámetros de la suma de matrices.
 * Se configuran desde el panel izquierdo de la vista.
 */
public class Parametros {
    // Tamaño de las matrices (las dos deben tener el mismo tamaño para poder sumarse)
    public final int filas;
    public final int columnas;
    // Rango de los números aleatorios que se generan
    public final int valorMinimo;
    public final int valorMaximo;
    // Tiempo máximo (ms) que tarda cada hilo de suma, para que se vea el trabajo en paralelo
    public final int retardoMaximo;

    public Parametros(int filas, int columnas, int valorMinimo, int valorMaximo, int retardoMaximo) {
        this.filas = filas;
        this.columnas = columnas;
        this.valorMinimo = valorMinimo;
        this.valorMaximo = valorMaximo;
        this.retardoMaximo = retardoMaximo;
    }

    public static Parametros porDefecto() {
        return new Parametros(3, 3, 0, 9, 2000);
    }

    /**
     * Comprueba que los parámetros tienen sentido.
     * @return null si son válidos, o el mensaje de error.
     */
    public String validar() {
        if (filas < 1 || columnas < 1) return "La matriz debe tener al menos 1 fila y 1 columna.";
        if (filas > 10 || columnas > 10) return "El tamaño máximo es 10 x 10 (serían demasiados hilos para verlo bien).";
        if (valorMaximo < valorMinimo) return "El valor máximo no puede ser menor que el mínimo.";
        if (retardoMaximo < 0) return "El retardo no puede ser negativo.";
        return null;
    }
}
