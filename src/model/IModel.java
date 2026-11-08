package model;

import presenter.IPresenter;

public interface IModel {
    void setPresenter(IPresenter presenter);
    Parametros getParametros();
    void configurar(Parametros parametros);
    int[][] generarMatriz();
    void sumar(int[][] a, int[][] b);
    boolean estaSumando();
}
