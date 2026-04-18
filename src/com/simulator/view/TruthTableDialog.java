package com.simulator.view;

import com.simulator.controller.Simulator;
import com.simulator.controller.TruthTable;
import com.simulator.controller.TruthTableGenerator;
import com.simulator.model.Circuit;
import com.simulator.util.CircuitFileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class TruthTableDialog extends JDialog {

    private final Circuit circuit;
    private final Simulator simulator;
    private TruthTable generatedTable;

    // UI holders — populated after generation completes
    private JPanel centerPanel;
    private JLabel statusLabel;

    public TruthTableDialog(JFrame parent, Circuit circuit, Simulator simulator) {
        super(parent, "Truth Table", true);
        this.circuit   = circuit;
        this.simulator = simulator;

        setSize(640, 460);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(0, 0));
        setResizable(true);

        // Header
        JLabel header = new JLabel("Truth Table Generator", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        add(header, BorderLayout.NORTH);

        // Center — shows either a spinner/message or the finished table
        centerPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Generating...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        centerPanel.add(statusLabel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom close button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        int numSwitches = circuit.getSwitches().size();

        if (numSwitches == 0) {
            statusLabel.setText("No switches found. Add switches to generate a truth table.");
            return;
        }

        if (circuit.getLEDs().isEmpty()) {
            statusLabel.setText("No LEDs found. Add at least one LED as output.");
            return;
        }

        // Warn for large tables
        if (numSwitches > 10) {
            int res = JOptionPane.showConfirmDialog(parent,
                    "Circuit has " + numSwitches + " switches ("
                    + (1 << numSwitches) + " rows).\nThis may take a while. Continue?",
                    "Large Table Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (res != JOptionPane.YES_OPTION) {
                statusLabel.setText("Generation cancelled.");
                return;
            }
        }

        statusLabel.setText("Generating table for " + numSwitches
                + " switch(es)... please wait.");

        // Run generation off the EDT to keep UI responsive
        SwingWorker<TruthTable, Void> worker = new SwingWorker<TruthTable, Void>() {
            @Override
            protected TruthTable doInBackground() {
                TruthTableGenerator gen = new TruthTableGenerator(circuit, simulator);
                return gen.generate();
            }

            @Override
            protected void done() {
                try {
                    generatedTable = get();
                    buildTableUI();
                } catch (Exception ex) {
                    statusLabel.setText("Error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void buildTableUI() {
        if (generatedTable == null) return;

        List<String> inLabels  = generatedTable.getInputLabels();
        List<String> outLabels = generatedTable.getOutputLabels();

        int totalCols  = inLabels.size() + outLabels.size();
        String[] colNames = new String[totalCols];
        for (int i = 0; i < inLabels.size(); i++)  colNames[i] = inLabels.get(i);
        for (int i = 0; i < outLabels.size(); i++) colNames[inLabels.size() + i] = outLabels.get(i);

        int rowCount = generatedTable.getInputRows().size();
        Object[][] data = new Object[rowCount][totalCols];

        for (int r = 0; r < rowCount; r++) {
            boolean[] in  = generatedTable.getInputRows().get(r);
            boolean[] out = generatedTable.getOutputRows().get(r);
            int col = 0;
            for (boolean b : in)  data[r][col++] = b ? 1 : 0;
            for (boolean b : out) data[r][col++] = b ? 1 : 0;
        }

        DefaultTableModel model = new DefaultTableModel(data, colNames) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setFont(new Font("Monospaced", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Colour output columns differently and highlight HIGH values
        int inputCount = inLabels.size();
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setHorizontalAlignment(CENTER);
                if (col < inputCount) {
                    setBackground(new Color(235, 245, 255));
                    setForeground(Color.BLACK);
                } else {
                    boolean high = Integer.valueOf(1).equals(val);
                    setBackground(high ? new Color(200, 255, 200) : new Color(255, 220, 220));
                    setForeground(high ? new Color(0, 100, 0) : new Color(140, 0, 0));
                }
                return this;
            }
        };
        for (int i = 0; i < totalCols; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scroll = new JScrollPane(table);

        // Export button
        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.addActionListener(e -> handleExport());

        JLabel countLabel = new JLabel(rowCount + " rows  |  "
                + inLabels.size() + " input(s)  |  " + outLabels.size() + " output(s)");
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        countLabel.setForeground(Color.GRAY);

        JPanel bottomRow = new JPanel(new BorderLayout(8, 0));
        bottomRow.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        bottomRow.add(countLabel, BorderLayout.WEST);
        bottomRow.add(exportBtn,  BorderLayout.EAST);

        // Replace the center panel contents cleanly
        centerPanel.removeAll();
        centerPanel.add(scroll, BorderLayout.CENTER);
        centerPanel.add(bottomRow, BorderLayout.SOUTH);
        centerPanel.revalidate();
        centerPanel.repaint();
    }

    private void handleExport() {
        if (generatedTable == null) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Truth Table as CSV");
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                CircuitFileManager.exportTruthTableToCSV(generatedTable.toCSV(), file);
                JOptionPane.showMessageDialog(this, "Exported successfully to " + file.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Export failed:\n" + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
