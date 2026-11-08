package presenter;

import model.IModel;
import model.Parametros;
import view.IView;

public class Presenter implements IPresenter {
    private final IView view;
    private final IModel model;

    public Presenter(IView view, IModel model) {
        this.view = view;
        this.model = model;

        this.view.setPresenter(this);
        this.model.setPresenter(this);
    }

    @Override
    public void aplicarParametros(Parametros p) {
        if (model.estaSumando()) {
            view.mostrarError("Espera a que termine la suma actual.");
            return;
        }
        String error = p.validar();
        if (error != null) {
            view.mostrarError(error);
            return;
        }
        model.configurar(p);
        generarMatrices();
    }

    @Override
    public void generarMatrices() {
        if (model.estaSumando()) {
            view.mostrarError("Espera a que termine la suma actual.");
            return;
        }
        Parametros p = model.getParametros();
        view.mostrarMatrices(model.generarMatriz(), model.generarMatriz());
        view.limpiarResultado();
        view.mostrarProgreso(0, p.filas * p.columnas);
        view.mostrarEstadoHiloFinal("Sin arrancar");
        view.mostrarMensaje("--> Matrices " + p.filas + "x" + p.columnas + " generadas (valores entre "
                + p.valorMinimo + " y " + p.valorMaximo + ")");
    }

    @Override
    public void sumar(int[][] a, int[][] b) {
        if (model.estaSumando()) {
            view.mostrarMensaje("Ya hay una suma en marcha.");
            return;
        }
        if (a == null || b == null) {
            view.mostrarError("Hay alguna casilla vacía o que no es un número entero.");
            return;
        }
        if (a.length != b.length || a[0].length != b[0].length) {
            view.mostrarError("Las dos matrices deben tener el mismo tamaño para poder sumarse.");
            return;
        }
        view.limpiarResultado();
        view.mostrarSumando(true);
        view.mostrarMensaje("--> Suma iniciada");
        model.sumar(a, b);
    }

    @Override
    public Parametros getParametros() {
        return model.getParametros();
    }

    @Override
    public void notificarProgreso(int terminados, int total) {
        view.mostrarProgreso(terminados, total);
    }

    @Override
    public void notificarEstadoHiloFinal(String estado) {
        view.mostrarEstadoHiloFinal(estado);
    }

    @Override
    public void notificarResultado(int[][] c, String resumen) {
        view.mostrarResultado(c, resumen);
        view.mostrarMensaje("--> Resultado mostrado. " + resumen);
    }

    @Override
    public void notificarFinSuma() {
        view.mostrarSumando(false);
    }

    @Override
    public void notificarMensaje(String mensaje) {
        view.mostrarMensaje(mensaje);
    }
}
