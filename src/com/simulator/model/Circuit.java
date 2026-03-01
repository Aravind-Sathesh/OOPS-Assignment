package com.simulator.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Circuit implements Serializable {
    private static final long serialVersionUID = 1L;

    private int circuitId;
    private String name;
    private List<Component> components;
    private int nextNodeId;
    private int nextComponentId;

    public Circuit(String name) {
        this.name = name;
        this.components = new ArrayList<>();
        this.nextNodeId = 1;
        this.nextComponentId = 1;
    }

    public void addComponent(Component c) {
        components.add(c);
    }

    public void removeComponent(Component c) {
        components.remove(c);
    }

    public List<Component> getComponents() {
        return components;
    }

    public List<Switch> getSwitches() {
        List<Switch> switches = new ArrayList<>();
        for (Component c : components) {
            if (c instanceof Switch) {
                switches.add((Switch) c);
            }
        }
        return switches;
    }

    public List<LED> getLEDs() {
        List<LED> leds = new ArrayList<>();
        for (Component c : components) {
            if (c instanceof LED) {
                leds.add((LED) c);
            }
        }
        return leds;
    }

    public Node getNodeById(int id) {
        for (Component c : components) {
            for (Node n : c.getInputNodes()) {
                if (n.getNodeId() == id) return n;
            }
            for (Node n : c.getOutputNodes()) {
                if (n.getNodeId() == id) return n;
            }
        }
        return null; 
    }
    
    // Finds all nodes that share a common nodeNumber (netlist identifier)
    public List<Node> getNodesByNumber(int nodeNumber) {
        List<Node> nodes = new ArrayList<>();
        if (nodeNumber == -1) return nodes;

        for (Component c : components) {
            for (Node n : c.getInputNodes()) {
                if (n.getNodeNumber() == nodeNumber) nodes.add(n);
            }
            for (Node n : c.getOutputNodes()) {
                if (n.getNodeNumber() == nodeNumber) nodes.add(n);
            }
        }
        return nodes;
    }

    public int getNextNodeId() {
        return nextNodeId++;
    }

    public int getNextComponentId() {
        return nextComponentId++;
    }

    public void reset() {
        components.clear();
        nextNodeId = 1;
        nextComponentId = 1;
    }
}
