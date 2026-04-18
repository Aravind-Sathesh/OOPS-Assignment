package com.simulator.view;

import com.simulator.controller.ShortCircuitDetector;
import com.simulator.controller.ShortCircuitResult;
import com.simulator.controller.Simulator;
import com.simulator.model.*;
import com.simulator.model.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CircuitPanel extends JPanel {

    private Circuit circuit;
    private Simulator simulator;
    private ShortCircuitDetector scDetector;
    private ToolPanel toolPanel;
    private StatusBar statusBar;

    // For dragging components
    private Component draggedComponent = null;
    private int dragOffsetX, dragOffsetY;

    // For wire drawing — stores first clicked node
    private Node pendingWireSource = null;

    public CircuitPanel(Circuit circuit, Simulator simulator, ShortCircuitDetector scDetector,
                        ToolPanel toolPanel, StatusBar statusBar) {
        this.circuit = circuit;
        this.simulator = simulator;
        this.scDetector = scDetector;
        this.toolPanel = toolPanel;
        this.statusBar = statusBar;

        setBackground(Color.WHITE);

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePress(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedComponent != null && toolPanel.getSelectedTool() == Tool.SELECT) {
                    draggedComponent.setPosition(e.getX() - dragOffsetX, e.getY() - dragOffsetY);
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedComponent = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handleDoubleClick(e);
                }
            }
        };

        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    // Called after load to refresh all references
    public void updateReferences(Circuit circuit, Simulator simulator, ShortCircuitDetector scDetector) {
        this.circuit = circuit;
        this.simulator = simulator;
        this.scDetector = scDetector;
        this.pendingWireSource = null;
        this.draggedComponent = null;
        repaint();
    }

    // Legacy setter kept for compatibility
    public void setCircuit(Circuit circuit) {
        this.circuit = circuit;
        repaint();
    }

    // -------------------------------------------------------------------------
    // Mouse handling
    // -------------------------------------------------------------------------

    private void handleMousePress(MouseEvent e) {
        Tool tool = toolPanel.getSelectedTool();

        switch (tool) {
            case SELECT:
                handleSelectPress(e);
                break;
            case WIRE:
                handleWirePress(e);
                break;
            case DELETE:
                handleDeletePress(e);
                break;
            default:
                handleAddComponentPress(e, tool);
                break;
        }
    }

    private void handleSelectPress(MouseEvent e) {
        // First check if clicking a Switch — toggle it
        for (Component c : circuit.getComponents()) {
            if (c instanceof Switch && boundsContain(c, e.getPoint())) {
                ((Switch) c).toggle();
                simulator.simulate();
                boolean state = ((Switch) c).getState();
                statusBar.setMessage("Switch " + c.getId() + " turned " + (state ? "ON" : "OFF"));
                repaint();
                return;
            }
        }
        // Otherwise try to drag
        for (int i = circuit.getComponents().size() - 1; i >= 0; i--) {
            Component c = circuit.getComponents().get(i);
            if (boundsContain(c, e.getPoint())) {
                draggedComponent = c;
                dragOffsetX = e.getX() - c.getX();
                dragOffsetY = e.getY() - c.getY();
                statusBar.setMessage("Dragging component: " + c.getName() + " [ID " + c.getId() + "]");
                return;
            }
        }
        statusBar.setMessage("Clicked empty canvas.");
    }

    private void handleWirePress(MouseEvent e) {
        Node clickedNode = getNodeAtPoint(e.getPoint());

        if (clickedNode == null) {
            // Clicking empty space cancels pending wire
            if (pendingWireSource != null) {
                pendingWireSource = null;
                statusBar.setMessage("Wire cancelled. Click a node pin to start again.");
                repaint();
            } else {
                statusBar.setMessage("WIRE mode: click a node pin (dot) to start a connection.");
            }
            return;
        }

        if (pendingWireSource == null) {
            // First click — pick source node
            pendingWireSource = clickedNode;
            statusBar.setMessage("Wire started from node " + clickedNode.getNodeId()
                    + " (" + clickedNode.getType() + "). Now click the destination node.");
            repaint();
        } else {
            // Second click — complete the wire
            if (pendingWireSource == clickedNode) {
                statusBar.setMessage("Cannot connect a node to itself. Pick a different node.");
                return;
            }

            // Decide source (OUTPUT) and destination (INPUT)
            Node src = pendingWireSource;
            Node dst = clickedNode;

            // Auto-swap if user clicked in reverse order
            if (src.getType() == NodeType.INPUT && dst.getType() == NodeType.OUTPUT) {
                src = clickedNode;
                dst = pendingWireSource;
            }

            // Validate: must be OUTPUT -> INPUT
            if (src.getType() != NodeType.OUTPUT || dst.getType() != NodeType.INPUT) {
                JOptionPane.showMessageDialog(this,
                        "A wire must connect an OUTPUT pin to an INPUT pin.\n"
                        + "Node " + src.getNodeId() + " is " + src.getType()
                        + ", Node " + dst.getNodeId() + " is " + dst.getType() + ".",
                        "Invalid Connection", JOptionPane.WARNING_MESSAGE);
                pendingWireSource = null;
                repaint();
                return;
            }

            // Assign a shared net number — reuse source's net if it has one, else create new
            int netNumber = src.getNodeNumber();
            if (netNumber == -1) {
                // Find a free net number
                netNumber = findFreeNetNumber();
                src.setNodeNumber(netNumber);
            }

            // Short circuit check before assigning destination
            ShortCircuitResult result = scDetector.checkAssignment(dst, netNumber);
            if (!result.isValid()) {
                JOptionPane.showMessageDialog(this, result.getDescription(),
                        "Short Circuit Detected", JOptionPane.ERROR_MESSAGE);
                pendingWireSource = null;
                repaint();
                return;
            }

            // Also check if destination already has a different net assigned
            if (dst.getNodeNumber() != -1 && dst.getNodeNumber() != netNumber) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Destination node " + dst.getNodeId() + " is already on net "
                        + dst.getNodeNumber() + ". Reassign it to net " + netNumber + "?",
                        "Reassign Net", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    pendingWireSource = null;
                    repaint();
                    return;
                }
            }

            dst.setNodeNumber(netNumber);
            simulator.simulate();
            statusBar.setMessage("Connected: node " + src.getNodeId() + " → node "
                    + dst.getNodeId() + " on net " + netNumber + ".");
            pendingWireSource = null;
            repaint();
        }
    }

    private void handleDeletePress(MouseEvent e) {
        // Check nodes first to allow disconnecting a single pin
        Node clickedNode = getNodeAtPoint(e.getPoint());
        if (clickedNode != null) {
            clickedNode.setNodeNumber(-1);
            simulator.simulate();
            statusBar.setMessage("Disconnected node " + clickedNode.getNodeId() + ".");
            repaint();
            return;
        }
        // Otherwise delete whole component
        Component toDelete = getComponentAtPoint(e.getPoint());
        if (toDelete != null) {
            // Disconnect all its nodes first
            for (Node n : toDelete.getInputNodes()) n.setNodeNumber(-1);
            for (Node n : toDelete.getOutputNodes()) n.setNodeNumber(-1);
            circuit.removeComponent(toDelete);
            simulator.simulate();
            statusBar.setMessage("Deleted: " + toDelete.getName() + " [ID " + toDelete.getId() + "]");
            repaint();
        }
    }

    private void handleAddComponentPress(MouseEvent e, Tool tool) {
        Component newComp = null;
        switch (tool) {
            case ADD_AND:    newComp = ComponentFactory.createANDGate(circuit);  break;
            case ADD_OR:     newComp = ComponentFactory.createORGate(circuit);   break;
            case ADD_NOT:    newComp = ComponentFactory.createNOTGate(circuit);  break;
            case ADD_XOR:    newComp = ComponentFactory.createXORGate(circuit);  break;
            case ADD_SWITCH: newComp = ComponentFactory.createSwitch(circuit);   break;
            case ADD_LED:    newComp = ComponentFactory.createLED(circuit);      break;
            default: break;
        }
        if (newComp != null) {
            newComp.setPosition(e.getX() - newComp.getWidth() / 2, e.getY() - newComp.getHeight() / 2);
            circuit.addComponent(newComp);
            simulator.simulate();
            statusBar.setMessage("Added " + newComp.getName() + " [ID " + newComp.getId() + "]. "
                    + "Double-click pins to assign net numbers manually.");
            repaint();
        }
    }

    // Double-click on a pin: manual net number entry (fallback / power-user feature)
    private void handleDoubleClick(MouseEvent e) {
        Node clickedNode = getNodeAtPoint(e.getPoint());
        if (clickedNode != null) {
            String current = clickedNode.getNodeNumber() == -1
                    ? "" : String.valueOf(clickedNode.getNodeNumber());
            String input = (String) JOptionPane.showInputDialog(this,
                    "Manually assign net number for " + clickedNode.getType()
                            + " pin [node ID " + clickedNode.getNodeId() + "].\n"
                            + "Enter -1 to disconnect.",
                    "Assign Net Number",
                    JOptionPane.PLAIN_MESSAGE, null, null, current);

            if (input == null) return; // cancelled

            try {
                int newNumber = Integer.parseInt(input.trim());
                if (newNumber != -1) {
                    ShortCircuitResult result = scDetector.checkAssignment(clickedNode, newNumber);
                    if (!result.isValid()) {
                        JOptionPane.showMessageDialog(this, result.getDescription(),
                                "Short Circuit Detected", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                clickedNode.setNodeNumber(newNumber);
                simulator.simulate();
                statusBar.setMessage("Node " + clickedNode.getNodeId() + " assigned to net "
                        + (newNumber == -1 ? "(disconnected)" : newNumber));
                repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid integer.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private int findFreeNetNumber() {
        int max = 0;
        for (Component c : circuit.getComponents()) {
            for (Node n : c.getInputNodes()) {
                if (n.getNodeNumber() > max) max = n.getNodeNumber();
            }
            for (Node n : c.getOutputNodes()) {
                if (n.getNodeNumber() > max) max = n.getNodeNumber();
            }
        }
        return max + 1;
    }

    private Component getComponentAtPoint(Point p) {
        for (int i = circuit.getComponents().size() - 1; i >= 0; i--) {
            Component c = circuit.getComponents().get(i);
            if (boundsContain(c, p)) return c;
        }
        return null;
    }

    private Node getNodeAtPoint(Point p) {
        int tolerance = 9;
        for (Component c : circuit.getComponents()) {
            for (Node n : c.getInputNodes()) {
                if (p.distance(n.getAbsolutePosition()) <= tolerance) return n;
            }
            for (Node n : c.getOutputNodes()) {
                if (p.distance(n.getAbsolutePosition()) <= tolerance) return n;
            }
        }
        return null;
    }

    private boolean boundsContain(Component c, Point p) {
        return new Rectangle(c.getX(), c.getY(), c.getWidth(), c.getHeight()).contains(p);
    }

    // -------------------------------------------------------------------------
    // Painting
    // -------------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawGrid(g2d);
        drawWires(g2d);
        drawComponents(g2d);
        drawPendingWireIndicator(g2d);

        g2d.dispose();
    }

    private void drawGrid(Graphics2D g) {
        g.setColor(new Color(235, 235, 235));
        g.setStroke(new BasicStroke(1));
        int gs = 20;
        for (int x = 0; x < getWidth(); x += gs) g.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += gs) g.drawLine(0, y, getWidth(), y);
    }

    private void drawWires(Graphics2D g) {
        // Collect one representative point per net number to draw lines between them
        Map<Integer, java.util.List<Point>> netPoints = new HashMap<>();
        for (Component c : circuit.getComponents()) {
            collectNetPoints(c.getInputNodes(), netPoints);
            collectNetPoints(c.getOutputNodes(), netPoints);
        }

        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Map.Entry<Integer, java.util.List<Point>> entry : netPoints.entrySet()) {
            java.util.List<Point> pts = entry.getValue();
            if (pts.size() < 2) continue;

            // Determine if net is active (any node on it is HIGH)
            boolean active = isNetActive(entry.getKey());
            g.setColor(active ? new Color(200, 30, 30) : new Color(50, 50, 50));

            // Draw Manhattan-routed lines between consecutive points
            for (int i = 0; i < pts.size() - 1; i++) {
                Point a = pts.get(i);
                Point b = pts.get(i + 1);
                int midX = (a.x + b.x) / 2;
                g.drawLine(a.x, a.y, midX, a.y);
                g.drawLine(midX, a.y, midX, b.y);
                g.drawLine(midX, b.y, b.x, b.y);
            }
        }
    }

    private void collectNetPoints(List<Node> nodes, Map<Integer, java.util.List<Point>> map) {
        for (Node n : nodes) {
            if (n.getNodeNumber() != -1) {
                map.computeIfAbsent(n.getNodeNumber(), k -> new java.util.ArrayList<>())
                   .add(n.getAbsolutePosition());
            }
        }
    }

    private boolean isNetActive(int netNumber) {
        for (Component c : circuit.getComponents()) {
            for (Node n : c.getOutputNodes()) {
                if (n.getNodeNumber() == netNumber && n.getValue()) return true;
            }
        }
        return false;
    }

    private void drawComponents(Graphics2D g) {
        for (Component c : circuit.getComponents()) {
            renderComponent(g, c);
            renderPins(g, c);
        }
    }

    // Highlight pending wire source node
    private void drawPendingWireIndicator(Graphics2D g) {
        if (pendingWireSource == null) return;
        Point p = pendingWireSource.getAbsolutePosition();
        g.setColor(new Color(255, 165, 0, 180));
        g.setStroke(new BasicStroke(2));
        g.drawOval(p.x - 7, p.y - 7, 14, 14);
    }

    private void renderPins(Graphics2D g, Component c) {
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        renderPinList(g, c.getInputNodes(), false);
        renderPinList(g, c.getOutputNodes(), true);
    }

    private void renderPinList(Graphics2D g, List<Node> nodes, boolean isOutput) {
        for (Node n : nodes) {
            Point p = n.getAbsolutePosition();
            boolean isSource = (n == pendingWireSource);

            // Pin dot
            if (isSource) {
                g.setColor(new Color(255, 140, 0));
            } else {
                g.setColor(n.getValue() ? new Color(200, 30, 30) : new Color(30, 30, 30));
            }
            g.fillOval(p.x - 4, p.y - 4, 8, 8);
            g.setColor(Color.WHITE);
            g.drawOval(p.x - 4, p.y - 4, 8, 8);

            // Node ID (small, internal)
            g.setColor(new Color(80, 80, 80));
            String idTxt = "#" + n.getNodeId();
            g.drawString(idTxt, p.x + (isOutput ? 10 : -24), p.y - 6);

            // Net number (larger, coloured)
            String netTxt = n.getNodeNumber() == -1 ? "·" : String.valueOf(n.getNodeNumber());
            g.setColor(n.getNodeNumber() == -1 ? Color.LIGHT_GRAY : new Color(30, 90, 200));
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.drawString(netTxt, p.x + (isOutput ? 10 : -16), p.y + 5);
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        }
    }

    private void renderComponent(Graphics2D g, Component c) {
        int x = c.getX(), y = c.getY(), w = c.getWidth(), h = c.getHeight();

        // Shadow
        g.setColor(new Color(0, 0, 0, 30));
        g.fillRoundRect(x + 3, y + 3, w, h, 8, 8);

        // Body fill
        if (c instanceof Switch) {
            g.setColor(((Switch) c).getState()
                    ? new Color(180, 240, 180) : new Color(240, 200, 200));
        } else if (c instanceof LED) {
            g.setColor(((LED) c).isLit()
                    ? new Color(255, 80, 80) : new Color(80, 80, 80));
        } else {
            g.setColor(new Color(230, 240, 255));
        }
        g.fillRoundRect(x, y, w, h, 8, 8);

        // Border
        g.setColor(new Color(100, 120, 160));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, h, 8, 8);

        // Label
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();

        if (c instanceof Switch) {
            String lbl = ((Switch) c).getState() ? "ON" : "OFF";
            g.setColor(((Switch) c).getState() ? new Color(0, 120, 0) : new Color(160, 0, 0));
            int tx = x + (w - fm.stringWidth(lbl)) / 2;
            g.drawString(lbl, tx, y + h / 2 + fm.getAscent() / 2 - 2);

            // Draw a small toggle-like indicator
            int iw = w - 20, ih = 8, ix = x + 10, iy = y + h - 14;
            g.setColor(Color.LIGHT_GRAY);
            g.fillRoundRect(ix, iy, iw, ih, ih, ih);
            g.setColor(((Switch) c).getState() ? new Color(0, 160, 0) : new Color(160, 0, 0));
            int knobX = ((Switch) c).getState() ? ix + iw - ih : ix;
            g.fillOval(knobX, iy, ih, ih);

        } else if (c instanceof LED) {
            String lbl = "LED";
            g.setColor(((LED) c).isLit() ? Color.WHITE : Color.LIGHT_GRAY);
            int tx = x + (w - fm.stringWidth(lbl)) / 2;
            g.drawString(lbl, tx, y + h / 2 + fm.getAscent() / 2 - 2);

            // Glow effect when lit
            if (((LED) c).isLit()) {
                g.setColor(new Color(255, 100, 100, 60));
                g.fillOval(x - 5, y - 5, w + 10, h + 10);
            }
        } else {
            // Gate: draw standard gate shape and label
            String label = c.getName();
            g.setColor(new Color(40, 60, 120));
            int tx = x + (w - fm.stringWidth(label)) / 2;
            g.drawString(label, tx, y + h / 2 + fm.getAscent() / 2 - 2);

            // Draw gate-specific symbol overlay
            drawGateSymbol(g, c, x, y, w, h);
        }

        // Component ID label (small, top-left corner)
        g.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g.setColor(Color.GRAY);
        g.drawString("C" + c.getId(), x + 3, y + 10);
    }

    private void drawGateSymbol(Graphics2D g, Component c, int x, int y, int w, int h) {
        g.setColor(new Color(100, 120, 160));
        g.setStroke(new BasicStroke(1f));
        int mx = x + w / 2, my = y + h / 2;

        if (c instanceof ANDGate) {
            // Simple D-shape on the right half
            g.drawLine(mx, y + 6, mx, y + h - 6);
            g.drawArc(mx - 10, y + 6, 20, h - 12, -90, 180);
        } else if (c instanceof ORGate) {
            // Curved shield shape
            g.drawArc(x + 5, y + 5, w / 2, h - 10, 90, 180);
            g.drawArc(x + w / 4, y + 5, w / 2, h - 10, -90, 180);
        } else if (c instanceof NOTGate) {
            // Triangle with bubble
            int[] px = {x + 8, x + 8, x + w - 14};
            int[] py = {y + 6, y + h - 6, my};
            g.drawPolygon(px, py, 3);
            g.drawOval(x + w - 14, my - 4, 8, 8);
        } else if (c instanceof XORGate) {
            // Like OR but with extra curved line
            g.drawArc(x + 3, y + 5, w / 2, h - 10, 90, 180);
            g.drawArc(x + 5, y + 5, w / 2, h - 10, 90, 180);
            g.drawArc(x + w / 4, y + 5, w / 2, h - 10, -90, 180);
        }
    }
}
