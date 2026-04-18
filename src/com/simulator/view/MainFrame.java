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
    private StatusBar statusBar;

    public MainFrame() {
        setTitle("Digital Circuit Simulator");
        setSize(1100, 750);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        circuit   = new Circuit("Untitled");
        simulator = new Simulator(circuit);
        scDetector = new ShortCircuitDetector(circuit);

        toolPanel    = new ToolPanel();
        statusBar    = new StatusBar();
        circuitPanel = new CircuitPanel(circuit, simulator, scDetector, toolPanel, statusBar);

        // Keep status bar in sync with tool changes
        toolPanel.setOnToolChanged(toolName -> {
            statusBar.setMode(toolName);
            updateStatusHint(toolName);
        });

        add(toolPanel,    BorderLayout.WEST);
        add(circuitPanel, BorderLayout.CENTER);
        add(statusBar,    BorderLayout.SOUTH);

        setupMenuBar();
        statusBar.setMessage("Welcome! Select a tool from the palette, then click on the canvas.");
    }

    private void updateStatusHint(String toolName) {
        switch (toolName) {
            case "SELECT":
                statusBar.setMessage("Click a component to drag it. Click a Switch to toggle it ON/OFF.");
                break;
            case "WIRE":
                statusBar.setMessage("Click a source pin, then click the destination pin to connect them.");
                break;
            case "DELETE":
                statusBar.setMessage("Click a component or pin to delete / disconnect it.");
                break;
            case "AND": case "OR": case "NOT": case "XOR":
            case "SWITCH": case "LED":
                statusBar.setMessage("Click anywhere on the canvas to place a " + toolName + ".");
                break;
            default:
                statusBar.setMessage("Tool selected: " + toolName);
        }
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // ---- File menu ----
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem  = new JMenuItem("Save Circuit");
        JMenuItem loadItem  = new JMenuItem("Load Circuit");
        JMenuItem exitItem  = new JMenuItem("Exit");

        saveItem.setAccelerator(KeyStroke.getKeyStroke("ctrl S"));
        loadItem.setAccelerator(KeyStroke.getKeyStroke("ctrl O"));

        saveItem.addActionListener(e -> handleSave());
        loadItem.addActionListener(e -> handleLoad());
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // ---- Circuit menu ----
        JMenu circuitMenu = new JMenu("Circuit");
        JMenuItem simulateItem = new JMenuItem("Run Simulation");
        JMenuItem ttItem       = new JMenuItem("Generate Truth Table");
        JMenuItem scItem       = new JMenuItem("Check Short Circuit");
        JMenuItem resetItem    = new JMenuItem("Reset / Clear Canvas");

        simulateItem.setAccelerator(KeyStroke.getKeyStroke("ctrl R"));

        simulateItem.addActionListener(e -> {
            simulator.simulate();
            circuitPanel.repaint();
            statusBar.setMessage("Simulation complete.");
        });

        ttItem.addActionListener(e -> {
            if (circuit.getSwitches().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Add at least one Switch to generate a truth table.",
                        "No Inputs", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            TruthTableDialog dialog = new TruthTableDialog(this, circuit, simulator);
            dialog.setVisible(true);
        });

        scItem.addActionListener(e -> {
            // Check each output node for multiple drivers
            boolean found = false;
            for (com.simulator.model.Component c : circuit.getComponents()) {
                for (com.simulator.model.Node n : c.getOutputNodes()) {
                    com.simulator.controller.ShortCircuitResult res =
                            scDetector.checkAssignment(n, n.getNodeNumber());
                    if (!res.isValid()) {
                        JOptionPane.showMessageDialog(this, res.getDescription(),
                                "Short Circuit Detected", JOptionPane.ERROR_MESSAGE);
                        found = true;
                        break;
                    }
                }
                if (found) break;
            }
            if (!found) {
                JOptionPane.showMessageDialog(this,
                        "No short circuits detected.", "All Clear",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        resetItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Clear the entire canvas? This cannot be undone.",
                    "Confirm Reset", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                circuit.reset();
                circuitPanel.repaint();
                statusBar.setMessage("Canvas cleared.");
            }
        });

        circuitMenu.add(simulateItem);
        circuitMenu.add(ttItem);
        circuitMenu.add(scItem);
        circuitMenu.addSeparator();
        circuitMenu.add(resetItem);

        menuBar.add(fileMenu);
        menuBar.add(circuitMenu);
        setJMenuBar(menuBar);
    }

    // -------------------------------------------------------------------------
    // File operations
    // -------------------------------------------------------------------------

    private void handleSave() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Circuit");
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            // Append extension if missing
            if (!f.getName().endsWith(".ckt")) {
                f = new File(f.getAbsolutePath() + ".ckt");
            }
            try {
                CircuitFileManager.save(circuit, f);
                statusBar.setMessage("Saved to: " + f.getName());
                JOptionPane.showMessageDialog(this, "Circuit saved successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving circuit:\n" + ex.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleLoad() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Load Circuit");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try {
                Circuit loaded = CircuitFileManager.load(f);

                // Fully replace all references so everything stays in sync
                this.circuit    = loaded;
                this.simulator  = new Simulator(circuit);
                this.scDetector = new ShortCircuitDetector(circuit);

                circuitPanel.updateReferences(circuit, simulator, scDetector);

                simulator.simulate();
                circuitPanel.repaint();
                statusBar.setMessage("Loaded: " + f.getName());
                JOptionPane.showMessageDialog(this, "Circuit loaded successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error loading circuit:\n" + ex.getMessage(),
                        "Load Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
