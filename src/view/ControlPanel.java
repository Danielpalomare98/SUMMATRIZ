package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.FlowLayout;

/** Panel inferior: generar matrices nuevas y lanzar la suma con hilos. */
public class ControlPanel extends JPanel {
    private final JButton btnGenerar = new JButton("Generar matrices aleatorias");
    private final JButton btnSumar = new JButton("Sumar con hilos");

    public ControlPanel(Runnable accionGenerar, Runnable accionSumar) {
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
        setBorder(BorderFactory.createTitledBorder("Control"));

        add(btnGenerar);
        add(btnSumar);

        btnGenerar.addActionListener(e -> accionGenerar.run());
        btnSumar.addActionListener(e -> accionSumar.run());
    }

    public void actualizarSumando(boolean sumando) {
        btnGenerar.setEnabled(!sumando);
        btnSumar.setEnabled(!sumando);
    }
}
