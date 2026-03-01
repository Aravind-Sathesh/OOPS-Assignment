package com.simulator.view;

import com.simulator.controller.ShortCircuitDetector;
import com.simulator.controller.Simulator;
import com.simulator.model.Circuit;
import com.simulator.util.CircuitFileManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {
    private Circuit circuit;
    private Simulator simulator;
    private ShortCircuitDetector scDetector;
    private CircuitPanel circuitPanel;
    private ToolPanel toolPanel;

    public MainFrame() {
        setTitle("Digital Circuit Simulator");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        circuit = new Circuit("Untitled");
        simulator = new Simulator(circuit);
        scDetector = new ShortCircuitDetector(circuit);

        toolPanel = new ToolPanel();
        circuitPanel = new CircuitPanel(circuit, simulator, scDetector, toolPanel);

        add(toolPanel, BorderLayout.WEST);
        add(circuitPanel, BorderLayout.CENTER);

        setupMenuBar();
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save Circuit");
        JMenuItem loadItem = new JMenuItem("Load Circuit");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        saveItem.addActionListener(e -> handleSave());
        loadItem.addActionListener(e -> handleLoad());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu circuitMenu = new JMenu("Circuit");
        JMenuItem simulateItem = new JMenuItem("Simulate Now");
        JMenuItem ttItem = new JMenuItem("Generate Truth Table");
        JMenuItem resetItem = new JMenuItem("Reset/Clear");

        simulateItem.addActionListener(e -> {
            simulator.simulate();
            circuitPanel.repaint();
        });
        
        ttItem.addActionListener(e -> {
            TruthTableDialog dialog = new TruthTableDialog(this, circuit, simulator);
            dialog.setVisible(true);
        });
        
        resetItem.addActionListener(e -> {
            circuit.reset();
            circuitPanel.repaint();
        });

        circuitMenu.add(simulateItem);
        circuitMenu.add(ttItem);
        circuitMenu.addSeparator();
        circuitMenu.add(resetItem);

        menuBar.add(fileMenu);
        menuBar.add(circuitMenu);
        setJMenuBar(menuBar);
    }

    private void handleSave() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try {
                CircuitFileManager.save(circuit, f);
                JOptionPane.showMessageDialog(this, "Saved successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleLoad() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try {
                Circuit loaded = CircuitFileManager.load(f);
                this.circuit = loaded;
                this.simulator = new Simulator(circuit);
                this.scDetector = new ShortCircuitDetector(circuit);
                this.circuitPanel.setCircuit(circuit); // Needs cascading refresh
                simulator.simulate(); // Initial state check
                circuitPanel.repaint();
                JOptionPane.showMessageDialog(this, "Loaded successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error loading: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
