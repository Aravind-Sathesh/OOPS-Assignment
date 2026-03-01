package com.simulator.controller;

import com.simulator.model.Circuit;
import com.simulator.model.Component;
import com.simulator.model.Node;

import java.util.*;

public class Simulator {
    private Circuit circuit;

    public Simulator(Circuit circuit) {
        this.circuit = circuit;
    }

    public void simulate() {
        if (detectCycle()) {
            System.err.println("Cycle detected in circuit! Simulation aborted.");
            return;
        }

        List<Component> sorted = topologicalSort();
        if (sorted == null) return;

        // Evaluate in topological order
        for (Component c : sorted) {
            c.evaluate();
            // Propagate signals along the netlist
            for (Node outNode : c.getOutputNodes()) {
                int netNumber = outNode.getNodeNumber();
                if (netNumber != -1) {
                    List<Node> connectedNodes = circuit.getNodesByNumber(netNumber);
                    for (Node n : connectedNodes) {
                        if (n.getType() == com.simulator.model.NodeType.INPUT) {
                            n.setValue(outNode.getValue());
                        }
                    }
                }
            }
        }
    }

    public List<Component> topologicalSort() {
        Map<Component, Integer> inDegree = new HashMap<>();
        Map<Component, List<Component>> adjList = new HashMap<>();

        for (Component c : circuit.getComponents()) {
            inDegree.put(c, 0);
            adjList.put(c, new ArrayList<>());
        }

        for (Component srcComp : circuit.getComponents()) {
            for (Node outNode : srcComp.getOutputNodes()) {
                int netNumber = outNode.getNodeNumber();
                if (netNumber != -1) {
                    List<Node> connectedNodes = circuit.getNodesByNumber(netNumber);
                    for (Node tgtNode : connectedNodes) {
                        if (tgtNode.getType() == com.simulator.model.NodeType.INPUT) {
                            Component tgtComp = tgtNode.getOwner();
                            if (tgtComp != null && tgtComp != srcComp) { // Prevent self loops tracking
                                adjList.get(srcComp).add(tgtComp);
                                inDegree.put(tgtComp, inDegree.get(tgtComp) + 1);
                            }
                        }
                    }
                }
            }
        }

        Queue<Component> queue = new LinkedList<>();
        for (Component c : circuit.getComponents()) {
            if (inDegree.get(c) == 0) {
                queue.add(c);
            }
        }

        List<Component> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            Component u = queue.poll();
            sorted.add(u);

            for (Component v : adjList.get(u)) {
                inDegree.put(v, inDegree.get(v) - 1);
                if (inDegree.get(v) == 0) {
                    queue.add(v);
                }
            }
        }

        if (sorted.size() != circuit.getComponents().size()) {
            return null; // Cycle exists
        }

        return sorted;
    }

    public boolean detectCycle() {
        return topologicalSort() == null;
    }
}
