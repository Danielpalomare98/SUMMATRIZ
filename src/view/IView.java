package view;

import presenter.IPresenter;

public interface IView {
    void setPresenter(IPresenter presenter);
    void mostrarMatrices(int[][] a, int[][] b);
    void mostrarResultado(int[][] c, String resumen);
    void limpiarResultado();
    void mostrarProgreso(int terminados, int total);
    void mostrarEstadoHiloFinal(String estado);
    void mostrarSumando(boolean sumando);
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
}
