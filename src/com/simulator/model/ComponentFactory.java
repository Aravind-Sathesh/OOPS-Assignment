package com.simulator.model;

public class ComponentFactory {

    public static ANDGate createANDGate(Circuit circuit) {
        ANDGate gate = new ANDGate(circuit.getNextComponentId());
        setupNodes(circuit, gate, 2, 1);
        return gate;
    }

    public static ORGate createORGate(Circuit circuit) {
        ORGate gate = new ORGate(circuit.getNextComponentId());
        setupNodes(circuit, gate, 2, 1);
        return gate;
    }

    public static NOTGate createNOTGate(Circuit circuit) {
        NOTGate gate = new NOTGate(circuit.getNextComponentId());
        setupNodes(circuit, gate, 1, 1);
        return gate;
    }

    public static XORGate createXORGate(Circuit circuit) {
        XORGate gate = new XORGate(circuit.getNextComponentId());
        setupNodes(circuit, gate, 2, 1);
        return gate;
    }

    public static Switch createSwitch(Circuit circuit) {
        Switch sw = new Switch(circuit.getNextComponentId());
        setupNodes(circuit, sw, 0, 1);
        return sw;
    }

    public static LED createLED(Circuit circuit) {
        LED led = new LED(circuit.getNextComponentId());
        setupNodes(circuit, led, 1, 0);
        return led;
    }

    /**
     * Assigns node objects to a component and spaces them evenly along
     * the left edge (inputs) and right edge (outputs) of the component body.
     *
     * Uses floating-point division so pins are always evenly distributed
     * regardless of component height or pin count.
     */
    private static void setupNodes(Circuit circuit, Component c, int numInputs, int numOutputs) {
        int h = c.getHeight();
        int w = c.getWidth();

        for (int i = 0; i < numInputs; i++) {
            Node n = new Node(circuit.getNextNodeId(), c, NodeType.INPUT);
            // Evenly space along left edge: divide height into (numInputs+1) slots
            int relY = (int) Math.round((double) h * (i + 1) / (numInputs + 1));
            n.setRelativePosition(0, relY);
            c.getInputNodes().add(n);
        }

        for (int i = 0; i < numOutputs; i++) {
            Node n = new Node(circuit.getNextNodeId(), c, NodeType.OUTPUT);
            // Evenly space along right edge
            int relY = (int) Math.round((double) h * (i + 1) / (numOutputs + 1));
            n.setRelativePosition(w, relY);
            c.getOutputNodes().add(n);
        }
    }
}
