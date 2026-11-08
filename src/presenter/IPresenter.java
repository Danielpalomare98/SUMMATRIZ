package presenter;

import model.Parametros;

public interface IPresenter {
    // Acciones que pide la vista
    void aplicarParametros(Parametros parametros);
    void generarMatrices();
    void sumar(int[][] a, int[][] b);
    Parametros getParametros();

    // Avisos que manda el modelo
    void notificarProgreso(int terminados, int total);
    void notificarEstadoHiloFinal(String estado);
    void notificarResultado(int[][] c, String resumen);
    void notificarFinSuma();
    void notificarMensaje(String mensaje);
}
