package com.simulator.view;

import com.simulator.controller.ShortCircuitDetector;
import com.simulator.controller.ShortCircuitResult;
import com.simulator.controller.Simulator;
import com.simulator.model.*;
import com.simulator.model.Component; // explicit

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

    private Component draggedComponent = null;
    private int dragOffsetX, dragOffsetY;

    public CircuitPanel(Circuit circuit, Simulator simulator, ShortCircuitDetector scDetector, ToolPanel toolPanel) {
        this.circuit = circuit;
        this.simulator = simulator;
        this.scDetector = scDetector;
        this.toolPanel = toolPanel;

        setBackground(Color.WHITE);

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePress(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedComponent != null) {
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

    public void setCircuit(Circuit circuit) {
        this.circuit = circuit;
        repaint();
    }

    private void handleMousePress(MouseEvent e) {
        Tool tool = toolPanel.getSelectedTool();

        if (tool == Tool.SELECT) {
            // Check if clicking a switch to toggle it
            for (Component c : circuit.getComponents()) {
                if (c instanceof Switch && boundsContain(c, e.getPoint())) {
                    ((Switch) c).toggle();
                    simulator.simulate();
                    repaint();
                    return; // Toggle takes precedence over drag
                }
            }
            // Check if clicking a component to drag
            for (Component c : circuit.getComponents()) {
                if (boundsContain(c, e.getPoint())) {
                    draggedComponent = c;
                    dragOffsetX = e.getX() - c.getX();
                    dragOffsetY = e.getY() - c.getY();
                    return;
                }
            }
        } else if (tool == Tool.DELETE) {
            Component toDelete = getComponentAtPoint(e.getPoint());
            if (toDelete != null) {
                circuit.removeComponent(toDelete);
                simulator.simulate();
                repaint();
            }
        } else {
            // Adding a component
            Component newComp = null;
            switch (tool) {
                case ADD_AND: newComp = ComponentFactory.createANDGate(circuit); break;
                case ADD_OR: newComp = ComponentFactory.createORGate(circuit); break;
                case ADD_NOT: newComp = ComponentFactory.createNOTGate(circuit); break;
                case ADD_XOR: newComp = ComponentFactory.createXORGate(circuit); break;
                case ADD_SWITCH: newComp = ComponentFactory.createSwitch(circuit); break;
                case ADD_LED: newComp = ComponentFactory.createLED(circuit); break;
                default: break;
            }
            
            if (newComp != null) {
                newComp.setPosition(e.getX() - newComp.getWidth() / 2, e.getY() - newComp.getHeight() / 2);
                circuit.addComponent(newComp);
                simulator.simulate(); // Refresh states
                repaint();
            }
        }
    }
    
    private void handleDoubleClick(MouseEvent e) {
        Node clickedNode = getNodeAtPoint(e.getPoint());
        if (clickedNode != null) {
            String input = JOptionPane.showInputDialog(this, 
                "Enter Node Number for " + clickedNode.getType() + " pin (-1 to disconnect):", 
                clickedNode.getNodeNumber());
                
            if (input != null) {
                try {
                    int newNumber = Integer.parseInt(input.trim());
                    // Validate via ShortCircuitDetector
                    ShortCircuitResult result = scDetector.checkAssignment(clickedNode, newNumber);
                    if (!result.isValid()) {
                        JOptionPane.showMessageDialog(this, result.getDescription(), "Short Circuit Detected", JOptionPane.ERROR_MESSAGE);
                    } else {
                        clickedNode.setNodeNumber(newNumber);
                        simulator.simulate();
                        repaint();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid number format.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private Component getComponentAtPoint(Point p) {
        for (int i = circuit.getComponents().size() - 1; i >= 0; i--) {
            Component c = circuit.getComponents().get(i);
            if (boundsContain(c, p)) return c;
        }
        return null;
    }
    
    private Node getNodeAtPoint(Point p) {
        int tolerance = 8;
        for (Component c : circuit.getComponents()) {
            for (Node n : c.getInputNodes()) {
                Point np = n.getAbsolutePosition();
                if (p.distance(np) <= tolerance) return n;
            }
            for (Node n : c.getOutputNodes()) {
                Point np = n.getAbsolutePosition();
                if (p.distance(np) <= tolerance) return n;
            }
        }
        return null;
    }

    private boolean boundsContain(Component c, Point p) {
        Rectangle r = new Rectangle(c.getX(), c.getY(), c.getWidth(), c.getHeight());
        return r.contains(p);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2d);

        // Render Components
        for (Component c : circuit.getComponents()) {
            renderComponent(g2d, c);
        }

        // Render Wires (Netlist lines)
        Map<Integer, Point> netPaths = new HashMap<>();
        g2d.setStroke(new BasicStroke(2));
        
        for (Component c : circuit.getComponents()) {
            // Collect all nodes into the netPaths tracking to draw lines
            drawPinsAndCollectNets(g2d, c.getInputNodes(), netPaths, false);
            drawPinsAndCollectNets(g2d, c.getOutputNodes(), netPaths, true);
        }
    }
    
    private void drawPinsAndCollectNets(Graphics2D g2d, List<Node> nodes, Map<Integer, Point> netPaths, boolean isOutput) {
        for (Node n : nodes) {
            Point p = n.getAbsolutePosition();
            
            // Draw pin
            g2d.setColor(n.getValue() ? Color.RED : Color.BLACK);
            g2d.fillOval(p.x - 4, p.y - 4, 8, 8);
            
            // Draw Node Number Text
            g2d.setColor(Color.BLUE);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            String txt = n.getNodeNumber() == -1 ? "-" : String.valueOf(n.getNodeNumber());
            int txtOffset = isOutput ? 10 : -20;
            g2d.drawString(txt, p.x + txtOffset, p.y + 4);
            
            // Draw Wire lines linking matching nodeNumbers
            int netNum = n.getNodeNumber();
            if (netNum != -1) {
                if (netPaths.containsKey(netNum)) {
                    Point prevP = netPaths.get(netNum);
                    g2d.setColor(n.getValue() ? Color.RED : Color.DARK_GRAY);
                    
                    // Simple Manhattan routing (horizontal then vertical)
                    int midX = (prevP.x + p.x) / 2;
                    g2d.drawLine(prevP.x, prevP.y, midX, prevP.y);
                    g2d.drawLine(midX, prevP.y, midX, p.y);
                    g2d.drawLine(midX, p.y, p.x, p.y);
                }
                netPaths.put(netNum, p); // Update last seen point for this net
            }
        }
    }

    private void renderComponent(Graphics2D g, Component c) {
        int x = c.getX();
        int y = c.getY();
        int w = c.getWidth();
        int h = c.getHeight();

        g.setColor(Color.WHITE);
        g.fillRect(x, y, w, h);

        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2));

        if (c instanceof ANDGate) {
            g.drawRect(x, y, w - 10, h);
            g.drawArc(x + w - 30, y, 40, h, -90, 180);
            g.drawString("AND", x + 10, y + 25);
        } else if (c instanceof ORGate) {
            g.drawArc(x - 20, y, 40, h, -90, 180);
            g.drawArc(x, y, w, h * 2, 90, 90);
            g.drawArc(x, y - h, w, h * 2, 180, 90);
            g.drawString("OR", x + 15, y + 25);
        } else if (c instanceof NOTGate) {
            Polygon p = new Polygon(new int[]{x, x, x + w - 10}, new int[]{y, y + h, y + h / 2}, 3);
            g.drawPolygon(p);
            g.drawOval(x + w - 10, y + h / 2 - 5, 10, 10);
            g.drawString("NOT", x + 5, y + 25);
        } else if (c instanceof XORGate) {
            g.drawArc(x - 25, y, 40, h, -90, 180);
            g.drawArc(x - 20, y, 40, h, -90, 180);
            g.drawArc(x, y, w, h * 2, 90, 90);
            g.drawArc(x, y - h, w, h * 2, 180, 90);
            g.drawString("XOR", x + 10, y + 25);
        } else if (c instanceof Switch) {
            g.drawRect(x, y, w, h);
            boolean state = ((Switch) c).getState();
            g.setColor(state ? Color.GREEN : Color.GRAY);
            g.fillRect(x + 5, y + 5, w - 10, h - 10);
            g.setColor(Color.BLACK);
            g.drawString(state ? "ON" : "OFF", x + 15, y + 25);
        } else if (c instanceof LED) {
            boolean lit = ((LED) c).isLit();
            g.setColor(lit ? Color.RED : Color.DARK_GRAY);
            g.fillOval(x, y, w, h);
            g.setColor(Color.BLACK);
            g.drawOval(x, y, w, h);
        }
    }

    private void drawGrid(Graphics2D g) {
        g.setColor(new Color(230, 230, 230));
        g.setStroke(new BasicStroke(1));
        int gridSize = 20;
        for (int i = 0; i < getWidth(); i += gridSize) {
            g.drawLine(i, 0, i, getHeight());
        }
        for (int i = 0; i < getHeight(); i += gridSize) {
            g.drawLine(0, i, getWidth(), i);
        }
    }
}
