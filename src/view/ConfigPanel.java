package view;

import model.Parametros;
import presenter.IPresenter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.text.ParseException;

/** Panel izquierdo: tamaño de las matrices, rango de valores y retardo de los hilos. */
public class ConfigPanel extends JPanel {
    private final JSpinner spFilas = spinner(3, 1, 10, 1);
    private final JSpinner spColumnas = spinner(3, 1, 10, 1);
    private final JSpinner spMin = spinner(0, -1000, 1000, 1);
    private final JSpinner spMax = spinner(9, -1000, 1000, 1);
    private final JSpinner spRetardo = spinner(2000, 0, 10000, 100);
    private final JButton btnAplicar = new JButton("Aplicar y generar");
    private final JButton btnRestaurar = new JButton("Valores por defecto");

    public ConfigPanel(IPresenter presenter) {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Parámetros"));

        JPanel campos = new JPanel(new GridLayout(0, 2, 6, 6));
        campos.add(new JLabel("Filas:"));                campos.add(spFilas);
        campos.add(new JLabel("Columnas:"));             campos.add(spColumnas);
        campos.add(new JLabel("Valor mínimo:"));         campos.add(spMin);
        campos.add(new JLabel("Valor máximo:"));         campos.add(spMax);
        campos.add(new JLabel("Retardo máx. hilo (ms):")); campos.add(spRetardo);

        JPanel botones = new JPanel(new GridLayout(2, 1, 4, 4));
        botones.add(btnAplicar);
        botones.add(btnRestaurar);

        add(campos, BorderLayout.NORTH);
        add(botones, BorderLayout.SOUTH);

        if (presenter != null) cargar(presenter.getParametros());

        btnAplicar.addActionListener(e -> {
            if (presenter != null) presenter.aplicarParametros(leer());
        });
        btnRestaurar.addActionListener(e -> {
            Parametros p = Parametros.porDefecto();
            cargar(p);
            if (presenter != null) presenter.aplicarParametros(p);
        });
    }

    private static JSpinner spinner(int valor, int min, int max, int paso) {
        return new JSpinner(new SpinnerNumberModel(valor, min, max, paso));
    }

    private static int valor(JSpinner s) {
        try {
            s.commitEdit(); // por si el usuario ha escrito el número sin pulsar Enter
        } catch (ParseException ignored) {
            // si el texto no es válido se queda el último valor correcto
        }
        return (Integer) s.getValue();
    }

    private Parametros leer() {
        return new Parametros(valor(spFilas), valor(spColumnas), valor(spMin), valor(spMax), valor(spRetardo));
    }

    private void cargar(Parametros p) {
        spFilas.setValue(p.filas);
        spColumnas.setValue(p.columnas);
        spMin.setValue(p.valorMinimo);
        spMax.setValue(p.valorMaximo);
        spRetardo.setValue(p.retardoMaximo);
    }

    public void actualizarSumando(boolean sumando) {
        btnAplicar.setEnabled(!sumando);
        btnRestaurar.setEnabled(!sumando);
    }
}
