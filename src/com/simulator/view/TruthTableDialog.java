package com.simulator.view;

import com.simulator.controller.TruthTable;
import com.simulator.controller.TruthTableGenerator;
import com.simulator.model.Circuit;
import com.simulator.controller.Simulator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import com.simulator.util.CircuitFileManager;

public class TruthTableDialog extends JDialog {
    private JTable table;
    private JLabel statusLabel;
    private JButton exportBtn;
    private TruthTable generatedTable;

    public TruthTableDialog(JFrame parent, Circuit circuit, Simulator simulator) {
        super(parent, "Truth Table Generation", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        int numSwitches = circuit.getSwitches().size();
        if (numSwitches > 10) {
            int res = JOptionPane.showConfirmDialog(parent, 
                "Circuit has " + numSwitches + " switches (" + (1 << numSwitches) + " rows).\nGenerating this table may take a long time and use significant memory. Continue?", 
                "Large Truth Table Warning", 
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (res != JOptionPane.YES_OPTION) {
                // Cancelled
                statusLabel = new JLabel("Generation cancelled.", SwingConstants.CENTER);
                add(statusLabel, BorderLayout.CENTER);
                return;
            }
        }

        statusLabel = new JLabel("Generating truth table with " + numSwitches + " switches...", SwingConstants.CENTER);
        add(statusLabel, BorderLayout.CENTER);

        // Run heavily lifting off the EDT
        SwingWorker<TruthTable, Void> worker = new SwingWorker<TruthTable, Void>() {
            @Override
            protected TruthTable doInBackground() throws Exception {
                TruthTableGenerator generator = new TruthTableGenerator(circuit, simulator);
                return generator.generate();
            }

            @Override
            protected void done() {
                try {
                    generatedTable = get();
                    buildTableUI();
                    statusLabel.setVisible(false);
                } catch (Exception ex) {
                    statusLabel.setText("Error generating truth table: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void buildTableUI() {
        if (generatedTable == null) return;

        java.util.List<String> inLabels = generatedTable.getInputLabels();
        java.util.List<String> outLabels = generatedTable.getOutputLabels();
        
        int cols = inLabels.size() + outLabels.size();
        String[] columnNames = new String[cols];
        for (int i = 0; i < inLabels.size(); i++) columnNames[i] = inLabels.get(i);
        for (int i = 0; i < outLabels.size(); i++) columnNames[inLabels.size() + i] = outLabels.get(i);

        int rows = generatedTable.getInputRows().size();
        Object[][] data = new Object[rows][cols];
        
        for (int r = 0; r < rows; r++) {
            boolean[] in = generatedTable.getInputRows().get(r);
            boolean[] out = generatedTable.getOutputRows().get(r);
            int c = 0;
            for (boolean b : in) data[r][c++] = b ? 1 : 0;
            for (boolean b : out) data[r][c++] = b ? 1 : 0;
        }

        DefaultTableModel model = new DefaultTableModel(data, columnNames);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        exportBtn = new JButton("Export to CSV");
        exportBtn.addActionListener(e -> handleExport());
        bottomPanel.add(exportBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        revalidate();
        repaint();
    }

    private void handleExport() {
        if (generatedTable == null) return;
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                CircuitFileManager.exportTruthTableToCSV(generatedTable.toCSV(), file);
                JOptionPane.showMessageDialog(this, "Export successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
