package model;

/**
 * Hilo final: se arranca a la vez que los demás, pero se queda bloqueado
 * en resultado.esperarFin() hasta que el último hilo de suma termina.
 * Solo entonces procesa la matriz resultado y la manda a la vista.
 */
public class HiloFinal implements Runnable {
    private final Resultado resultado;
    private final Model model;

    public HiloFinal(Resultado resultado, Model model) {
        this.resultado = resultado;
        this.model = model;
    }

    @Override
    public void run() {
        try {
            model.estadoHiloFinal("Esperando a " + resultado.getPendientes() + " hilos de suma...");
            model.registrar("Hilo-Final arrancado: esperando a que terminen los " + resultado.getTotal() + " hilos de suma");

            resultado.esperarFin(); // <-- aquí se bloquea hasta que pendientes == 0

            model.estadoHiloFinal("Procesando el resultado");
            model.registrar("Hilo-Final: todos los hilos han terminado, procesando el resultado");

            int[][] c = resultado.getMatriz();

            // Procesado del resultado: suma total, máximo y mínimo
            int sumaTotal = 0;
            int max = Integer.MIN_VALUE;
            int min = Integer.MAX_VALUE;
            for (int[] fila : c) {
                for (int valor : fila) {
                    sumaTotal += valor;
                    if (valor > max) max = valor;
                    if (valor < min) min = valor;
                }
            }

            String resumen = "Suma de todos los elementos: " + sumaTotal
                    + "   |   Máximo: " + max
                    + "   |   Mínimo: " + min;

            model.resultadoFinal(c, resumen);
            model.estadoHiloFinal("Terminado");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            model.estadoHiloFinal("Interrumpido");
        } finally {
            model.sumaTerminada();
        }
    }
}
