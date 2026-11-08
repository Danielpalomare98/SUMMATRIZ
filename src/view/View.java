package view;

import presenter.IPresenter;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

public class View extends JFrame implements IView, Runnable {
    private IPresenter presenter;
    private DataPanel dataPanel;
    private ConfigPanel configPanel;
    private MatricesPanel matricesPanel;
    private ControlPanel controlPanel;
    private Viewer viewer;

    @Override
    public void setPresenter(IPresenter presenter) {
        this.presenter = presenter;
        initUI();
    }

    private void initUI() {
        setTitle("Suma de matrices (MVP con hilos)");
        setSize(1050, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        dataPanel = new DataPanel();
        configPanel = new ConfigPanel(presenter);
        matricesPanel = new MatricesPanel();
        viewer = new Viewer();
        controlPanel = new ControlPanel(
                () -> presenter.generarMatrices(),
                () -> presenter.sumar(matricesPanel.getMatrizA(), matricesPanel.getMatrizB()));

        JSplitPane centro = new JSplitPane(JSplitPane.VERTICAL_SPLIT, matricesPanel, viewer);
        centro.setResizeWeight(0.6);

        add(dataPanel, BorderLayout.NORTH);
        add(configPanel, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void run() {
        mostrarMensaje("Hilo de la vista en ejecución. Pulsa 'Sumar con hilos' para empezar.");
        // Al arrancar se generan unas matrices de ejemplo
        presenter.generarMatrices();
    }

    @Override
    public void mostrarMatrices(int[][] a, int[][] b) {
        SwingUtilities.invokeLater(() -> matricesPanel.mostrarMatrices(a, b));
    }

    @Override
    public void mostrarResultado(int[][] c, String resumen) {
        SwingUtilities.invokeLater(() -> matricesPanel.mostrarResultado(c, resumen));
    }

    @Override
    public void limpiarResultado() {
        SwingUtilities.invokeLater(() -> matricesPanel.limpiarResultado());
    }

    @Override
    public void mostrarProgreso(int terminados, int total) {
        SwingUtilities.invokeLater(() -> dataPanel.actualizarProgreso(terminados, total));
    }

    @Override
    public void mostrarEstadoHiloFinal(String estado) {
        SwingUtilities.invokeLater(() -> dataPanel.actualizarHiloFinal(estado));
    }

    @Override
    public void mostrarSumando(boolean sumando) {
        SwingUtilities.invokeLater(() -> {
            dataPanel.actualizarSumando(sumando);
            configPanel.actualizarSumando(sumando);
            controlPanel.actualizarSumando(sumando);
            matricesPanel.actualizarSumando(sumando);
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        SwingUtilities.invokeLater(() -> viewer.agregarLog(mensaje));
    }

    @Override
    public void mostrarError(String error) {
        SwingUtilities.invokeLater(() -> {
            viewer.agregarLog("ERROR: " + error);
            JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }
}
