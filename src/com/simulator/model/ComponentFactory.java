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

    private static void setupNodes(Circuit circuit, Component c, int numInputs, int numOutputs) {
        for (int i = 0; i < numInputs; i++) {
            Node n = new Node(circuit.getNextNodeId(), c, NodeType.INPUT);
            n.setRelativePosition(0, (i + 1) * (40 / (numInputs + 1))); 
            c.getInputNodes().add(n);
        }
        for (int i = 0; i < numOutputs; i++) {
            Node n = new Node(circuit.getNextNodeId(), c, NodeType.OUTPUT);
            n.setRelativePosition(60, (i + 1) * (40 / (numOutputs + 1))); 
            c.getOutputNodes().add(n);
        }
    }
}
