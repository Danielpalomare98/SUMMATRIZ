package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Panel central: matriz A + matriz B = matriz C.
 * A y B se pueden editar a mano; C solo se rellena cuando el hilo final termina.
 */
public class MatricesPanel extends JPanel {
    private final JTable tablaA = crearTabla(true);
    private final JTable tablaB = crearTabla(true);
    private final JTable tablaC = crearTabla(false);
    private final JLabel lblResumen = new JLabel("Resultado: pendiente", JLabel.CENTER);

    public MatricesPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Matrices"));

        // A + B = C en una fila: las tablas se estiran, los signos no
        JPanel fila = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 4, 0, 4);
        Component[] piezas = {
                envolver("Matriz A (editable)", tablaA), signo("+"),
                envolver("Matriz B (editable)", tablaB), signo("="),
                envolver("Matriz C (resultado)", tablaC)
        };
        for (int i = 0; i < piezas.length; i++) {
            gbc.gridx = i;
            gbc.weightx = (i % 2 == 0) ? 1 : 0;
            fila.add(piezas[i], gbc);
        }

        lblResumen.setFont(lblResumen.getFont().deriveFont(Font.BOLD, 13f));

        add(fila, BorderLayout.CENTER);
        add(lblResumen, BorderLayout.SOUTH);
    }

    private static JTable crearTabla(boolean editable) {
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return editable;
            }
        };
        JTable t = new JTable(modelo);
        t.setTableHeader(null);
        t.setRowHeight(26);
        t.setCellSelectionEnabled(true);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(JLabel.CENTER);
        t.setDefaultRenderer(Object.class, centro);
        if (!editable) t.setBackground(new Color(235, 245, 235));
        return t;
    }

    private static JPanel envolver(String titulo, JTable tabla) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(titulo));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(180, 150));
        scroll.setMinimumSize(new Dimension(120, 100));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private static JLabel signo(String s) {
        JLabel l = new JLabel(s, JLabel.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 28f));
        return l;
    }

    private static void rellenar(JTable tabla, int[][] m) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0);
        modelo.setColumnCount(m[0].length);
        for (int[] fila : m) {
            Object[] datos = new Object[fila.length];
            for (int j = 0; j < fila.length; j++) datos[j] = fila[j];
            modelo.addRow(datos);
        }
    }

    /** @return la matriz de la tabla, o null si alguna casilla no es un entero. */
    private static int[][] leer(JTable tabla) {
        if (tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        int filas = modelo.getRowCount();
        int columnas = modelo.getColumnCount();
        if (filas == 0 || columnas == 0) return null;
        int[][] m = new int[filas][columnas];
        try {
            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < columnas; j++) {
                    m[i][j] = Integer.parseInt(String.valueOf(modelo.getValueAt(i, j)).trim());
                }
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return m;
    }

    public void mostrarMatrices(int[][] a, int[][] b) {
        rellenar(tablaA, a);
        rellenar(tablaB, b);
    }

    public int[][] getMatrizA() {
        return leer(tablaA);
    }

    public int[][] getMatrizB() {
        return leer(tablaB);
    }

    public void mostrarResultado(int[][] c, String resumen) {
        rellenar(tablaC, c);
        lblResumen.setText(resumen);
    }

    public void limpiarResultado() {
        DefaultTableModel modelo = (DefaultTableModel) tablaC.getModel();
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
        lblResumen.setText("Resultado: pendiente (se mostrará cuando terminen todos los hilos)");
    }

    public void actualizarSumando(boolean sumando) {
        tablaA.setEnabled(!sumando);
        tablaB.setEnabled(!sumando);
    }
}
