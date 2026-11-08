package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/** Panel superior: cuántos hilos de suma han terminado y en qué estado está el hilo final. */
public class DataPanel extends JPanel {
    private final JLabel lblHilos = new JLabel("Hilos de suma: -", JLabel.CENTER);
    private final JProgressBar barra = new JProgressBar();
    private final JLabel lblFinal = new JLabel("Hilo final: Sin arrancar");
    private final JLabel lblEstado = new JLabel("Proceso: PARADO");

    public DataPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Estado de los hilos"));

        lblHilos.setFont(lblHilos.getFont().deriveFont(Font.BOLD, 20f));
        barra.setStringPainted(true);

        JPanel arriba = new JPanel(new BorderLayout(5, 5));
        arriba.add(lblHilos, BorderLayout.NORTH);
        arriba.add(barra, BorderLayout.CENTER);

        JPanel datos = new JPanel(new GridLayout(1, 2, 10, 4));
        datos.add(lblFinal);
        datos.add(lblEstado);

        lblEstado.setFont(lblEstado.getFont().deriveFont(Font.BOLD));
        lblEstado.setForeground(Color.RED.darker());

        add(arriba, BorderLayout.NORTH);
        add(datos, BorderLayout.CENTER);
    }

    public void actualizarProgreso(int terminados, int total) {
        lblHilos.setText("Hilos de suma terminados: " + terminados + " / " + total);
        barra.setMinimum(0);
        barra.setMaximum(Math.max(total, 1));
        barra.setValue(terminados);
        barra.setString(terminados + " / " + total);
        barra.setForeground(terminados == total && total > 0 ? new Color(40, 140, 60) : new Color(200, 120, 0));
    }

    public void actualizarHiloFinal(String estado) {
        lblFinal.setText("Hilo final: " + estado);
    }

    public void actualizarSumando(boolean sumando) {
        lblEstado.setText(sumando ? "Proceso: SUMANDO" : "Proceso: PARADO");
        lblEstado.setForeground(sumando ? new Color(40, 140, 60) : Color.RED.darker());
    }
}
